package com.prepbuddy.app.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class ProgressTest {
    private val original = mergeSeed(
        emptyList(), parseSeed(listOf("# A\n## B\n### C\n### D\n## E", "# F")),
    )

    private fun mark(id: Long, status: StudyStatus, time: Long, rows: List<StudyRecord> = original) =
        editStudy(rows, StudyEdit.SetStatus(id, status), time)

    @Test fun emptyAndUntouched() {
        assertEquals(0f, StudyTree.from(emptyList()).overall.fraction)
        val tree = StudyTree.from(original)
        assertEquals(2, tree.subjects.size)
        assertEquals(Progress(0, 4, 0), tree.overall)
        assertEquals(StudyStatus.NOT_STARTED, tree.overall.status)
    }

    @Test fun parentsWeightEveryLeafEquallyIncludingAnEmptySubject() {
        val rows = mark(3, StudyStatus.DONE, 1)
        val tree = StudyTree.from(rows)
        assertEquals(0.25f, tree.overall.fraction)
        assertEquals(1f / 3, tree.subjects.first().progress.fraction)
        assertEquals(0.5f, tree.subjects.first().children.first().progress.fraction)
        assertEquals(StudyStatus.IN_PROGRESS, tree.overall.status)
        assertNull(rows.first().state)
        assertNull(rows[1].state)
    }

    @Test fun startedIsNotComplete() {
        val tree = StudyTree.from(mark(3, StudyStatus.IN_PROGRESS, 1))
        assertEquals(StudyStatus.IN_PROGRESS, tree.subjects.first().progress.status)
        assertEquals(0f, tree.overall.fraction)
        assertEquals(1, tree.overall.started)
    }

    @Test fun donePreservesOriginalTimestampUntilReopened() {
        val done = mark(3, StudyStatus.DONE, 10)
        assertEquals(done, mark(3, StudyStatus.DONE, 20, done))
        val reopened = mark(3, StudyStatus.IN_PROGRESS, 30, done)
        assertEquals(LeafState(StudyStatus.IN_PROGRESS, null, 10), reopened[2].state)
        val again = mark(3, StudyStatus.DONE, 40, reopened)
        assertEquals(LeafState(StudyStatus.DONE, 40, 10), again[2].state)
        assertNull(mark(3, StudyStatus.NOT_STARTED, 50, again)[2].state?.completedAt)
    }

    @Test fun confirmedBulkUpdatesLeavesOnly() {
        assertFailsWith<IllegalArgumentException> { mark(1, StudyStatus.DONE, 80) }
        val rows = editStudy(mark(3, StudyStatus.DONE, 10), StudyEdit.SetStatus(1, StudyStatus.DONE, true), 90)
        assertEquals(listOf(null, null, 10L, 90L, 90L, null), rows.map { it.state?.completedAt })
        val tree = StudyTree.from(rows)
        assertEquals(StudyStatus.DONE, tree.subjects.first().progress.status)
        assertEquals(Progress(3, 4, 3), tree.overall)
        assertEquals(StudyStatus.DONE, StudyTree.from(mark(6, StudyStatus.DONE, 91, rows)).overall.status)
    }

    @Test fun treeEditsPersistAcrossSyncAndHideDeletedDescendants() {
        var rows = mark(5, StudyStatus.DONE, 1)
        rows = editStudy(rows, StudyEdit.Add(5, "Child"), 2)
        assertNull(rows[4].state)
        rows = editStudy(rows, StudyEdit.Rename(5, "Edit"), 3)
        rows = editStudy(rows, StudyEdit.Move(5, -1), 4)
        rows = editStudy(rows, StudyEdit.Delete(2), 5)
        rows = mergeSeed(rows, parseSeed(listOf("# A\n## B\n### C\n### D\n## E", "# F")))
        val subject = StudyTree.from(rows).subjects.first()
        assertEquals("Edit", subject.children.single().node.displayTitle)
        assertEquals("Child", subject.children.single().children.single().node.title)
        assertEquals(0, rows[4].node.position)
        assertEquals(2, StudyTree.from(rows).overall.total)
        rows = editStudy(rows, StudyEdit.Delete(7), 6)
        assertEquals(StudyStatus.NOT_STARTED, StudyTree.from(rows).subjects.first().children.single().progress.status)
    }
}
