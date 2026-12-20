package com.prepbuddy.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import com.prepbuddy.app.domain.StudyEdit
import com.prepbuddy.app.domain.StudyStatus
import com.prepbuddy.app.domain.Topic

internal sealed interface NodeDialog {
    data class Status(val topic: Topic) : NodeDialog
    data class Add(val parent: Topic?) : NodeDialog
    data class Rename(val topic: Topic) : NodeDialog
    data class Delete(val topic: Topic) : NodeDialog
    data class Move(val topic: Topic, val offset: Int) : NodeDialog
}

@Composable
internal fun StudyDialog(dialog: NodeDialog, edit: (StudyEdit) -> Unit, close: () -> Unit) {
    fun submit(change: StudyEdit) {
        close()
        edit(change)
    }

    when (dialog) {
        is NodeDialog.Move -> LaunchedEffect(dialog) {
            submit(StudyEdit.Move(dialog.topic.node.id, dialog.offset))
        }
        is NodeDialog.Status -> {
            val topic = dialog.topic
            val title = topic.node.displayTitle
            if (topic.isLeaf) {
                AlertDialog(
                    onDismissRequest = close,
                    title = { Text(title) },
                    text = {
                        Column(Modifier.verticalScroll(rememberScrollState())) {
                            StudyStatus.entries.forEach { status ->
                                val selected = topic.progress.status == status
                                Row(
                                    Modifier.fillMaxWidth().heightIn(min = Space.touch)
                                        .selectable(selected, role = Role.RadioButton) {
                                            submit(StudyEdit.SetStatus(topic.node.id, status))
                                        },
                                    horizontalArrangement = Arrangement.spacedBy(Space.medium),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    RadioButton(selected, onClick = null)
                                    Text(status.label)
                                }
                            }
                        }
                    },
                    confirmButton = { OutlinedButton(onClick = close) { Text("Cancel") } },
                )
            } else {
                ConfirmChange("Mark all done?", "This marks all ${topic.progress.total} items under $title as done.", "Mark all done", close) {
                    submit(StudyEdit.SetStatus(topic.node.id, StudyStatus.DONE, bulk = true))
                }
            }
        }
        is NodeDialog.Delete -> ConfirmChange(
            "Delete ${dialog.topic.node.displayTitle}?",
            "This removes the item and its children from progress. You can undo immediately.",
            "Delete", close,
        ) { submit(StudyEdit.Delete(dialog.topic.node.id)) }
        is NodeDialog.Add, is NodeDialog.Rename -> {
            val rename = (dialog as? NodeDialog.Rename)?.topic
            val parent = (dialog as? NodeDialog.Add)?.parent
            var name by rememberSaveable { mutableStateOf(rename?.node?.displayTitle.orEmpty()) }
            val title = when {
                rename != null -> "Rename"
                parent == null -> "Add subject"
                parent.node.parentId == null -> "Add topic"
                else -> "Add sub-topic"
            }
            AlertDialog(
                onDismissRequest = close,
                title = { Text(title) },
                text = {
                    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(Space.medium)) {
                        if (parent?.isLeaf == true) {
                            Text("The new child will determine progress for ${parent.node.displayTitle}. Its previous status will be cleared.")
                        }
                        OutlinedTextField(
                            value = name, onValueChange = { name = it },
                            label = { Text("Title") }, singleLine = true,
                        )
                    }
                },
                confirmButton = {
                    Button(enabled = name.isNotBlank(), onClick = {
                        if (rename == null) submit(StudyEdit.Add(parent?.node?.id, name))
                        else submit(StudyEdit.Rename(rename.node.id, name))
                    }) { Text("Save") }
                },
                dismissButton = { OutlinedButton(onClick = close) { Text("Cancel") } },
            )
        }
    }
}

@Composable
private fun ConfirmChange(title: String, body: String, action: String, close: () -> Unit, confirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = close,
        title = { Text(title) },
        text = { Text(body, Modifier.verticalScroll(rememberScrollState())) },
        confirmButton = { Button(onClick = confirm) { Text(action) } },
        dismissButton = { OutlinedButton(onClick = close) { Text("Cancel") } },
    )
}
