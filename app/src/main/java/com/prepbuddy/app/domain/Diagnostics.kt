package com.prepbuddy.app.domain

import java.time.Instant

internal const val EVENT_LIMIT = 200

internal data class DiagnosticEvent(
    val id: Long, val occurredAt: Long, val type: String, val kind: String? = null,
    val dueAt: Long? = null, val reason: String? = null,
)

// The clock can move backwards. The generated ID reflects insertion order.
internal fun recentEvents(events: List<DiagnosticEvent>) = events.sortedByDescending { it.id }.take(EVENT_LIMIT)

internal data class ChannelCounts(val total: Int, val blocked: Int)

internal data class SystemStatus(
    val notifications: Boolean? = null,
    val exactAlarms: Boolean? = null,
    val optimized: Boolean? = null,
    val channels: ChannelCounts? = null,
    val scheduled: Int? = null,
) {
    private fun Boolean?.label(yes: String, no: String) = when (this) {
        true -> yes
        false -> no
        null -> "not available"
    }

    val rows get() = listOf(
        "Notification permission" to notifications.label("Allowed", "Denied"),
        "Notification channels" to (channels?.let { "${it.total} total · ${it.blocked} blocked" } ?: "not available"),
        "Exact alarms" to exactAlarms.label("Allowed", "Denied"),
        "Battery optimization" to optimized.label("Enabled", "Exempt"),
    ) + listOfNotNull(scheduled?.let { "Scheduled alarms" to it.toString() })
}

// Only known codes may cross the clipboard boundary. Never forward arbitrary database strings.
private val eventCodes = setOf("ALARM_SCHEDULED", "ALARM_FIRED", "ALARM_SUPPRESSED", "TIMER_STARTED",
    "TIMER_PAUSED", "TIMER_RESUMED", "TIMER_STOPPED", "TIMER_DISCARDED", "RECONCILE", "WIDGET_REFRESH",
    "SESSION_ADDED", "SESSION_EDITED", "SESSION_DELETED", "NOTIFICATION_POSTED", "PERMISSION_DENIED", "RESCHEDULE",
    "TEST_REQUESTED", "ONCE_DISABLED", "REMINDER_DELETED", "REMINDER_CHANGED",
    "BACKUP_EXPORT", "BACKUP_IMPORT", "BACKUP_RESTORE", "BACKUP_FAILED", "BACKUP_VALIDATED", "WIDGET_ACTION", "WIDGET_FAILED")
private val timerResult = Regex(
    "(UNCHANGED|CORRECTED) (IDLE|RUNNING|PAUSED|FINISHED|WAITING_FOR_NEXT)( (FOCUS|SHORT_BREAK|LONG_BREAK) [1-9][0-9]{0,9})?",
)
private val kinds = Kind.entries.map { it.name }.toSet()
private val reasons = setOf("DISABLED", "NO_DUE_ITEMS", "ALREADY_STUDIED", "PERMISSION_DENIED", "CHANNEL_BLOCKED",
    "OPEN", "SETTINGS", "BOOT", "UPDATE", "ZONE", "TIME", "ACCESS", "STALE", "POST_FAILED", "FIRED",
    "SCHEDULE_FAILED", "CLOCK", "INEXACT", "EXACT_IDLE", "NO_STREAK", "REST_DAY", "THRESHOLD_MET", "TIMER", "TEST",
    "IMPORT", "BACKUP_EXPORT", "BACKUP_IMPORT", "BACKUP_RESTORE", "BACKUP_VALIDATED", "RESCHEDULE", "START", "STOP", "REVIEW") + WidgetReason.entries.map { it.name }

internal fun diagnosticReport(version: String, build: Int, status: SystemStatus, events: List<DiagnosticEvent>) =
    buildString {
        appendLine("Prep Buddy $version (build $build)")
        status.rows.forEach { (label, value) -> appendLine("$label · $value") }
        appendLine("Events (newest first, UTC)")
        if (events.isEmpty()) appendLine("No events yet")
        for (event in recentEvents(events)) {
            append("#${event.id} ${Instant.ofEpochMilli(event.occurredAt)} ")
            append(event.type.takeIf { it in eventCodes } ?: "EVENT")
            event.kind?.takeIf { it in kinds }?.let { append(" · $it") }
            event.dueAt?.let { append(" · due ${Instant.ofEpochMilli(it)}") }
            event.reason?.takeIf {
                it in reasons || (event.type == "RECONCILE" && event.kind == "TIMER" && timerResult.matches(it))
            }?.let { append(" · $it") }
            appendLine()
        }
    }.trimEnd()
