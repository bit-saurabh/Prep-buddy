package com.prepbuddy.app.data

import androidx.room.withTransaction
import com.prepbuddy.app.domain.*
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.flow.map

private fun RevisionItemRow.model() = Revision(
    nodeId, LocalDate.parse(nextDueDate), step, lastConfidence?.let(Rating::valueOf), lastRevisedAt,
)

private fun Revision.row() = RevisionItemRow(nodeId, step, due.toString(), lastRevisedAt, lastRating?.name)

internal class RevisionRepository(
    private val db: PrepDatabase,
    private val clock: Clock,
    private val zone: () -> ZoneId = { clock.zone },
    private val autoEnrol: suspend () -> Boolean = { DEFAULT_AUTO_ENROL },
) {
    private val dao = db.revisions()
    private fun day(now: Long) = Instant.ofEpochMilli(now).atZone(zone()).toLocalDate()
    private suspend fun records() = db.study().snapshot().map { it.toRecord() }

    val items = dao.observe().map { rows -> rows.associate { it.nodeId to it.model() } }
    val history = dao.history().map { rows ->
        rows.map { (log, title) ->
            ReviewRecord(log.id, log.nodeId, title, LocalDate.parse(log.localDate),
                Rating.valueOf(log.rating), log.stepBefore, log.stepAfter)
        }
    }

    // ENROL is a lifecycle event, never a completed review. Its generated ID identifies
    // this schedule even if the owner changes the clock or enrols twice on the same day.
    private suspend fun add(item: Revision, now: Long, today: LocalDate): Enrolment {
        dao.add(item.row())
        val id = dao.log(RevisionLogRow(0, item.nodeId, today.toString(), now, ENROL, 0, 0))
        return Enrolment(item.nodeId, id)
    }

    suspend fun backfill() = db.withTransaction {
        val hasRun = dao.marker() != null
        if (hasRun) return@withTransaction
        val now = clock.millis()
        val today = day(now)
        if (autoEnrol()) {
            val plan = backfillPlan(hasRun, records(), dao.known().toSet(), today) ?: return@withTransaction
            plan.forEach { add(it, now, today) }
        }
        // Seed 1 belongs to the asset importer. Seed 2 records even an empty revision import.
        db.study().setSeedState(SeedState(REVISION_SEED, "revision-done-v1", now))
    }

    // Called inside the same Room transaction as the corresponding progress write.
    suspend fun onStatus(before: List<StudyRecord>, after: List<StudyRecord>, now: Long): List<Enrolment> {
        val today = day(now)
        if (!autoEnrol()) return emptyList()
        return newlyDone(before, after, dao.known().toSet(), today).map { add(it, now, today) }
    }

    suspend fun undo(additions: List<Enrolment>) {
        for (entry in additions) {
            val range = entry.undoRange(dao.enrolmentIds(entry.nodeId))
            if (range.removesSchedule) dao.remove(entry.nodeId)
            dao.removeLogs(entry.nodeId, range.first, range.next)
        }
    }

    suspend fun setEnrolled(id: Long, enabled: Boolean) = db.withTransaction {
        check(activeLeaves(records()).any { it.node.id == id })
        val current = dao.get(id)
        if (enabled && current == null) {
            val now = clock.millis()
            val today = day(now)
            add(enrol(id, today), now, today)
        } else if (!enabled && current != null) {
            dao.remove(id)
        }
        Unit
    }

    suspend fun review(expected: Revision, rating: Rating = Rating.MEDIUM) = db.withTransaction {
        val now = clock.millis()
        val today = day(now)
        if (dao.get(expected.nodeId)?.model() != expected || today < expected.due) return@withTransaction
        check(activeLeaves(records()).any { it.node.id == expected.nodeId })
        val next = expected.reviewed(today, now, rating)
        dao.update(next.row())
        dao.log(RevisionLogRow(0, next.nodeId, today.toString(), now, rating.name, expected.step, next.step))
        Unit
    }
}
