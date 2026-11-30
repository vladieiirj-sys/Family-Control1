package com.familycontrol.app

import android.content.SharedPreferences
import java.lang.reflect.Proxy
import java.util.Calendar
import org.junit.Assert.*
import org.junit.Test

class LimitRulesTest {
    private fun prefs(vararg entries: Pair<String, Any>): SharedPreferences {
        val values = entries.toMap()
        return Proxy.newProxyInstance(SharedPreferences::class.java.classLoader,
            arrayOf(SharedPreferences::class.java)) { _, method, args ->
            when (method.name) {
                "getBoolean", "getInt", "getLong", "getString" -> values[args!![0]] ?: args[1]
                "contains" -> values.containsKey(args!![0])
                else -> error("Unexpected preference method: " + method.name)
            }
        } as SharedPreferences
    }
    private fun time(day: Int, hour: Int, minute: Int = 0): Calendar =
        Calendar.getInstance().apply { clear(); set(2026, Calendar.NOVEMBER, day, hour, minute) }

    @Test fun dailyLimitBoundary() {
        val p = prefs("child_mode" to true, "daily_enabled" to true, "day_0" to 60)
        val now = time(30, 12)
        assertNull(LimitRules.evaluate(p,"app",0,3599999,false,now))
        assertEquals(LimitRules.Reason.DAILY_LIMIT, LimitRules.evaluate(p,"app",0,3600000,false,now))
    }

    @Test fun notifyOnlyStillEnforcesIndividualLimitsAndExplicitBlocks() {
        val p = prefs(
            "child_mode" to true, "daily_enabled" to true, "day_0" to 60,
            "daily_consequence" to "NOTIFY_ONLY", "app_mode_limited" to "limited",
            "app_minutes_limited" to 15, "app_mode_blocked" to "blocked"
        )
        val now = time(30, 12)
        assertNull(LimitRules.evaluate(p, "unlimited", 0, 3_600_000L, false, now))
        assertEquals(LimitRules.Reason.APP_LIMIT, LimitRules.evaluate(p, "limited", 900_000L, 3_600_000L, false, now))
        assertEquals(LimitRules.Reason.APP_BLOCKED, LimitRules.evaluate(p, "blocked", 0, 3_600_000L, false, now))
    }

    @Test fun notifyOnlyStillEnforcesRestAndSchoolSchedules() {
        val p = prefs(
            "child_mode" to true, "daily_enabled" to true, "day_0" to 60,
            "daily_consequence" to "NOTIFY_ONLY", "rest_enabled" to true,
            "school_enabled" to true
        )
        assertEquals(LimitRules.Reason.REST, LimitRules.evaluate(p, "app", 0, 3_600_000L, false, time(30, 22)))
        assertEquals(LimitRules.Reason.SCHOOL, LimitRules.evaluate(p, "app", 0, 3_600_000L, false, time(30, 10)))
    }

    @Test fun notificationModesSupportExistingAndUnmanagedDevices() {
        val automatic = LimitRules.DailyConsequence.read(prefs("daily_consequence" to "unknown"))
        assertEquals(LimitRules.DailyConsequence.AUTOMATIC, automatic)
        assertTrue(automatic.sendsNotification(owner = false, admin = true))
        assertFalse(automatic.sendsNotification(owner = true, admin = true))
        assertFalse(automatic.sendsNotification(owner = false, admin = false))
        assertTrue(LimitRules.DailyConsequence.NOTIFY_ONLY.sendsNotification(owner = false, admin = false))
        assertTrue(LimitRules.DailyConsequence.RESTRICT_AND_NOTIFY.sendsNotification(owner = true, admin = true))
    }

