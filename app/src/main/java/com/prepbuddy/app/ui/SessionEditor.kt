package com.prepbuddy.app.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.text.format.DateFormat
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import com.prepbuddy.app.domain.*
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

private val dateFormat = DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.ENGLISH)

@Composable
private fun SessionTimeButton(label: String, time: LocalTime, change: (LocalTime) -> Unit) {
    val context = pickerContext()
    OutlinedButton(onClick = {
        TimePickerDialog(context, { _, hour, minute -> change(LocalTime.of(hour, minute)) },
            time.hour, time.minute, DateFormat.is24HourFormat(context)).show()
    }) { Text("$label · ${time.display()}") }
}

@Composable
internal fun SessionEditor(
    form: SessionForm, tree: StudyTree?, busy: Boolean, close: () -> Unit, save: (SessionDraft) -> Unit,
) {
    val original = form.group
    val locked = original != null && original.intervals.size > 1
    val context = pickerContext()
    val now = Instant.ofEpochMilli(form.now).atZone(form.zone).truncatedTo(ChronoUnit.MINUTES)
    val from = original?.let { Instant.ofEpochMilli(it.startAt).atZone(form.zone) } ?: now.minusMinutes(30)
    val until = original?.let { Instant.ofEpochMilli(it.endAt).atZone(form.zone) } ?: now
    var date by rememberSaveable { mutableStateOf(from.toLocalDate()) }
    var start by rememberSaveable { mutableStateOf(from.toLocalTime()) }
    var end by rememberSaveable { mutableStateOf(until.toLocalTime()) }
    var pickedDate by rememberSaveable { mutableStateOf(false) }
    var node by rememberSaveable { mutableStateOf(original?.first?.nodeId) }
    var note by rememberSaveable { mutableStateOf(original?.first?.note.orEmpty()) }
    var picking by rememberSaveable { mutableStateOf(false) }
    val names = remember(tree) { tree?.topicNames().orEmpty() }
    val times = SessionTimes(date, start, end)
    val unchanged = original != null && date == from.toLocalDate() &&
        start == from.toLocalTime() && end == until.toLocalTime()
    val draft = if (original != null && (locked || unchanged)) {
        SessionDraft(original.startAt, original.endAt, node, note.trim().ifEmpty { null })
    } else times.draft(form.zone, node, note, original)

    AlertDialog(
        onDismissRequest = close,
        title = { Text(if (original == null) "Add session" else "Edit session") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(Space.small)) {
                if (locked) {
                    Text("This timer has several focus intervals. You can change the topic and note for the whole session.")
                    Text(sessionRange(original.startAt, original.endAt, form.zone, detailed = true))
                } else {
                    OutlinedButton(onClick = {
                        DatePickerDialog(context, { _, year, month, day ->
                            date = LocalDate.of(year, month + 1, day)
                            pickedDate = true
                        }, date.year, date.monthValue - 1, date.dayOfMonth).show()
                    }) { Text("Start date · ${date.format(dateFormat)}") }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.small)) {
                        SessionTimeButton("Start", start) { value ->
                            val anchor = if (!pickedDate && original != null) until.toLocalDate() else null
                            date = times.changeStart(value, anchor).date
                            start = value
                        }
                        SessionTimeButton("End", end) { end = it }
                    }
                    val endDate = if (unchanged) until.toLocalDate() else times.endDate
                    Text("Ends ${endDate.format(dateFormat)}", style = MaterialTheme.typography.bodyMedium)
                    Text("An earlier end time means the next day.", style = MaterialTheme.typography.bodySmall)
                }
                Text("Subject or topic", style = MaterialTheme.typography.labelLarge)
                OutlinedButton(onClick = { picking = true }, enabled = tree != null,
                    modifier = Modifier.fillMaxWidth()) {
                    Text(names[node] ?: if (node == null) "Unassigned" else "Unavailable topic")
                }
                OutlinedTextField(note, { note = it }, label = { Text("Note (optional)") }, maxLines = 4)
                if (draft != null && draft.endAt > draft.startAt) {
                    Text(focusDuration(if (locked) original.activeMs else draft.endAt - draft.startAt) + " active")
                }
                val error = if (draft == null) "That local time doesn’t exist. Choose another time." else form.error
                if (error != null) Text(error, color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = {
            Button(enabled = draft != null && !busy, onClick = { draft?.let(save) }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = close, enabled = !busy) { Text("Cancel") } },
    )
    if (picking) TopicPicker(tree?.subjects.orEmpty(), node, { picking = false }, recent = emptyMap()) {
        node = it
        picking = false
    }
}
