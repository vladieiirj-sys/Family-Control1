package com.familycontrol.app

import android.content.SharedPreferences
import java.util.Calendar

object LimitRules {
    enum class Reason { APP_BLOCKED, APP_LIMIT, REST, SCHOOL }

    internal const val DAILY_NOTIFICATION_KEY = "daily_limit_notification"

    internal fun dailyNotificationEnabled(prefs: SharedPreferences): Boolean =
        prefs.getBoolean(DAILY_NOTIFICATION_KEY, true)

    internal fun dailyNotificationState(prefs: SharedPreferences, elapsed: Long?, now: Calendar): Boolean? {
        if (!prefs.getBoolean("child_mode", false) || !dailyNotificationEnabled(prefs)) return false
        val limit = dailyMinutes(prefs, now)
        if (limit == 0 || extraTimeActive(prefs, now)) return false
        return elapsed?.let { it >= limit * 60_000L }
    }

    internal fun dailyEnabled(prefs: SharedPreferences): Boolean =
        prefs.getBoolean("daily_enabled", prefs.getInt("limit_minutes", 0) > 0)

    internal fun baseDailyMinutes(prefs: SharedPreferences, day: Int): Int {
        val legacy = prefs.getInt("limit_minutes", 0)
        return prefs.getInt("day_$day", legacy.takeIf { it > 0 } ?: 120).coerceIn(0, 1440)
    }

    internal fun dateKey(now: Calendar): String =
        java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.ROOT).apply {
            timeZone = now.timeZone
        }.format(now.time)

    fun dailyMinutes(prefs: SharedPreferences, now: Calendar = Calendar.getInstance()): Int {
        if (!dailyEnabled(prefs)) return 0
        val day = (now.get(Calendar.DAY_OF_WEEK) + 5) % 7
        val base = baseDailyMinutes(prefs, day)
        val extra = if (prefs.getString("extra_day", "") == dateKey(now)) prefs.getInt("extra_minutes", 0) else 0
        return if (base > 0) (base + extra).coerceIn(0, 1440) else 0
    }
    fun resting(prefs: SharedPreferences, now: Calendar = Calendar.getInstance()): Boolean {
        if (!prefs.getBoolean("rest_enabled", false)) return false
        val day = (now.get(Calendar.DAY_OF_WEEK)+5)%7
        val minute = now.get(Calendar.HOUR_OF_DAY)*60+now.get(Calendar.MINUTE)
        val start = prefs.getInt("rest_start",1260)
        val end = prefs.getInt("rest_end",420)
        if(start == end) return false
        val activeDay = if(start > end && minute < end) (day+6)%7 else day
        val inWindow = if(start < end) minute >= start && minute < end else minute >= start || minute < end
        return inWindow && prefs.getBoolean("rest_day_"+activeDay,true)
    }
    fun schoolActive(prefs: SharedPreferences, now: Calendar = Calendar.getInstance()): Boolean {
        if (now.timeInMillis < prefs.getLong("school_pause_until",0L)) return false
        if (prefs.getBoolean("school_manual",false)) return true
        if (!prefs.getBoolean("school_enabled",false)) return false
        val day=(now.get(Calendar.DAY_OF_WEEK)+5)%7
        val minute=now.get(Calendar.HOUR_OF_DAY)*60+now.get(Calendar.MINUTE)
        fun activeOnDay(index: Int, at: Int, previousNight: Boolean): Boolean {
            if (!prefs.getBoolean("school_day_"+index,index<5)) return false
            val start=prefs.getInt("school_start_"+index,480).coerceIn(0,1439)
            val end=prefs.getInt("school_end_"+index,900).coerceIn(0,1439)
            if (start==end) return false
            val inWindow=if (start<end) !previousNight && at>=start && at<end
                else if (previousNight) at<end else at>=start
            if (!inWindow) return false
            val inBreak=(0..2).any { i ->
                val a=prefs.getInt("school_break_start_"+index+"_"+i,0).coerceIn(0,1439)
                val b=prefs.getInt("school_break_end_"+index+"_"+i,0).coerceIn(0,1439)
                a<b && at>=a && at<b
            }
            return !inBreak
        }
        return activeOnDay(day,minute,false) || activeOnDay((day+6)%7,minute,true)
    }
    internal fun individualLimitMinutes(prefs: SharedPreferences, pkg: String): Int =
        if (prefs.getString("app_mode_$pkg", "unlimited") == "limited") {
            prefs.getInt("app_minutes_$pkg", 60).coerceAtLeast(1)
        } else 0

    internal fun extraTimeActive(prefs: SharedPreferences, now: Calendar): Boolean =
        now.timeInMillis < prefs.getLong("extra_until", 0L)

    internal fun parentUnlockActive(until: Long, now: Long): Boolean =
        until > now && until - now <= 15 * 60_000L

    internal fun restriction(
        prefs: SharedPreferences, pkg: String, appLimitReached: Boolean, exempt: Boolean,
        now: Calendar = Calendar.getInstance()
    ): Reason? {
        if (exempt || !prefs.getBoolean("child_mode", false)) return null
        val parentApprovedUntil = prefs.getLong("ai_unlock_until_$pkg", 0L)
        val temporaryParentUnlock = parentUnlockActive(parentApprovedUntil, now.timeInMillis)
        if (prefs.getString("app_mode_$pkg", "unlimited") == "blocked" && !temporaryParentUnlock) return Reason.APP_BLOCKED
        if (resting(prefs, now)) return Reason.REST
        if (schoolActive(prefs, now) && !prefs.getBoolean("school_allow_$pkg", false)) return Reason.SCHOOL
        return Reason.APP_LIMIT.takeIf { appLimitReached && !extraTimeActive(prefs, now) }
    }
}
