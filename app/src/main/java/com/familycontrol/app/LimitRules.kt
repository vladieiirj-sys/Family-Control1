package com.familycontrol.app

import android.content.SharedPreferences
import java.util.Calendar

object LimitRules {
    enum class Reason { APP_BLOCKED, APP_LIMIT, DAILY_LIMIT, REST, SCHOOL }
    fun dailyMinutes(prefs: SharedPreferences, now: Calendar = Calendar.getInstance()): Int {
        val day = (now.get(Calendar.DAY_OF_WEEK) + 5) % 7
        val old = prefs.getInt("limit_minutes", 0)
        val base = if (prefs.getBoolean("daily_enabled", old > 0))
            prefs.getInt("day_"+day, old.takeIf { it > 0 } ?: 120).coerceIn(0,1440) else 0
        val date = java.text.SimpleDateFormat("yyyy-MM-dd",java.util.Locale.ROOT).format(now.time)
        val extra = if (prefs.getString("extra_day","")==date) prefs.getInt("extra_minutes",0) else 0
        return if(base>0) (base+extra).coerceIn(0,1440) else 0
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
        val start=prefs.getInt("school_start_"+day,480)
        val end=prefs.getInt("school_end_"+day,900)
        val inBreak = (0..2).any { i ->
            val a=prefs.getInt("school_break_start_"+day+"_"+i,0)
            val b=prefs.getInt("school_break_end_"+day+"_"+i,0)
            minute>=a && minute<b
        }
        return prefs.getBoolean("school_day_"+day,day<5) && minute>=start && minute<end && !inBreak
    }
    fun evaluate(prefs: SharedPreferences, pkg: String, appMillis: Long, totalMillis: Long, exempt: Boolean, now: Calendar = Calendar.getInstance()): Reason? {
        if(exempt || !prefs.getBoolean("child_mode",false)) return null
        val mode = prefs.getString("app_mode_"+pkg,"unlimited")
        if(mode == "blocked") return Reason.APP_BLOCKED
        if(resting(prefs,now)) return Reason.REST
        if(schoolActive(prefs,now) && !prefs.getBoolean("school_allow_"+pkg,false)) return Reason.SCHOOL
        if(now.timeInMillis < prefs.getLong("extra_until",0L)) return null
        if(mode == "limited" && appMillis >= prefs.getInt("app_minutes_"+pkg,60).coerceAtLeast(1)*60000L) return Reason.APP_LIMIT
        val daily = dailyMinutes(prefs,now)
        if(daily > 0 && totalMillis >= daily*60000L) return Reason.DAILY_LIMIT
        return null
    }
}
