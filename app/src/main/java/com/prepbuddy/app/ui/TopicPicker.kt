package com.prepbuddy.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import com.prepbuddy.app.domain.Topic

private fun Topic.descendants(): List<Topic> = children.flatMap { listOf(it) + it.descendants() }

// The dropdown expands inline so the search remains usable above the keyboard.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TopicPicker(
    subjects: List<Topic>, current: Long?, close: () -> Unit,
    recent: Map<Long, String>? = null, subjectsOnly: Boolean = false,
    unassignedSelected: Boolean = false, choose: (Long?) -> Unit,
) {
    var subjectId by rememberSaveable {
        mutableStateOf(subjects.find { root ->
            root.node.id == current || root.descendants().any { it.node.id == current }
        }?.node?.id)
    }
    val subject = subjects.find { it.node.id == subjectId }
    var showSubjects by rememberSaveable { mutableStateOf(false) }
    var showTopics by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    ModalBottomSheet(
        onDismissRequest = close,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        val options = remember(subject) { subject?.descendants().orEmpty() }
        val matches = remember(options, query) {
            options.filter { it.node.displayTitle.contains(query.trim(), ignoreCase = true) }
        }
        LazyColumn(
            Modifier.fillMaxWidth().imePadding(),
            contentPadding = PaddingValues(horizontal = Space.large, vertical = Space.medium),
            verticalArrangement = Arrangement.spacedBy(Space.small),
        ) {
            item { ScreenBar(if (subjectsOnly) "Filter by subject" else "Link a topic", back = close) }
            if (subjectsOnly) {
                item { PickerRow("Unassigned", unassignedSelected) { choose(null) } }
                items(subjects, key = { it.node.id }) { root ->
                    PickerRow(root.node.displayTitle, root.node.id == current) { choose(root.node.id) }
                }
                return@LazyColumn
            }
            item {
                if (recent != null) {
                    PickerRow("Unassigned", current == null) { choose(null) }
                    if (recent.isNotEmpty()) Text("Recent", style = MaterialTheme.typography.labelLarge)
                    recent.forEach { (id, title) -> PickerRow(title, current == id) { choose(id) } }
                } else if (current != null) OutlinedButton(onClick = { choose(null) }) { Text("Remove link") }
            }
            if (subjects.isEmpty()) {
                item { Text("No subjects yet. Add one in Subjects.") }
                return@LazyColumn
            }
            item {
                Text("Subject", style = MaterialTheme.typography.labelLarge)
                OutlinedButton(onClick = { showSubjects = !showSubjects; showTopics = false },
                    modifier = Modifier.fillMaxWidth()) {
                    Text(subject?.node?.displayTitle ?: "Select subject", Modifier.weight(1f))
                    Text(if (showSubjects) "▴" else "▾")
                }
            }
            if (showSubjects) {
                items(subjects, key = { it.node.id }) { root ->
                    PickerRow(root.node.displayTitle, root == subject) {
                        subjectId = root.node.id
                        showSubjects = false
                        query = ""
                    }
                }
            }
            item {
                Text("Topic", style = MaterialTheme.typography.labelLarge)
                OutlinedButton(onClick = { showTopics = !showTopics; showSubjects = false },
                    enabled = subject != null, modifier = Modifier.fillMaxWidth()) {
                    val selected = options.find { it.node.id == current }
                    Text(when {
                        selected != null -> selected.node.displayTitle
                        current != null && subjectId == current -> "Whole subject"
                        else -> "Select topic"
                    }, Modifier.weight(1f))
                    Text(if (showTopics) "▴" else "▾")
                }
            }
            if (showTopics && subject != null) {
                item {
                    OutlinedTextField(query, { query = it }, label = { Text("Search topics") },
                        modifier = Modifier.fillMaxWidth(), singleLine = true)
                    PickerRow("Whole subject", current == subjectId) { choose(subjectId) }
                }
                if (matches.isEmpty()) item { Text("No matching topics") }
                items(matches, key = { it.node.id }) { option ->
                    PickerRow(option.node.displayTitle, current == option.node.id) { choose(option.node.id) }
                }
            }
        }
    }
}

@Composable
private fun PickerRow(title: String, selected: Boolean, choose: () -> Unit) {
    Surface(
        onClick = choose, modifier = Modifier.fillMaxWidth().heightIn(min = Space.touch),
        shape = MaterialTheme.shapes.small,
        color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
    ) {
        Row(Modifier.padding(Space.medium)) {
            Text(title, Modifier.weight(1f))
            if (selected) Text("✓")
        }
    }
}
