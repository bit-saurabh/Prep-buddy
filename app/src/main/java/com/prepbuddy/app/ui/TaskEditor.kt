package com.prepbuddy.app.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.prepbuddy.app.domain.*
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

@Composable
private fun DateButton(label: String, value: LocalDate?, today: LocalDate, change: (LocalDate?) -> Unit) {
    val context = LocalContext.current
    FlowRow {
        OutlinedButton(onClick = {
            val date = value ?: today
            DatePickerDialog(context, { _, year, month, day ->
                change(LocalDate.of(year, month + 1, day))
            }, date.year, date.monthValue - 1, date.dayOfMonth).show()
        }) { Text("$label · ${value ?: "None"}") }
        if (label != "Start date" && value != null) TextButton(onClick = { change(null) }) { Text("Clear") }
    }
}

@Composable
internal fun TaskEditor(
    old: Task?, today: LocalDate, topics: Map<Long, String>, ticks: Set<LocalDate>,
    close: () -> Unit, save: (Task, Boolean) -> Unit,
) {
    val context = LocalContext.current
    val previous = old?.recurrence
    var title by rememberSaveable { mutableStateOf(old?.title.orEmpty()) }
    var notes by rememberSaveable { mutableStateOf(old?.notes.orEmpty()) }
    var priority by rememberSaveable { mutableStateOf(old?.priority ?: Priority.MEDIUM) }
    var node by rememberSaveable { mutableStateOf(old?.nodeId) }
    var picking by rememberSaveable { mutableStateOf(false) }
    var rule by rememberSaveable { mutableStateOf(previous?.rule ?: Repeat.NONE) }
    var due by rememberSaveable { mutableStateOf(if (old == null) today else old.due) }
    var time by rememberSaveable { mutableStateOf(old?.time) }
    var start by rememberSaveable { mutableStateOf(previous?.start ?: today) }
    var end by rememberSaveable { mutableStateOf(previous?.end) }
    var period by rememberSaveable { mutableStateOf(previous?.period?.toString() ?: "3") }
    var mask by rememberSaveable { mutableIntStateOf(previous?.weekdays?.sumOf { 1 shl it.ordinal } ?: 0) }
    val days = DayOfWeek.values().filter { mask and (1 shl it.ordinal) != 0 }.toSet()
    val issue = when {
        rule == Repeat.WEEKLY && days.isEmpty() -> "Choose at least one weekday."
        rule == Repeat.EVERY_N_DAYS && (period.toIntOrNull() ?: 0) <= 0 -> "Enter a positive number of days."
        rule != Repeat.NONE && end?.isBefore(start) == true -> "End date must be on or after start."
        else -> null
    }

    AlertDialog(
        onDismissRequest = close,
        title = { Text(if (old == null) "New task" else "Edit task") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Title") }, singleLine = true)
                OutlinedTextField(notes, { notes = it }, label = { Text("Notes") }, maxLines = 4)
                Choice("Priority · ${priority.caption}", Priority.entries, { it.caption }) { priority = it }
                Choice("Repeat · ${rule.caption}", Repeat.entries,
                    { if (it == Repeat.EVERY_N_DAYS) "Every N days" else it.caption }) { rule = it }
                if (rule == Repeat.NONE) {
                    DateButton("Due date", due, today) { due = it }
                } else {
                    DateButton("Start date", start, today) { start = it ?: today }
                    if (rule == Repeat.WEEKLY) FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        DayOfWeek.values().forEach { day ->
                            FilterChip(day in days, { mask = mask xor (1 shl day.ordinal) },
                                label = { Text(day.caption.take(3)) })
                        }
                    }
                    if (rule == Repeat.EVERY_N_DAYS) OutlinedTextField(
                        period, { period = it }, label = { Text("Every how many days?") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                    DateButton("End date", end, today) { end = it }
                }
                issue?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                FlowRow {
                    OutlinedButton(onClick = {
                        TimePickerDialog(context, { _, h, m -> time = LocalTime.of(h, m) },
                            time?.hour ?: 9, time?.minute ?: 0, true).show()
                    }) { Text("Due time · ${time ?: "None"}") }
                    if (time != null) TextButton(onClick = { time = null }) { Text("Clear time") }
                }
                OutlinedButton(onClick = { picking = true }) {
                    Text("Topic · ${topics[node] ?: if (node == null) "None" else "Unavailable"}")
                }
                if (previous != null) {
                    Text("Recent occurrences", style = MaterialTheme.typography.titleSmall)
                    val dates = remember(previous, today) { previous.recentBefore(today, 10) }
                    if (dates.isEmpty()) Text("No past dates")
                    dates.forEach { Text("$it · " + if (it in ticks) "Done" else "Missed") }
                }
                if (old != null) TextButton(onClick = { save(old, true) }) {
                    Text("Delete task", color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(enabled = title.isNotBlank() && issue == null, onClick = {
                val repeat = if (rule == Repeat.NONE) null else Recurrence(
                    rule, start, end, if (rule == Repeat.WEEKLY) days else emptySet(),
                    if (rule == Repeat.EVERY_N_DAYS) period.toInt() else 1,
                )
                save(Task(title.trim(), old?.id ?: 0, notes, priority, due.takeIf { repeat == null },
                    time, node, old?.checklistId, repeat, old?.completedAt.takeIf { repeat == null }), false)
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = close) { Text("Cancel") } },
    )
    if (picking) {
        var query by rememberSaveable { mutableStateOf("") }
        AlertDialog(onDismissRequest = { picking = false }, title = { Text("Link a topic") }, text = {
            Column {
                OutlinedTextField(query, { query = it }, label = { Text("Search topics") }, singleLine = true)
                LazyColumn(Modifier.weight(1f, fill = false)) {
                    items(topics.filterValues { it.contains(query, ignoreCase = true) }.keys.toList()) { id ->
                        TextButton(onClick = { node = id; picking = false }) { Text(topics.getValue(id)) }
                    }
                }
            }
        }, confirmButton = { TextButton(onClick = { node = null; picking = false }) { Text("No link") } },
            dismissButton = { TextButton(onClick = { picking = false }) { Text("Cancel") } })
    }
}
