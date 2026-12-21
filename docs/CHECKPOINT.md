# Phase 3 · E+F+X · UI fixes, alarms, stats, backup and widget · 0.7.0
## Scope and rules
Step 0 complete. C+D checkpoint done, status clean, incremental unit tests passed. Only E+F+X authorized. No Phase 4.
No schema edits without approval (stop and propose migration, drop Once if necessary). Reuse session aggregator for minutes. Existing theme, both palettes, 48dp, large fonts. Preserve signing. No device tools, no changes to study material or instruction.md.
Overwrite before and after each milestone. One commit per milestone immediately after filtered tests, log ~8 lines incl Not verified. WIP Mx if low budget. No clean, polling, long logs, assembly or lint before M7. Keep tests, adapt changed labels. Stop on second identical test failure or widget blocker.
M1 idle countdown only: replace presets and input with snap LazyColumn H:M:S 0–23/59/59, highlighted, accessible step, zero disabled. Remember last used DataStore 25:00 default. Pure conversions and smoke.
M2 verify API 37 docs in PLAN, replace low channel with silent default, public ongoing standard chronometer, short state/title/actions and alerts, repost correctly, Reliability lock settings and OriginOS note. Test decisions.
M3 Timer | Alarms | History. Padded floating + Alarm, empty action, summary/next, enabled, editor with repeat chips/quick choices including Once, label/subject/sound/vibration, delete undo. Move out of Settings, smart link. Consent, reschedule, event log, subject tap. Fake clock/duplicate tests.
M4 Home Stats with navigable Day/Mon Week/Month, range, total/average, accessible tappable Canvas hourly/daily time, subjects, daily task/topic/revision completions. Test boundaries, empty, midnight, averages and recurrence.
M5 Settings Backup SAF versioned JSON all Room except event_log + all DataStore. Validate whole file incl versions/references/counts, summary confirm, verified automatic private copy, last 3 restore/export. Atomic replacement, refresh/reschedule, private events. Test full roundtrip, invalid inputs and failures. No launch recovery.
M6 FIRST Widget PLAN ≤30 lines. One responsive Glance compact/wide with app colours, Home, streak/today/week/Running, idempotent last subject stopwatch Start or save Stop. Log actions/refresh after timer, session edits, rest/threshold, midnight, boot/update, periodic. Test snapshot, reasons, duplicates. Stop on blocker.
M7 raise code and version, one full gate assembleDebug/testDebugUnitTest/assembleDebugAndroidTest/lintDebug. Stop/log lint stall >5m. Retry failures only then gate. Verify original signature, path and SHA-256. Short X300 checklist only changes incl 4h goal/1h session, disposable restore and force-stop. Stop.
## Milestones
- M1 Countdown wheels — done · 3060d70
- M2 Lock-screen timer notification — done · d73ffed
- M3 Alarms tab — done · 8a21521
- M4 Stats — done · 7319721
- M5 Backup and restore — done · 43f6ed0
- M6 Glance widget — done · 7731981
- M7 0.7.0 handoff — done · P3-EFX-M7: verify and hand off the signed 0.7.0 update
## Now
Complete · stopped at M7
- Passed the single gate with 138 tests.
- Verified original signer, version and SHA-256 in progress.md.
- Recorded six phone checks in docs/TASKS.md.
## Uncommitted work
No — handoff commit includes code, verification and checklist.
## Next action
Stop and await phone evidence.
## Decisions
- Room v1 unchanged. Once uses a zero study weekday mask. Alarm taps preselect without interrupting active or unsaved sessions.
- Public ongoing notifications may show study titles. Earlier phone gates remain open.
- Backup excludes derived alarm ledger and event_log. Settings publication waits for the Room commit. No crash recovery.
- Stats excludes ENROL and averages across every calendar day.
- Widget shows saved minutes. Active timers can stop, and paused, waiting or short unsaved sessions open Timer for review.
## Not verified yet
Android instrumentation execution and owner checks on the X300 (update, wheels, lock screen, alarms, Stats, SAF and widget). Earlier device gates open. AndroidX skipped two lifecycle lint checks.
