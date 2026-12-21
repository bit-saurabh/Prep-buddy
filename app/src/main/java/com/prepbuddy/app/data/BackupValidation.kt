package com.prepbuddy.app.data

import com.prepbuddy.app.domain.*
import java.time.LocalDate

// Explicitly validate the complete v1 shape, including nullable columns and Room integer booleans.
internal val columnsByTable = mapOf(
    "nodes" to "id:Long parentId:Long? title:String titleOverride:String? position:Int seedKey:String? archived:Boolean deletedAt:Long?",
    "leaf_progress" to "nodeId:Long status:String completedAt:Long? firstDoneAt:Long?",
    "seed_state" to "id:Long assetVersion:String importedAt:Long",
    "checklists" to "id:Long name:String deletedAt:Long?",
    "checklist_items" to "id:Long checklistId:Long position:Int title:String checked:Boolean",
    "checklist_runs" to "id:Long checklistId:Long completedAt:Long",
    "tasks" to "id:Long title:String notes:String priority:String dueDate:String? dueMinute:Int? status:String completedAt:Long? nodeId:Long? checklistId:Long? rule:String startDate:String? endDate:String? weekdayMask:Int? everyNDays:Int? deletedAt:Long?",
    "task_completions" to "taskId:Long localDate:String completedAt:Long",
    "revision_items" to "nodeId:Long step:Int nextDueDate:String lastRevisedAt:Long? lastConfidence:String?",
    "revision_log" to "id:Long nodeId:Long localDate:String revisedAt:Long rating:String stepBefore:Int stepAfter:Int",
    "timer_state" to "id:Long mode:String status:String groupId:String? runningSince:Long? accumulatedMs:Long nodeId:Long? phase:String? cycle:Int plannedEnd:Long? durationMs:Long? focusMs:Long? shortBreakMs:Long? longBreakMs:Long? longEvery:Int? autoStart:Boolean targetCycles:Int? generation:Long",
    "sessions" to "id:Long groupId:String startAt:Long endAt:Long activeMs:Long mode:String nodeId:Long? note:String? source:String phase:String? cycle:Int? saved:Boolean",
    "reminders" to "id:Long kind:String enabled:Boolean label:String nodeId:Long? minuteOfDay:Int? weekdayMask:Int? soundKind:String soundUri:String? vibrate:Boolean vibrationPattern:String channelVersion:Int",
    "rest_days" to "localDate:String",
).mapValues { (_, spec) ->
    spec.split(' ').associate { it.substringBefore(':') to it.substringAfter(':') }
}

private fun Fields.long(key: String) = getValue(key) as Long
private fun Fields.string(key: String) = getValue(key) as String
private fun List<Fields>.ids() = map { it.long("id") }.toSet()

internal fun List<Fields>.parentFirst(): List<Fields> {
    val children = groupBy { it["parentId"] }
    val result = children[null].orEmpty().toMutableList()
    var i = 0
    while (i < result.size) result.addAll(children[result[i++]["id"]].orEmpty())
    require(result.size == size)
    return result
}

private fun validateTimer(row: Fields) {
    val stored = TimerStateRow(
        id = row["id"] as Long,
        mode = row["mode"] as String,
        status = row["status"] as String,
        groupId = row["groupId"] as String?,
        runningSince = row["runningSince"] as Long?,
        accumulatedMs = row["accumulatedMs"] as Long,
        nodeId = row["nodeId"] as Long?,
        phase = row["phase"] as String?,
        cycle = (row["cycle"] as Long).toInt(),
        plannedEnd = row["plannedEnd"] as Long?,
        durationMs = row["durationMs"] as Long?,
        focusMs = row["focusMs"] as Long?,
        shortBreakMs = row["shortBreakMs"] as Long?,
        longBreakMs = row["longBreakMs"] as Long?,
        longEvery = (row["longEvery"] as Long?)?.toInt(),
        autoStart = row["autoStart"] == 1L,
        targetCycles = (row["targetCycles"] as Long?)?.toInt(),
        generation = row["generation"] as Long,
    )
    val state = stored.model()
    require(stored.id == 1L && state.row() == stored && state.generation >= 0)
    require(state.accumulatedMs in 0..(state.durationMs ?: Long.MAX_VALUE))
    require((state.status == TimerStatus.IDLE) == (state.groupId == null))
    require((state.status == TimerStatus.RUNNING) == (state.runningSince != null))
    require((state.setup.mode == TimerMode.POMODORO) == (state.phase != null))
    require(if (state.phase == null) state.cycle == 0 else state.cycle > 0)
    if (state.status == TimerStatus.WAITING_FOR_NEXT) require(state.phase != null)
    if (state.status == TimerStatus.RUNNING) {
        val since = requireNotNull(state.runningSince)
        require(since >= 0 && state.plannedEnd == state.durationMs?.let { Math.addExact(since, it - state.accumulatedMs) })
    } else if (state.status != TimerStatus.FINISHED) require(state.plannedEnd == null)
}

