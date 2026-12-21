package com.prepbuddy.app.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Update
import com.prepbuddy.app.domain.*
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn

@Dao
internal interface SessionDao {
    // Select by intersection, then fetch whole groups. A page boundary must not hide a pause
    // or turn a multi-interval timer into a single editable interval.
    @Query("""
        SELECT * FROM sessions WHERE saved = 1 AND groupId IN (
            SELECT groupId FROM sessions WHERE saved = 1 AND startAt < :end AND endAt > :start
        ) ORDER BY startAt, id
    """)
    fun observe(start: Long, end: Long): Flow<List<SessionRow>>

    @Query("SELECT completedAt FROM tasks WHERE deletedAt IS NULL AND completedAt >= :start AND completedAt < :end")
    fun taskTimes(start: Long, end: Long): Flow<List<Long>>

    @Query("""SELECT c.localDate FROM task_completions c JOIN tasks t ON t.id=c.taskId
        WHERE t.deletedAt IS NULL AND c.localDate BETWEEN :first AND :last""")
    fun recurringDates(first: String, last: String): Flow<List<String>>

    @Query("SELECT completedAt FROM leaf_progress WHERE completedAt >= :start AND completedAt < :end")
    fun leafTimes(start: Long, end: Long): Flow<List<Long>>

    @Query("SELECT localDate FROM revision_log WHERE rating != '$ENROL' AND localDate BETWEEN :first AND :last")
    fun revisionDates(first: String, last: String): Flow<List<String>>

    @Query("SELECT MIN(startAt) FROM sessions WHERE saved = 1")
    fun earliest(): Flow<Long?>

    @Query("SELECT * FROM nodes")
    fun nodes(): Flow<List<NodeRow>>

    @Query("SELECT * FROM sessions WHERE startAt < :end AND endAt > :start ORDER BY startAt, id")
    suspend fun intersecting(start: Long, end: Long): List<SessionRow>

    @Update
    suspend fun update(rows: List<SessionRow>)

    @Query("DELETE FROM sessions WHERE groupId = :id AND saved = 1")
    suspend fun delete(id: String)
}

internal fun SessionRow.interval() = SessionInterval(
    groupId, startAt, endAt, nodeId, note, SessionSource.valueOf(source), mode, id,
)

internal data class SessionHistory(val summary: SessionSummary, val hasEarlier: Boolean)
internal class SessionRejected(val issue: SessionIssue) : IllegalArgumentException()
internal class DeletedSession internal constructor(internal val rows: List<SessionRow>)

internal class SessionRepository(
    private val db: PrepDatabase,
    private val clock: Clock,
    private val zone: () -> ZoneId = { clock.zone },
    private val events: EventRepository = EventRepository(db.events(), clock),
    private val timer: TimerRepository = TimerRepository(db, clock, events, zone),
) {
    var onWidgetChange: suspend (String) -> Unit = {}
    private val dao = db.sessions()
    fun now() = clock.millis()

    fun window(days: Int): SessionWindow {
        val zone = zone()
        val today = clock.instant().atZone(zone).toLocalDate()
        return SessionWindow(today.minusDays(days.toLong() - 1), today, zone)
    }

    fun history(window: SessionWindow, filter: SubjectFilter? = null) =
        combine(dao.observe(window.start, window.end), dao.nodes(), dao.earliest()) { rows, nodes, earliest ->
            val summary = window.aggregate(rows.map { it.interval() }, nodes.map { it.toNode() }, filter)
            SessionHistory(summary, earliest != null && earliest < window.start)
        }.flowOn(Dispatchers.Default)

    fun stats(range: StatsRange): Flow<Stats> {
        val window = SessionWindow(range.first, range.last, zone())
        val first = range.first.toString()
        val last = range.last.toString()
        return combine(history(window), dao.taskTimes(window.start, window.end), dao.recurringDates(first, last),
            dao.leafTimes(window.start, window.end), dao.revisionDates(first, last)) { history, tasks, repeats, leaves, reviews ->
            range.aggregateStats(window.zone, history.summary, tasks, repeats.map(LocalDate::parse),
                leaves, reviews.map(LocalDate::parse))
        }.flowOn(Dispatchers.Default)
    }

    private suspend fun current(group: SessionGroup): List<SessionRow> {
        val rows = db.timer().group(group.id)
        if (rows.any { !it.saved } || rows.map { it.interval() } != group.intervals) {
            throw SessionRejected(SessionIssue.Stale)
        }
        return rows
    }

    private suspend fun occupied(start: Long, end: Long, now: Long): List<SessionInterval> {
        val stored = dao.intersecting(start, end).map { it.interval() }
        val timer = db.timer().state()?.model() ?: return stored
        if (timer.status != TimerStatus.RUNNING) return stored
        // The current focus may not have a draft row yet, including at a missed boundary.
        val change = reconcile(timer, now)
        val open = change.closed + listOfNotNull(change.state.openFocus(now))
        return stored + open.map {
            SessionInterval(requireNotNull(timer.groupId), it.start, it.end, timer.setup.nodeId)
        }
    }

    suspend fun save(draft: SessionDraft, original: SessionGroup? = null) {
        timer.changeSessions { now ->
            val rows = original?.let { current(it) }
            val sameTimes = original != null && original.startAt == draft.startAt && original.endAt == draft.endAt
            val conflicts = if (sameTimes) emptyList() else occupied(draft.startAt, draft.endAt, now)
            validateSession(draft, now, conflicts, original)?.let { throw SessionRejected(it) }
            if (rows == null) {
                db.timer().insert(listOf(SessionRow(
                    groupId = UUID.randomUUID().toString(), startAt = draft.startAt, endAt = draft.endAt,
                    activeMs = draft.endAt - draft.startAt, mode = "MANUAL", source = SessionSource.MANUAL.name,
                    nodeId = draft.nodeId, note = draft.note, saved = true,
                )))
            } else {
                dao.update(rows.map { row ->
                    val edited = row.copy(nodeId = draft.nodeId, note = draft.note)
                    if (sameTimes) edited else edited.copy(startAt = draft.startAt, endAt = draft.endAt,
                        activeMs = draft.endAt - draft.startAt)
                })
                val state = db.timer().state()
                if (state != null && state.groupId == rows.first().groupId) {
                    db.timer().put(state.copy(nodeId = draft.nodeId))
                }
            }
        }
        log(if (original == null) "SESSION_ADDED" else "SESSION_EDITED")
    }

    suspend fun delete(group: SessionGroup): DeletedSession {
        val removed = timer.changeSessions {
            val rows = current(group)
            dao.delete(group.id)
            val state = db.timer().state()?.model()
            if (state != null && state.groupId == group.id) db.timer().put(state.reset().row())
            DeletedSession(rows)
        }
        log("SESSION_DELETED")
        return removed
    }

    suspend fun undo(deleted: DeletedSession) {
        timer.changeSessions { now ->
            for (row in deleted.rows) {
                val busy = occupied(row.startAt, row.endAt, now)
                overlappingSession(row.startAt, row.endAt, busy)?.let {
                    throw SessionRejected(SessionIssue.Overlap(it))
                }
            }
            db.timer().insert(deleted.rows)
        }
        log("SESSION_ADDED")
    }

    private suspend fun log(code: String) {
        onWidgetChange(code)
        try {
            events.record(code)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Never report a committed change as failed just because Diagnostics was unavailable.
        }
    }
}
