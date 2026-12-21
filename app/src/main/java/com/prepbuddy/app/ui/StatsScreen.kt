package com.prepbuddy.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prepbuddy.app.domain.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private fun LocalDate.label(pattern: String) = format(DateTimeFormatter.ofPattern(pattern, Locale.ENGLISH))
private fun StatsRange.label() = when (size) {
    PeriodSize.Day -> first.label("EEE d MMM yyyy")
    PeriodSize.Week -> first.label(if (first.year == last.year) "EEE d MMM" else "EEE d MMM yyyy") +
        " – " + last.label("EEE d MMM yyyy")
    PeriodSize.Month -> first.label("MMMM yyyy")
}

private fun minuteLabel(ms: Long) = buildString {
    append("${ms / MINUTE_MS} min")
    if (ms % MINUTE_MS >= 1000L) append(" ${ms / 1000 % 60} s")
    else if (ms in 1..999) append(" (<1 s)")
}

@Composable
internal fun StatsScreen(model: SessionViewModel, back: () -> Unit) {
    val stats by model.stats.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().padding(horizontal = Space.page)) {
        ScreenBar("Stats", back)
        val data = stats
        if (data == null) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
            return@Column
        }
        PaneSwitch(PeriodSize.entries.map { it.name }, data.range.size.ordinal) { model.period(PeriodSize.entries[it]) }
        key(data.range) {
            val subjects = remember(data.summary) { data.summary.bySubject.entries.sortedByDescending { it.value } }
            var selectedSubject by remember(subjects) { mutableIntStateOf(0) }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(Space.medium),
                contentPadding = PaddingValues(bottom = Space.bottom)) {
                item {
                    Text(data.range.label(), Modifier.fillMaxWidth().padding(top = Space.medium),
                        style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
                    FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        TextButton(onClick = { model.shift(-1) }) { Text("Previous") }
                        TextButton(onClick = model::today) { Text("Today") }
                        TextButton(onClick = { model.shift(1) }) { Text("Next") }
                    }
                    Text("${minuteLabel(data.summary.totalMs)} total · ${minuteLabel(data.dailyAverageMs)} daily average",
                        style = MaterialTheme.typography.titleMedium)
                }
                val dates = data.dates.map { it.label(if (data.range.size == PeriodSize.Month) "d MMM" else "EEE d") }
                val hours = data.range.size == PeriodSize.Day
                item {
                    Bars(if (hours) "Study time by hour" else "Study time by day",
                        if (hours) List(24) { it.toString().padStart(2, '0') + ":00" } else dates,
                        data.time, ::minuteLabel)
                }
                subjectsChart(data.summary, subjects, selectedSubject) { selectedSubject = it }
                item { Bars("Tasks completed", dates, data.tasks) }
                item { Bars("Topics completed", dates, data.topics) }
                item { Bars("Revisions done", dates, data.revisions) }
            }
        }
    }
}

@Composable
private fun Chart(title: String, empty: Boolean, content: @Composable () -> Unit) {
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(Space.medium), verticalArrangement = Arrangement.spacedBy(Space.small)) {
            Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
            if (empty) Text("Nothing recorded for this period yet.") else content()
        }
    }
}

@Composable
private fun Bars(title: String, labels: List<String>, values: List<Long>, format: (Long) -> String = { it.toString() }) {
    val max = values.max()
    Chart(title, max == 0L) {
        var selected by remember(values) { mutableIntStateOf(values.indexOf(max)) }
        fun detail(i: Int) = "${labels[i]} · ${format(values[i])}"
        Text(detail(selected), Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        val colors = MaterialTheme.colorScheme
        LazyRow(Modifier.fillMaxWidth()) {
            items(values.size) { index ->
                val active = selected == index
                Column(Modifier.widthIn(min = Space.touch).clickable { selected = index }
                    .semantics { contentDescription = detail(index); this.selected = active }
                    .padding(horizontal = Space.tiny), horizontalAlignment = Alignment.CenterHorizontally) {
                    Canvas(Modifier.size(32.dp, 96.dp)) {
                        val height = size.height * values[index] / max.toFloat()
                        drawRoundRect(colors.surfaceVariant, cornerRadius = CornerRadius(6.dp.toPx()))
                        if (height > 0f) drawRoundRect(if (active) colors.primary else colors.secondary,
                            Offset(0f, size.height - height), Size(size.width, height), CornerRadius(6.dp.toPx()))
                    }
                    Text(labels[index], style = MaterialTheme.typography.labelMedium)
                }
            }
        }
        if (values.size > 1) Text("Scroll across and tap a bar for details.", style = MaterialTheme.typography.bodySmall)
    }
}

private fun LazyListScope.subjectsChart(
    summary: SessionSummary, values: List<Map.Entry<Long?, Long>>, selected: Int, select: (Int) -> Unit,
) {
    item {
        Text("Time by subject", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
        if (values.isEmpty()) Text("Nothing recorded for this period yet.")
    }
    items(values.size) { index ->
        val colors = MaterialTheme.colorScheme
        val (id, value) = values[index]
        val name = summary.paths[id] ?: "Unassigned"
        val detail = "$name · ${minuteLabel(value)}"
        Column(Modifier.fillMaxWidth().heightIn(min = Space.touch).clickable { select(index) }
            .semantics { contentDescription = detail; this.selected = selected == index }) {
            Text(if (index == selected) detail else name)
            Canvas(Modifier.fillMaxWidth().height(Space.medium)) {
                drawRoundRect(colors.surfaceVariant, cornerRadius = CornerRadius(size.height / 2))
                drawRoundRect(if (selected == index) colors.primary else colors.secondary,
                    size = Size(size.width * value / values.first().value.toFloat(), size.height),
                    cornerRadius = CornerRadius(size.height / 2))
            }
        }
    }
}
