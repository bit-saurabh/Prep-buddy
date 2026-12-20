package com.prepbuddy.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

private enum class Edit { CREATE, RENAME, ADD, ITEM }

@Composable
internal fun ChecklistsScreen(model: TaskViewModel, back: () -> Unit) {
    val lists by model.lists.collectAsStateWithLifecycle()
    var selected by rememberSaveable { mutableStateOf<Long?>(null) }
    var editing by rememberSaveable { mutableStateOf<Edit?>(null) }
    var itemId by rememberSaveable { mutableStateOf<Long?>(null) }
    val list = lists.find { it.id == selected }
    fun leave() { if (selected == null) back() else selected = null }
    BackHandler { leave() }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                TextButton(onClick = ::leave) { Text(if (list == null) "Back to tasks" else "All checklists") }
                PageTitle(list?.name ?: "Checklists")
            }
            if (list == null) {
                if (lists.isEmpty()) item { Text("Create a reusable list for your next study session.") }
                items(lists, key = { it.id }) { row ->
                    OutlinedCard(onClick = { selected = row.id }, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text(row.name, style = MaterialTheme.typography.titleMedium)
                            Text("${row.items.count { it.checked }} of ${row.items.size} checked")
                        }
                    }
                }
            } else {
                item {
                    FlowRow {
                        TextButton(onClick = { editing = Edit.RENAME }) { Text("Rename") }
                        TextButton(onClick = { model.editList(list.id, null); selected = null }) {
                            Text("Delete checklist", color = MaterialTheme.colorScheme.error)
                        }
                    }
                    if (list.items.isEmpty()) Text("Add your first item below.")
                }
                items(list.items, key = { it.id }) { row ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(row.checked, { model.tickItem(list.id, row.id, it) },
                            Modifier.semantics { contentDescription = "Tick ${row.title}" })
                        Text(row.title, Modifier.weight(1f))
                        TextButton(onClick = { itemId = row.id; editing = Edit.ITEM }) { Text("Edit") }
                    }
                }
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (list == null) {
                Button(onClick = { editing = Edit.CREATE }) { Text("+ Checklist") }
            } else {
                TextButton(onClick = { model.reset(list.id) }, enabled = list.items.isNotEmpty()) { Text("Reset") }
                OutlinedButton(onClick = { editing = Edit.ADD }) { Text("+ Item") }
                Button(onClick = { model.copyToToday(list.id) }, enabled = list.items.isNotEmpty()) {
                    Text("Add to today")
                }
            }
        }
    }
    editing?.let { mode ->
        val row = list?.items?.find { it.id == itemId }
        val initial = when (mode) {
            Edit.RENAME -> list?.name
            Edit.ITEM -> row?.title
            else -> ""
        }
        if (initial == null) return@let
        var title by rememberSaveable { mutableStateOf(initial) }
        AlertDialog(onDismissRequest = { editing = null }, title = {
            Text(when (mode) {
                Edit.CREATE -> "New checklist"
                Edit.RENAME -> "Rename checklist"
                Edit.ADD -> "Add item"
                Edit.ITEM -> "Edit item"
            })
        }, text = {
            Column {
                OutlinedTextField(title, { title = it }, singleLine = true, label = { Text("Name") })
                if (mode == Edit.ITEM && list != null) TextButton(onClick = {
                    model.editItem(list.id, itemId, null)
                    editing = null
                }) { Text("Delete item", color = MaterialTheme.colorScheme.error) }
            }
        }, confirmButton = {
            Button(onClick = {
                when (mode) {
                    Edit.CREATE -> model.create(title)
                    Edit.RENAME -> model.editList(requireNotNull(selected), title)
                    Edit.ADD -> model.editItem(requireNotNull(selected), null, title)
                    Edit.ITEM -> model.editItem(requireNotNull(selected), itemId, title)
                }
                editing = null
            }, enabled = title.isNotBlank()) { Text("Save") }
        }, dismissButton = { TextButton(onClick = { editing = null }) { Text("Cancel") } })
    }
}
