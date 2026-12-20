package com.prepbuddy.app.ui

import com.prepbuddy.app.domain.*
import java.time.LocalDate
import java.time.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TaskPresentationTest {
    private val today = LocalDate.of(2026, 12, 20)
    private val tomorrow = today.plusDays(1)

    @Test fun datesAndClockLabels() {
        assertEquals("Today", today.friendly(today))
        assertEquals("Tomorrow", tomorrow.friendly(today))
        assertEquals("2 days overdue", today.minusDays(2).friendly(today, true))
        assertEquals("Wed, 23 Dec", today.plusDays(3).friendly(today))
        assertEquals("Fri, 1 Jan 2027", today.plusDays(12).friendly(today))
        assertEquals("13:05", LocalTime.of(13, 5).friendly(true))
        assertEquals("1:05 PM", LocalTime.of(13, 5).friendly(false))
    }

    @Test fun allShowsOpenSectionsAndKeepsTimeOrderWithinPriority() {
        val tasks = listOf(
            Task("Undated", 1), Task("First", 2, due = today.minusDays(1)),
            Task("Later", 3, due = today, time = LocalTime.NOON),
            Task("Early", 4, due = today, time = LocalTime.of(9, 0)),
            Task("High", 5, due = today, priority = Priority.HIGH),
            Task("Done", 6, due = today, completedAt = 1L),
            Task("Future", 7, recurrence = Recurrence(Repeat.DAILY, tomorrow)),
            Task("Ticked", 8, recurrence = Recurrence(Repeat.DAILY, today)),
            Task("Ended", 9, recurrence = Recurrence(Repeat.DAILY, today.minusDays(3), today.minusDays(1))),
        )
        val ticks = mapOf(8L to setOf(today))
        val rows = visibleTasks(tasks, ticks, today, TaskView.ALL, null)
        assertEquals(listOf(2L, 5L, 4L, 3L, 7L, 1L), rows.map { it.task.id })
        assertEquals(TaskSection.entries.toList(), rows.map { it.section(today) }.distinct())
        assertEquals(2, visibleTasks(tasks, ticks, today, TaskView.DONE, null).size)
        assertEquals(TaskView.UPCOMING, hiddenAfterSave(tasks[6], emptySet(), today, TaskView.TODAY, null)?.target)
        assertEquals(TaskView.ALL, hiddenAfterSave(tasks[0], emptySet(), today, TaskView.ALL, Priority.LOW)?.target)
        assertNull(hiddenAfterSave(tasks[6], emptySet(), today, TaskView.ALL, null))
    }
}
