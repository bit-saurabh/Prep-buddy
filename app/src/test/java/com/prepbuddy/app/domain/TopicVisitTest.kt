package com.prepbuddy.app.domain

import kotlin.test.*

class TopicVisitTest {
    private var now = 42_000L
    private val opened = now
    private fun mark(
        visit: TopicVisit = TopicVisit.WAITING, status: StudyStatus = StudyStatus.NOT_STARTED,
        leaf: Boolean = true, since: Long = opened,
    ) = visit.remainingMillis(leaf, status, now - since) == 0L

    @Test fun onlyTenContinuousVisibleSecondsQualify() {
        now += 9_999
        assertFalse(mark())
        val reopened = now
        now++
        assertTrue(mark())
        assertFalse(mark(since = reopened))
        now += 9_999
        assertTrue(mark(since = reopened))
    }

    @Test fun branchesAndAlreadyStartedTopicsAreExcluded() {
        now += 30_000
        assertFalse(mark(leaf = false))
        assertFalse(mark(status = StudyStatus.DONE))
        assertFalse(mark(status = StudyStatus.IN_PROGRESS))
    }

    @Test fun manualChoiceBackToNotStartedBlocksThisVisit() {
        now += 12_000
        assertFalse(mark(TopicVisit.MANUAL, StudyStatus.NOT_STARTED))
    }

    @Test fun undoDoesNotRearmUntilNextVisit() {
        now += 10_000
        assertTrue(mark())
        now += 10_000
        assertFalse(mark(TopicVisit.AUTO_MARKED, StudyStatus.NOT_STARTED))
        val nextVisit = now
        now += 10_000
        assertTrue(mark(since = nextVisit))
    }
}
