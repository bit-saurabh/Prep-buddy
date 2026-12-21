package com.prepbuddy.app.ui

import android.app.TimePickerDialog
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prepbuddy.app.domain.*
import java.time.LocalTime

import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.ZoneId

@Composable
internal fun AlarmsPane(model: SettingsViewModel, tree: StudyTree?, smart: () -> Unit) {
    val stored by model.reminders.collectAsStateWithLifecycle()
    val busy by model.saving.collectAsStateWithLifecycle()
    val failed by model.failed.collectAsStateWithLifecycle()
    val explain = LocalExplainNotifications.current
    val snack = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var editing by rememberSaveable { mutableStateOf<Long?>(null) }
    var now by remember { mutableLongStateOf(model.now()) }
    LaunchedEffect(model) {
        while (true) {
            now = model.now()
            delay(MINUTE_MS - now % MINUTE_MS)
        }
    }
    val alarms = stored?.studyAlarms() ?: return
    FloatingActionList("alarms", snack, Space.medium, actions = {
        ExtendedFloatingActionButton(onClick = { if (!busy) editing = 0L }) { Text("+ Alarm") }
    }) {
        if (failed) item { Text("Couldn’t update alarms. Try again.", color = MaterialTheme.colorScheme.error) }
        if (alarms.isEmpty()) item {
            EmptyAction("Pick a time to start studying.", "Create your first alarm") { editing = 0L }
        }
        items(alarms, key = { it.id }) { row ->
            OutlinedCard(onClick = { editing = row.id }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(Space.medium)) {
                    Text(LocalTime.ofSecondOfDay(row.minute * 60L).display(), style = MaterialTheme.typography.headlineMedium)
                    TimerSwitch(row.displayName, row.enabled) {
                        if (!busy) {
                            if (it) explain()
                            model.update(row.copy(enabled = it))
                        }
                    }
                    Text(row.weekdays.daysLabel(), style = MaterialTheme.typography.titleSmall)
                    Text(row.nextLabel(now, ZoneId.systemDefault()), color = MaterialTheme.colorScheme.primary)
                    TextButton(onClick = { editing = row.id }, enabled = !busy) { Text("Edit") }
                }
            }
        }
        item { TextButton(onClick = smart) { Text("Smart reminders") } }
    }
    val row = if (editing == 0L) Reminder(Kind.STUDY, enabled = true)
        else alarms.find { it.id == editing }
    if (row != null) ReminderEditor(row, tree, { editing = null }) { next, delete ->
        if (!delete && next.enabled && (!row.enabled || row.id == 0L)) explain()
        model.update(next, delete) {
            if (delete) scope.launch {
                snack.currentSnackbarData?.dismiss()
                val result = snack.showSnackbar("Alarm deleted", "Undo", duration = SnackbarDuration.Long)
                if (result == SnackbarResult.ActionPerformed) model.update(row)
            }
        }
        editing = null
    }
}

