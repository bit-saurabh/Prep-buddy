package com.prepbuddy.app.data

import androidx.room.withTransaction
import com.prepbuddy.app.domain.*
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal data class TimerSnapshot(
    val state: TimerState,
    val groupMs: Long,
    val saved: Boolean,
    val closedTodayMs: Long,
    val day: LocalDate,
    val zone: ZoneId,
) {
    private val window = SessionWindow(day, day, zone)

    fun todayMs(now: Long): Long {
        val open = state.openFocus(now) ?: return closedTodayMs
        return closedTodayMs + window.activeMs(open.start, open.end)
    }
}

internal enum class TimerCommand { START_WATCH, START, PAUSE, RESUME, STOP, DISCARD, ACKNOWLEDGE, RECONCILE }

internal class TimerRepository(
    private val db: PrepDatabase,
    private val clock: Clock,
    private val events: EventRepository,
    private val zone: () -> ZoneId = { clock.zone },
    private val minimumMinutes: suspend () -> Int = { 1 },
) {
    private val dao = db.timer()
    private val lock = Mutex()
    private val current = MutableStateFlow<TimerSnapshot?>(null)
    val snapshot = current.asStateFlow()
    fun now() = clock.millis()
    var onWidgetChange: suspend (String) -> Unit = {}
    var onTransition: suspend (TimerState, Occurrence?) -> Unit = { _, _ -> }
    suspend fun exclusive(block: suspend () -> Unit) = lock.withLock { block() }

    suspend fun hasSavedGroup(state: TimerState) = state.groupId?.let { dao.group(it).any { row -> row.saved } } == true

    suspend fun title(id: Long) = dao.title(id)
    suspend fun stored() = dao.state()?.model() ?: TimerState()

    private suspend fun closeIntervals(change: TimerChange) {
        if (change.closed.isEmpty()) return
        val state = change.state
        dao.insert(change.closed.map { span ->
            SessionRow(
                groupId = requireNotNull(state.groupId), startAt = span.start, endAt = span.end,
                activeMs = span.end - span.start, mode = state.setup.mode.name, nodeId = state.setup.nodeId,
                source = "TIMER", phase = span.phase?.name, cycle = span.cycle, saved = false,
            )
        })
    }

    private suspend fun read(state: TimerState, now: Long): TimerSnapshot {
        val zone = zone()
        val day = java.time.Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
        val window = SessionWindow(day, day, zone)
        val group = state.groupId?.let { dao.group(it) }.orEmpty()
        val rows = dao.overlapping(window.start, window.end, state.groupId)
        val today = window.aggregate(rows.map { it.interval() }).totalMs
        return TimerSnapshot(state, group.sumOf { it.activeMs }, group.any { it.saved }, today, day, zone)
    }

    // A history change can affect Today and the unacknowledged Finished card. Publish both
    // from the same transaction, serialized with start, stop and the foreground deadline.
    internal suspend fun <T> changeSessions(write: suspend (Long) -> T): T = lock.withLock {
        val (value, snapshot) = db.withTransaction {
            val now = now()
            val value = write(now)
            value to read(dao.state()?.model() ?: TimerState(), now)
        }
        current.value = snapshot
        value
    }

    // Serialize publication as well as the Room transaction. A stale button must never act on a new group.
    suspend fun apply(
        command: TimerCommand, generation: Long? = null, setup: TimerSetup? = null, expected: Occurrence? = null,
    ): TimerSnapshot = lock.withLock {
        val minimum = minimumMinutes() * MINUTE_MS
        val log = mutableListOf<Pair<String, String?>>()
        var advanced: Occurrence? = null
        var publish = false
        val result = db.withTransaction {
            val now = now()
            val row = dao.state()
            val initial = row?.model() ?: TimerState()
            // The same transaction that claims the deadline advances the persisted generation.
            if (expected != null && (expected != initial.alarm() || expected.due > now)) {
                return@withTransaction read(initial, now)
            }
            val change = reconcile(initial, now)
            if (initial != change.state) advanced = initial.alarm()
            closeIntervals(change)
            var state = change.state
            if (command == TimerCommand.RECONCILE || state != initial) {
                val kind = if (state == initial) "UNCHANGED" else "CORRECTED"
                val phase = state.phase?.let { " ${it.name} ${state.cycle}" }.orEmpty()
                log += "RECONCILE" to "$kind ${state.status.name}$phase"
            }
            if (state.status == TimerStatus.FINISHED && initial.status != TimerStatus.FINISHED) {
                val id = requireNotNull(state.groupId)
                if (dao.group(id).sumOf { it.activeMs } >= minimum) dao.save(id)
                log += "TIMER_STOPPED" to null
            }
            val status = state.status
            val id = state.groupId
            if (generation == state.generation) when (command) {
                TimerCommand.START, TimerCommand.START_WATCH -> if (status == TimerStatus.IDLE ||
                    (command == TimerCommand.START_WATCH && status == TimerStatus.FINISHED &&
                        id != null && dao.group(id).any { it.saved })) {
                    if (status == TimerStatus.FINISHED) state = state.reset()
                    state = state.start(requireNotNull(setup), UUID.randomUUID().toString(), now)
                    log += "TIMER_STARTED" to null
                }
                TimerCommand.PAUSE -> if (status == TimerStatus.RUNNING) {
                    val paused = state.pause(now)
                    closeIntervals(paused)
                    state = paused.state
                    log += "TIMER_PAUSED" to null
                }
                TimerCommand.RESUME -> if (status == TimerStatus.PAUSED || status == TimerStatus.WAITING_FOR_NEXT) {
                    state = state.resume(now)
                    log += "TIMER_RESUMED" to null
                }
                TimerCommand.STOP -> if (id != null && status != TimerStatus.FINISHED) {
                    // Freeze a short session at the tap. The owner can resume it or confirm discard.
                    if (status == TimerStatus.RUNNING) {
                        val paused = state.pause(now)
                        closeIntervals(paused)
                        state = paused.state
                    }
                    if (dao.group(id).sumOf { it.activeMs } >= minimum) {
                        dao.save(id)
                        state = state.finish(now).state
                        log += "TIMER_STOPPED" to null
                    } else if (status == TimerStatus.RUNNING) log += "TIMER_PAUSED" to null
                }
                TimerCommand.DISCARD -> if (id != null && dao.group(id).none { it.saved }) {
                    dao.discard(id)
                    state = state.reset()
                    log += "TIMER_DISCARDED" to null
                }
                TimerCommand.ACKNOWLEDGE -> if (id != null && status == TimerStatus.FINISHED &&
                    dao.group(id).any { it.saved }) state = state.reset()
                TimerCommand.RECONCILE -> Unit
            }
            publish = state != initial || command == TimerCommand.RECONCILE
            if (row == null || state != initial) dao.put(state.row())
            read(state, now)
        }
        current.value = result
        if (publish) {
            try {
                onTransition(result.state, advanced)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                log += "ALARM_SUPPRESSED" to "SCHEDULE_FAILED"
            }
        }
        if (publish) {
            val event = log.lastOrNull { it.first.startsWith("TIMER_") }?.first
                ?: if (advanced != null) "RECONCILE" else null
            if (event != null) onWidgetChange(event)
        }
        // Diagnostics must never roll back a committed session or keep the timer from starting.
        for ((type, reason) in log) {
            try {
                events.record(type, alarmKind = "TIMER", reason = reason)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // Best-effort, no private text in the fallback path.
            }
        }
        result
    }
}
