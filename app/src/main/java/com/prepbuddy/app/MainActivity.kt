package com.prepbuddy.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val lightBar = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = lightBar, navigationBarStyle = lightBar)
        setContent {
            PrepBuddyTheme { PrepBuddyShell(studyModel, tasks) }
        }
    }
}
