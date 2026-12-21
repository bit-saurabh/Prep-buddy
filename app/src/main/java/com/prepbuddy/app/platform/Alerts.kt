package com.prepbuddy.app.platform

import android.app.*
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import androidx.core.net.toUri
import android.provider.Settings
import com.prepbuddy.app.MainActivity
import com.prepbuddy.app.R
import com.prepbuddy.app.data.EventRepository
import com.prepbuddy.app.domain.*
import kotlinx.coroutines.CancellationException

internal class Alerts(private val context: Context, private val events: EventRepository,
    private val nodeTitle: suspend (Long) -> String?) {
    private val manager get() = requireNotNull(context.getSystemService(NotificationManager::class.java))

    suspend fun log(type: String, kind: Kind? = null, due: Long? = null, reason: String? = null) {
        try {
            events.record(type, kind?.name, due, reason)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Diagnostics is independent of timer and alarm delivery.
        }
    }

    fun open(kind: Kind, node: Long? = null): PendingIntent {
        val intent = Intent(context, MainActivity::class.java)
            .setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            .setAction("com.prepbuddy.app.OPEN.${kind.name}.$node")
            .putExtra("destination", kind.name)
        node?.let { intent.putExtra("subject", it) }
        return PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }

    private fun channel(kind: Kind, r: Reminder? = null): String {
        val family = if (kind == Kind.TEST) Kind.STUDY else kind
        val id = if (family == Kind.RUNNING) ONGOING_CHANNEL else r?.channel ?: "base-${family.name}"
        if (manager.getNotificationChannel(id) != null) return id
        val quiet = family == Kind.RUNNING
        val loud = family == Kind.TIMER || family == Kind.STUDY
        val channel = NotificationChannel(id, family.title + (r?.let { " #${it.id}" } ?: ""),
            if (quiet) NotificationManager.IMPORTANCE_DEFAULT else NotificationManager.IMPORTANCE_HIGH)
        val sound = when {
            quiet || r?.sound == "SILENT" -> null
            r?.sound == "PICKED" && r.uri != null -> r.uri.toUri()
            loud -> Settings.System.DEFAULT_ALARM_ALERT_URI
            else -> Settings.System.DEFAULT_NOTIFICATION_URI
        }
        val usage = if (loud) AudioAttributes.USAGE_ALARM else AudioAttributes.USAGE_NOTIFICATION
        channel.setSound(sound, AudioAttributes.Builder().setUsage(usage).build())
        channel.enableVibration(!quiet && (r?.vibrate ?: true))
        manager.createNotificationChannel(channel)
        return id
    }

    fun channels(rows: List<Reminder>) {
        Kind.entries.filter { it != Kind.TEST }.forEach { channel(it) }
        // Channel importance is fixed at creation. Retire the 0.6 silent channel on upgrade.
        if (manager.getNotificationChannel("base-RUNNING") != null) manager.deleteNotificationChannel("base-RUNNING")
        val keep = rows.map { channel(it.kind, it) }.toSet()
        manager.notificationChannels.filter { it.id.startsWith("choice-") && it.id !in keep }
            .forEach { manager.deleteNotificationChannel(it.id) }
    }

    suspend fun ongoing(state: TimerState, now: Long) {
        val display = state.display(now)
        if (display == null) {
            manager.cancel(Kind.RUNNING.name, 0)
            return
        }
        val paused = display.base == null
        val copy = state.copyForDisplay(display, state.setup.nodeId?.let { nodeTitle(it) })
        fun action(name: String): Notification.Action {
            val intent = Intent(context, TimerActionReceiver::class.java).setAction("$name:${state.generation}")
            return Notification.Action.Builder(null, name,
                PendingIntent.getBroadcast(context, 0, intent, PendingIntent.FLAG_IMMUTABLE)).build()
        }
        post(Kind.RUNNING, copy.title, copy.text) {
            setVisibility(Notification.VISIBILITY_PUBLIC).setCategory(Notification.CATEGORY_PROGRESS)
            setAutoCancel(false).setOnlyAlertOnce(true).setOngoing(true)
            if (display.base != null) {
                setWhen(display.base).setShowWhen(true).setUsesChronometer(true).setChronometerCountDown(display.countdown)
            } else setShowWhen(false)
            addAction(action(if (paused) "Resume" else "Pause"))
            addAction(action("Stop"))
        }
    }

    @android.annotation.SuppressLint("MissingPermission")
    suspend fun post(kind: Kind, title: String, text: String, row: Reminder? = null, due: Long? = null,
                     configure: Notification.Builder.() -> Unit = {}): Boolean {
        try {
            val id = channel(kind, row)
            val allowed = systemStatus(context).notifications == true && manager.areNotificationsEnabled()
            val reason = suppression(row?.enabled ?: true, allowed,
                manager.getNotificationChannel(id)?.importance == NotificationManager.IMPORTANCE_NONE)
            if (reason != null) {
                log("ALARM_SUPPRESSED", kind, due, reason)
                return false
            }
            val notification = Notification.Builder(context, id)
                .setSmallIcon(R.drawable.ic_timer).setContentTitle(title).setContentText(text)
                .setContentIntent(open(kind, row?.node)).setAutoCancel(true)
                .setCategory(if (kind in listOf(Kind.STUDY,Kind.TEST,Kind.TIMER)) Notification.CATEGORY_ALARM
                    else Notification.CATEGORY_REMINDER)
                .setShowWhen(false)
                .apply(configure).build()
            manager.notify(kind.name, row?.id?.toInt() ?: 0, notification)
            log("NOTIFICATION_POSTED", kind, due)
            return true
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            log("ALARM_SUPPRESSED", kind, due, "POST_FAILED")
            return false
        }
    }
}
