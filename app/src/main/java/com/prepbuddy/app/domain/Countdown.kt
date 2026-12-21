package com.prepbuddy.app.domain

internal data class Countdown(val hours: Int, val minutes: Int, val seconds: Int) {
    init { require(hours in 0..23 && minutes in 0..59 && seconds in 0..59) }
    val total get() = hours * 3600 + minutes * 60 + seconds
    val canStart get() = total > 0

    companion object {
        const val DEFAULT = 25 * 60
        const val MAX = 86_399
        fun from(total: Int): Countdown {
            require(total in 0..MAX)
            return Countdown(total / 3600, total / 60 % 60, total % 60)
        }

        fun restore(seconds: Int?, legacyMinutes: Int? = null): Int =
            seconds?.takeIf { it in 1..MAX }
                ?: legacyMinutes?.takeIf { it in 1..1439 }?.times(60) ?: DEFAULT
    }
}
