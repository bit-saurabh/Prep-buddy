package com.prepbuddy.app.domain

internal fun TimerState.alarm(): Occurrence? {
    if (status != TimerStatus.RUNNING || plannedEnd == null) return null
    return Occurrence(Kind.TIMER, 0, plannedEnd, generation)
}

internal const val ONGOING_CHANNEL = "timer-progress-v2"

internal data class TimerCopy(val title: String, val text: String)

internal fun TimerState.copyForDisplay(display: RunningDisplay, subject: String?): TimerCopy {
    val title = when {
        phase == TimerPhase.FOCUS -> "Focus"
        phase != null -> "Break"
        setup.mode == TimerMode.STOPWATCH -> "Stopwatch"
        else -> "Countdown"
    }
    val suffix = subject?.trim()?.takeIf { it.isNotEmpty() && title != "Break" }?.let { " - $it" }.orEmpty()
    val text = when {
        display.base == null -> with(display.pausedSeconds) {
            val minutes = (this / 60 % 60).toString().padStart(2, '0')
            val hours = if (this >= 3600) "${this / 3600}:" else ""
            "Paused · $hours$minutes:${(this % 60).toString().padStart(2, '0')}"
        }
        phase != null -> "Cycle $cycle" + setup.pomodoro.targetCycles?.let { " of $it" }.orEmpty()
        else -> "Running"
    }
    return TimerCopy(title + suffix, text)
}

internal fun TimerState.completionCopy(): TimerCopy {
    val next = if (phase == TimerPhase.FOCUS) "Focus" else "Break"
    return when (status) {
        TimerStatus.RUNNING -> TimerCopy("$next started", "Cycle $cycle")
        TimerStatus.WAITING_FOR_NEXT -> TimerCopy("Phase complete", "Start ${next.lowercase()}")
        else -> TimerCopy("Timer finished", "View session")
    }
}

internal data class RunningDisplay(val base: Long?, val countdown: Boolean, val pausedSeconds: Long)

internal fun TimerState.display(now: Long): RunningDisplay? {
    if (status != TimerStatus.RUNNING && status != TimerStatus.PAUSED) return null
    val active = elapsed(now)
    val duration = durationMs
    if (status == TimerStatus.RUNNING) return RunningDisplay(plannedEnd ?: (now - active), duration != null, 0)
    return RunningDisplay(null, duration != null, duration?.let { (it - active + 999) / 1000 } ?: (active / 1000))
}
