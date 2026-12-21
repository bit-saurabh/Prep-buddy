package com.prepbuddy.app.domain

internal data class Conditions(
    val due: Int = 0, val studiedMs: Long = 0, val threshold: Int = 30, val streak: Int = 0, val rest: Boolean = false,
) {
    val remaining get() = threshold - studiedMs / MINUTE_MS
    fun reason(kind: Kind): String? = when {
        kind == Kind.REVISION && due <= 0 -> "NO_DUE_ITEMS"
        kind == Kind.NUDGE && studiedMs > 0 -> "ALREADY_STUDIED"
        kind != Kind.STREAK -> null
        remaining <= 0 -> "THRESHOLD_MET"
        rest -> "REST_DAY"
        streak <= 0 -> "NO_STREAK"
        else -> null
    }
    fun title(r: Reminder) = when (r.kind) {
        Kind.REVISION -> "$due revisions due today"
        Kind.STREAK -> "$remaining min left to keep your streak"
        Kind.STUDY -> r.label.ifBlank { r.kind.title }
        else -> r.kind.title
    }
}
