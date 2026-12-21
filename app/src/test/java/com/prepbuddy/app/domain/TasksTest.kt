package com.prepbuddy.app.domain

import java.time.DayOfWeek.*
import java.time.LocalDate
import java.time.LocalTime
import kotlin.test.*

class TasksTest {
    private val today = LocalDate.of(2027, 1, 1)
    private val start = today.minusDays(2)

    @Test fun largeBookKeepsStablePriorityOrderAndOneCurrentRowPerSeries() {
        val series = Recurrence(Repeat.DAILY, start.minusYears(20))
        val tasks = (10_000L downTo 1L).map { id ->
            Task("Read $id", id, priority = if (id % 2 == 0L) Priority.HIGH else Priority.LOW,
                recurrence = series)
        }
        val rows = taskList(tasks, emptyMap(), today, TaskView.TODAY)
        assertEquals(10_000, rows.map { it.task.id }.distinct().size)
        assertEquals(10_000, rows.size)
        assertTrue(rows.all { it.date == today && !it.overdue })
        assertEquals(2L, rows.first().task.id)
        assertEquals(1L, rows[5000].task.id)
        assertTrue(taskList(tasks, emptyMap(), today, TaskView.DONE).isEmpty())
    }

    @Test fun inclusiveBoundsAcrossNewYearAndLeapDay() {
        val daily = Recurrence(Repeat.DAILY, start, today)
        assertFalse(daily.fallsOn(start.minusDays(1)))
        assertTrue(daily.fallsOn(start))
        assertTrue(daily.fallsOn(today))
        assertNull(daily.nextFrom(today.plusDays(1)))
        val leap = Recurrence(Repeat.EVERY_N_DAYS, LocalDate.of(2028, 2, 27), period = 3)
        assertTrue(leap.fallsOn(LocalDate.of(2028, 3, 1)))
        assertFalse(leap.fallsOn(LocalDate.of(2028, 2, 29)))
    }

    @Test fun chosenWeekdaysAndSkippedWeeks() {
        val weekly = Recurrence(Repeat.WEEKLY, start, today.plusDays(3), setOf(MONDAY, FRIDAY))
        assertEquals(today, weekly.nextFrom(start))
        assertTrue(weekly.fallsOn(today))
        assertFalse(weekly.fallsOn(today.plusDays(1)))
        assertEquals(today.plusDays(3), weekly.nextFrom(today.plusDays(1)))
        assertNull(weekly.nextFrom(today.plusDays(4)))
        assertFailsWith<IllegalArgumentException> { weekly.copy(weekdays = emptySet()) }
    }

    @Test fun everyThreeIsAnchoredAndBounded() {
        val rule = Recurrence(Repeat.EVERY_N_DAYS, start, today.plusDays(4), period = 3)
        assertTrue(rule.fallsOn(start))
        assertFalse(rule.fallsOn(today))
        assertEquals(today.plusDays(1), rule.nextFrom(today))
        assertTrue(rule.fallsOn(today.plusDays(4)))
        assertNull(rule.nextFrom(today.plusDays(5)))
        assertEquals(listOf(today.plusDays(4), today.plusDays(1), start), rule.recentBefore(today.plusYears(1), 10))
        assertFailsWith<IllegalArgumentException> { rule.copy(period = 0) }
        assertFailsWith<IllegalArgumentException> { rule.copy(end = start.minusDays(1)) }
    }

    @Test fun todayCombinesOnlyCurrentOccurrencesAndOutstandingOverdues() {
        val daily = Task("Daily", 1, recurrence = Recurrence(Repeat.DAILY, start))
        val tasks = listOf(
            daily, Task("Late", 2, due = start, time = LocalTime.NOON),
            Task("Urgent", 3, priority = Priority.HIGH, due = today),
            Task("Old", 4, due = start, completedAt = 10), Task("Anytime", 5),
            Task("Early", 6, due = today, time = LocalTime.MIN),
            Task("Later", 7, due = today.plusDays(2)),
            daily.copy(id = 8, recurrence = Recurrence(Repeat.DAILY, start, start)),
        )
        fun rows(view: TaskView, priority: Priority? = null) =
            taskList(tasks, mapOf(1L to setOf(start, today)), today, view, priority)
        val current = rows(TaskView.TODAY)
        assertEquals(listOf("Urgent", "Early", "Late", "Daily"), current.map { it.task.title })
        assertTrue(current.last().done)
        assertEquals("Late", current.single { it.overdue }.task.title)
        assertEquals("Urgent", rows(TaskView.TODAY, Priority.HIGH).single().task.title)
        assertEquals("Late", rows(TaskView.OVERDUE).single().task.title)
        assertEquals(listOf("Daily", "Later"), rows(TaskView.UPCOMING).map { it.task.title })
        assertEquals(8, rows(TaskView.ALL).size)
        assertEquals(3, rows(TaskView.DONE).size)
        assertFalse(taskList(listOf(daily), mapOf(1L to setOf(start)), today, TaskView.TODAY).single().done)
    }
}
