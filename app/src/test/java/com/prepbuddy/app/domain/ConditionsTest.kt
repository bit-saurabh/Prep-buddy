package com.prepbuddy.app.domain
import kotlin.test.*

class ConditionsTest {
    @Test fun nudgeAndDue() {
        assertNull(Conditions().reason(Kind.NUDGE))
        assertEquals("ALREADY_STUDIED", Conditions(studiedMs=1).reason(Kind.NUDGE))
        assertEquals("NO_DUE_ITEMS", Conditions().reason(Kind.REVISION))
        assertNull(Conditions(due=2).reason(Kind.REVISION))
        assertEquals("2 revisions due today", Conditions(due=2).title(Reminder(Kind.REVISION)))
    }
    @Test fun streakBoundaries() {
        val risk = Conditions(studiedMs=30*MINUTE_MS-1, streak=1)
        assertEquals(1, risk.remaining)
        assertNull(risk.reason(Kind.STREAK))
        assertEquals("REST_DAY", risk.copy(rest=true).reason(Kind.STREAK))
        assertEquals("NO_STREAK", risk.copy(streak=0).reason(Kind.STREAK))
        assertEquals("THRESHOLD_MET", risk.copy(studiedMs=30*MINUTE_MS).reason(Kind.STREAK))
    }
}
