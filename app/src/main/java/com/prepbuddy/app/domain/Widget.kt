package com.prepbuddy.app.domain

import java.time.*

internal enum class WidgetReason {
    TIMER_STARTED, TIMER_PAUSED, TIMER_RESUMED, TIMER_STOPPED, TIMER_DISCARDED, RECONCILE,
    SESSION_ADDED, SESSION_EDITED, SESSION_DELETED, REST, SETTINGS, MIDNIGHT, BOOT, UPDATE,
    OPEN, IMPORT, TIME, ZONE, PERIODIC, ACTION
}

internal fun widgetReason(code: String): WidgetReason? = WidgetReason.entries.find { it.name == code }

internal enum class WidgetAction { START, STOP, REVIEW }

internal data class WidgetSnapshot(
    val streak: Int, val today: Long, val week: Long, val action: WidgetAction, val generation: Long,
)

internal fun widgetSnapshot(
    date: LocalDate, summary: SessionSummary, streak: Int, state: TimerState, saved: Boolean,
): WidgetSnapshot {
    val bars = goals(summary.byDate, date, Targets(weekly = 1))
    val action = when {
        state.status == TimerStatus.RUNNING -> WidgetAction.STOP
        state.status == TimerStatus.IDLE || state.status == TimerStatus.FINISHED && saved -> WidgetAction.START
        else -> WidgetAction.REVIEW
    }
    return WidgetSnapshot(streak, bars[0].minutes, bars[1].minutes, action, state.generation)
}

internal fun WidgetSnapshot.accepts(request: WidgetAction, expected: Long) =
    action == request && generation == expected && request != WidgetAction.REVIEW

internal fun nextMidnight(now: Instant, zone: ZoneId): Long =
    now.atZone(zone).toLocalDate().plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
