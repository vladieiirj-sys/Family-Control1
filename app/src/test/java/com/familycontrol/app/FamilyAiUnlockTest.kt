package com.familycontrol.app

import org.junit.Assert.*
import org.junit.Test

class FamilyAiUnlockTest {
    @Test fun approvalExpiresAfterFifteenMinutes() {
        val now = 1_000_000L
        assertTrue(LimitRules.parentUnlockActive(now + 15 * 60_000L, now))
        assertTrue(LimitRules.parentUnlockActive(now + 1L, now))
        assertFalse(LimitRules.parentUnlockActive(now, now))
        assertFalse(LimitRules.parentUnlockActive(now - 1L, now))
        assertFalse(LimitRules.parentUnlockActive(now + 15 * 60_000L + 1L, now))
    }

    @Test fun zeroAndStaleApprovalsAreInvalid() {
        assertFalse(LimitRules.parentUnlockActive(0L, System.currentTimeMillis()))
        assertFalse(LimitRules.parentUnlockActive(1L, 2L))
    }
}
