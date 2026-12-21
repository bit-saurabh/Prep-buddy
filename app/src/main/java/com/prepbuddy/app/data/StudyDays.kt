package com.prepbuddy.app.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.room.*
import com.prepbuddy.app.domain.*
import java.time.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*

@Dao
internal interface RestDao {
    @Query("SELECT localDate FROM rest_days") fun dates(): Flow<List<String>>
    @Query("SELECT localDate FROM rest_days") suspend fun read(): List<String>
    @Insert suspend fun add(row: RestDayRow)
    @Query("DELETE FROM rest_days WHERE localDate = :day") suspend fun remove(day: String)
}

internal data class StudyDays(
    val window: SessionWindow, val summary: SessionSummary, val rests: Set<LocalDate>, val targets: Targets,
) {
    val today = window.through
    val minutes = summary.byDate.mapValues { it.value / MINUTE_MS }
    val streak = streak(minutes, rests, targets.threshold, today)
}

internal class DayRepository(
    private val db: PrepDatabase, private val store: DataStore<Preferences>, private val clock: Clock,
    private val sessions: SessionRepository, private val changes: Flow<LocalDate>,
) {
    var onRestChange: suspend () -> Unit = {}
    private val threshold = intPreferencesKey("threshold")
    private val weeklyRest = intPreferencesKey("weekly_rest")
    private val daily = intPreferencesKey("daily_goal")
    private val weekly = intPreferencesKey("weekly_goal")
    val targets = store.data.map {
        Targets(it[threshold] ?: 30, it[weeklyRest] ?: 1, it[daily] ?: 240, it[weekly])
    }.distinctUntilChanged()
    suspend fun save(t: Targets) {
        require(t.threshold > 0 && t.rests in 0..1)
        require(t.daily > 0 && (t.weekly == null || t.weekly > 0))
        store.edit {
            it[threshold] = t.threshold
            it[weeklyRest] = t.rests
            it[daily] = t.daily
            if (t.weekly == null) it.remove(weekly) else it[weekly] = t.weekly
        }
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val overview = combine(changes, db.sessions().earliest()) { today, earliest ->
        val zone = ZoneId.systemDefault()
        SessionWindow(earliest?.let { Instant.ofEpochMilli(it).atZone(zone).toLocalDate() } ?: today, today, zone)
    }.flatMapLatest { window ->
        combine(sessions.history(window), db.rest().dates(), targets) { history, dates, t ->
            StudyDays(window, history.summary, dates.map(LocalDate::parse).toSet(), t)
        }
    }.flowOn(Dispatchers.Default)

    suspend fun toggle(date: LocalDate): String? {
        val limit = targets.first().rests
        return db.withTransaction {
            val dao = db.rest()
            val dates = dao.read().map(LocalDate::parse).toSet()
            val today = clock.instant().atZone(ZoneId.systemDefault()).toLocalDate()
            val error = restProblem(date, today, dates, limit)
            if (error == null) {
                if (date in dates) dao.remove(date.toString()) else dao.add(RestDayRow(date.toString()))
            }
            error
        }.also { if (it == null) onRestChange() }
    }
}