internal fun BackupImage.validate() {
    require(tables.keys == tableNames.toSet())
    fun rows(name: String) = tables.getValue(name)
    for ((table, data) in tables) {
        val fields = columnsByTable.getValue(table)
        val primary = when (table) {
            "task_completions" -> listOf("taskId", "localDate")
            "revision_items", "leaf_progress" -> listOf("nodeId")
            "rest_days" -> listOf("localDate")
            else -> listOf("id")
        }
        val seen = mutableSetOf<List<Any?>>()
        for (row in data) {
            require(row.keys == fields.keys && seen.add(primary.map { row[it] }))
            for ((key, type) in fields) {
                val value = row[key]
                require(when {
                    value == null -> type.endsWith('?')
                    type.startsWith("String") -> value is String
                    type.startsWith("Boolean") -> value == 1L || value == 0L
                    type.startsWith("Int") -> value is Long && value.toInt().toLong() == value
                    else -> value is Long
                })
                if (key == "id") require(value as Long > 0)
                if (key.endsWith("Date") && value != null) require(LocalDate.parse(value as String).toString() == value)
            }
        }
    }
    val nodes = rows("nodes").parentFirst()
    val seeds = nodes.mapNotNull { it["seedKey"] }
    require(seeds.size == seeds.distinct().size)
    val ids = nodes.ids()
    val lists = rows("checklists").ids()
    val tasks = rows("tasks").ids()
    for (row in tables.values.flatten()) {
        row["nodeId"]?.let { require(it in ids) }
        row["checklistId"]?.let { require(it in lists) }
        row["taskId"]?.let { require(it in tasks) }
    }
    for (row in rows("leaf_progress")) {
        val done = StudyStatus.valueOf(row.string("status")) == StudyStatus.DONE
        require(done == (row["completedAt"] != null))
    }
    for (row in rows("tasks")) {
        require(row.string("title").isNotBlank())
        Priority.valueOf(row.string("priority"))
        require(row["status"] == if (row["completedAt"] == null) "OPEN" else "DONE")
        row["dueMinute"]?.let { require(it as Long in 0..1439) }
        val repeat = Repeat.valueOf(row.string("rule"))
        if (repeat != Repeat.NONE) {
            require(row["dueDate"] == null && row["completedAt"] == null)
            val start = row.string("startDate")
            require(row["endDate"] == null || row.string("endDate") >= start)
            if (repeat == Repeat.WEEKLY) require(row.long("weekdayMask") in 1..127)
            if (repeat == Repeat.EVERY_N_DAYS) require(row.long("everyNDays") > 0)
        }
    }
    for (row in rows("revision_items")) {
        require(row.long("step").toInt() in revisionIntervals.indices)
        row["lastConfidence"]?.let { Rating.valueOf(it as String) }
    }
    for (row in rows("revision_log")) {
        if (row["rating"] != ENROL) Rating.valueOf(row.string("rating"))
        require(listOf("stepBefore", "stepAfter").all { row.long(it).toInt() in revisionIntervals.indices })
    }
    rows("timer_state").forEach(::validateTimer)
    val timer = rows("timer_state").singleOrNull()
    for (row in rows("sessions")) {
        val source = SessionSource.valueOf(row.string("source"))
        if (source == SessionSource.TIMER) TimerMode.valueOf(row.string("mode")) else require(row["mode"] == "MANUAL")
        row["phase"]?.let { TimerPhase.valueOf(it as String) }
        require(row.string("groupId").isNotBlank() && row.long("activeMs") > 0)
        require(Math.subtractExact(row.long("endAt"), row.long("startAt")) == row["activeMs"])
        if (row["saved"] == 0L) require(row["groupId"] == timer?.get("groupId"))
    }
    val smart = mutableSetOf<Kind>()
    for (row in rows("reminders")) {
        val kind = Kind.valueOf(row.string("kind"))
        require(kind == Kind.STUDY || (kind in setOf(Kind.STREAK, Kind.NUDGE, Kind.REVISION) && smart.add(kind)))
        require(row.long("minuteOfDay") in 0..1439 && row.long("channelVersion") > 0)
        row["weekdayMask"]?.let { require(it as Long in (if (kind == Kind.STUDY) 0L else 1L)..127L) }
        require(row["soundKind"] in setOf("DEFAULT", "PICKED", "SILENT"))
        if (row["soundKind"] == "PICKED") require(row.string("soundUri").isNotBlank())
    }
    val weeks = rows("rest_days").map { LocalDate.parse(it.string("localDate")).with(java.time.DayOfWeek.MONDAY) }
    require(weeks.size == weeks.distinct().size)
    for ((key, value) in settings.asMap()) when (key.name) {
        "theme" -> ThemeChoice.valueOf(value as String)
        "timer_mode" -> TimerMode.valueOf(value as String)
        "recent_timer_nodes" -> (value as String).split(',').forEach { require(it.toLong() in ids) }
        "timer_node", "last_topic_id" -> require(value in ids)
        "weekly_rest" -> require(value as Int in 0..1)
        "countdown_seconds" -> require(value as Int in 1..Countdown.MAX)
        else -> if (value is Int) require(value > 0)
    }
}
