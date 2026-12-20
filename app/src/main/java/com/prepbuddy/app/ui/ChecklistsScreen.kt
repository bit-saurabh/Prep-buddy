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
import androidx.lifecycle.compose.collectAsStateWithLifecycle

private enum class Edit { CREATE, RENAME, ADD, ITEM }

@Composable
internal fun ChecklistsScreen(model: TaskViewModel, snack: SnackbarHostState, back: () -> Unit) {
    val lists by model.lists.collectAsStateWithLifecycle()
    var selected by rememberSaveable { mutableStateOf<Long?>(null) }
    var editing by rememberSaveable { mutableStateOf<Edit?>(null) }
    var itemId by rememberSaveable { mutableStateOf<Long?>(null) }
    val list = lists.find { it.id == selected }
    fun leave() { if (selected == null) back() else selected = null }
    BackHandler { leave() }
    Column(Modifier.fillMaxSize().padding(horizontal = Space.page)) {
        if (list == null) {
            ScreenBar("Checklists")
            TaskPanes(true) { if (!it) back() }
            Spacer(Modifier.height(Space.small))
        } else ScreenBar(list.name, back = ::leave)
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(vertical = Space.medium),
            verticalArrangement = Arrangement.spacedBy(Space.medium)) {
            if (list == null) {
                if (lists.isEmpty()) item { EmptyAction("No checklists yet", "Create checklist") { editing = Edit.CREATE } }
                items(lists, key = { it.id }) { row ->
                    OutlinedCard(onClick = { selected = row.id }, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(Space.page)) {
                            Text(row.name, style = MaterialTheme.typography.titleMedium)
                            Text("${row.items.count { it.checked }}/${row.items.size} done")
                        }
                    }
                }
            } else {
                item {
                    FlowRow {
                        OutlinedButton(onClick = { editing = Edit.RENAME }) { Text("Rename") }
                        OutlinedButton(onClick = { model.editList(list.id, null); selected = null }) {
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
                        OutlinedButton(onClick = { itemId = row.id; editing = Edit.ITEM }) { Text("Edit") }
                    }
                }
                if (list.items.isNotEmpty()) item {
                    HorizontalDivider()
                    Text("Reset records a completed run and clears the ticks.",
                        Modifier.padding(vertical = Space.small), style = MaterialTheme.typography.bodySmall)
                    OutlinedButton(onClick = { model.reset(list.id) }) { Text("Reset") }
                }
            }
        }
        SnackbarHost(snack)
        FlowRow(Modifier.fillMaxWidth().padding(vertical = Space.small),
            horizontalArrangement = Arrangement.spacedBy(Space.small, Alignment.End)) {
            if (list == null) {
                Button(onClick = { editing = Edit.CREATE }) { Text("+ Checklist") }
            } else {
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
                if (mode == Edit.ITEM && list != null) OutlinedButton(onClick = {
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
        }, dismissButton = { OutlinedButton(onClick = { editing = null }) { Text("Cancel") } })
    }
}
