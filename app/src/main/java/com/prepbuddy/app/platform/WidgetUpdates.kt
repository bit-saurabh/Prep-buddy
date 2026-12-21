package com.prepbuddy.app.platform

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.*
import androidx.glance.appwidget.updateAll
import com.prepbuddy.app.PrepBuddyApplication
import com.prepbuddy.app.data.*
import com.prepbuddy.app.domain.*
import java.time.Clock
import java.time.ZoneId
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

internal val Context.widgetUpdates get() = (applicationContext as PrepBuddyApplication).container.widget

internal class WidgetUpdates(
    private val context: Context, private val days: DayRepository, private val settings: SettingsRepository,
    private val preferences: TimerPreferences, private val timer: TimerRepository,
    private val events: EventRepository, private val clock: Clock,
) {
    // Glance can keep an existing composition alive across updateAll calls.
    private val revision = MutableStateFlow(0L)
    val snapshots = revision.map { read() }.flowOn(Dispatchers.IO)

    suspend fun read(): Pair<WidgetSnapshot, ThemeChoice> {
        val day = days.overview.first()
        val state = timer.stored()
        return widgetSnapshot(day.today, day.summary, day.streak.current, state, timer.hasSavedGroup(state)) to
            settings.choice.first()
    }

    private suspend fun log(code: String, reason: String) {
        runCatching { events.record(code, reason = reason) }
    }

    fun midnight() {
        val alarm = requireNotNull(context.getSystemService(AlarmManager::class.java))
        val intent = Intent(context, WidgetMidnightReceiver::class.java)
        val operation = PendingIntent.getBroadcast(context, 0, intent, PendingIntent.FLAG_IMMUTABLE)
        alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextMidnight(clock.instant(), ZoneId.systemDefault()), operation)
    }

    suspend fun periodic() {
        runCatching { midnight() }.onFailure { log("WIDGET_FAILED", "MIDNIGHT") }
        log("WIDGET_REFRESH", "PERIODIC")
    }

    suspend fun refresh(code: String) {
        val reason = widgetReason(code) ?: return
        try {
            val provider = ComponentName(context, StudyWidgetReceiver::class.java)
            if (AppWidgetManager.getInstance(context).getAppWidgetIds(provider).isEmpty()) return
            revision.update { it + 1 }
            runCatching { midnight() }.onFailure { log("WIDGET_FAILED", "MIDNIGHT") }
            StudyWidget().updateAll(context)
            log("WIDGET_REFRESH", reason.name)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            log("WIDGET_FAILED", reason.name)
        }
    }

    suspend fun tap(action: WidgetAction, generation: Long) {
        try {
            if (!read().first.accepts(action, generation)) {
                log("WIDGET_ACTION", "STALE")
                refresh("ACTION")
                return
            }
            val result = when (action) {
                WidgetAction.START -> {
                    val last = preferences.defaults.first().setup.nodeId?.takeIf { timer.title(it) != null }
                    timer.apply(TimerCommand.START_WATCH, generation, TimerSetup(nodeId = last))
                }
                WidgetAction.STOP -> timer.apply(TimerCommand.STOP, generation)
                WidgetAction.REVIEW -> return
            }
            log("WIDGET_ACTION", if (result.state.generation == generation) "STALE" else action.name)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            log("WIDGET_FAILED", action.name)
        }
    }
}

class WidgetMidnightReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val token = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try { context.widgetUpdates.refresh("MIDNIGHT") } finally { token.finish() }
        }
    }
}
