package com.prepbuddy.app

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
        timer.apply(TimerCommand.DISCARD, paused.generation)
        assertFalse(notifications.activeNotifications.any { it.tag == "RUNNING" })
        assertTrue(app.container.events.events.first().any { it.type == "TEST_REQUESTED" })
    }
}
