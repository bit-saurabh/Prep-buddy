# Phase 3 · Part B · Session history and manual sessions · 0.5.1 (10)
## Scope and rules
Owner authorized Part B only. Step 0 read only AGENTS and checkpoint. Stop for RESUME if A incomplete. Git status, incremental build + unit tests and two-line Review of Part A done.
Use v1 continuous focus intervals grouped by groupId, preserving pauses. Stop and propose any necessary migration. No notifications, alarms, permission work or Part C. Original signing, increase versionCode.
M1 extend splitByDay and Today. Domain + repository day, range, subject and Unassigned totals, group active sums. Fake-clock tests for pauses, groups, midnight, multiple days, DST, filters, empty and large ranges.
M2 Timer | History like Tasks | Checklists, no back link. Lazy 30-day pages, Load earlier, friendly daily headers + total. Show range, active duration, path/Unassigned, Timer/Manual, details. Existing subject picker and Clear filter. No sessions yet / No sessions match this filter. 48dp, floating bottom-right action and list padding.
M3 + Session with date, times across midnight, topic picker or Unassigned and optional note. Pure tests and errors for nonpositive, future, >16h and named overlap (touching OK). Edit all for manual or single timer interval, metadata only across multi-interval group. Delete group with snackbar Undo. Private added/edited/deleted events.
Handoff single full gate, verify signed debug APK path and SHA-256. X300 Update, previous durations, pause grouping, DSA yesterday 23:50 to today 00:10 (10 each), edit to today 00:05 (5), filter/clear, reject clash, delete/Undo/delete. Stop.
No clean, no long logs/polling, filtered tests per change, keep existing tests and update labels, small UI smoke tests, stop on second same failure. Gate assembleDebug/testDebugUnitTest/assembleDebugAndroidTest/lintDebug. Stop + record 5 min lint stall. Retry only failures then gate once more. APK file copy only. No device tooling.
Overwrite checkpoint before and after each milestone, <50 lines. Commit once immediately after tests (WIP Mx if low). Record hash and next action. Log ~8 lines each in progress.md incl. Not verified. No rewrites.
## Milestones
- M1 Aggregation and Timer Today — in progress · pending
- M2 History tab and details — not started · pending
- M3 Manual sessions, edit, delete and Undo — not started · pending
- M4 Handoff — not started · pending
## Now
M1 · Aggregation and Timer Today
- Extend existing day splits and group intervals.
- Add Room reads and share totals with Timer.
- Test boundaries, filtering and volume.
## Uncommitted work
Yes — Part A review and checkpoint.
## Next action
Implement shared session summaries and use them in Today.
## Decisions
- Explicit Part B authorization supersedes the old part cap. Part A phone results remain open.
## Not verified yet
M1 onward, instrumentation execution and all phone checks.
