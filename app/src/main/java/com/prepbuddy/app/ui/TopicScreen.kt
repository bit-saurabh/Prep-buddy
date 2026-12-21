package com.prepbuddy.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.prepbuddy.app.R
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlinx.coroutines.launch
import com.prepbuddy.app.domain.TopicVisit
import kotlinx.coroutines.delay
import com.prepbuddy.app.domain.NoteBlock
import com.prepbuddy.app.domain.Revision
import com.prepbuddy.app.domain.StudyEdit
import com.prepbuddy.app.domain.StudyTree
import com.prepbuddy.app.domain.Topic
import kotlinx.coroutines.CancellationException

private fun Topic.findTopic(id: Long): Topic? =
    if (node.id == id) this else children.firstNotNullOfOrNull { it.findTopic(id) }

@Composable
internal fun TopicScreen(
    tree: StudyTree?,
    id: Long,
    today: java.time.LocalDate,
    load: suspend (String?) -> List<NoteBlock>,
    edit: (StudyEdit) -> Unit,
    markReading: (Long) -> Unit,
    schedules: Map<Long, Revision>?,
    enrol: (Long, Boolean) -> Unit,
    study: () -> Unit,
    back: () -> Unit,
) {
    val topic = tree?.subjects?.firstNotNullOfOrNull { it.findTopic(id) }
    var showStatus by rememberSaveable(id) { mutableStateOf(false) }
    var visit by rememberSaveable(id) { mutableStateOf(TopicVisit.WAITING) }
    val scope = rememberCoroutineScope()
    val wait = topic?.let { visit.remainingMillis(it.isLeaf, it.progress.status) }
    if (wait != null) {
        // Cancel even during the exit animation, before Navigation disposes this entry.
        LifecycleResumeEffect(id, wait) {
            val timer = scope.launch {
                delay(wait)
                if (visit == TopicVisit.WAITING) {
                    visit = TopicVisit.AUTO_MARKED
                    markReading(id)
                }
            }
            onPauseOrDispose { timer.cancel() }
        }
    }
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = Space.medium, vertical = Space.small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = back) {
                Icon(painterResource(R.drawable.ic_next), "Back", Modifier.rotate(180f))
            }
            Text("Topic", Modifier.weight(1f).padding(horizontal = Space.small),
                style = MaterialTheme.typography.titleMedium)
            if (topic != null) {
                FilledTonalButton(
                    onClick = { showStatus = true },
                    modifier = Modifier.testTag("topic-status"),
                ) {
                    Text(if (topic.isLeaf) topic.progress.status.label else "Mark all done")
                    Icon(painterResource(R.drawable.ic_next), "Change status", Modifier.rotate(90f))
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.primaryContainer)
        if (topic != null) {
            TopicBody(topic, load) {
                if (topic.isLeaf) RevisionControl(today, schedules?.get(id), schedules != null) { enrol(id, it) }
                FilledTonalButton(onClick = study) { Text("Study this topic") }
            }
            if (showStatus) {
                StudyDialog(NodeDialog.Status(topic), { change ->
                    visit = TopicVisit.MANUAL
                    edit(change)
                }) { showStatus = false }
            }
        } else {
            Text(if (tree == null) "Loading…" else "Topic unavailable", Modifier.padding(Space.large))
        }
    }
}

