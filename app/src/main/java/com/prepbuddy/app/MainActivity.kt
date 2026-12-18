package com.prepbuddy.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.prepbuddy.app.ui.PrepBuddyShell
import com.prepbuddy.app.ui.PrepBuddyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val lightBar = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = lightBar, navigationBarStyle = lightBar)
        setContent {
            PrepBuddyTheme { PrepBuddyShell() }
        }
    }
}
