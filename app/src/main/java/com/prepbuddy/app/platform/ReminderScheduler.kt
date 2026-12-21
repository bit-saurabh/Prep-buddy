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
) {
    private val alarms get() = requireNotNull(context.getSystemService(AlarmManager::class.java))
    private val lock = Mutex()
    private val keys = stringSetPreferencesKey("scheduled")
    private val asked = booleanPreferencesKey("asked")
    private val fallback = booleanPreferencesKey("fallback")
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

    suspend fun rescheduleAll(reason: String) = lock.withLock { rebuild(reason) }

    private suspend fun rebuild(reason: String) {
        val now = clock.millis()
        val rows = reminders.reminders.first()
        val previous = scheduled.first()
        val wanted = rows.mapNotNull { nextOccurrence(it, now, ZoneId.systemDefault()) }.toMutableList()
        var failure = runCatching { alerts.channels(rows) }.isFailure
        for (old in previous - wanted.toSet()) {
            runCatching { alarms.cancel(operation(old)) }
            // A simultaneous open must not cancel a due occurrence before it is evaluated.
            if (old.due <= now && reason != "ZONE" && reason != "TIME") deliver(old, rows)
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

    private suspend fun deliver(item: Occurrence, rows: List<Reminder>) {
        alerts.log("ALARM_FIRED", item.kind, item.due)
        val r = rows.find { it.id == item.id && it.kind == item.kind && it.enabled }
        if (r == null || nextOccurrence(r, item.due - 1, ZoneId.systemDefault()) != item) {
            alerts.log("ALARM_SUPPRESSED", item.kind, item.due, "DISABLED")
            return
        }
        val facts = conditions.read(item.kind)
        val reason = facts.reason(item.kind)
        if (reason != null) alerts.log("ALARM_SUPPRESSED", item.kind, item.due, reason)
        else alerts.post(item.kind, facts.title(r), when (item.kind) {
            Kind.REVISION -> "Open Revise"
            Kind.STREAK -> "View your streak"
            else -> "Open Timer"
        }, r, item.due)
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
        dispatch(context) { it.fire(item) }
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
        dispatch(context) { it.rescheduleAll(reason) }
    }
}
