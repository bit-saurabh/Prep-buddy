package com.prepbuddy.app.domain

import java.time.LocalDate
import kotlin.test.*

class RevisionQueueTest {
    private val today = LocalDate.of(2026, 12, 31)
    private val tree = StudyTree.from(
        listOf(StudyRecord(StudyNode(1, null, "Subject", 0), null)) +
            (2L..11L).map { StudyRecord(StudyNode(it, 1, "Topic $it", it.toInt(), archived = it == 11L), null) }
    )

    @Test fun noEnrolmentsOrOnlyHiddenAndBranchSchedulesHaveNoNext() {
        for (items in listOf(emptyList(), listOf(1L, 11L, 99L).map { enrol(it, today) })) {
            val queue = tree.revisionQueue(items, today)
            assertEquals(0, queue.enrolled)
            assertNull(queue.next)
            assertTrue(queue.due.isEmpty() && queue.upcoming.isEmpty())
        }
    }

    @Test fun futureOnlyUsesEarliestNextAndCountsBeyondFive() {
        val items = (8L downTo 2L).map { Revision(it, today.plusDays(if (it == 7L) 1 else it)) }
        val queue = tree.revisionQueue(items, today)
        assertEquals(7, queue.enrolled)
        assertTrue(queue.due.isEmpty())
        assertEquals(Revision(7, LocalDate.of(2027, 1, 1)), queue.next)
        assertEquals(listOf(7L, 2L, 3L, 4L, 5L), queue.upcoming.map { it.nodeId })
    }

    @Test fun dueAndOverdueStayOutOfUpcomingAndTiesUseId() {
        val items = listOf(Revision(2, today), Revision(3, today.minusDays(1)), enrol(5, today), enrol(4, today))
        val queue = tree.revisionQueue(items, today)
        assertEquals(listOf(3L, 2L), queue.due.map { it.item.nodeId })
        assertEquals(listOf(4L, 5L), queue.upcoming.map { it.nodeId })
        assertEquals(4, queue.enrolled)
        val tomorrow = tree.revisionQueue(items, today.plusDays(1))
        assertNull(tomorrow.next)
        assertEquals(4, tomorrow.due.size)
    }
}
