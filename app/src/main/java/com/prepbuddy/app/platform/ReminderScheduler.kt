package com.prepbuddy.app.platform

import android.app.*
import android.content.*
import android.os.Build
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import com.prepbuddy.app.PrepBuddyApplication
import com.prepbuddy.app.data.*
import com.prepbuddy.app.domain.*
import java.time.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal class ReminderScheduler(
    private val context: Context, private val store: DataStore<Preferences>, private val clock: Clock,
    val reminders: ReminderRepository, val alerts: Alerts, private val conditions: ReminderConditions,
    private val timer: TimerRepository,
) {
    private val alarms get() = requireNotNull(context.getSystemService(AlarmManager::class.java))
    private val lock = Mutex()
    private val keys = stringSetPreferencesKey("scheduled")
    private val asked = booleanPreferencesKey("asked")
    private val fallback = booleanPreferencesKey("fallback")
    private val testDue = longPreferencesKey("test_due")

    suspend fun test(later: Boolean) = withContext(Dispatchers.IO) {
        if (later) lock.withLock {
            val due = clock.millis() + MINUTE_MS
            alerts.log("TEST_REQUESTED", Kind.TEST, due)
            store.edit { it[testDue] = due }
            rebuild("TEST")
            scheduled.first().any { it.kind == Kind.TEST && it.due == due }
        } else {
            alerts.log("TEST_REQUESTED", Kind.TEST)
            alerts.post(Kind.TEST, "Prep Buddy test", "Notifications are working")
        }
    }
    val scheduled = store.data.map { it[keys].orEmpty().map(Occurrence::parse) }
    val degraded = store.data.map { it[fallback] ?: false }
    val explained = store.data.map { it[asked] ?: false }
    suspend fun rememberConsent() { store.edit { it[asked] = true } }

    private fun operation(item: Occurrence) = PendingIntent.getBroadcast(context, 0,
        Intent(context, AlarmReceiver::class.java).setAction(item.key), PendingIntent.FLAG_IMMUTABLE)

    @android.annotation.SuppressLint("ScheduleExactAlarm")
    private suspend fun arm(item: Occurrence): Precision? {
        val op = operation(item)
        var mode = precision(item, Build.VERSION.SDK_INT, systemStatus(context).exactAlarms == true)
        try {
            if (mode == Precision.CLOCK) alarms.setAlarmClock(
                AlarmManager.AlarmClockInfo(item.due, alerts.open(item.kind)), op)
            if (mode == Precision.EXACT_IDLE) alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, item.due, op)
        } catch (_: RuntimeException) {
            mode = Precision.INEXACT
        }
        if (mode == Precision.INEXACT) try {
            alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, item.due, op)
        } catch (_: RuntimeException) {
            alerts.log("ALARM_SUPPRESSED", item.kind, item.due, "SCHEDULE_FAILED")
            return null
        }
        alerts.log("ALARM_SCHEDULED", item.kind, item.due, mode.name)
        return mode
    }

    suspend fun exclusive(block: suspend () -> Unit) = lock.withLock { block() }

    fun now() = clock.millis()

    suspend fun update(r: Reminder, delete: Boolean = false) = withContext(Dispatchers.IO) {
        lock.withLock {
            if (delete) reminders.delete(r.id) else reminders.save(r)
            alerts.log(if (delete) "REMINDER_DELETED" else "REMINDER_CHANGED", r.kind)
            rebuild("SETTINGS")
        }
    }

    suspend fun rescheduleAll(reason: String) = withContext(Dispatchers.IO) {
        lock.withLock { rebuild(reason) }
        if (reason == "ACCESS") alerts.ongoing(timer.stored(), clock.millis())
    }

    // Never call timer.apply while holding the scheduler lock. Publication runs under the timer lock.
    suspend fun transition(state: TimerState, ended: Occurrence?) = withContext(Dispatchers.IO) {
        if (ended != null) {
            val copy = state.completionCopy()
            alerts.post(Kind.TIMER, copy.title, copy.text, due = ended.due)
        }
        if (state.status != TimerStatus.IDLE || scheduled.first().any { it.kind == Kind.TIMER }) {
            rescheduleAll("TIMER")
        }
        alerts.ongoing(state, clock.millis())
    }

    suspend fun action(command: TimerCommand, generation: Long) {
        timer.apply(command, generation)
    }

    var onRestore: suspend (String) -> Unit = {}
    suspend fun restore(reason: String) {
        timer.apply(TimerCommand.RECONCILE)
        rescheduleAll(reason)
        onRestore(reason)
    }

    suspend fun timerFire(item: Occurrence) {
        alerts.log("ALARM_FIRED", Kind.TIMER, item.due)
        if (timer.stored().alarm() != item) {
            alerts.log("ALARM_SUPPRESSED", Kind.TIMER, item.due, "STALE")
            return
        }
        timer.apply(TimerCommand.RECONCILE, expected = item)
    }

    private suspend fun rebuild(reason: String) {
        val now = clock.millis()
        val rows = reminders.reminders.first()
        val previous = scheduled.first()
        val wanted = rows.mapNotNull { nextOccurrence(it, now, ZoneId.systemDefault()) }.toMutableList()
        timer.stored().alarm()?.let { wanted += it }
        val test = store.data.first()[testDue]
        if (test != null && test > now) wanted += Occurrence(Kind.TEST, 0, test)
        else if (test != null) store.edit { it.remove(testDue) }
        var failure = runCatching { alerts.channels(rows) }.isFailure
        for (old in previous - wanted.toSet()) {
            runCatching { alarms.cancel(operation(old)) }
            // A simultaneous open must not cancel a due occurrence before it is evaluated.
            if (old.kind != Kind.TIMER && old.due <= now && reason !in setOf("ZONE", "TIME", "IMPORT")) {
                store.edit { it[keys] = it[keys].orEmpty() - old.key }
                if (old.kind != Kind.TEST || old.due == test) {
                    // A stale broadcast for an edited time must leave the replacement armed.
                    val disabledOnce = deliver(old, rows)
                    if (disabledOnce) {
                        wanted.removeAll { it.kind == Kind.STUDY && it.id == old.id }
                    }
                }
            }
        }
        val armed = mutableSetOf<String>()
        for (item in wanted) {
            val mode = arm(item)
            if (mode != null) armed += item.key
            if (mode == null || mode == Precision.INEXACT) failure = true
        }
        store.edit { it[keys] = armed; it[fallback] = failure }
        alerts.log("RESCHEDULE", reason = reason)
    }

    /** True only if delivery consumed a one-shot and disabled it in Room. */
    private suspend fun deliver(item: Occurrence, rows: List<Reminder>): Boolean {
        alerts.log("ALARM_FIRED", item.kind, item.due)
        if (item.kind == Kind.TEST) {
            alerts.post(Kind.TEST, "Test alarm", "Your one-minute alarm fired", due = item.due)
            return false
        }
        val r = rows.find { it.id == item.id && it.kind == item.kind && it.enabled }
        if (r == null || nextOccurrence(r, item.due - 1, ZoneId.systemDefault()) != item) {
            alerts.log("ALARM_SUPPRESSED", item.kind, item.due, "DISABLED")
            return false
        }
        if (r.once) {
            reminders.save(r.copy(enabled = false))
            alerts.log("ONCE_DISABLED", r.kind, item.due)
        }
        val facts = conditions.read(item.kind)
        val reason = facts.reason(item.kind)
        if (reason != null) alerts.log("ALARM_SUPPRESSED", item.kind, item.due, reason)
        else alerts.post(item.kind, facts.title(r), when (item.kind) {
            Kind.REVISION -> "Open Revise"
            Kind.STREAK -> "View your streak"
            else -> "Open Timer"
        }, r, item.due)
        return r.once
    }

    suspend fun fire(item: Occurrence) = lock.withLock {
        val current = scheduled.first()
        if (item !in current || item.due > clock.millis()) {
            alerts.log("ALARM_SUPPRESSED", item.kind, item.due, "STALE")
            return@withLock
        }
        store.edit { it[keys] = it[keys].orEmpty() - item.key }
        try { deliver(item, reminders.reminders.first()) } finally { rebuild("FIRED") }
    }
}

