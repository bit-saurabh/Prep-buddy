package com.prepbuddy.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prepbuddy.app.platform.Link
import com.prepbuddy.app.platform.openSettings
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
internal fun ReliabilityScreen(model: SettingsViewModel, back: () -> Unit) {
    val status by model.status.collectAsStateWithLifecycle()
    val events by model.events.collectAsStateWithLifecycle()
    val fallback by model.degraded.collectAsStateWithLifecycle()
    val result by model.testResult.collectAsStateWithLifecycle()
    val test = LocalTestRequest.current
    val context = LocalContext.current
    val last = events?.firstOrNull { it.type == "ALARM_FIRED" }
    val lastText = last?.let {
        Instant.ofEpochMilli(it.occurredAt).atZone(ZoneId.systemDefault())
            .format(DateTimeFormatter.ofPattern("d MMM, HH:mm:ss")) + " · " + it.kind
    } ?: "None in recent events"
    var unavailable by remember { mutableStateOf(false) }
    LifecycleResumeEffect(model) {
        model.refreshStatus()
        onPauseOrDispose { }
    }
    Column(Modifier.fillMaxSize().padding(horizontal = Space.page)) {
        ScreenBar("Make reminders reliable", back)
        Column(Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Space.medium)) {
            if (fallback) Text("Some alarms may be late or unavailable. Check access and Diagnostics.",
                color = MaterialTheme.colorScheme.error)
            if (unavailable) Text("Open your phone settings and look for Prep Buddy under Apps.")
            val links = listOf(Link.NOTIFICATIONS, Link.NOTIFICATIONS, Link.EXACT, Link.POWER, Link.DETAILS)
            val rows = status.rows.take(4) + ("Last alarm fired" to lastText)
            rows.forEachIndexed { i, (title, value) ->
                Column {
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    Text(value)
                    val link = links[i]
                    OutlinedButton(onClick = { unavailable = !openSettings(context, link) }) {
                        Text(when (link) {
                            Link.NOTIFICATIONS -> "Notification settings"
                            Link.POWER -> "Battery optimization list"
                            Link.EXACT -> if (android.os.Build.VERSION.SDK_INT in 31..32) "Alarms & reminders" else "App details"
                            Link.DETAILS -> "App details"
                        })
                    }
                }
            }
            Column {
                Text("Show on lock screen", style = MaterialTheme.typography.titleMedium)
                Text("OriginOS may have a separate lock-screen setting that Prep Buddy can’t read.")
                OutlinedButton(onClick = { unavailable = !openSettings(context, Link.NOTIFICATIONS) }) {
                    Text("Open notification settings")
                }
            }
            Button(onClick = { test(false) }) { Text("Send a test notification now") }
            Button(onClick = { test(true) }) { Text("Test alarm in 1 minute") }
            result?.let { Text(it) }
            Text("vivo / OriginOS checklist", style = MaterialTheme.typography.titleMedium)
            Text("Menu names vary. Prep Buddy cannot read these switches.")
            Text("1. Find Prep Buddy in app management and allow auto-start.")
            Text("2. In battery settings, allow background activity or high background power use for Prep Buddy.")
            Text("3. Open Recents and lock the Prep Buddy card if that option is available.")
            Spacer(Modifier.height(Space.bottom))
        }
    }
}
