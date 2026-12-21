package com.prepbuddy.app.domain
import java.time.LocalDate
import kotlin.test.*

class GoalTest {
    @Test fun zeroOverAndUnset() {
        assertFalse(Goal(10,0).reached)
        assertEquals(0f, Goal(10,0).fraction)
        assertEquals(1f, Goal(500,240).fraction)
        assertTrue(Goal(240,240).reached)
        assertEquals(240, goals(emptyMap(), LocalDate.EPOCH, Targets()).single().target)
    }
    @Test fun mondayAndFractionalMinutes() {
        val monday = LocalDate.parse("2026-12-21")
        val rows = mapOf(monday.minusDays(1) to 500000L, monday to 90000L, monday.plusDays(1) to 90000L)
        assertEquals(1L, goals(rows,monday,Targets(weekly=10)).last().minutes)
        assertEquals(3L, goals(rows,monday.plusDays(1),Targets(weekly=10)).last().minutes)
    }
}
