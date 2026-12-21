package com.prepbuddy.app.domain

import java.time.*
import kotlin.test.*

class StreakTest {
    private val today = LocalDate.now(Clock.fixed(Instant.parse("2026-12-21T12:00:00Z"), ZoneOffset.UTC))
    private val sunday = today.minusDays(1)
    @Test fun incompleteTodayAndMisses() {
        val days = mutableMapOf<LocalDate, Long>()
        fun result(n: Int = 30) = streak(days, emptySet(), n, today)
        assertEquals(Streak(0,0), result())
        for (i in 4L..7L) days[today.minusDays(i)] = 40
        assertEquals(Streak(0,4), result())
        days[sunday] = 30
        days[today] = 29
        assertEquals(Streak(1,4), result())
        assertEquals(Streak(2,4), result(29))
        days.remove(sunday)
        assertEquals(Streak(0,4), result())
        days[today] = 30
        assertEquals(Streak(1,4), result())
    }
    @Test fun bridgeOrQualifyAndMondayReset() {
        val rows = mapOf(sunday.minusDays(1) to 30L, today to 30L)
        assertEquals(2, streak(rows, setOf(sunday), 30, today).current)
        assertEquals(3, streak(rows + (sunday to 30L), setOf(sunday), 30, today).current)
        assertNull(restProblem(today, today, setOf(sunday), 1))
        assertNotNull(restProblem(today.plusDays(6), today, setOf(today), 1))
        assertNull(restProblem(today, today, setOf(today), 0))
        assertNotNull(restProblem(sunday, today, emptySet(), 1))
        assertNull(restProblem(today.plusDays(6), today, emptySet(), 1))
    }
}
