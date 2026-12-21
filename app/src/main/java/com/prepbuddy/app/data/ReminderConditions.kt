package com.prepbuddy.app.data

import androidx.room.withTransaction
import com.prepbuddy.app.domain.*
import java.time.*
import kotlinx.coroutines.flow.first

internal class ReminderConditions(
    private val db: PrepDatabase, private val days: DayRepository, private val study: StudyRepository,
    private val revision: RevisionRepository, private val clock: Clock,
) {
    suspend fun read(kind: Kind): Conditions {
        val today = clock.instant().atZone(ZoneId.systemDefault()).toLocalDate()
        if (kind == Kind.REVISION) {
            val due = study.tree.first().revisionQueue(revision.items.first().values, today).due.size
            return Conditions(due = due)
        }
        if (kind != Kind.NUDGE && kind != Kind.STREAK) return Conditions()
        val overview = days.overview.first()
        val window = overview.window.copy(from = today, through = today)
        val total = db.withTransaction {
            val now = clock.millis()
            val state = db.timer().state()?.model() ?: TimerState()
            val rows = db.timer().overlapping(window.start, window.end, state.groupId)
            val change = reconcile(state, now)
            window.aggregate(rows.map { it.interval() }).totalMs +
                (change.closed + listOfNotNull(change.state.openFocus(now))).sumOf { window.activeMs(it.start, it.end) }
        }
        return Conditions(studiedMs = total, threshold = overview.targets.threshold,
            streak = overview.streak.current, rest = today in overview.rests)
    }
}
