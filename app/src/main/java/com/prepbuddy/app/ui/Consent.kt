package com.prepbuddy.app.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prepbuddy.app.platform.ReminderScheduler
import com.prepbuddy.app.platform.systemStatus
import kotlinx.coroutines.launch

internal val LocalExplainNotifications = staticCompositionLocalOf<() -> Unit> { {} }

@Composable
internal fun NotificationConsent(scheduler: ReminderScheduler, content: @Composable () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val asked by scheduler.explained.collectAsStateWithLifecycle(initialValue = null)
    var explain by rememberSaveable { mutableStateOf(false) }
    fun result(granted: Boolean) {
        scope.launch {
            scheduler.rememberConsent()
            if (!granted) scheduler.alerts.log("PERMISSION_DENIED")
            scheduler.rescheduleAll("ACCESS")
        }
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission(), ::result)
    CompositionLocalProvider(LocalExplainNotifications provides {
        if (Build.VERSION.SDK_INT >= 33 && asked != true && systemStatus(context).notifications != true) explain = true
    }, content = content)
    if (explain) {
        val decline = { explain = false; result(false) }
        AlertDialog(onDismissRequest = decline, title = { Text("Allow study alerts?") },
            text = { Text("Notifications show timer controls, phase endings and reminders when the app is closed. You can keep studying without them.") },
            confirmButton = { Button(onClick = {
                explain = false
                if (Build.VERSION.SDK_INT >= 33) launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }) { Text("Continue") } },
            dismissButton = { TextButton(onClick = decline) { Text("Not now") } })
    }
}
