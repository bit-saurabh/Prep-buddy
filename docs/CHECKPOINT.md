# Phase 3 · Part A · Timer engine · 0.5.0 (9)
## Scope and rules
Owner authorized only M1–M4. Stop after M4, no Part B, alarms, notifications or permissions.
Step 0 only AGENTS, latest progress, PLAN timer/session/event_log, instruction 4.4/7.2, git status, incremental build + unit tests. Stop on breakage, PLAN conflict or needed migration. Preserve schema, signing and studies.
M1 pure elapsed from timestamps (clamp rollback), idle/running/paused/finished/waiting, stopwatch/countdown/planned ends, Pomodoro 25/5/15 every 4, optional target and auto. Fake-clock tests incl. duplicate/missed phases, pause, midnight and DST.
M2 singleton timer_state start/pause/resume/stop-save/discard. Focus-only draft rows per interval and group. Configurable minimum 1 min, confirm discard. DataStore defaults, app open/resume reconcile, private transition/result events, fake-clock tests.
M3 themed accessible tab, 15/25/45/60/custom, Pomodoro sheet, recent/last/unassigned picker, notes Study this topic preselection only, redraw-only ticker, controls, keep awake opt-in, splitByDay Today and one-time Finished length.
M4 one full gate, verify original signature, APK path and SHA-256. X300 update, locked stopwatch 10 min, pause 30s, save/Today, locked 2 min countdown, 1/1 auto for 5 min, notes and Diagnostics.
No clean, no long logs/polling, filtered tests per change, keep existing tests, stop on second same failure. End gate assembleDebug, testDebugUnitTest, assembleDebugAndroidTest, lintDebug (stop + record 5 min stall). No device tooling. Fix failures, rerun only failures then the gate once. Use APK file copy only.
Overwrite checkpoint before and after each milestone. Commit once immediately after targeted tests, WIP Mx if low. Keep under 50 lines, plans to 3 lines, decisions to 5, one next action. Log ~8 lines each in progress.md incl. Not verified. Never rewrite history.
## Milestones
- M1 Pure timer and day splits — done · 034a32e
- M2 Room, defaults, events and ViewModel — done · 3a143af
- M3 Timer tab and notes shortcut — done · f5efd5b
- M4 Gate, signature and handoff — done · HEAD (P3-A-M4)
## Now
Complete · stopped after M4
- Combined gate passed. All 89 local tests passed, Android tests built, lint 0 errors with 1 existing warning.
- Verified original signer and 0.5.0 (9). APK and SHA-256 in progress.md.
- X300 checks recorded in docs/TASKS.md. Part B has not started.
## Uncommitted work
Yes — M4 handoff documentation and checkpoint awaiting the milestone commit.
## Next action
Stop here and await the owner’s X300 results.
## Decisions
- Explicit Phase 3 Part A scope supersedes the older phase cap. Previous phone results remain open.
- Manual Pomodoro waits at the next phase. A target ends at the final focus boundary.
- Apply the save minimum to combined group focus. Short stops keep drafts for confirmation. Finished stays until acknowledged.
- Notes preselect the next session without changing a live timer. Screen-on is scoped to Timer.
## Not verified yet
Android instrumentation execution, real X300 update, locked timing, screen-on behavior, clipboard and prior phone gates. AndroidX skipped two lifecycle lint checks.
