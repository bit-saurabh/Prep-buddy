package com.prepbuddy.app.data

import androidx.room.Dao
import androidx.room.Query
import com.prepbuddy.app.domain.*
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneId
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

    @Query("SELECT MIN(startAt) FROM sessions WHERE saved = 1")
    fun earliest(): Flow<Long?>

    @Query("SELECT * FROM nodes")
    fun nodes(): Flow<List<NodeRow>>
}

internal fun SessionRow.interval() = SessionInterval(
    groupId, startAt, endAt, nodeId, note, SessionSource.valueOf(source), mode, id,
)

internal data class SessionHistory(val summary: SessionSummary, val hasEarlier: Boolean)

internal class SessionRepository(
    private val db: PrepDatabase,
    private val clock: Clock,
    private val zone: () -> ZoneId = { clock.zone },
) {
    private val dao = db.sessions()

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
}