@Composable
private fun TopicBody(topic: Topic, load: suspend (String?) -> List<NoteBlock>, revision: @Composable () -> Unit) {
    val key = topic.node.seedKey
    var attempt by remember(key) { mutableIntStateOf(0) }
    val result by produceState<Result<List<NoteBlock>>?>(null, key, attempt) {
        value = null
        value = try {
            Result.success(load(key))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    val notes = result?.getOrNull()
    when {
        result == null -> LinearProgressIndicator(Modifier.fillMaxWidth())
        notes == null -> Column(Modifier.padding(Space.large)) {
            Text("Couldn’t read the bundled notes.")
            OutlinedButton(onClick = { attempt++ }) { Text("Retry") }
        }
        else -> LazyColumn(
            modifier = Modifier.fillMaxSize().testTag("topic-notes"),
            contentPadding = PaddingValues(start = Space.large, end = Space.large, top = Space.large, bottom = Space.bottom),
            verticalArrangement = Arrangement.spacedBy(Space.large),
        ) {
            item {
                Text(
                    topic.node.displayTitle, Modifier.semantics { heading() },
                    style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold,
                )
            }
            if (notes.isEmpty()) item { Text("No study notes") }
            item { Column(verticalArrangement = Arrangement.spacedBy(Space.small)) { revision() } }
            itemsIndexed(notes, contentType = { _, block -> block.javaClass }) { index, block ->
                when (block) {
                    is NoteBlock.Paragraph -> NoteText(block.text)
                    is NoteBlock.Subheading -> Text(
                        block.text, Modifier.semantics { heading() },
                        style = MaterialTheme.typography.titleLarge,
                    )
                    is NoteBlock.Code -> CodeBlock(block, index)
                    is NoteBlock.Table -> NotesTable(block, index)
                    is NoteBlock.ListItem -> Row(horizontalArrangement = Arrangement.spacedBy(Space.medium)) {
                        Text(if (block.marker.first().isDigit()) block.marker else "•", style = readingStyle)
                        Box(Modifier.weight(1f)) { NoteText(block.text) }
                    }
                    is NoteBlock.Quote -> Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Box(Modifier.padding(Space.page)) { NoteText(block.text) }
                    }
                }
            }
        }
    }
}

private val inlineStyle = Regex("""\*\*(.+?)\*\*|`([^`]+)`""")

@Composable
private fun NoteText(source: String, compact: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    val content = remember(source, colors) {
        buildAnnotatedString {
            var offset = 0
            for (token in inlineStyle.findAll(source)) {
                append(source.substring(offset, token.range.first))
                val bold = token.groups[1] != null
                val style = if (bold) {
                    SpanStyle(color = colors.primary, fontWeight = FontWeight.Bold)
                } else {
                    SpanStyle(fontFamily = FontFamily.Monospace, color = colors.onPrimaryContainer, background = colors.primaryContainer)
                }
                withStyle(style) { append(token.groupValues[if (bold) 1 else 2]) }
                offset = token.range.last + 1
            }
            append(source.substring(offset))
        }
    }
    Text(
        content,
        style = if (compact) MaterialTheme.typography.bodyMedium
        else readingStyle,
    )
}

@Composable
private fun CodeBlock(block: NoteBlock.Code, index: Int) {
    Surface(
        modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerHighest, contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column {
            if (block.language.isNotEmpty()) {
                Text(
                    block.language.uppercase(), Modifier.padding(start = Space.page, top = Space.page),
                    style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(
                block.text,
                Modifier.fillMaxWidth().testTag("code-$index")
                    .horizontalScroll(rememberScrollState()).padding(Space.page),
                style = codeStyle,
                softWrap = false,
            )
        }
    }
}

@Composable
private fun NotesTable(table: NoteBlock.Table, index: Int) {
    val colors = MaterialTheme.colorScheme
    val scale = LocalDensity.current.fontScale.coerceAtLeast(1f)
    val columns = table.headers.size
    Surface(shape = MaterialTheme.shapes.medium, color = colors.surface) {
        Column(Modifier.testTag("table-$index").horizontalScroll(rememberScrollState())) {
            // One scroll container keeps each column aligned across the header and all rows.
            @Composable
            fun TableRow(cells: List<String>, row: Int) {
                val background = when {
                    row == 0 -> colors.primaryContainer
                    row % 2 == 0 -> colors.surfaceContainer
                    else -> colors.surface
                }
                Row(Modifier.background(background)) {
                    repeat(columns) { column ->
                        val width = when {
                            column == columns - 1 -> 248
                            column == 0 -> 176
                            else -> 112
                        }
                        Box(Modifier.width((width * scale).dp).padding(Space.medium)) {
                            val text = cells.getOrElse(column) { "" }
                            if (row == 0) {
                                Text(
                                    text, Modifier.semantics { heading() },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold, color = colors.onPrimaryContainer,
                                )
                            } else {
                                NoteText(text, compact = true)
                            }
                        }
                    }
                }
            }
            TableRow(table.headers, 0)
            table.rows.forEachIndexed { i, row -> TableRow(row, i + 1) }
        }
    }
}