@Composable
internal fun RemindersScreen(model: SettingsViewModel, tree: StudyTree?, back: () -> Unit) {
    val stored by model.reminders.collectAsStateWithLifecycle()
    val busy by model.saving.collectAsStateWithLifecycle()
    val failed by model.failed.collectAsStateWithLifecycle()
    val explain = LocalExplainNotifications.current
    var editing by rememberSaveable { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize().padding(horizontal = Space.page)) {
        ScreenBar("Reminders", back)
        if (failed) Text("Couldn’t update reminders. Please try again.", color = MaterialTheme.colorScheme.error)
        val rows = stored ?: return@Column
        val items = listOf(Kind.REVISION, Kind.NUDGE, Kind.STREAK).map { k -> rows.find { it.kind == k } ?: Reminder(k) }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(Space.medium),
            contentPadding = PaddingValues(bottom = Space.bottom)) {
            items(items) { r ->
                OutlinedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(Space.medium)) {
                        TimerSwitch(r.label.ifBlank { r.kind.title }, r.enabled) {
                            if (!busy) {
                                if (it) explain()
                                model.update(r.copy(enabled = it))
                            }
                        }
                        Text(LocalTime.ofSecondOfDay(r.minute * 60L).display() + " · " + r.weekdays.daysLabel())
                        TextButton(onClick = { editing = r.kind.name + r.id }, enabled = !busy) { Text("Edit") }
                    }
                }
            }
        }
        val row = items.find { it.kind.name + it.id == editing }
        if (row != null) ReminderEditor(row, tree, { editing = null }) { next, delete ->
            if (next.enabled && !delete && !row.enabled) explain()
            model.update(next, delete)
            editing = null
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Suppress("DEPRECATION")
@Composable
private fun ReminderEditor(r: Reminder, tree: StudyTree?, close: () -> Unit, save: (Reminder, Boolean) -> Unit) {
    val context = pickerContext()
    val study = r.kind == Kind.STUDY
    var label by rememberSaveable { mutableStateOf(r.label) }
    var minute by rememberSaveable { mutableIntStateOf(r.minute) }
    var mask by rememberSaveable { mutableIntStateOf(r.weekdays) }
    var node by rememberSaveable { mutableStateOf(r.node) }
    var enabled by rememberSaveable { mutableStateOf(r.enabled) }
    var sound by rememberSaveable { mutableStateOf(r.sound) }
    var uri by rememberSaveable { mutableStateOf(r.uri) }
    var vibration by rememberSaveable { mutableStateOf(r.vibrate) }
    var picking by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        result.data?.getParcelableExtra<Uri>(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)?.let {
            uri = it.toString()
            sound = "PICKED"
            error = false
        }
    }
    ModalBottomSheet(onDismissRequest = close, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.fillMaxWidth().imePadding().verticalScroll(rememberScrollState()).padding(Space.page),
            verticalArrangement = Arrangement.spacedBy(Space.small)) {
            Text(r.kind.title, style = MaterialTheme.typography.titleLarge)
            TimerSwitch("Enabled", enabled) { enabled = it }
            if (study) OutlinedTextField(label, { label = it }, label = { Text("Label") }, singleLine = true)
            OutlinedButton(onClick = {
                TimePickerDialog(context, { _, h, m -> minute = h * 60 + m },
                    minute / 60, minute % 60, DateFormat.is24HourFormat(context)).show()
            }) { Text("Time · " + LocalTime.ofSecondOfDay(minute * 60L).display()) }
            if (study) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.tiny)) {
                    listOf(127, 31, 0).forEach { choice ->
                        FilterChip(mask == choice, { mask = choice }, label = { Text(choice.daysLabel()) })
                    }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.tiny)) {
                    weekdayNames.forEachIndexed { i, name ->
                        val bit = 1 shl i
                        FilterChip(mask and bit != 0, { mask = mask xor bit }, label = { Text(name) })
                    }
                }
                if (mask == 0) Text("Rings once at the next selected time, then switches off.")
                OutlinedButton(onClick = { picking = true }) {
                    Text(tree?.topicNames()?.get(node) ?: "Choose subject (optional)")
                }
            }
            Text("Sound", style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.small)) {
                FilterChip(sound == "DEFAULT", { sound = "DEFAULT"; uri = null }, label = { Text("System default") })
                FilterChip(sound == "SILENT", { sound = "SILENT"; uri = null }, label = { Text("Silent") })
                FilterChip(sound == "PICKED", {
                    try {
                        picker.launch(Intent(RingtoneManager.ACTION_RINGTONE_PICKER)
                            .putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALL)
                            .putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, false)
                            .putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false))
                    } catch (_: RuntimeException) { error = true }
                }, label = { Text(if (sound == "PICKED") "Ringtone selected" else "Pick ringtone") })
            }
            if (error) Text("Ringtone picker unavailable. Choose default or silent.")
            TimerSwitch("Vibration", vibration) { vibration = it }
            Button(modifier = Modifier.fillMaxWidth(), onClick = {
                val changed = r.sound != sound || r.uri != uri || r.vibrate != vibration
                save(r.copy(enabled = enabled, label = label.trim(), minute = minute, node = node,
                    weekdays = mask, sound = sound, uri = uri, vibrate = vibration,
                    version = if (changed) r.version + 1 else r.version), false)
            }) { Text("Save") }
            FlowRow {
                TextButton(onClick = close) { Text("Cancel") }
                if (study && r.id != 0L) TextButton(onClick = { save(r, true) }) { Text("Delete alarm") }
            }
        }
    }
    if (picking) TopicPicker(tree?.subjects.orEmpty(), node, { picking = false }, recent = emptyMap()) {
        node = it
        picking = false
    }
}
