# Phase 3 · C+D · Streaks, goals, alarms and notifications · 0.6.0 (11)
## Scope and rules
Step 0 read AGENTS and checkpoint only, B complete, git status + incremental unit build and two-line review done. No APK, assembly or lint until M7. No clean, long logs or polling. Filter tests per change, retain tests and update changed UI labels. Stop on second identical test failure.
Room v1 only. Stop and propose any required migration. Reuse B session aggregation for all minutes. No INTERNET, foreground service, Part E or widget. Keep original signing. No device tooling. File-copy APK only.
M1 threshold 30 configurable, current through today or yesterday, all-time longest, one optional rest per Monday week including future days this week. Qualifying wins. Home streak card to six-month Canvas heatmap and daily sessions/mark/unmark. Test boundaries, edits and recalculation.
M2 daily 240 min and optional weekly goals from Settings/Home. Rings then streak, Start studying (idle last subject), existing cards. Test zero, unset, Monday and overflow.
M3 first PLAN Notifications and alarms ≤40 lines with current API 37 docs, failure cases and duplicate guard. POST_NOTIFICATIONS, USE_EXACT_ALARM, SCHEDULE through 32, boot and vibrate. In-context explanation/request. Six channels versioned by sound/vibration. One next alarm per reminder, setAlarmClock with show intent for study/timer, exact idle for others.
Cold idempotent fire/boot/update/time/zone receivers. Recompute on start/settings. Private scheduled/due, fired, suppressed/reason, posted, denial and reschedule events. Test scheduling, API branches, suppression.
M4 Settings Reminders multiple study labels, weekdays, optional subject, time. Off defaults revision 08, nudge 18, risk 21. System/picked/silent and vibration. Recheck database at fire: due count, zero study, active streak below threshold without rest and minutes remaining. Route taps Revise/Timer/Streak. Test conditions.
M5 exact countdown/phase end once across concurrent opens, rearm auto, cancel on pause/stop. Ongoing chronometer countdown or elapsed, static paused, repository Pause/Resume/Stop, repost on open and remove when done. Test decisions and duplicates.
M6 reliability live permission, exact access, battery and last fire with safe settings links. Generic unreadable vivo toggles. Real immediate notification and 1 minute alarm tests logged. Diagnostics events and scheduled count.
M7 bump version. Single gate assembleDebug/testDebugUnitTest/assembleDebugAndroidTest/lintDebug. Stop and log 5 min lint stall. Retry failures only then gate. Signed APK path, SHA-256 and ~14 X300 checks: update, both tests first, study +3, locked countdown 2 once, 1/1 phases, controls, revision/nudge ±study, streak/rest, goals, reboot +5.
Overwrite checkpoint before and after milestones ≤80 lines. Commit once immediately after tests (WIP Mx if low). Log ~8 lines each incl Not verified. Stop after M7.
## Milestones
- M1 Streaks and heatmap — done · d2031e3
- M2 Goals and Home — done · f4a40f5
- M3 Notification foundation — done · cde30a9
- M4 Reminder controls and conditions — done · aee9d97
- M5 Timer alerts and actions — done · be54d31
- M6 Reliability and Diagnostics — done · 9fa35b0
- M7 0.6.0 handoff — done · 8d77442
## Now
Complete · stopped after M7
- Completed the gate with 122 passing tests
- Verified signer, version and SHA-256 in progress.md
- Recorded X300 checklist in docs/TASKS.md and stopped.
## Uncommitted work
Yes — only this post-commit checkpoint with the new hash.
## Next action
Stop here and await the owner’s X300 results.
## Decisions
- Owner authorized C+D only. Earlier device gates remain open.
- Rest setting enables zero or one mark. Existing marks persist. Streaks and goals use saved focus.
- Only the committed Room phase transition posts. Power loss between commit and notify can lose an alert. No foreground service.
## Not verified yet
Instrumentation execution, X300 update, permissions, lock, alert count, sound, chronometer actions, conditions and reboot. Earlier phone gates remain open. AndroidX skipped two lifecycle lint checks.
