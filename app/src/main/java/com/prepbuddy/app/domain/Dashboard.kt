package com.prepbuddy.app.domain

import java.time.LocalDate
import kotlin.math.roundToInt

internal data class Dashboard(
    val progress: Progress,
    val tasksToday: Int,
    val revisionsDue: Int,
    val upcoming: List<TaskEntry>,
) {
    val percent = (progress.fraction * 100).roundToInt()
    val inProgress = progress.started - progress.done
    val notStarted = progress.total - progress.started
}

internal fun StudyTree.due(items: Collection<Revision>, today: LocalDate): List<DueRevision> {
    val leaves = subjects.flatMap { it.leaves() }.toSet()
    return dueRevisions(items.filter { it.nodeId in leaves }, today)
}

internal fun dashboard(
    tree: StudyTree, revisions: Collection<Revision>, tasks: List<Task>,
    ticks: Map<Long, Set<LocalDate>>, today: LocalDate,
): Dashboard {
    // Keep priority/time order on equal dates. Show just the next open date for each series.
    val open = taskList(tasks, ticks, today, TaskView.ALL).mapNotNull { entry ->
        val date = entry.date ?: return@mapNotNull null
        if (!entry.done) return@mapNotNull entry
        val rule = entry.task.recurrence ?: return@mapNotNull null
        val checked = ticks[entry.task.id].orEmpty()
        var next = date
        while (next in checked) {
            if (next == LocalDate.MAX) return@mapNotNull null
            next = rule.nextFrom(next.plusDays(1)) ?: return@mapNotNull null
        }
        entry.copy(date = next, done = false)
    }.sortedBy { it.date }
    return Dashboard(tree.overall, open.count { it.overdue || it.date == today },
        tree.due(revisions, today).size, open.take(3))
}
