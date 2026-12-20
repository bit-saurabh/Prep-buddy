package com.prepbuddy.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prepbuddy.app.data.ThemeChoice
import com.prepbuddy.app.ui.ThemeViewModel
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.prepbuddy.app.ui.StudyViewModel
import com.prepbuddy.app.ui.TaskViewModel
import com.prepbuddy.app.ui.PrepBuddyShell
import com.prepbuddy.app.ui.PrepBuddyTheme

class MainActivity : ComponentActivity() {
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

    private val themes by viewModels<ThemeViewModel> {
        viewModelFactory {
            initializer { ThemeViewModel((application as PrepBuddyApplication).container.themes) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val choice by themes.choice.collectAsStateWithLifecycle()
            val failed by themes.failed.collectAsStateWithLifecycle()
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
                PrepBuddyShell(studyModel, tasks, choice, failed, themes::select)
            }
        }
    }
}
