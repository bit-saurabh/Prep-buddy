package com.prepbuddy.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prepbuddy.app.BuildConfig
import com.prepbuddy.app.domain.diagnosticReport
import com.prepbuddy.app.platform.copyDiagnostics
import java.time.Instant
import kotlinx.coroutines.launch

@Composable
internal fun DiagnosticsScreen(model: SettingsViewModel, back: () -> Unit) {
    val status by model.status.collectAsStateWithLifecycle()
    val events by model.events.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snack = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    LifecycleResumeEffect(model) {
        model.refreshStatus()
        onPauseOrDispose { }
    }
    Scaffold(snackbarHost = { SnackbarHost(snack) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = Space.page)) {
            ScreenBar("Diagnostics", back) {
                Button(enabled = events != null, onClick = {
                    val report = diagnosticReport(BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE,
                        status, events.orEmpty())
                    val copied = copyDiagnostics(context, report)
                    scope.launch {
                        snack.currentSnackbarData?.dismiss()
                        snack.showSnackbar(if (copied) "Diagnostics copied" else "Couldn’t copy diagnostics")
                    }
                }) { Text("Copy") }
            }
            LazyColumn(Modifier.testTag("diagnostic-list"), contentPadding = PaddingValues(vertical = Space.page),
                verticalArrangement = Arrangement.spacedBy(Space.page)) {
                items(status.rows) { (label, value) ->
                    Column {
                        Text(label, style = MaterialTheme.typography.titleMedium)
                        Text(value, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                item {
                    HorizontalDivider()
                    Text("Recent events", Modifier.padding(top = Space.page), style = MaterialTheme.typography.titleLarge)
                    Text("Newest first · UTC", style = MaterialTheme.typography.bodySmall)
                }
                when {
                    events == null -> item { Text("Loading…") }
                    events.isNullOrEmpty() -> item { Text("No events yet") }
                    else -> items(events.orEmpty(), key = { it.id }) { event ->
                        Column {
                            Text("#${event.id} · ${event.type}", style = MaterialTheme.typography.titleMedium)
                            Text(Instant.ofEpochMilli(event.occurredAt).toString())
                            event.kind?.let { Text(it) }
                            event.dueAt?.let { Text("Due ${Instant.ofEpochMilli(it)}") }
                            event.reason?.let { Text(it) }
                        }
                    }
                }
            }
        }
    }
}
