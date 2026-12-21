package com.prepbuddy.app

import android.app.Notification
import android.app.AlarmManager
import android.app.NotificationManager
import androidx.test.core.app.ApplicationProvider
import com.prepbuddy.app.data.TimerCommand
import com.prepbuddy.app.domain.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import kotlin.test.*

@RunWith(RobolectricTestRunner::class)
class AlarmIntegrationTest {
    @Test fun onceDisablesAndNeverRearmsOnOpen() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<PrepBuddyApplication>()
        shadowOf(app).grantPermissions("android.permission.POST_NOTIFICATIONS")
        val clock = object : java.time.Clock() {
            var time = java.time.Instant.parse("2026-12-31T00:00:00Z")
            override fun instant() = time
            override fun getZone() = java.time.ZoneOffset.UTC
            override fun withZone(zone: java.time.ZoneId) = fixed(time, zone)
        }
        val scheduler = AppContainer(app, clock).scheduler
        val alarm = Reminder(Kind.STUDY, 42, true, "  Test  ", 600, 0)
        scheduler.update(alarm)
        val first = scheduler.scheduled.first().single()
        scheduler.update(alarm.copy(enabled = false))
        assertTrue(scheduler.scheduled.first().isEmpty())
        scheduler.update(alarm)
        scheduler.rescheduleAll("OPEN")
        assertEquals(listOf(first), scheduler.scheduled.first())
        assertEquals("Test", scheduler.reminders.reminders.first().single().label)
        clock.time = java.time.Instant.ofEpochMilli(first.due + 1)
        scheduler.rescheduleAll("OPEN")
        scheduler.fire(first)
        assertFalse(scheduler.reminders.reminders.first().single().enabled)
        assertTrue(scheduler.scheduled.first().isEmpty())
        // Editing a due alarm can race a delayed receiver. Keep the new time armed.
        scheduler.update(alarm)
        val old = scheduler.scheduled.first().single()
        clock.time = java.time.Instant.ofEpochMilli(old.due + 1)
        val edited = alarm.copy(minute = alarm.minute + 5)
        scheduler.update(edited)
        scheduler.fire(old)
        assertEquals(listOf(nextOccurrence(edited, clock.millis(), java.time.ZoneId.systemDefault())),
            scheduler.scheduled.first())
        scheduler.update(alarm, delete = true)
        assertTrue(scheduler.reminders.reminders.first().isEmpty())
    }

    @Test fun testButtonsAndTimerUseRealSchedulerInSimulation() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<PrepBuddyApplication>()
        shadowOf(app).grantPermissions("android.permission.POST_NOTIFICATIONS")
        val alarms = requireNotNull(app.getSystemService(AlarmManager::class.java))
        org.robolectric.shadows.ShadowAlarmManager.setCanScheduleExactAlarms(true)
        val scheduler = app.container.scheduler
        assertTrue(scheduler.test(false))
        assertTrue(scheduler.test(true))
        val first = scheduler.scheduled.first().single()
        assertEquals(Kind.TEST, first.kind)
        assertEquals(first.due, alarms.nextAlarmClock?.triggerTime)
        scheduler.rescheduleAll("OPEN")
        assertEquals(listOf(first), scheduler.scheduled.first())
        val timer = app.container.timer
        val state = timer.apply(TimerCommand.START, 0, TimerSetup(TimerMode.COUNTDOWN, 120)).state
        assertTrue(state.alarm() in scheduler.scheduled.first())
        val paused = timer.apply(TimerCommand.PAUSE, state.generation).state
        assertEquals(listOf(first), scheduler.scheduled.first())
        val notifications = requireNotNull(app.getSystemService(NotificationManager::class.java))
        val control = notifications.activeNotifications.single { it.tag == "RUNNING" }
        assertEquals(listOf("Resume","Stop"), control.notification.actions.map { it.title.toString() })
        val channel = notifications.getNotificationChannel(ONGOING_CHANNEL)
        assertEquals(NotificationManager.IMPORTANCE_DEFAULT, channel.importance)
        assertNull(channel.sound)
        assertFalse(channel.shouldVibrate())
        assertNull(notifications.getNotificationChannel("base-RUNNING"))
        assertEquals(Notification.VISIBILITY_PUBLIC, control.notification.visibility)
        assertEquals(Notification.CATEGORY_PROGRESS, control.notification.category)
        assertTrue(control.notification.flags and Notification.FLAG_ONLY_ALERT_ONCE != 0)
        val resumed = timer.apply(TimerCommand.RESUME, paused.generation).state
        timer.apply(TimerCommand.RECONCILE)
        val running = notifications.activeNotifications.single { it.tag == "RUNNING" }.notification
        assertTrue(running.extras.getBoolean(Notification.EXTRA_SHOW_CHRONOMETER))
        assertEquals(listOf("Pause", "Stop"), running.actions.map { it.title.toString() })
        timer.apply(TimerCommand.DISCARD, resumed.generation)
        assertFalse(notifications.activeNotifications.any { it.tag == "RUNNING" })
        assertTrue(app.container.events.events.first().any { it.type == "TEST_REQUESTED" })
    }
}
