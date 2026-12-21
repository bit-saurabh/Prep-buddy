package com.prepbuddy.app.domain

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

internal const val MINUTE_MS = 60_000L
internal enum class TimerMode { STOPWATCH, COUNTDOWN, POMODORO }
internal enum class TimerStatus { IDLE, RUNNING, PAUSED, FINISHED, WAITING_FOR_NEXT }
internal enum class TimerPhase { FOCUS, SHORT_BREAK, LONG_BREAK }

internal data class Pomodoro(
    val focus: Int = 25,
    val shortBreak: Int = 5,
    val longBreak: Int = 15,
    val longEvery: Int = 4,
    val autoStart: Boolean = false,
    val targetCycles: Int? = null,
) {
    init {
        require(listOf(focus, shortBreak, longBreak, longEvery).all { it > 0 })
        require(targetCycles == null || targetCycles > 0)
    }
}

internal data class TimerSetup(
    val mode: TimerMode = TimerMode.STOPWATCH,
    val countdownSeconds: Int = Countdown.DEFAULT,
    val pomodoro: Pomodoro = Pomodoro(),
    val nodeId: Long? = null,
) {
    init { require(countdownSeconds > 0) }
}

internal data class TimerState(
    val setup: TimerSetup = TimerSetup(),
    val status: TimerStatus = TimerStatus.IDLE,
    val groupId: String? = null,
    val runningSince: Long? = null,
    val accumulatedMs: Long = 0,
    val phase: TimerPhase? = null,
    val cycle: Int = 0,
    val plannedEnd: Long? = null,
    val generation: Long = 0,
) {
    val durationMs: Long? get() = when (setup.mode) {
        TimerMode.STOPWATCH -> null
        TimerMode.COUNTDOWN -> setup.countdownSeconds * 1000L
        TimerMode.POMODORO -> with(setup.pomodoro) {
            when (requireNotNull(phase)) {
                TimerPhase.FOCUS -> focus
                TimerPhase.SHORT_BREAK -> shortBreak
                TimerPhase.LONG_BREAK -> longBreak
            } * MINUTE_MS
        }
    }

    fun elapsed(now: Long): Long {
        val delta = if (status == TimerStatus.RUNNING) {
            (now - requireNotNull(runningSince)).coerceAtLeast(0)
        } else 0L
        return (accumulatedMs + delta).coerceIn(0, durationMs ?: Long.MAX_VALUE)
    }

    fun start(setup: TimerSetup, groupId: String, now: Long): TimerState {
        require(status == TimerStatus.IDLE)
        val pomodoro = setup.mode == TimerMode.POMODORO
        return TimerState(
            setup = setup, groupId = groupId, generation = generation,
            phase = if (pomodoro) TimerPhase.FOCUS else null, cycle = if (pomodoro) 1 else 0,
        ).runFrom(now)
    }

    private fun runFrom(now: Long) = copy(
        status = TimerStatus.RUNNING, runningSince = now, generation = generation + 1,
        plannedEnd = durationMs?.let { now + (it - accumulatedMs) },
    )

    fun resume(now: Long): TimerState {
        require(status == TimerStatus.PAUSED || status == TimerStatus.WAITING_FOR_NEXT)
        return runFrom(now)
    }

    fun reset() = TimerState(generation = generation + 1)

    // The open interval excludes earlier intervals already closed by a pause.
    fun openFocus(now: Long): FocusInterval? {
        if (status != TimerStatus.RUNNING || (phase != null && phase != TimerPhase.FOCUS)) return null
        val start = requireNotNull(runningSince)
        val end = minOf(plannedEnd ?: now, now)
        return if (start < end) FocusInterval(start, end, phase, cycle.takeIf { phase != null }) else null
    }

    // Commands are applied to a reconciled state, even when a tap crosses a deadline.
    fun pause(now: Long): TimerChange {
        require(status == TimerStatus.RUNNING && (plannedEnd == null || now < plannedEnd))
        return TimerChange(
            copy(status = TimerStatus.PAUSED, accumulatedMs = elapsed(now), runningSince = null,
                plannedEnd = null, generation = generation + 1),
            listOfNotNull(openFocus(now)),
        )
    }

    fun finish(now: Long): TimerChange {
        require(status != TimerStatus.IDLE && status != TimerStatus.FINISHED)
        return TimerChange(
            copy(status = TimerStatus.FINISHED, runningSince = null, accumulatedMs = elapsed(now),
                plannedEnd = null, generation = generation + 1),
            listOfNotNull(openFocus(now)),
        )
    }

    internal fun atBoundary(end: Long): TimerState {
        val options = setup.pomodoro
        if (phase == null || (phase == TimerPhase.FOCUS && cycle == options.targetCycles)) {
            return finish(end).state.copy(plannedEnd = end)
        }
        val next = if (phase != TimerPhase.FOCUS) TimerPhase.FOCUS
            else if (cycle % options.longEvery == 0) TimerPhase.LONG_BREAK else TimerPhase.SHORT_BREAK
        val ready = copy(
            phase = next, cycle = if (next == TimerPhase.FOCUS) cycle + 1 else cycle,
            status = TimerStatus.WAITING_FOR_NEXT, runningSince = null, accumulatedMs = 0, plannedEnd = null,
        )
        return if (options.autoStart) ready.runFrom(end) else ready.copy(generation = generation + 1)
    }
}

internal data class FocusInterval(val start: Long, val end: Long, val phase: TimerPhase?, val cycle: Int?)
internal data class TimerChange(val state: TimerState, val closed: List<FocusInterval> = emptyList())

internal fun reconcile(state: TimerState, now: Long): TimerChange {
    var current = state
    val closed = mutableListOf<FocusInterval>()
    while (current.status == TimerStatus.RUNNING) {
        val end = current.plannedEnd ?: break
        if (now < end) break
        current.openFocus(end)?.let(closed::add)
        current = current.atBoundary(end)
    }
    return TimerChange(current, closed)
}

internal fun splitByDay(start: Long, end: Long, zone: ZoneId): Map<LocalDate, Long> = buildMap {
    var cursor = start
    while (cursor < end) {
        val date = Instant.ofEpochMilli(cursor).atZone(zone).toLocalDate()
        val next = date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val until = minOf(end, next)
        put(date, until - cursor)
        cursor = until
    }
}
