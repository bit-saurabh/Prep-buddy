package com.prepbuddy.app.domain

import java.time.LocalDate
import kotlin.test.*

class RevisionTest {
    private val today = LocalDate.of(2026, 12, 31)
    private val tree = mergeSeed(emptyList(), parseSeed(listOf("# A\n## B\n### C\n### D\n## E")))

    @Test fun everyRatingAtEveryStepUsesActualCompletionDateAndClamps() {
        val outcomes = mapOf(
            Rating.EASY to listOf(2, 3, 4, 4, 4),
            Rating.MEDIUM to listOf(1, 2, 3, 4, 4),
            Rating.HARD to listOf(0, 0, 1, 2, 3),
        )
        val days = listOf(1L, 3L, 7L, 14L, 30L)
        for ((rating, steps) in outcomes) steps.forEachIndexed { step, expected ->
            val result = Revision(1, today.minusDays(6), step).reviewed(today, 42, rating)
            assertEquals(Revision(1, today.plusDays(days[expected]), expected, rating, 42), result)
        }
        assertEquals(today.plusDays(1), enrol(1, today).due)
        assertEquals(today.plusDays(3), Revision(1, today).reviewed(today, 1).due)
        assertFailsWith<IllegalArgumentException> { enrol(1, today).reviewed(today, 42) }
    }

    @Test fun overdueFirstThroughTodayThenStableId() {
        val rows = dueRevisions(listOf(Revision(4, today), Revision(3, today.minusDays(7)),
            Revision(2, today.minusDays(7)), enrol(1, today)), today)
        assertEquals(listOf(2L, 3L, 4L), rows.map { it.item.nodeId })
        assertEquals(listOf(7L, 7L, 0L), rows.map { it.overdueDays })
    }

    @Test fun backfillRunsOnceEvenWhenEmptyAndSkipsKnownTopics() {
        val done = editStudy(tree, StudyEdit.SetStatus(1, StudyStatus.DONE, true), 1)
        assertEquals(emptyList(), backfillPlan(false, tree, emptySet(), today))
        assertEquals(listOf(Revision(4, today), Revision(5, today)), backfillPlan(false, done, setOf(3), today))
        assertNull(backfillPlan(true, done, emptySet(), today))
        assertTrue(backfillPlan(false, done, setOf(3, 4, 5), today)!!.isEmpty())
    }

    @Test fun bulkEnrolOnlyFirstDoneAndNeverRejoinAfterOptOut() {
        fun mark(rows: List<StudyRecord>, status: StudyStatus) =
            editStudy(rows, StudyEdit.SetStatus(3, status), 1)
        val prior = mark(mark(tree, StudyStatus.DONE), StudyStatus.IN_PROGRESS)
        val done = editStudy(prior, StudyEdit.SetStatus(1, StudyStatus.DONE, true), 2)
        assertEquals(listOf(enrol(5, today)), newlyDone(prior, done, setOf(4), today))
        assertTrue(newlyDone(prior, done, emptySet(), today, enabled = false).isEmpty())
        assertTrue(newlyDone(done, done, emptySet(), today).isEmpty())
    }

    @Test fun undoStopsAtNextManualEnrolment() {
        val added = Enrolment(3, 7)
        assertTrue(added.undoRange(listOf(7)).removesSchedule)
        val range = added.undoRange(listOf(12, 7, 19))
        assertEquals(UndoRange(7, 12), range)
        assertFalse(range.removesSchedule)
    }
}
