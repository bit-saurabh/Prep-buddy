package com.prepbuddy.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.prepbuddy.app.R
import com.prepbuddy.app.domain.Progress
import com.prepbuddy.app.domain.StudyEdit
import com.prepbuddy.app.domain.StudyStatus
import com.prepbuddy.app.domain.StudyTree
import com.prepbuddy.app.domain.Topic

internal fun StudyTree.countLabel() = "${subjects.size} subjects · $topicCount topics"

internal val StudyStatus.label: String
    get() = when (this) {
        StudyStatus.NOT_STARTED -> "Not started"
        StudyStatus.IN_PROGRESS -> "In progress"
        StudyStatus.DONE -> "Done"
    }

@Composable
internal fun ProgressSummary(title: String, progress: Progress, caption: String) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = RoundedCornerShape(24.dp), color = colors.primary, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(caption, color = colors.primaryContainer, style = MaterialTheme.typography.bodyMedium)
            LinearProgressIndicator(
                progress = { progress.fraction },
                modifier = Modifier.fillMaxWidth().height(8.dp).testTag("summary-progress"),
                color = colors.secondaryContainer,
                trackColor = colors.onPrimary.copy(alpha = 0.2f),
                drawStopIndicator = {},
            )
            Text("${progress.done} / ${progress.total} done", fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
internal fun StudyScreen(
    tree: StudyTree?,
    sync: ImportState,
    subjectId: Long?,
    edit: (StudyEdit) -> Unit,
    retry: () -> Unit,
    open: (Long) -> Unit,
    back: () -> Unit,
) {
    val subject = tree?.subjects?.find { it.node.id == subjectId }
    var dialog by remember(subjectId) { mutableStateOf<NodeDialog?>(null) }
    val show: (NodeDialog) -> Unit = { dialog = it }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("study-list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (subjectId != null) {
                    TextButton(onClick = back) { Text("‹  Subjects") }
                    Spacer(Modifier.weight(1f))
                } else {
                    Text(
                        "Subjects", Modifier.weight(1f).semantics { heading() },
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                if (tree != null && sync != ImportState.LOADING && (subjectId == null || subject != null)) {
                    TextButton(onClick = { show(NodeDialog.Add(subject)) }) {
                        Text(if (subjectId == null) "+ Subject" else "+ Topic")
                    }
                }
            }
        }
        if (sync == ImportState.FAILED) {
            item {
                Text("Couldn’t read study material. Your saved data is unchanged.")
                Button(onClick = retry) { Text("Retry import") }
            }
        }
        when {
            tree == null || sync == ImportState.LOADING -> item { Text("Loading study material…") }
            subjectId != null && subject == null -> item { Text("Subject unavailable. Return to Subjects.") }
            subject == null -> {
                item { ProgressSummary("Overall progress", tree.overall, tree.countLabel()) }
                if (tree.subjects.isEmpty()) {
                    item { Text("Tap + Subject to add your first subject.") }
                }
                topicRows(tree.subjects, 0, show, open)
            }
            else -> {
                item {
                    ProgressSummary(
                        subject.node.displayTitle, subject.progress,
                        if (subject.isLeaf) subject.progress.status.label
                        else "${subject.children.size} topics · ${subject.progress.status.label}",
                    )
                }
                item {
                    TextButton(onClick = { show(NodeDialog.Status(subject)) }) {
                        Text(if (subject.isLeaf) "Change status" else "Mark subject done")
                    }
                }
                if (subject.isLeaf) item { Text("Use + Topic to start a topic tree.") }
                topicRows(subject.children, 1, show, open)
            }
        }
    }
    dialog?.let { current ->
        StudyDialog(current, edit) { dialog = null }
    }
}

private fun LazyListScope.topicRows(
    siblings: List<Topic>,
    depth: Int,
    show: (NodeDialog) -> Unit,
    open: (Long) -> Unit,
) {
    siblings.forEachIndexed { index, topic ->
        item(key = topic.node.id) {
            TopicRow(
                topic, depth, index, siblings.lastIndex, show,
                onClick = {
                    if (depth == 0) open(topic.node.id)
                    else show(NodeDialog.Status(topic))
                },
            )
        }
        if (depth > 0) topicRows(topic.children, depth + 1, show, open)
    }
}

@Composable
private fun TopicRow(
    topic: Topic,
    depth: Int,
    index: Int,
    last: Int,
    show: (NodeDialog) -> Unit,
    onClick: () -> Unit,
) {
    val title = topic.node.displayTitle
    val colors = MaterialTheme.colorScheme
    val progress = topic.progress
    val status = progress.status
    val tint = when (status) {
        StudyStatus.DONE -> colors.primary
        StudyStatus.IN_PROGRESS -> Color(0xFF865108)
        StudyStatus.NOT_STARTED -> colors.onSurfaceVariant
    }
    var expanded by remember { mutableStateOf(false) }
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.surface,
        modifier = Modifier.fillMaxWidth().padding(start = (depth - 1).coerceIn(0, 3).times(14).dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(
                Modifier.weight(1f).clickable(onClickLabel = when {
                    depth == 0 -> "Open subject"
                    topic.isLeaf -> "Change status"
                    else -> "Mark group done"
                }, onClick = onClick).padding(start = 14.dp, top = 15.dp, bottom = 15.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (depth == 0) {
                    Box(
                        Modifier.sizeIn(minWidth = 40.dp, minHeight = 40.dp)
                            .background(colors.primaryContainer, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text((index + 1).toString().padStart(2, '0'), color = colors.primary, fontWeight = FontWeight.Bold)
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        "${status.label}  ·  ${progress.done} / ${progress.total} done",
                        color = tint, style = MaterialTheme.typography.labelMedium,
                    )
                    LinearProgressIndicator(
                        progress = { progress.fraction },
                        modifier = Modifier.fillMaxWidth().height(5.dp).testTag("progress-${topic.node.id}"),
                        color = colors.primary, trackColor = colors.primaryContainer,
                        drawStopIndicator = {},
                    )
                }
                if (depth == 0) Icon(painterResource(R.drawable.ic_next), null, tint = colors.primary)
            }
            Box {
                IconButton(onClick = { expanded = true }) {
                    Icon(painterResource(R.drawable.ic_more), contentDescription = "Options for $title")
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    fun choose(action: NodeDialog) {
                        expanded = false
                        show(action)
                    }
                    DropdownMenuItem(
                        text = { Text(if (topic.isLeaf) "Change status" else "Mark all done") },
                        onClick = { choose(NodeDialog.Status(topic)) },
                    )
                    DropdownMenuItem(
                        text = { Text(if (depth == 0) "Add topic" else "Add sub-topic") },
                        onClick = { choose(NodeDialog.Add(topic)) },
                    )
                    DropdownMenuItem(text = { Text("Rename") }, onClick = { choose(NodeDialog.Rename(topic)) })
                    DropdownMenuItem(text = { Text("Move up") }, enabled = index > 0,
                        onClick = { choose(NodeDialog.Move(topic, -1)) })
                    DropdownMenuItem(text = { Text("Move down") }, enabled = index < last,
                        onClick = { choose(NodeDialog.Move(topic, 1)) })
                    DropdownMenuItem(text = { Text("Delete", color = colors.error) },
                        onClick = { choose(NodeDialog.Delete(topic)) })
                }
            }
        }
    }
}