    @Test fun legacyLimitRemainsDefaultOnDaysWithoutOverrides() {
        val p = prefs("limit_minutes" to 75, "day_0" to 0, "day_2" to 120)
        assertEquals(0, LimitRules.dailyMinutes(p, time(30, 12)))
        assertEquals(75, LimitRules.dailyMinutes(p, time(30, 12).apply { add(Calendar.DAY_OF_YEAR, 1) }))
        assertEquals(120, LimitRules.dailyMinutes(p, time(30, 12).apply { add(Calendar.DAY_OF_YEAR, 2) }))
    }
    @Test fun parentAndExemptAppsAreNotBlocked() {
        val p = prefs("app_mode_app" to "blocked")
        assertNull(LimitRules.evaluate(p,"app",0,0,false))
        assertNull(LimitRules.evaluate(prefs("child_mode" to true,"app_mode_app" to "blocked"),"app",0,0,true))
    }
    @Test fun overnightRestUsesPreviousDay() {
        val p = prefs("rest_enabled" to true,"rest_day_0" to true,"rest_day_1" to false)
        assertTrue(LimitRules.resting(p,time(30,22)))
        assertTrue(LimitRules.resting(p,time(1,6).apply { add(Calendar.MONTH,1) }))
        assertFalse(LimitRules.resting(p,time(1,7).apply { add(Calendar.MONTH,1) }))
    }
    @Test fun schoolBreakAndEnd() {
        val p = prefs("school_enabled" to true,"school_break_start_0_0" to 600,"school_break_end_0_0" to 615)
        assertTrue(LimitRules.schoolActive(p,time(30,9)))
        assertFalse(LimitRules.schoolActive(p,time(30,10)))
        assertTrue(LimitRules.schoolActive(p,time(30,10,15)))
        assertFalse(LimitRules.schoolActive(p,time(30,15)))
    }
    @Test fun extraTimeDoesNotOverrideExplicitBlock() {
        val now = time(30,12)
        val p = prefs("child_mode" to true,"app_mode_app" to "blocked","extra_until" to (now.timeInMillis+60000))
        assertEquals(LimitRules.Reason.APP_BLOCKED,LimitRules.evaluate(p,"app",0,0,false,now))
    }

    @Test fun individualAppLimitBoundary() {
        val p = prefs("child_mode" to true, "app_mode_app" to "limited", "app_minutes_app" to 15)
        assertNull(LimitRules.evaluate(p,"app",899999,900000,false,time(30,12)))
        assertEquals(LimitRules.Reason.APP_LIMIT,LimitRules.evaluate(p,"app",900000,900000,false,time(30,12)))
    }
    @Test fun temporaryExtraTimeExpires() {
        val now = time(30,12)
        val p = prefs("child_mode" to true,"daily_enabled" to true,"day_0" to 60,"extra_until" to (now.timeInMillis+60000))
        assertNull(LimitRules.evaluate(p,"app",0,3600000,false,now))
        now.add(Calendar.MINUTE,1)
        assertEquals(LimitRules.Reason.DAILY_LIMIT,LimitRules.evaluate(p,"app",0,3600000,false,now))
    }
    @Test fun extraMinutesAreDateScoped() {
        val p = prefs("daily_enabled" to true,"day_0" to 60,"day_1" to 60,"extra_day" to "2026-11-30","extra_minutes" to 15)
        assertEquals(75,LimitRules.dailyMinutes(p,time(30,12)))
        assertEquals(60,LimitRules.dailyMinutes(p,time(30,12).apply { add(Calendar.DAY_OF_YEAR,1) }))
    }
    @Test fun schoolPauseExpires() {
        val now = time(30,9)
        val p = prefs("school_enabled" to true,"school_pause_until" to (now.timeInMillis+60000))
        assertFalse(LimitRules.schoolActive(p,now))
        now.add(Calendar.MINUTE,1)
        assertTrue(LimitRules.schoolActive(p,now))
    }
    @Test fun schoolAllowedAppAndManualMode() {
        val p = prefs("child_mode" to true,"school_manual" to true,"school_allow_study" to true)
        assertNull(LimitRules.evaluate(p,"study",0,0,false,time(30,20)))
        assertEquals(LimitRules.Reason.SCHOOL,LimitRules.evaluate(p,"game",0,0,false,time(30,20)))
    }
}
