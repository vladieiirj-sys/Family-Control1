package com.familycontrol.app

import android.content.Context
import org.json.JSONObject
import java.util.Calendar

internal object UsageArchive {
    private const val STORE = "usage_archive"
    private const val RETENTION = 365
    fun enabled(context: Context): Boolean =
        context.getSharedPreferences("family_rules",0).getBoolean("usage_archive_enabled",false)

    private fun key(daysAgo: Int): String {
        val day = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR,-daysAgo) }
        return LimitRules.dateKey(day)
    }

    @Synchronized fun save(context: Context, daysAgo: Int, data: ManagedLimitRunner.DayUsage) {
        if (!enabled(context) || !ManagedLimitRunner.hasUsageAccess(context) || data.elapsed <= 0L) return
        val prefs = context.getSharedPreferences(STORE,0)
        val date = key(daysAgo)
        val old = read(context,daysAgo)
        if (old != null && old.elapsed > data.elapsed) return
        val apps = JSONObject()
        data.apps.forEach { (pkg,time) -> apps.put(pkg,time) }
        val record = JSONObject().put("elapsed",data.elapsed).put("apps",apps)
        val edit = prefs.edit().putString(date,record.toString())
        val cutoff = key(RETENTION-1)
        prefs.all.keys.filter { it < cutoff }.forEach { edit.remove(it) }
        edit.apply()
    }

    @Synchronized fun read(context: Context, daysAgo: Int): ManagedLimitRunner.DayUsage? {
        if (!enabled(context) || !ManagedLimitRunner.hasUsageAccess(context)) return null
        return runCatching {
            val raw = context.getSharedPreferences(STORE,0).getString(key(daysAgo),null) ?: return null
            val record = JSONObject(raw)
            val apps = record.getJSONObject("apps")
            ManagedLimitRunner.DayUsage(record.getLong("elapsed"),apps.keys().asSequence().associateWith { apps.getLong(it) })
        }.getOrNull()
    }

    @Synchronized fun clear(context: Context) {
        context.getSharedPreferences(STORE,0).edit().clear().apply()
    }
}
