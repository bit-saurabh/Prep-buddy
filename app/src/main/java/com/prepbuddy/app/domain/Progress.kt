package com.prepbuddy.app.domain

data class Progress(val done: Int, val total: Int, val started: Int) {
    val fraction: Float get() = if (total == 0) 0f else done.toFloat() / total
    val status: StudyStatus get() = when {
        started == 0 -> StudyStatus.NOT_STARTED
        done == total -> StudyStatus.DONE
        else -> StudyStatus.IN_PROGRESS
    }

    companion object {
        fun combine(parts: List<Progress>) = Progress(
            parts.sumOf { it.done }, parts.sumOf { it.total }, parts.sumOf { it.started },
        )
    }
}

data class Topic(val node: StudyNode, val children: List<Topic>, val progress: Progress) {
    val isLeaf get() = children.isEmpty()
    fun leaves(): List<Long> = if (isLeaf) listOf(node.id) else children.flatMap { it.leaves() }
}

data class StudyTree(val subjects: List<Topic>) {
    val overall = Progress.combine(subjects.map { it.progress })
    val topicCount = subjects.sumOf { it.children.size }

    companion object {
        fun from(records: List<StudyRecord>): StudyTree {
            val children = visibleRecords(records)
                .sortedWith(compareBy({ it.node.position }, { it.node.id }))
                .groupBy { it.node.parentId }

            fun build(record: StudyRecord): Topic {
                val items = children[record.node.id].orEmpty().map(::build)
                val progress = if (items.isEmpty()) {
                    when (record.state?.status) {
                        StudyStatus.DONE -> Progress(1, 1, 1)
                        StudyStatus.IN_PROGRESS -> Progress(0, 1, 1)
                        else -> Progress(0, 1, 0)
                    }
                } else Progress.combine(items.map { it.progress })
                return Topic(record.node, items, progress)
            }

            return StudyTree(children[null].orEmpty().map(::build))
        }
    }
}

sealed interface StudyEdit {
    data class SetStatus(val id: Long, val status: StudyStatus, val bulk: Boolean = false) : StudyEdit
    data class Add(val parentId: Long?, val title: String) : StudyEdit
    data class Rename(val id: Long, val title: String) : StudyEdit
    data class Move(val id: Long, val offset: Int) : StudyEdit
    data class Delete(val id: Long) : StudyEdit
}

private fun LeafState.transition(status: StudyStatus, now: Long): LeafState {
    if (this.status == status) return this
    return if (status == StudyStatus.DONE) LeafState(status, now, firstDoneAt ?: now)
    else LeafState(status, null, firstDoneAt)
}

fun editStudy(before: List<StudyRecord>, edit: StudyEdit, now: Long): List<StudyRecord> {
    val visible = visibleRecords(before).associateBy { it.node.id }
    val rows = before.associateByTo(linkedMapOf()) { it.node.id }
    fun renameOrMove(node: StudyNode) {
        rows[node.id] = visible.getValue(node.id).copy(node = node)
    }

    when (edit) {
        is StudyEdit.SetStatus -> {
            val byParent = visible.values.groupBy { it.node.parentId }
            fun mark(id: Long) {
                val record = visible.getValue(id)
                val children = byParent[id].orEmpty()
                if (children.isEmpty()) {
                    val state = record.state ?: LeafState()
                    rows[id] = record.copy(state = state.transition(edit.status, now))
                } else {
                    require(edit.bulk && edit.status == StudyStatus.DONE)
                    children.forEach { mark(it.node.id) }
                }
            }
            mark(edit.id)
        }
        is StudyEdit.Add -> {
            require(edit.title.isNotBlank())
            require(edit.parentId == null || edit.parentId in visible)
            val position = before.filter { it.node.parentId == edit.parentId }
                .maxOfOrNull { it.node.position } ?: -1
            val id = (rows.keys.maxOrNull() ?: 0L) + 1
            val node = StudyNode(id, edit.parentId, edit.title.trim(), position + 1)
            rows[id] = StudyRecord(node, null)
        }
        is StudyEdit.Rename -> {
            require(edit.title.isNotBlank())
            val node = visible.getValue(edit.id).node
            val title = edit.title.trim()
            renameOrMove(if (node.seedKey == null) node.copy(title = title)
                else node.copy(titleOverride = title))
        }
        is StudyEdit.Move -> {
            require(edit.offset == 1 || edit.offset == -1)
            val node = visible.getValue(edit.id).node
            val siblings = visible.values.map { it.node }.filter { it.parentId == node.parentId }
                .sortedWith(compareBy({ it.position }, { it.id })).toMutableList()
            val index = siblings.indexOf(node)
            val target = index + edit.offset
            if (target !in siblings.indices) return before
            siblings.add(target, siblings.removeAt(index))
            siblings.forEachIndexed { i, item -> renameOrMove(item.copy(position = i)) }
        }
        is StudyEdit.Delete -> {
            val node = visible.getValue(edit.id).node
            renameOrMove(node.copy(deletedAt = now))
        }
    }
    return withoutBranchStates(rows.values.toList())
}
