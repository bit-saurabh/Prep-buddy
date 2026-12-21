package com.prepbuddy.app.domain

import java.time.LocalDate

internal fun LocalDate.monday() = minusDays(dayOfWeek.value - 1L)
internal data class Targets(val threshold: Int = 30, val rests: Int = 1, val daily: Int = 240, val weekly: Int? = null)

internal data class Goal(val minutes: Long, val target: Int) {
    val reached = target > 0 && minutes >= target
    val fraction = if (target <= 0) 0f else (minutes.toFloat() / target).coerceIn(0f, 1f)
}

internal fun goals(ms: Map<LocalDate, Long>, today: LocalDate, targets: Targets) = buildList {
    add(Goal((ms[today] ?: 0L) / MINUTE_MS, targets.daily))
    targets.weekly?.let { goal ->
        add(Goal(ms.filterKeys { it in today.monday()..today }.values.sum() / MINUTE_MS, goal))
    }
}
internal data class Streak(val current: Int, val longest: Int)

internal fun streak(minutes: Map<LocalDate, Long>, rests: Set<LocalDate>, threshold: Int, today: LocalDate): Streak {
    var count = 0
    var best = 0
    var previous: LocalDate? = null
    for (day in (minutes.keys + rests).sorted()) {
        if (day > today) break
        if (previous?.plusDays(1) != day) count = 0
        if ((minutes[day] ?: 0) >= threshold) count++
        else if (day !in rests && day != today) count = 0
        previous = day
        best = maxOf(count, best)
    }
    return Streak(if (previous == today || previous == today.minusDays(1)) count else 0, best)
}

internal fun restProblem(day: LocalDate, today: LocalDate, rests: Set<LocalDate>, allowed: Int): String? = when {
    day.monday() != today.monday() -> "Only this week can be changed."
    day in rests -> null
    allowed == 0 -> "Enable a weekly rest day in Settings first."
    rests.any { it.monday() == today.monday() } -> "One rest day per week. Unmark the other day first."
    else -> null
}
