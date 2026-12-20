package com.prepbuddy.app.domain

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.ChronoUnit.DAYS

enum class Priority { HIGH, MEDIUM, LOW }
enum class Repeat { NONE, DAILY, WEEKLY, EVERY_N_DAYS }
enum class TaskView { TODAY, UPCOMING, OVERDUE, ALL, DONE }

data class Recurrence(
    val rule: Repeat,
    val start: LocalDate,
    val end: LocalDate? = null,
    val weekdays: Set<DayOfWeek> = emptySet(),
    val period: Int = 1,
) {
    init {
        require(rule != Repeat.NONE && (end == null || end >= start))
        require(rule != Repeat.WEEKLY || weekdays.isNotEmpty())
        require(period > 0)
    }

    /** Find a single occurrence without enumerating a potentially years-long gap. */
    fun nextFrom(date: LocalDate): LocalDate? {
        val from = maxOf(start, date)
        val offset = when (rule) {
            Repeat.DAILY -> 0L
            Repeat.WEEKLY -> weekdays.minOf { (it.value - from.dayOfWeek.value + 7) % 7 }.toLong()
            Repeat.EVERY_N_DAYS -> (period - DAYS.between(start, from) % period) % period
            Repeat.NONE -> error("One-off tasks have no recurrence")
        }
        return from.plusDays(offset).takeIf { end == null || it <= end }
    }

    fun fallsOn(date: LocalDate) = nextFrom(date) == date

    fun recentBefore(date: LocalDate, limit: Int): List<LocalDate> = buildList {
        var until = minOf(date.minusDays(1), end ?: date)
        while (until >= start && size < limit) {
            val back = when (rule) {
                Repeat.EVERY_N_DAYS -> DAYS.between(start, until) % period
                Repeat.WEEKLY -> weekdays.minOf { (until.dayOfWeek.value - it.value + 7) % 7 }.toLong()
                else -> 0L
            }
            val previous = until.minusDays(back)
            if (previous < start) break
            add(previous)
            until = previous.minusDays(1)
        }
    }
}

data class Task(
    val title: String,
    val id: Long = 0,
    val notes: String = "",
    val priority: Priority = Priority.MEDIUM,
    val due: LocalDate? = null,
    val time: LocalTime? = null,
    val nodeId: Long? = null,
    val checklistId: Long? = null,
    val recurrence: Recurrence? = null,
    val completedAt: Long? = null,
) {
    init {
        require(title.isNotBlank())
        require(recurrence == null || due == null && completedAt == null)
    }
}

data class TaskEntry(val task: Task, val date: LocalDate?, val done: Boolean, val overdue: Boolean, val occurrence: Boolean = task.recurrence != null)

fun taskList(
    tasks: List<Task>,
    completions: Map<Long, Set<LocalDate>>,
    today: LocalDate,
    view: TaskView,
    priority: Priority? = null,
): List<TaskEntry> {
    val result = mutableListOf<TaskEntry>()
    for (task in tasks) {
        if (priority != null && task.priority != priority) continue
        val repeat = task.recurrence
        val ticks = completions[task.id].orEmpty()
        val done = task.completedAt != null
        val due = task.due
        val overdue = !done && due != null && due < today
        if (view == TaskView.DONE) {
            if (done) result += TaskEntry(task, due, true, false)
            for (date in ticks) result += TaskEntry(task, date, true, false, occurrence = true)
        } else if (repeat != null) {
            val next = repeat.nextFrom(if (view == TaskView.UPCOMING) today.plusDays(1) else today)
            if (view == TaskView.ALL || view == TaskView.TODAY && next == today ||
                view == TaskView.UPCOMING && next != null
            ) result += TaskEntry(task, next, next in ticks, false)
        } else {
            val include = when (view) {
                TaskView.TODAY -> overdue || due == today
                TaskView.UPCOMING -> !done && due != null && due > today
                TaskView.OVERDUE -> overdue
                TaskView.ALL -> true
                TaskView.DONE -> false
            }
            if (include) result += TaskEntry(task, due, done, overdue)
        }
    }
    val byPriority = compareBy<TaskEntry>({ it.task.priority }, { it.task.time ?: LocalTime.MAX }, { it.task.id })
    return when (view) {
        TaskView.UPCOMING, TaskView.OVERDUE -> result.sortedWith(compareBy<TaskEntry> { it.date }.then(byPriority))
        TaskView.DONE -> result.sortedByDescending { it.date }
        else -> result.sortedWith(byPriority)
    }
}

data class ChecklistItem(val id: Long, val title: String, val checked: Boolean)
data class Checklist(val id: Long, val name: String, val items: List<ChecklistItem>)
