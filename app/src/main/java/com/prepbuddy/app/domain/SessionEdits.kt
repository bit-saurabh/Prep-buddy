package com.prepbuddy.app.domain

import java.time.*

internal data class SessionDraft(
    val startAt: Long, val endAt: Long, val nodeId: Long? = null, val note: String? = null,
)

internal sealed interface SessionIssue {
    data object EndBeforeStart : SessionIssue
    data object Future : SessionIssue
    data object TooLong : SessionIssue
    data object FixedIntervals : SessionIssue
    data object Stale : SessionIssue
    data class Overlap(val clash: SessionInterval) : SessionIssue
}

internal fun overlappingSession(
    start: Long, end: Long, existing: List<SessionInterval>, except: String? = null,
): SessionInterval? = existing.firstOrNull {
    it.groupId != except && it.startAt < end && it.endAt > start
}

internal fun validateSession(
    draft: SessionDraft, now: Long, existing: List<SessionInterval>, original: SessionGroup? = null,
): SessionIssue? {
    // Existing timers can legitimately run longer than the manual limit. A metadata edit
    // does not create a new time span or fill any breaks inside the group.
    if (original != null && original.startAt == draft.startAt && original.endAt == draft.endAt) return null
    if (original != null && original.intervals.size > 1) return SessionIssue.FixedIntervals
    if (draft.endAt <= draft.startAt) return SessionIssue.EndBeforeStart
    if (draft.endAt > now) return SessionIssue.Future
    if (draft.endAt - draft.startAt > 16 * 60 * MINUTE_MS) return SessionIssue.TooLong
    return overlappingSession(draft.startAt, draft.endAt, existing, original?.id)?.let(SessionIssue::Overlap)
}

internal data class SessionTimes(val date: LocalDate, val start: LocalTime, val end: LocalTime) {
    val endDate: LocalDate get() = if (end < start) date.plusDays(1) else date

    // Moving the start of a saved overnight entry past midnight keeps its original end date.
    fun changeStart(value: LocalTime, anchorEnd: LocalDate?): SessionTimes {
        val moveToEndDate = anchorEnd == date.plusDays(1) && endDate == anchorEnd && value < end
        return copy(date = if (moveToEndDate) endDate else date, start = value)
    }

    fun draft(zone: ZoneId, nodeId: Long?, note: String?, original: SessionGroup?): SessionDraft? {
        // Reject nonexistent wall times. Preserve which side of a DST overlap an unchanged timer used.
        fun resolve(day: LocalDate, time: LocalTime, previous: Long?): Long? {
            val local = day.atTime(time)
            val offset = previous?.let { Instant.ofEpochMilli(it).atZone(zone).offset }
            val moment = ZonedDateTime.ofLocal(local, zone, offset)
            if (moment.toLocalDateTime() != local) return null
            return moment.toInstant().toEpochMilli()
        }
        return SessionDraft(
            resolve(date, start, original?.startAt) ?: return null,
            resolve(endDate, end, original?.endAt) ?: return null,
            nodeId, note?.trim()?.ifEmpty { null },
        )
    }
}
