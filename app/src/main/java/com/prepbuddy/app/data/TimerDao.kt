package com.prepbuddy.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import com.prepbuddy.app.domain.*

@Dao
internal interface TimerDao {
    @Query("SELECT * FROM timer_state WHERE id = 1")
    suspend fun state(): TimerStateRow?

    @Query("SELECT COALESCE(titleOverride, title) FROM nodes WHERE id = :id AND deletedAt IS NULL")
    suspend fun title(id: Long): String?

    @Upsert
    suspend fun put(row: TimerStateRow)

    @Insert
    suspend fun insert(rows: List<SessionRow>)

    @Query("SELECT * FROM sessions WHERE groupId = :id ORDER BY startAt, id")
    suspend fun group(id: String): List<SessionRow>

    @Query("SELECT * FROM sessions WHERE startAt < :end AND endAt > :start AND (saved = 1 OR groupId = :id)")
    suspend fun overlapping(start: Long, end: Long, id: String?): List<SessionRow>

    @Query("UPDATE sessions SET saved = 1 WHERE groupId = :id AND saved = 0")
    suspend fun save(id: String)

    @Query("DELETE FROM sessions WHERE groupId = :id AND saved = 0")
    suspend fun discard(id: String)
}

internal fun TimerState.row(): TimerStateRow {
    val options = setup.pomodoro.takeIf { setup.mode == TimerMode.POMODORO }
    return TimerStateRow(
        mode = setup.mode.name, status = status.name, groupId = groupId, runningSince = runningSince,
        accumulatedMs = accumulatedMs, nodeId = setup.nodeId, phase = phase?.name, cycle = cycle,
        plannedEnd = plannedEnd, durationMs = durationMs, focusMs = options?.focus?.times(MINUTE_MS),
        shortBreakMs = options?.shortBreak?.times(MINUTE_MS), longBreakMs = options?.longBreak?.times(MINUTE_MS),
        longEvery = options?.longEvery, autoStart = options?.autoStart ?: false, targetCycles = options?.targetCycles,
        generation = generation,
    )
}

internal fun TimerStateRow.model(): TimerState {
    val mode = TimerMode.valueOf(mode)
    val options = if (mode == TimerMode.POMODORO) Pomodoro(
        (requireNotNull(focusMs) / MINUTE_MS).toInt(), (requireNotNull(shortBreakMs) / MINUTE_MS).toInt(),
        (requireNotNull(longBreakMs) / MINUTE_MS).toInt(), requireNotNull(longEvery), autoStart, targetCycles,
    ) else Pomodoro()
    val countdown = if (mode == TimerMode.COUNTDOWN) (requireNotNull(durationMs) / 1000L).toInt() else Countdown.DEFAULT
    return TimerState(
        TimerSetup(mode, countdown, options, nodeId), TimerStatus.valueOf(status), groupId, runningSince,
        accumulatedMs, phase?.let(TimerPhase::valueOf), cycle, plannedEnd, generation,
    )
}
