package com.prepbuddy.app.domain

import java.time.*
import kotlin.test.*

class WidgetTest {
    private val zone = ZoneId.of("Asia/Kolkata")
    private val date = LocalDate.of(2026, 12, 21)
    private val day = SessionWindow(date.minusDays(1), date, zone)
    private val midnight = date.atStartOfDay(zone).toInstant().toEpochMilli()

    @Test fun snapshotAndMidnight() {
        val empty = widgetSnapshot(date, day.aggregate(emptyList()), 0, TimerState(), false)
        assertEquals(WidgetSnapshot(0, 0, 0, WidgetAction.START, 0), empty)
        val summary = day.aggregate(listOf(SessionInterval("x", midnight - 60000, midnight + 120000)))
        val state = TimerState().start(TimerSetup(), "watch", midnight)
        val running = widgetSnapshot(date, summary, 4, state, false)
        assertEquals(WidgetSnapshot(4, 2, 2, WidgetAction.STOP, 1), running)
        assertEquals(midnight, nextMidnight(Instant.ofEpochMilli(midnight - 1), zone))
        assertEquals(midnight + 86400000L, nextMidnight(Instant.ofEpochMilli(midnight), zone))
        assertFalse(running.accepts(WidgetAction.START, 0))
        assertFalse(running.accepts(WidgetAction.STOP, 0))
        assertTrue(running.accepts(WidgetAction.STOP, 1))
        val stopped = state.finish(midnight + 90000).state
        assertEquals(WidgetAction.REVIEW, widgetSnapshot(date, summary, 4, stopped, false).action)
        assertFalse(widgetSnapshot(date, summary, 4, stopped, true).accepts(WidgetAction.STOP, 1))
    }

    @Test fun refreshReasons() {
        for (name in listOf("OPEN", "TIMER_STARTED", "TIMER_STOPPED", "SESSION_ADDED", "SESSION_EDITED",
            "SESSION_DELETED", "REST", "SETTINGS", "MIDNIGHT", "BOOT", "UPDATE", "PERIODIC", "IMPORT")) {
            assertEquals(name, widgetReason(name)?.name)
        }
        assertNull(widgetReason("ALARM_SCHEDULED"))
        assertNull(widgetReason("WIDGET_REFRESH"))
    }
}
