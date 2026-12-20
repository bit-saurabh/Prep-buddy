package com.prepbuddy.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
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
import androidx.compose.ui.unit.sp
import com.prepbuddy.app.R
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
    load: suspend (String?) -> List<NoteBlock>,
    edit: (StudyEdit) -> Unit,
    schedules: Map<Long, Revision>?,
    enrol: (Long, Boolean) -> Unit,
    back: () -> Unit,
) {
    val topic = tree?.subjects?.firstNotNullOfOrNull { it.findTopic(id) }
    var showStatus by rememberSaveable(id) { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = back) {
                Icon(painterResource(R.drawable.ic_next), null, Modifier.rotate(180f))
                Text("Back")
            }
            Spacer(Modifier.weight(1f))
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
                if (topic.isLeaf) RevisionControl(schedules?.get(id), schedules != null) { enrol(id, it) }
            }
            if (showStatus) {
                StudyDialog(NodeDialog.Status(topic), edit) { showStatus = false }
            }
        } else {
            Text(if (tree == null) "Loading…" else "Topic unavailable", Modifier.padding(20.dp))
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
        notes == null -> Column(Modifier.padding(20.dp)) {
            Text("Couldn’t read the bundled notes.")
            TextButton(onClick = { attempt++ }) { Text("Retry") }
        }
        else -> LazyColumn(
            modifier = Modifier.fillMaxSize().testTag("topic-notes"),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                Text(
                    topic.node.displayTitle, Modifier.semantics { heading() },
                    style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold,
                )
            }
            if (notes.isEmpty()) item { Text("No study notes") }
            item { revision() }
            itemsIndexed(notes) { index, block ->
                when (block) {
                    is NoteBlock.Paragraph -> NoteText(block.text)
                    is NoteBlock.Subheading -> Text(
                        block.text, Modifier.semantics { heading() },
                        style = MaterialTheme.typography.titleLarge,
                    )
                    is NoteBlock.Code -> CodeBlock(block, index)
                    is NoteBlock.Table -> NotesTable(block, index)
                    is NoteBlock.ListItem -> Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(if (block.marker.first().isDigit()) block.marker else "•")
                        NoteText(block.text)
                    }
                    is NoteBlock.Quote -> Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Box(Modifier.padding(16.dp)) { NoteText(block.text) }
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
                    SpanStyle(fontFamily = FontFamily.Monospace, background = colors.primaryContainer)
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
        else MaterialTheme.typography.bodyLarge.copy(lineHeight = 26.sp),
    )
}

@Composable
private fun CodeBlock(block: NoteBlock.Code, index: Int) {
    Surface(
        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
        color = Color(0xFF142F29), contentColor = Color(0xFFF4FBF8),
    ) {
        Column {
            if (block.language.isNotEmpty()) {
                Text(
                    block.language.uppercase(), Modifier.padding(start = 16.dp, top = 14.dp),
                    style = MaterialTheme.typography.labelMedium, color = Color(0xFFABE5CC),
                    fontWeight = FontWeight.Bold, letterSpacing = 1.sp,
                )
            }
            Text(
                block.text,
                Modifier.fillMaxWidth().testTag("code-$index")
                    .horizontalScroll(rememberScrollState()).padding(16.dp),
                fontFamily = FontFamily.Monospace, fontSize = 14.sp, lineHeight = 21.sp,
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
    Surface(shape = RoundedCornerShape(16.dp), color = colors.surface) {
        Column(Modifier.testTag("table-$index").horizontalScroll(rememberScrollState())) {
            // One scroll container keeps each column aligned across the header and all rows.
            @Composable
            fun TableRow(cells: List<String>, row: Int) {
                val background = when {
                    row == 0 -> colors.primaryContainer
                    row % 2 == 0 -> colors.primaryContainer.copy(alpha = 0.25f)
                    else -> colors.surface
                }
                Row(Modifier.background(background)) {
                    repeat(columns) { column ->
                        val width = when {
                            column == columns - 1 -> 248
                            column == 0 -> 176
                            else -> 112
                        }
                        Box(Modifier.width((width * scale).dp).padding(12.dp)) {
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
