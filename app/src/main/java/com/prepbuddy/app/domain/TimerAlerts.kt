package com.prepbuddy.app.domain

internal fun TimerState.alarm(): Occurrence? {
    if (status != TimerStatus.RUNNING || plannedEnd == null) return null
    return Occurrence(Kind.TIMER, 0, plannedEnd, generation)
}

internal data class RunningDisplay(val base: Long?, val countdown: Boolean, val pausedSeconds: Long)

internal fun TimerState.display(now: Long): RunningDisplay? {
    if (status != TimerStatus.RUNNING && status != TimerStatus.PAUSED) return null
    val active = elapsed(now)
    val duration = durationMs
    if (status == TimerStatus.RUNNING) return RunningDisplay(plannedEnd ?: (now - active), duration != null, 0)
    return RunningDisplay(null, duration != null, duration?.let { (it - active + 999) / 1000 } ?: (active / 1000))
}
