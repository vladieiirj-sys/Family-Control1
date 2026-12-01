package com.familycontrol.app

import org.junit.Assert.*
import org.junit.Test

class FamilyAiPolicyTest {
    @Test fun noAutonomousLimitExtension() {
        assertEquals(0, FamilyAiPolicy.MAX_AUTONOMOUS_EXTENSION_MINUTES)
        assertFalse(FamilyAiPolicy.mayTighten(60, 60))
        assertFalse(FamilyAiPolicy.mayTighten(60, 61))
        assertFalse(FamilyAiPolicy.mayTighten(60, 1440))
        assertTrue(FamilyAiPolicy.mayTighten(60, 45))
    }

    @Test fun neverCreateOrRemoveLimit() {
        assertFalse(FamilyAiPolicy.mayTighten(0, 15))
        assertFalse(FamilyAiPolicy.mayTighten(60, 0))
        assertFalse(FamilyAiPolicy.mayTighten(60, 14))
        assertTrue(FamilyAiPolicy.mayTighten(60, 15))
    }

    @Test fun onlyExplicitTighteningCommandsAreParsed() {
        assertEquals(FamilyAiPolicy.Command.TightenDailyLimit(45),
            FamilyAiPolicy.parse("Уменьши дневной лимит до 45 минут"))
        assertNull(FamilyAiPolicy.parse("Увеличь дневной лимит до 90 минут"))
        assertNull(FamilyAiPolicy.parse("Отключи защиту"))
        assertNull(FamilyAiPolicy.parse("Уменьши лимит до 45 минут и отключи PIN"))
        assertNull(FamilyAiPolicy.parse("Разблокируй все приложения"))
    }

    @Test fun schoolModeOnlyEnables() {
        assertEquals(FamilyAiPolicy.Command.EnableSchoolSchedule,
            FamilyAiPolicy.parse("Включи школьный режим"))
        assertNull(FamilyAiPolicy.parse("Выключи школьный режим"))
    }
}
