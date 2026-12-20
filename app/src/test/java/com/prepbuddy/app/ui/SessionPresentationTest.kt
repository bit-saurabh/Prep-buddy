package com.prepbuddy.app.ui

import java.time.*
import kotlin.test.*

class SessionPresentationTest {
    @Test fun friendlyHeadersAndClippedMidnightRanges() {
        val day = LocalDate.of(2026, 12, 21)
        val start = day.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        assertEquals("Mon, 21 Dec", day.friendly(day.plusDays(1)))
        assertEquals("2 h 10 min", focusDuration(130 * 60_000))
        assertEquals("23:50 – 00:00 (+1 day)", sessionRange(start - 600_000, start, ZoneOffset.UTC))
        assertEquals("1 min 30 s", focusDuration(90_000))
    }
}
