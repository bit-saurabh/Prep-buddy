package com.prepbuddy.app.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.prepbuddy.app.R

internal enum class Tab(val route: String, @get:StringRes val label: Int, @get:DrawableRes val icon: Int) {
    Home("home", R.string.home, R.drawable.ic_home),
    Subjects("subjects", R.string.subjects, R.drawable.ic_subjects),
    Tasks("tasks", R.string.tasks, R.drawable.ic_tasks),
    Revise("revise", R.string.revise, R.drawable.ic_revise),
    Timer("timer", R.string.timer, R.drawable.ic_timer),
}
