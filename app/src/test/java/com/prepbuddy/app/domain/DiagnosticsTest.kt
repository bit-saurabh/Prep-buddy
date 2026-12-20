package com.prepbuddy.app.domain

import kotlin.test.*

class DiagnosticsTest {
    @Test fun onlyStructuredTimerResultsReachClipboard() {
        val report = diagnosticReport("0.5.0", 9, SystemStatus(), listOf(
            DiagnosticEvent(1, 0, "RECONCILE", "TIMER", reason = "CORRECTED RUNNING SHORT_BREAK 3"),
            DiagnosticEvent(2, 0, "RECONCILE", "TIMER", reason = "UNCHANGED IDLE private name"),
            DiagnosticEvent(3, 0, "TIMER_DISCARDED", "TIMER"),
        ))
        assertTrue("CORRECTED RUNNING SHORT_BREAK 3" in report)
        assertFalse("private" in report)
        assertTrue("TIMER_DISCARDED" in report)
    }
    @Test fun orderAndCapSurviveEqualTimesAndClockRollback() {
        val rows = (1L..202L).map { DiagnosticEvent(it, if (it == 202L) 0 else 1, "ALARM_FIRED") }
        val recent = recentEvents(rows)
        assertEquals((202L downTo 3L).toList(), recent.map { it.id })
        val copied = diagnosticReport("0.4.0", 7, SystemStatus(), rows)
        assertEquals(200, copied.lines().count { it.startsWith("#") })
        assertTrue(copied.lines().first { it.startsWith("#") }.startsWith("#202 "))
        assertTrue(copied.lines().last().startsWith("#3 "))
    }

    @Test fun reportContainsOnlyKnownCodesAndNoFreeText() {
        val events = listOf(
            DiagnosticEvent(2, 0, "Private title\nALARM_FIRED", "STUDY notes", reason = "SECRET"),
            DiagnosticEvent(1, 1000, "ALARM_SUPPRESSED", "STUDY", 2000, "DISABLED"),
        )
        val status = SystemStatus(false, true, true, ChannelCounts(2, 1))
        val report = diagnosticReport("0.4.0", 7, status, events)
        assertEquals(
            """
            Prep Buddy 0.4.0 (build 7)
            Notification permission · Denied
            Notification channels · 2 total · 1 blocked
            Exact alarms · Allowed
            Battery optimization · Enabled
            Events (newest first, UTC)
            #2 1970-01-01T00:00:00Z EVENT
            #1 1970-01-01T00:00:01Z ALARM_SUPPRESSED · STUDY · due 1970-01-01T00:00:02Z · DISABLED
            """.trimIndent(), report,
        )
    }

    @Test fun unknownStatusAndEmptyLogAreExplicit() {
        val report = diagnosticReport("0.4.0", 7, SystemStatus(), emptyList())
        assertEquals(4, report.lines().count { it.endsWith("not available") })
        assertTrue(report.endsWith("No events yet"))
    }
}
