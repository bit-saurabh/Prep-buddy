package com.prepbuddy.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prepbuddy.app.data.*
import java.io.InputStream
import java.io.OutputStream
import java.time.*
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

internal class BackupViewModel(private val repository: BackupRepository) : ViewModel() {
    val copies = MutableStateFlow<List<SafetyCopy>>(emptyList())
    val busy = MutableStateFlow(false)
    val preview = MutableStateFlow<ImportPreview?>(null)
    val message = MutableStateFlow<String?>(null)
    private var exporting: SafetyCopy? = null
    private var requested = false

    init { viewModelScope.launch { copies.value = repository.copies() } }

    private fun runOperation(failure: String, block: suspend () -> Unit) {
        if (!busy.compareAndSet(false, true)) return
        message.value = null
        viewModelScope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (_: NewerBackup) {
                message.value = "This file needs a newer version of Prep Buddy."
            } catch (_: Exception) {
                message.value = failure
            } finally {
                copies.value = repository.copies()
                busy.value = false
            }
        }
    }

    fun requestExport(copy: SafetyCopy?) {
        exporting = copy
        requested = true
    }

    fun export(open: () -> OutputStream) {
        if (!requested) {
            message.value = "Please select the backup to export again."
            return
        }
        requested = false
        val copy = exporting
        runOperation("Couldn’t write the backup. Check the destination and try again.") {
            repository.export(copy, open)
            message.value = "Backup exported."
        }
    }

    fun inspect(copy: SafetyCopy? = null, open: () -> InputStream = { error("No file") }) =
        runOperation("Can’t read this backup. Check the file and format. No data changed.") {
            preview.value = repository.preview(copy, open)
        }

    fun confirm(after: () -> Unit) {
        val selected = preview.value ?: return
        preview.value = null
        runOperation("Couldn’t verify the safety copy or replace the data. Check storage and try again.") {
            val refreshed = repository.confirm(selected)
            after()
            message.value = if (refreshed) "Data restored. Your previous data is in Safety copies."
                else "Data restored. Reopen Prep Buddy to refresh alarms."
        }
    }
}

private fun stamp(time: Long) = Instant.ofEpochMilli(time).atZone(ZoneId.systemDefault())
    .format(DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm:ss"))

@Composable
internal fun BackupScreen(model: BackupViewModel, after: () -> Unit, back: () -> Unit) {
    val resolver = LocalContext.current.contentResolver
    val busy by model.busy.collectAsStateWithLifecycle()
    val copies by model.copies.collectAsStateWithLifecycle()
    val message by model.message.collectAsStateWithLifecycle()
    val pending by model.preview.collectAsStateWithLifecycle()
    val create = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) model.export { requireNotNull(resolver.openOutputStream(uri, "wt")) }
    }
    val open = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) model.inspect { requireNotNull(resolver.openInputStream(uri)) }
    }
    fun export(copy: SafetyCopy?) {
        model.requestExport(copy)
        create.launch(if (copy == null) "Prep-Buddy.json" else "Prep-Buddy-${copy.time}.json")
    }
    Column(Modifier.fillMaxSize().padding(horizontal = Space.page)) {
        ScreenBar("Backup", if (busy) null else back)
        Column(Modifier.verticalScroll(rememberScrollState()).padding(bottom = Space.bottom),
            verticalArrangement = Arrangement.spacedBy(Space.medium)) {
            Text("The JSON file contains all your study data and settings in plain text. Store it somewhere safe.")
            Text("Diagnostics are excluded. A custom ringtone may need to be selected again on another phone.")
            Button(onClick = { export(null) }, enabled = !busy) { Text("Export backup") }
            OutlinedButton(onClick = { open.launch(arrayOf("*/*")) }, enabled = !busy) { Text("Import backup") }
            if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            message?.let { Text(it) }
            HorizontalDivider()
            Text("Safety copies", style = MaterialTheme.typography.titleLarge)
            Text("Before replacing your data, Prep Buddy saves and checks a private copy. The last three stay on this phone.")
            if (copies.isEmpty()) Text("No safety copies yet.")
            copies.forEach { copy ->
                OutlinedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(Space.medium)) {
                        Text(stamp(copy.time), style = MaterialTheme.typography.titleMedium)
                        FlowRow {
                            TextButton(enabled = !busy, onClick = { model.inspect(copy) }) { Text("Restore") }
                            TextButton(enabled = !busy, onClick = { export(copy) }) { Text("Export this copy") }
                        }
                    }
                }
            }
        }
    }
    pending?.let { selection ->
        val image = selection.image
        val close = { model.preview.value = null }
        AlertDialog(onDismissRequest = close, title = { Text("Replace all your data?") }, text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(Space.small)) {
                Text("${stamp(image.exportedAt)} · Prep Buddy ${image.appVersion}")
                Text("This replaces study data, alarms, timers and settings after a verified safety copy.")
                for ((name, count) in image.counts) {
                    Text(name.replace('_', ' ').replaceFirstChar { it.uppercase() } + " · $count")
                }
            }
        }, confirmButton = {
            Button(onClick = { model.confirm(after) }) { Text(if (selection.safety) "Restore" else "Import") }
        }, dismissButton = { TextButton(onClick = close) { Text("Cancel") } })
    }
}