private fun BroadcastReceiver.dispatch(context: Context, run: suspend (ReminderScheduler) -> Unit) {
    val pending = goAsync()
    CoroutineScope(Dispatchers.IO).launch {
        try {
            val scheduler = (context.applicationContext as PrepBuddyApplication).container.scheduler
            withTimeout(8500) { run(scheduler) }
        } catch (_: Exception) {
            // A subsequent open rebuilds the schedule from Room.
        } finally {
            pending.finish()
        }
    }
}

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val item = runCatching { Occurrence.parse(intent.action.orEmpty()) }.getOrNull() ?: return
        dispatch(context) { if (item.kind == Kind.TIMER) it.timerFire(item) else it.fire(item) }
    }
}

class RestoreReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val reason = when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED -> "BOOT"
            Intent.ACTION_MY_PACKAGE_REPLACED -> "UPDATE"
            Intent.ACTION_TIME_CHANGED -> "TIME"
            Intent.ACTION_TIMEZONE_CHANGED -> "ZONE"
            AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED -> "ACCESS"
            else -> return
        }
        dispatch(context) { it.restore(reason) }
    }
}

class TimerActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val parts = intent.action.orEmpty().split(':')
        val generation = parts.getOrNull(1)?.toLongOrNull() ?: return
        val command = when (parts.first()) {
            "Pause" -> TimerCommand.PAUSE
            "Resume" -> TimerCommand.RESUME
            "Stop" -> TimerCommand.STOP
            else -> return
        }
        dispatch(context) { it.action(command, generation) }
    }
}
