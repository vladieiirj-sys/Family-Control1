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

    @Test fun dailyLimitNotifiesAtBoundaryWithoutDevicePolicy() {
        val p = prefs(
            "child_mode" to true, "daily_enabled" to true, "day_0" to 60,
            "daily_consequence" to "RESTRICT_AND_NOTIFY"
        )
        val now = time(30, 12)
        assertEquals(false, LimitRules.dailyNotificationState(p, 3_599_999L, now))
        assertEquals(true, LimitRules.dailyNotificationState(p, 3_600_000L, now))
        assertNull(LimitRules.restriction(p, "app", false, false, now))
    }

    @Test fun dailyNotificationDistinguishesUnavailableUsageFromDisabledReminder() {
        val now = time(30, 12)
        val enabled = prefs("child_mode" to true, "daily_enabled" to true, "day_0" to 60)
        val disabled = prefs(
            "child_mode" to true, "daily_enabled" to true, "day_0" to 60,
            "daily_limit_notification" to false
        )
        assertNull(LimitRules.dailyNotificationState(enabled, null, now))
        assertEquals(false, LimitRules.dailyNotificationState(disabled, 3_600_000L, now))
        assertEquals(false, LimitRules.dailyNotificationState(prefs("daily_enabled" to true), 9_000_000L, now))
    }

    @Test fun dailyNotificationSkipsDaysWithoutALimit() {
        val p = prefs("child_mode" to true, "daily_enabled" to true, "day_0" to 0)
        assertEquals(false, LimitRules.dailyNotificationState(p, 3_600_000L, time(30, 12)))
    }

    @Test fun legacyLimitRemainsDefaultOnDaysWithoutOverrides() {
        val p = prefs("limit_minutes" to 75, "day_0" to 0, "day_2" to 120)
        assertEquals(0, LimitRules.dailyMinutes(p, time(30, 12)))
        assertEquals(75, LimitRules.dailyMinutes(p, time(30, 12).apply { add(Calendar.DAY_OF_YEAR, 1) }))
        assertEquals(120, LimitRules.dailyMinutes(p, time(30, 12).apply { add(Calendar.DAY_OF_YEAR, 2) }))
    }
    @Test fun parentAndExemptAppsAreNotBlocked() {
        val p = prefs("app_mode_app" to "blocked")
        assertNull(LimitRules.restriction(p, "app", false, false))
        assertNull(LimitRules.restriction(prefs("child_mode" to true, "app_mode_app" to "blocked"), "app", false, true))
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
        assertEquals(LimitRules.Reason.APP_BLOCKED,LimitRules.restriction(p, "app", false, false, now))
    }

    @Test fun individualAppLimitStillAppliesWhenReached() {
        val p = prefs("child_mode" to true, "app_mode_app" to "limited", "app_minutes_app" to 15)
        assertEquals(15, LimitRules.individualLimitMinutes(p, "app"))
        assertNull(LimitRules.restriction(p, "app", false, false, time(30, 12)))
        assertEquals(LimitRules.Reason.APP_LIMIT, LimitRules.restriction(p, "app", true, false, time(30, 12)))
    }
    @Test fun temporaryExtraTimeDefersDailyNotification() {
        val now = time(30, 12)
        val p = prefs("child_mode" to true,"daily_enabled" to true,"day_0" to 60,"extra_until" to (now.timeInMillis+60000))
        assertEquals(false, LimitRules.dailyNotificationState(p, 3_600_000L, now))
        now.add(Calendar.MINUTE, 1)
        assertEquals(true, LimitRules.dailyNotificationState(p, 3_600_000L, now))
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
        assertNull(LimitRules.restriction(p, "study", false, false, time(30, 20)))
        assertEquals(LimitRules.Reason.SCHOOL,LimitRules.restriction(p, "game", false, false, time(30, 20)))
    }
    @Test fun overnightSchoolScheduleUsesPreviousEnabledDay() {
        val p = prefs(
            "school_enabled" to true, "school_day_0" to true, "school_day_1" to false,
            "school_start_0" to 1320, "school_end_0" to 120
        )
        assertTrue(LimitRules.schoolActive(p,time(30,23)))
        assertTrue(LimitRules.schoolActive(p,time(30,23).apply { add(Calendar.HOUR_OF_DAY,2) }))
        assertFalse(LimitRules.schoolActive(p,time(30,23).apply { add(Calendar.HOUR_OF_DAY,3) }))
    }

    @Test fun zeroLengthSchoolWindowDoesNotBlockApps() {
        val p = prefs("child_mode" to true,"school_enabled" to true,
            "school_start_0" to 600,"school_end_0" to 600)
        assertFalse(LimitRules.schoolActive(p,time(30,10)))
        assertNull(LimitRules.restriction(p,"study",false,false,time(30,10)))
    }

    @Test fun restOverridesTemporaryExtraTime() {
        val now = time(30,22)
        val p = prefs("child_mode" to true,"rest_enabled" to true,
            "rest_day_0" to true,"extra_until" to (now.timeInMillis+600000))
        assertEquals(LimitRules.Reason.REST,LimitRules.restriction(p,"game",false,false,now))
    }

    @Test fun schoolPauseRestoresRestrictionAfterExpiry() {
        val now = time(30,9)
        val p = prefs("child_mode" to true,"school_enabled" to true,
            "school_pause_until" to (now.timeInMillis+60000))
        assertNull(LimitRules.restriction(p,"game",false,false,now))
        now.add(Calendar.MINUTE,1)
        assertEquals(LimitRules.Reason.SCHOOL,LimitRules.restriction(p,"game",false,false,now))
    }

}
