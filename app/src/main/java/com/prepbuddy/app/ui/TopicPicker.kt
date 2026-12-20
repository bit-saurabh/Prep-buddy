package com.prepbuddy.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
        Column(
            Modifier.fillMaxWidth().imePadding().verticalScroll(rememberScrollState())
                .padding(horizontal = Space.large, vertical = Space.medium),
            verticalArrangement = Arrangement.spacedBy(Space.small),
        ) {
            if (subjectsOnly) {
                ScreenBar("Filter by subject", back = close)
                PickerRow("Unassigned", unassignedSelected) { choose(null) }
                subjects.forEach { root ->
                    PickerRow(root.node.displayTitle, root.node.id == current) { choose(root.node.id) }
                }
                return@Column
            }
            ScreenBar("Link a topic", back = close)
            if (recent != null) {
                PickerRow("Unassigned", current == null) { choose(null) }
                if (recent.isNotEmpty()) Text("Recent", style = MaterialTheme.typography.labelLarge)
                recent.forEach { (id, title) -> PickerRow(title, current == id) { choose(id) } }
            } else if (current != null) OutlinedButton(onClick = { choose(null) }) { Text("Remove link") }
            Text("Subject", style = MaterialTheme.typography.labelLarge)
            OutlinedButton(onClick = { showSubjects = !showSubjects; showTopics = false },
                modifier = Modifier.fillMaxWidth()) {
                Text(subject?.node?.displayTitle ?: "Select subject", Modifier.weight(1f))
                Text(if (showSubjects) "▴" else "▾")
            }
            if (showSubjects) {
                subjects.forEach { root ->
                    PickerRow(root.node.displayTitle, root == subject) {
                        subjectId = root.node.id
                        showSubjects = false
                        query = ""
                    }
                }
            }
            Text("Topic", style = MaterialTheme.typography.labelLarge)
            val options = remember(subject) { subject?.descendants().orEmpty() }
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
            if (showTopics && subject != null) {
                OutlinedTextField(query, { query = it }, label = { Text("Search topics") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true)
                PickerRow("Whole subject", current == subjectId) { choose(subjectId) }
                val matches = options.filter { it.node.displayTitle.contains(query.trim(), ignoreCase = true) }
                if (matches.isEmpty()) Text("No matching topics")
                matches.forEach { option ->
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
