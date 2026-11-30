package com.familycontrol.app
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Intent
import java.util.Calendar

object ManagedLimitRunner {
    private data class DailyUsage(val packageName: String,val totalTimeInForeground: Long)
    private data class UsageResult(val rows: List<DailyUsage>, val elapsed: Long)
    internal fun hasUsageAccess(context: android.content.Context): Boolean {
        val ops = context.getSystemService(android.content.Context.APP_OPS_SERVICE) as android.app.AppOpsManager
        return ops.checkOpNoThrow(android.app.AppOpsManager.OPSTR_GET_USAGE_STATS,android.os.Process.myUid(),context.packageName)==android.app.AppOpsManager.MODE_ALLOWED
    }
    private fun getTodayUsage(context: android.content.Context, schoolOnly: Boolean = false, daysAgo: Int = 0): UsageResult? {
        val manager = context.getSystemService(android.content.Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val current = System.currentTimeMillis()
        val day = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -daysAgo.coerceIn(0, 29))
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val midnight = day.timeInMillis
        val now = minOf(current, (day.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }.timeInMillis)
        val lookback = Calendar.getInstance().apply {
            timeInMillis = midnight
            add(Calendar.DAY_OF_YEAR, -1)
        }.timeInMillis
        val events = manager.queryEvents(lookback, now) ?: return null
        val prefs = context.getSharedPreferences("family_rules", 0)
        val active = mutableMapOf<String, Long>()
        val totals = mutableMapOf<String, Long>()
        val intervals = mutableListOf<Pair<Long, Long>>()
        fun close(pkg: String, end: Long) {
            val start = active.remove(pkg) ?: return
            val from = maxOf(start, midnight)
            val until = minOf(end, now)
            if (until > from && !schoolOnly) intervals.add(from to until)
            var duration = (until - from).coerceAtLeast(0L)
            if (schoolOnly) {
                duration = 0L
                var cursor = from
                val cal = Calendar.getInstance()
                while (cursor < until) {
                    cal.timeInMillis = cursor
                    val next = minOf(until, cursor + 60000L - cursor % 60000L)
                    if (LimitRules.schoolActive(prefs, cal)) duration += next - cursor
                    cursor = next
                }
            }
            totals[pkg] = (totals[pkg] ?: 0L) + duration
        }
        val event = UsageEvents.Event()
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.eventType in listOf(16, 26, 27)) {
                active.keys.toList().forEach { close(it, event.timeStamp) }
                continue
            }
            val pkg = event.packageName ?: continue
            when (event.eventType) {
                UsageEvents.Event.MOVE_TO_FOREGROUND -> active.putIfAbsent(pkg, event.timeStamp)
                UsageEvents.Event.MOVE_TO_BACKGROUND -> close(pkg, event.timeStamp)
            }
        }
        active.keys.toList().forEach { close(it, now) }
        var elapsed = 0L
        var end = midnight
        for ((from, until) in intervals.sortedBy { it.first }) {
            elapsed += (until - maxOf(from, end)).coerceAtLeast(0L)
            end = maxOf(end, until)
        }
        return UsageResult(totals.filterValues { it > 0L }.map { DailyUsage(it.key, it.value) }
            .sortedByDescending { it.totalTimeInForeground }, elapsed)
    }


    internal fun usageSnapshot(context: android.content.Context, schoolOnly: Boolean = false): Map<String, Long>? =
        if (hasUsageAccess(context)) runCatching { getTodayUsage(context, schoolOnly)?.rows?.associate { it.packageName to it.totalTimeInForeground } }.getOrNull() else null

    internal fun elapsedToday(context: android.content.Context): Long? =
        if (hasUsageAccess(context)) runCatching { getTodayUsage(context)?.elapsed }.getOrNull() else null

    internal data class DayUsage(val elapsed: Long, val apps: Map<String, Long>)
    internal fun dayUsage(context: android.content.Context, daysAgo: Int): DayUsage? =
        if (hasUsageAccess(context)) runCatching {
            if (daysAgo !in 0..364) return null
            if (daysAgo > 29) return UsageArchive.read(context,daysAgo)
            val live = getTodayUsage(context, daysAgo = daysAgo)?.let { result ->
                DayUsage(result.elapsed, result.rows.associate { it.packageName to it.totalTimeInForeground })
            }
            if (live != null) UsageArchive.save(context,daysAgo,live)
            val archived = UsageArchive.read(context,daysAgo)
            if (daysAgo > 0 && archived != null && (live == null || archived.elapsed > live.elapsed)) archived else live
        }.getOrNull() else null

    internal fun needsBackgroundChecks(context: android.content.Context): Boolean {
        val prefs = context.getSharedPreferences("family_rules", 0)
        if (UsageArchive.enabled(context) && hasUsageAccess(context)) return true
        if (!prefs.getBoolean("child_mode", false)) return false
        val policy = DevicePolicyBridge(context)
        return policy.ready() ||
            (LimitRules.dailyEnabled(prefs) && LimitRules.dailyNotificationEnabled(prefs))
    }

    @Synchronized fun reconcile(context: android.content.Context) {
        val policy = DevicePolicyBridge(context)
        val prefs = context.getSharedPreferences("family_rules", 0)
        val owner = policy.ready()
        val notify = LimitRules.dailyEnabled(prefs) && LimitRules.dailyNotificationEnabled(prefs)
        val child = prefs.getBoolean("child_mode", false)
        val now = Calendar.getInstance()
        val day = LimitRules.dateKey(now)
        val usage = if (child && (owner || notify) && hasUsageAccess(context)) {
            runCatching { getTodayUsage(context) }.getOrNull()
        } else null
        if (UsageArchive.enabled(context) && hasUsageAccess(context)) {
            if (usage != null) {
                UsageArchive.save(context,0,DayUsage(usage.elapsed,usage.rows.associate { it.packageName to it.totalTimeInForeground }))
            } else dayUsage(context,0)
            dayUsage(context,1)
        }
        updateDailyNotification(context, prefs, day, LimitRules.dailyNotificationState(prefs, usage?.elapsed, now))
        if (!owner) return

        val previous = prefs.getStringSet("managed_suspended", emptySet()).orEmpty().toSet()
        val next = previous.toMutableSet()
        val apps = context.packageManager.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
            .map { it.activityInfo.packageName }.toSet() + previous
        val totals = usage?.rows.orEmpty().associate { it.packageName to it.totalTimeInForeground }
        val quotaDay = prefs.getString("managed_quota_day", null)
        val previousAppLimits = prefs.getStringSet("managed_app_limits", emptySet()).orEmpty()
        val reachedAppLimits = mutableSetOf<String>()
        for (pkg in apps) {
            val appLimit = LimitRules.individualLimitMinutes(prefs, pkg)
            val appReached = if (usage != null) {
                appLimit > 0 && (totals[pkg] ?: 0L) >= appLimit * 60_000L
            } else {
                appLimit > 0 && pkg in previous &&
                    quotaDay == day && "$appLimit:$pkg" in previousAppLimits
            }
            if (usage != null && appReached) reachedAppLimits.add("$appLimit:$pkg")
            val blocked = LimitRules.restriction(prefs, pkg, appReached, exempt = false, now = now) != null &&
                policy.eligible(pkg)
            if (blocked && pkg !in previous && policy.apply(pkg, true)) next.add(pkg)
            if (!blocked && pkg in previous && policy.apply(pkg, false)) next.remove(pkg)
        }
        val edit = prefs.edit().putStringSet("managed_suspended", next)
        if (usage != null) {
            edit.putString("managed_quota_day", day)
                .putStringSet("managed_app_limits", reachedAppLimits)
        }
        edit.apply()
        scheduleSchoolBoundary(context)
    }

    private fun updateDailyNotification(
        context: android.content.Context, prefs: android.content.SharedPreferences, day: String, exhausted: Boolean?
    ) {
        val id = 4204
        val manager = context.getSystemService(android.content.Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        val notifiedDay = prefs.getString("admin_lock_day", null)
        if (exhausted == false || notifiedDay != day) {
            manager.cancel(id)
            if (notifiedDay != null) prefs.edit().remove("admin_lock_day").apply()
        }
        if (exhausted != true || notifiedDay == day) return
        if (android.os.Build.VERSION.SDK_INT >= 24 && !manager.areNotificationsEnabled()) return
        val channel = "family_limits"
        val builder = if (android.os.Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(android.app.NotificationChannel(
                channel, "Лимиты Family Control", android.app.NotificationManager.IMPORTANCE_DEFAULT
            ))
            if (manager.getNotificationChannel(channel)?.importance == android.app.NotificationManager.IMPORTANCE_NONE) return
            android.app.Notification.Builder(context, channel)
        } else android.app.Notification.Builder(context)
        val intent = android.app.PendingIntent.getActivity(
            context, id, Intent(context, MainActivity::class.java),
            android.app.PendingIntent.FLAG_IMMUTABLE or android.app.PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notification = builder.setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Экранное время закончилось")
            .setContentText("Откройте Family Control для запроса дополнительного времени")
            .setContentIntent(intent).setAutoCancel(true).build()
        runCatching { manager.notify(id, notification) }
            .onSuccess { prefs.edit().putString("admin_lock_day", day).apply() }
    }

    private fun scheduleSchoolBoundary(context: android.content.Context) {
        val prefs = context.getSharedPreferences("family_rules",0)
        val scheduler = context.getSystemService(android.content.Context.JOB_SCHEDULER_SERVICE) as android.app.job.JobScheduler
        scheduler.cancel(4202)
        if (!prefs.getBoolean("child_mode",false) || !DevicePolicyBridge(context).ready()) return

        val now = Calendar.getInstance()
        val probe = (now.clone() as Calendar).apply {
            set(Calendar.SECOND,0)
            set(Calendar.MILLISECOND,0)
            if (timeInMillis <= now.timeInMillis) add(Calendar.MINUTE,1)
        }
        val initialSchool = LimitRules.schoolActive(prefs,now)
        val initialRest = LimitRules.resting(prefs,now)
        var nextBoundary: Long? = null
        repeat(10081) {
            if (LimitRules.schoolActive(prefs,probe) != initialSchool ||
                LimitRules.resting(prefs,probe) != initialRest) {
                nextBoundary = probe.timeInMillis
                return@repeat
            }
            if (nextBoundary == null) probe.add(Calendar.MINUTE,1)
        }
        val temporary = listOf("school_pause_until","extra_until")
            .map { prefs.getLong(it,0L) }
            .filter { it > now.timeInMillis }
            .minOrNull()
        val next = listOfNotNull(nextBoundary,temporary).minOrNull() ?: return
        val wait = (next-now.timeInMillis).coerceAtLeast(1000L)
        scheduler.schedule(android.app.job.JobInfo.Builder(4202,android.content.ComponentName(context,LimitCheckJob::class.java))
            .setMinimumLatency(wait).setOverrideDeadline(wait+60000L).build())
    }


}
class LimitCheckJob : android.app.job.JobService() {
    override fun onStartJob(params: android.app.job.JobParameters): Boolean {
        Thread { try { ManagedLimitRunner.reconcile(applicationContext) } finally { jobFinished(params,false) } }.start()
        return true
    }
    override fun onStopJob(params: android.app.job.JobParameters): Boolean = true
}
