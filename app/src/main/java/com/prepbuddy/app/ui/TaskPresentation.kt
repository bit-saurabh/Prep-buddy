package com.prepbuddy.app.ui

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.prepbuddy.app.domain.*
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

internal fun LocalDate.friendly(today: LocalDate, overdue: Boolean = false, relativeTomorrow: Boolean = true): String {
    val days = ChronoUnit.DAYS.between(this, today)
    return when {
        days == 0L -> "Today"
        days == -1L && relativeTomorrow -> "Tomorrow"
        overdue && days == 1L -> "1 day overdue"
        overdue && days > 1L -> "$days days overdue"
        else -> format(DateTimeFormatter.ofPattern(
            if (year == today.year) "EEE, d MMM" else "EEE, d MMM yyyy", Locale.ENGLISH,
        ))
    }
}

internal fun LocalTime.friendly(use24: Boolean): String =
    format(DateTimeFormatter.ofPattern(if (use24) "HH:mm" else "h:mm a", Locale.ENGLISH))

@Composable
internal fun LocalTime.display() = friendly(DateFormat.is24HourFormat(LocalContext.current))

internal enum class TaskSection(val title: String) {
    OVERDUE("Overdue"), TODAY("Today"), UPCOMING("Upcoming"), UNDATED("No date"),
}

internal fun TaskEntry.section(today: LocalDate) = when {
    overdue -> TaskSection.OVERDUE
    date == today -> TaskSection.TODAY
    date != null -> TaskSection.UPCOMING
    else -> TaskSection.UNDATED
}

// The existing domain projection includes closed series and checked tasks.
// Keep it intact for history, and preserve its priority/time order within groups.
internal fun visibleTasks(
    tasks: List<Task>, ticks: Map<Long, Set<LocalDate>>, today: LocalDate,
    view: TaskView, priority: Priority?,
): List<TaskEntry> {
    val rows = taskList(tasks, ticks, today, view, priority)
    return if (view != TaskView.ALL) rows else rows
        .filterNot { it.done || (it.occurrence && it.date == null) }
        .sortedBy { it.section(today) }
}

internal data class HiddenTask(val message: String, val target: TaskView)

internal fun hiddenAfterSave(
    task: Task, ticks: Set<LocalDate>, today: LocalDate, view: TaskView, priority: Priority?,
): HiddenTask? {
    val saved = listOf(task)
    val history = mapOf(task.id to ticks)
    if (visibleTasks(saved, history, today, view, priority).isNotEmpty()) return null
    val next = task.recurrence?.nextFrom(today) ?: task.due
    val target = when {
        task.completedAt != null || next in ticks -> TaskView.DONE
        next != null && next > today -> TaskView.UPCOMING
        next == today -> TaskView.TODAY
        next != null -> TaskView.OVERDUE
        task.recurrence == null -> TaskView.ALL
        else -> return null
    }
    val whenDue = next?.let { "for ${it.friendly(today)}" } ?: "without a date"
    return HiddenTask("Task added $whenDue.", target)
}
