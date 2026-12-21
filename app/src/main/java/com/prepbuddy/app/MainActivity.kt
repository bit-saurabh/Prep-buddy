package com.prepbuddy.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prepbuddy.app.data.ThemeChoice
import com.prepbuddy.app.ui.SettingsViewModel
import com.prepbuddy.app.platform.systemStatus
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.prepbuddy.app.ui.StudyViewModel
import com.prepbuddy.app.ui.TaskViewModel
import com.prepbuddy.app.ui.TimerViewModel
import com.prepbuddy.app.ui.SessionViewModel
import com.prepbuddy.app.ui.PrepBuddyShell
import com.prepbuddy.app.ui.PrepBuddyTheme

class MainActivity : ComponentActivity() {
    private val sessions by viewModels<SessionViewModel> {
        viewModelFactory {
            initializer {
                val app = (application as PrepBuddyApplication).container
                SessionViewModel(app.sessions, app.clockChanges)
            }
        }
    }

    private val timer by viewModels<TimerViewModel> {
        viewModelFactory {
            initializer {
                val app = (application as PrepBuddyApplication).container
                TimerViewModel(app.timer, app.timerPreferences, app.clockChanges)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        timer.foreground()
        (application as PrepBuddyApplication).container.refresh("OPEN")
    }

    override fun onPause() {
        timer.background()
        super.onPause()
    }

    private val studyModel by viewModels<StudyViewModel> {
        viewModelFactory {
            initializer {
                val container = (application as PrepBuddyApplication).container
                StudyViewModel(container.seed, container.study, container.days, container.revision)
            }
        }
    }

    private val tasks by viewModels<TaskViewModel> {
        viewModelFactory {
            initializer { TaskViewModel((application as PrepBuddyApplication).container.tasks) }
        }
    }

    private val settings by viewModels<SettingsViewModel> {
        viewModelFactory {
            initializer {
                val app = application as PrepBuddyApplication
                SettingsViewModel(app.container.settings, app.container.events, app.container.overview, app.container.scheduler, app.container.backup) { systemStatus(app) }
            }
        }
    }

    private fun route(intent: android.content.Intent) {
        val target = intent.getStringExtra("destination") ?: return
        settings.destination.value = target to intent.getLongExtra("subject", 0).takeIf { it > 0 }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        route(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) route(intent)
        setContent {
            val choice by settings.choice.collectAsStateWithLifecycle()
            val dark = when (choice) {
                ThemeChoice.SYSTEM -> isSystemInDarkTheme()
                ThemeChoice.LIGHT -> false
                ThemeChoice.DARK -> true
            }
            LaunchedEffect(dark) {
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !dark
                    isAppearanceLightNavigationBars = !dark
                }
            }
            PrepBuddyTheme(dark) {
                com.prepbuddy.app.ui.NotificationConsent((application as PrepBuddyApplication).container.scheduler, settings) {
                    PrepBuddyShell(studyModel, tasks, settings, timer, sessions)
                }
            }
        }
    }
}
