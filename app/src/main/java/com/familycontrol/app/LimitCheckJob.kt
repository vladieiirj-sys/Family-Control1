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
            add(Calendar.DAY_OF_YEAR, -daysAgo.coerceIn(0, 6))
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
            getTodayUsage(context, daysAgo = daysAgo)?.let { result ->
                DayUsage(result.elapsed, result.rows.associate { it.packageName to it.totalTimeInForeground })
            }
        }.getOrNull() else null

    internal data class DayUsage(val elapsed: Long, val apps: Map<String, Long>)
    internal fun dayUsage(context: android.content.Context, daysAgo: Int): DayUsage? =
        if (hasUsageAccess(context)) runCatching {
            getTodayUsage(context, daysAgo = daysAgo)?.let { DayUsage(it.elapsed, it.rows.associate { row -> row.packageName to row.totalTimeInForeground }) }
        }.getOrNull() else null

    @Synchronized fun reconcile(context: android.content.Context) {
        val policy = DevicePolicyBridge(context)
        val aiPrefs = context.getSharedPreferences("family_rules",0)
        val nm = context.getSystemService(android.content.Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        if (!policy.ready() && !policy.adminActive()) {
            nm.cancel(4204)
            aiPrefs.edit().remove("admin_lock_day").apply()
            return
        }
        val packageManager = context.packageManager
        val previous = aiPrefs.getStringSet("managed_suspended", emptySet()).orEmpty().toSet()
        val child = aiPrefs.getBoolean("child_mode",false)
        val usage = if (child && hasUsageAccess(context)) runCatching { getTodayUsage(context) }.getOrNull() else null
        if (policy.adminActive() && !policy.ready()) {
            val daily = LimitRules.dailyMinutes(aiPrefs)
            val exhausted = child && usage != null && daily > 0 &&
                usage.elapsed >= daily * 60000L &&
                System.currentTimeMillis() >= aiPrefs.getLong("extra_until", 0L)
            val day = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.ROOT).format(java.util.Date())
            if (!exhausted && (!child || usage != null || daily <= 0 ||
                    System.currentTimeMillis() < aiPrefs.getLong("extra_until", 0L))) {
                nm.cancel(4204)
                aiPrefs.edit().remove("admin_lock_day").apply()
            }
            // Notify rather than repeatedly locking a device that may be needed for calls.
            if (exhausted && aiPrefs.getString("admin_lock_day", "") != day) {
                if (android.os.Build.VERSION.SDK_INT >= 26) nm.createNotificationChannel(android.app.NotificationChannel("family_limits", "Лимиты Family Control", android.app.NotificationManager.IMPORTANCE_DEFAULT))
                val intent = android.app.PendingIntent.getActivity(context, 4204, Intent(context, MainActivity::class.java), android.app.PendingIntent.FLAG_IMMUTABLE or android.app.PendingIntent.FLAG_UPDATE_CURRENT)
                val builder = if (android.os.Build.VERSION.SDK_INT >= 26) android.app.Notification.Builder(context, "family_limits") else android.app.Notification.Builder(context)
                val notification = builder.setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("Экранное время закончилось").setContentText("Откройте Family Control для запроса дополнительного времени").setContentIntent(intent).setAutoCancel(true).build()
                if (android.os.Build.VERSION.SDK_INT < 24 || nm.areNotificationsEnabled()) {
                    runCatching { nm.notify(4204, notification) }.onSuccess { aiPrefs.edit().putString("admin_lock_day", day).apply() }
                }
            }
            return
        }
        nm.cancel(4204)
        aiPrefs.edit().remove("admin_lock_day").apply()
        val next = previous.toMutableSet()
        val apps = packageManager.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0)
            .map { it.activityInfo.packageName }.toSet() + previous
        val totals = usage?.rows.orEmpty().associate { it.packageName to it.totalTimeInForeground }
        val total = usage?.elapsed ?: 0L
        for (pkg in apps) {
            val eligible = policy.eligible(pkg)
            val reason = LimitRules.evaluate(aiPrefs,pkg,totals[pkg] ?: 0L,total,false)
            val blocked = child && eligible && (reason != null || (usage == null && pkg in previous))
            if (blocked && pkg !in previous && policy.apply(pkg,true)) next.add(pkg)
            if (!blocked && pkg in previous && policy.apply(pkg,false)) next.remove(pkg)
        }
        aiPrefs.edit().putStringSet("managed_suspended",next).apply()
        scheduleSchoolBoundary(context)
    }

    private fun scheduleSchoolBoundary(context: android.content.Context) {
        val prefs=context.getSharedPreferences("family_rules",0)
        val scheduler=context.getSystemService(android.content.Context.JOB_SCHEDULER_SERVICE) as android.app.job.JobScheduler
        scheduler.cancel(4202)
        if (!prefs.getBoolean("child_mode",false)) return
        val now=Calendar.getInstance()
        val probe=now.clone() as Calendar
        val active=LimitRules.schoolActive(prefs,now)
        probe.set(Calendar.SECOND,0)
        probe.set(Calendar.MILLISECOND,0)
        var delay: Long?=null
        for(i in 1..10081) {
            probe.add(Calendar.MINUTE,1)
            if(LimitRules.schoolActive(prefs,probe)!=active) {
                delay=(probe.timeInMillis-now.timeInMillis).coerceAtLeast(1000L)
                break
            }
        }
        val wait=delay ?: return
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
