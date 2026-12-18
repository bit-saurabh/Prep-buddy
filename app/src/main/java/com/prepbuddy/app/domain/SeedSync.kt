package com.prepbuddy.app.domain

/** Archived ancestors are structural only when needed to reach a surviving custom node. */
fun visibleRecords(records: List<StudyRecord>): List<StudyRecord> {
    val byId = records.associateBy { it.node.id }
    val visible = mutableSetOf<Long>()
    for ((node) in records) {
        if (node.archived || node.deletedAt != null) continue
        var ancestor: StudyNode? = node
        val path = mutableListOf<Long>()
        while (ancestor != null && ancestor.deletedAt == null && ancestor.id !in visible) {
            path.add(ancestor.id)
            ancestor = byId[ancestor.parentId]?.node
        }
        if (ancestor?.deletedAt == null) visible.addAll(path)
    }
    return records.filter { it.node.id in visible }
}

/** A branch never retains a leaf status. Hidden or removed leaves keep their own history. */
fun withoutBranchStates(records: List<StudyRecord>): List<StudyRecord> {
    val parents = visibleRecords(records).mapNotNullTo(mutableSetOf()) { it.node.parentId }
    return records.map { if (it.node.id in parents) it.copy(state = null) else it }
}

fun mergeSeed(existing: List<StudyRecord>, seed: List<SeedEntry>): List<StudyRecord> {
    val keys = seed.mapTo(mutableSetOf()) { it.key }
    require(keys.size == seed.size) { "Duplicate seed key" }
    val rows = existing.associateByTo(linkedMapOf()) { it.node.id }
    val keyed = existing.filter { it.node.seedKey != null }.associateBy { it.node.seedKey }
    val positions = existing.groupBy { it.node.parentId }.mapValues { (_, siblings) ->
        siblings.maxOf { it.node.position }
    }.toMutableMap()
    var lastId = rows.keys.maxOrNull() ?: 0L
    for ((key, row) in keyed) {
        if (key !in keys) rows[row.node.id] = row.copy(node = row.node.copy(archived = true))
    }
    val ids = mutableMapOf<String, Long>()
    for (entry in seed) {
        val parentId = entry.parentKey?.let { ids.getValue(it) }
        val current = keyed[entry.key]
        val row = if (current == null) {
            val position = (positions[parentId] ?: -1) + 1
            positions[parentId] = position
            StudyRecord(StudyNode(++lastId, parentId, entry.title, position, entry.key), null)
        } else {
            current.copy(node = current.node.copy(title = entry.title, archived = false))
        }
        rows[row.node.id] = row
        ids[entry.key] = row.node.id
    }
    return withoutBranchStates(rows.values.toList())
}
