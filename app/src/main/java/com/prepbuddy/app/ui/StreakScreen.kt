package com.prepbuddy.app.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prepbuddy.app.domain.*
import java.time.LocalDate

@Composable
internal fun TargetSettings(model: SettingsViewModel) {
    val days by model.overview.collectAsStateWithLifecycle()
    val t = days?.targets ?: return
    var edit by remember { mutableStateOf(false) }
    GoalControls(model, home = false)
    Text("Streak", style = MaterialTheme.typography.titleMedium)
    OutlinedButton(onClick = { edit = true }) { Text("Streak threshold · ${t.threshold} min") }
    TimerSwitch("Allow one rest day per week", t.rests == 1) { model.targets(t.copy(rests = if (it) 1 else 0)) }
    if (edit) MinutesDialog("Streak threshold", t.threshold, { edit = false }) {
        model.targets(t.copy(threshold = it))
        edit = false
    }
}

@Composable
internal fun StreakCard(count: Int, open: () -> Unit) {
    OutlinedCard(onClick = open, modifier = Modifier.fillMaxWidth()) {
        Text("Current streak · $count " + if (count == 1) "day" else "days",
            Modifier.padding(Space.page), style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
internal fun StreakScreen(model: SettingsViewModel, back: () -> Unit) {
    val data by model.overview.collectAsStateWithLifecycle()
    val error by model.restError.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().padding(horizontal = Space.page)) {
        ScreenBar("Streak", back)
        val d = data ?: return@Column
        var selected by remember { mutableStateOf<LocalDate?>(null) }
        val colors = MaterialTheme.colorScheme
        val monday = d.today.monday()
        Text("Current · ${d.streak.current} days    Longest · ${d.streak.longest} days",
            style = MaterialTheme.typography.titleMedium)
        Text("Darker fill means more study. A circle marks rest. Tap a date for details.",
            style = MaterialTheme.typography.bodySmall)
        Row { "MTWTFSS".forEach { Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { Text("$it") } } }
        LazyColumn {
            items(27) { week ->
                val start = monday.minusWeeks(week.toLong())
                Text("Week of ${start.friendly(d.today)}", style = MaterialTheme.typography.labelMedium)
                Row {
                    repeat(7) { i ->
                        val day = start.plusDays(i.toLong())
                        val min = d.minutes[day] ?: 0
                        val rest = day in d.rests
                        val intensity = if (min == 0L) 0f else 0.18f + 0.72f * (min / 120f).coerceAtMost(1f)
                        Box(Modifier.weight(1f).heightIn(min = Space.touch)
                            .clickable { model.restError.value = null; selected = day }
                            .clearAndSetSemantics {
                                contentDescription = "$day, $min minutes" + if (rest) ", rest day" else ""
                                onClick { model.restError.value = null; selected = day; true }
                            }, contentAlignment = Alignment.Center) {
                            Canvas(Modifier.matchParentSize().padding(3.dp)) {
                                drawRect(colors.surfaceVariant)
                                drawRect(colors.primary.copy(alpha = intensity))
                                if (rest) drawCircle(if (intensity > .55f) colors.onPrimary else colors.onSurface,
                                    size.minDimension * .45f, style = Stroke(2.dp.toPx()))
                            }
                            Text("${day.dayOfMonth}", color = if (intensity > .55f) colors.onPrimary else colors.onSurface,
                                style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
        selected?.let { day ->
            val rows = d.summary.days.find { it.date == day }?.entries.orEmpty()
            val rest = day in d.rests
            AlertDialog(onDismissRequest = { selected = null }, title = { Text(day.friendly(d.today)) },
                text = {
                    LazyColumn(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Space.small)) {
                        item { Text("${d.minutes[day] ?: 0} min · " + if (rest) "Rest day" else "Study day") }
                        if (day.monday() == monday) item {
                            OutlinedButton(onClick = { model.rest(day) }) {
                                Text(if (rest) "Unmark rest day" else "Mark rest day")
                            }
                        }
                        error?.let { message -> item { Text(message, color = colors.error) } }
                        if (rows.isEmpty()) item { Text("No sessions yet") }
                        items(rows.size, key = { rows[it].group.id }) { index ->
                            val row = rows[index]
                            Text(row.group.assignment(d.summary.paths))
                            Text(sessionRange(row.startAt, row.endAt, d.window.zone) + " · " + focusDuration(row.activeMs))
                        }
                    }
                }, confirmButton = { TextButton(onClick = { selected = null }) { Text("Close") } })
        }
    }
}
