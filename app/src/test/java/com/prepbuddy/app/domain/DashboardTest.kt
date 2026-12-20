package com.prepbuddy.app.domain

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DashboardTest {
    private val day = LocalDate.of(2026, 12, 20)
    private val empty = StudyTree(emptyList())

    @Test fun countsOnlyCurrentLeavesAndDueReviews() {
        val tree = StudyTree.from(listOf(
            StudyRecord(StudyNode(1, null, "Subject", 0), null),
            StudyRecord(StudyNode(2, 1, "A", 0), LeafState(StudyStatus.DONE)),
            StudyRecord(StudyNode(3, 1, "B", 1), LeafState(StudyStatus.IN_PROGRESS)),
            StudyRecord(StudyNode(4, 1, "C", 2), null),
            StudyRecord(StudyNode(5, 1, "Old", 3, archived = true), LeafState(StudyStatus.DONE)),
        ))
        val home = dashboard(tree, (1L..5L).map { Revision(it, day.plusDays(it - 3)) }, emptyList(), emptyMap(), day)
        assertEquals(33, home.percent)
        assertEquals(1, home.inProgress)
        assertEquals(1, home.notStarted)
        assertEquals(2, home.revisionsDue)
        assertTrue(home.upcoming.isEmpty())
    }

    @Test fun datesBeforePriorityAndCountIndependentOfPreviewLimit() {
        val tasks = listOf(Task("later", due = day.plusDays(1)), Task("today", due = day),
            Task("late", due = day.minusDays(1), priority = Priority.LOW),
            Task("urgent", due = day, priority = Priority.HIGH), Task("undated"),
            Task("finished", due = day.minusDays(2), completedAt = 1),
            Task("repeat", 10, recurrence = Recurrence(Repeat.DAILY, day.minusDays(4))))
        val home = dashboard(empty, emptyList(), tasks, emptyMap(), day)
        assertEquals(4, home.tasksToday)
        assertEquals(listOf("late", "urgent", "today"), home.upcoming.map { it.task.title })
        assertEquals(0, home.percent)
    }

    @Test fun checkedRecurrenceAdvancesWithoutCatchUpAndExpiredSeriesDropOut() {
        val tasks = listOf(Task("daily", 1, recurrence = Recurrence(Repeat.DAILY, day)),
            Task("ended", 2, recurrence = Recurrence(Repeat.DAILY, day.minusDays(3), day.minusDays(1))))
        val home = dashboard(empty, emptyList(), tasks, mapOf(1L to setOf(day)), day)
        assertEquals(0, home.tasksToday)
        assertEquals(day.plusDays(1), home.upcoming.single().date)
    }
}
