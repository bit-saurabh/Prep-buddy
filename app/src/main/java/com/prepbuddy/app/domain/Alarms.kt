package com.prepbuddy.app.domain

import java.time.*

internal enum class Kind(val title: String, val minute: Int = 0) {
    RUNNING("Timer running"), TIMER("Timer finished"), STUDY("Study alarm", 540),
    REVISION("Revision reminder", 480), NUDGE("You haven’t studied today", 1080),
    STREAK("Streak at risk", 1260), TEST("Test alarm")
}

internal data class Reminder(
    val kind: Kind, val id: Long = 0, val enabled: Boolean = false, val label: String = "",
    val minute: Int = kind.minute, val weekdays: Int = 127, val node: Long? = null,
    val sound: String = "DEFAULT", val uri: String? = null, val vibrate: Boolean = true, val version: Int = 1,
) {
    val once get() = kind == Kind.STUDY && weekdays == 0
    val displayName get() = label.trim().ifBlank { kind.title }
    val channel get() = "choice-${kind.name}-$id-$version-$sound-${uri.hashCode()}-$vibrate"
}

internal data class Occurrence(val kind: Kind, val id: Long, val due: Long, val generation: Long = 0) {
    val key get() = "${kind.name}:$id:$due:$generation"
    val clock get() = kind in listOf(Kind.STUDY, Kind.TIMER, Kind.TEST)
    companion object {
        fun parse(key: String): Occurrence {
            val (k,id,d,g) = key.split(':')
            return Occurrence(Kind.valueOf(k), id.toLong(), d.toLong(), g.toLong())
        }
    }
}

internal enum class Precision { CLOCK, EXACT_IDLE, INEXACT }
internal fun precision(item: Occurrence, api: Int, exact: Boolean) = when {
    api >= 31 && !exact -> Precision.INEXACT
    item.clock -> Precision.CLOCK
    else -> Precision.EXACT_IDLE
}

internal fun nextOccurrence(r: Reminder, now: Long, zone: ZoneId): Occurrence? {
    if (!r.enabled) return null
    val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
    for (offset in 0L..7L) {
        val date = today.plusDays(offset)
        if (!r.once && r.weekdays and (1 shl (date.dayOfWeek.value - 1)) == 0) continue
        val local = date.atTime(r.minute / 60, r.minute % 60)
        val gap = zone.rules.getTransition(local)?.takeIf { it.isGap }
        val due = (gap?.dateTimeAfter ?: local).atZone(zone).toInstant().toEpochMilli()
        if (due > now) return Occurrence(r.kind, r.id, due)
    }
    return null
}

internal val weekdayNames = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
internal fun Int.daysLabel() = when (this) {
    0 -> "Once"
    31 -> "Weekdays"
    127 -> "Every day"
    else -> weekdayNames.filterIndexed { i, _ -> this and (1 shl i) != 0 }.joinToString(", ")
}

internal fun List<Reminder>.studyAlarms() = filter { it.kind == Kind.STUDY }
    .sortedWith(compareBy(Reminder::minute, Reminder::id))

internal fun Reminder.nextLabel(now: Long, zone: ZoneId): String {
    val next = nextOccurrence(this, now, zone) ?: return "Off"
    val date = Instant.ofEpochMilli(next.due).atZone(zone)
    val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
    val day = when (date.toLocalDate()) {
        today -> "Today"
        today.plusDays(1) -> "Tomorrow"
        else -> weekdayNames[date.dayOfWeek.value - 1]
    }
    return "$day " + date.format(java.time.format.DateTimeFormatter.ofPattern("h:mm a", java.util.Locale.US))
}

internal fun suppression(enabled: Boolean, allowed: Boolean, blocked: Boolean) = when {
    !enabled -> "DISABLED"
    !allowed -> "PERMISSION_DENIED"
    blocked -> "CHANNEL_BLOCKED"
    else -> null
}
