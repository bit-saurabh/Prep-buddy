# Ordered delivery checklist

All items below are future work. Apply AGENTS.md checks to each code task, log evidence and commit each ID separately. At each phase start review the last phase and re-run its build, tests and available smoke checks. Record any missing device evidence.

## Phase 2 · Core build

- [ ] **P2-01** Room v1, KSP, manual container and repositories. Check exported schema against PLAN, DAO transactions, indexes and foreign keys on device.
- [ ] **P2-02** Asset copy, parser, first import and Settings re-sync action. Unit-test fences, duplicates, empty and jumped levels. Import the approved files twice on device and compare counts, titles, archives and saved progress.
- [ ] **P2-03** Subject tree editing, leaf states and progress bars. Test weighted leaf counts, timestamps, reorder, bulk confirmation and undo. Relaunch and inspect persisted totals.
- [ ] **P2-04** Tasks, recurrence, filters and reusable checklists. Test daily, weekdays and N-day rules across month/year boundaries, missed ticks and inclusive ends. Exercise overdue highlighting, reset, copy and undo.
- [ ] **P2-05** Revision policy, enrolment, due list and history. Test all ratings at every step, clamping, overdue dates, skipped ratings and first completion. Verify log and due order after restart.
- [ ] **P2-06** System/light/dark selection with DataStore. Switch all modes, rotate, restart and check contrast and font scaling.
- [ ] **P2-07** Home progress and due revisions only. Change a leaf and complete a revision, verify both Home values and navigation.
- [ ] **P2-08** Settings basics and entry points. Verify persistence, auto-enrol switch, read-only intervals and repeat re-sync without lost data.

Gate requires green unit tests and owner phone checks of prefilled subjects, marks, recurring ticks, due revisions and dark mode.

## Phase 3 · Time and platform

- [ ] **P3-01** Persisted stopwatch, countdown and Pomodoro engine. Test pause/resume, elapsed bounds, phase targets and missed transitions with fake time. Reopen mid-run and compare elapsed time.
- [ ] **P3-02** Session assignment, focus intervals, history and manual edits. Test splitByDay across midnight, exact boundaries, multiple days, pauses and DST. Check short-session prompt, subject filter and grouped totals.
- [ ] **P3-03** Alarms, permissions, notifications, receivers and Vivo guidance. Test conditional checks, denied permissions and idempotent scheduling. Verify screen-off alerts, channel changes, actions and reboot recovery.
- [ ] **P3-04** Streak, rest dates and heatmap. Test empty history, threshold edits, weekly limits, midnight and rest bridges. Tap a day and compare its sessions.
- [ ] **P3-05** Goals, rings, remaining Home cards and Stats. Test Monday/month boundaries and optional weekly goal. Compare charts and completions to known history.
- [ ] **P3-06** Versioned SAF backup and restore. Unit-test export/wipe/import equality, malformed input and incompatible versions. Check cancel, recovery and replacement using disposable data.
- [ ] **P3-07** Glance widget last. Test both sizes and themes, body link, start/stop, Running, saved totals, midnight, boot and fallback. Stop and report failure and options if blocked.

Gate requires correct elapsed time after 10 locked minutes, working alarms, correct streak and heatmap and a widget refresh after saving.

## Phase 4 · Verification and hardening only

- [ ] **P4-01** Audit against instruction.md and PLAN.md. Map each requirement to evidence or a gap in docs/GAPS.md.
- [ ] **P4-02** Fill test gaps. Run all unit and connected suites including migrations when applicable. Check reports for skips and failures.
- [ ] **P4-03** Run lint, fix real issues and re-run lint and regression tests. Explain remaining warnings.
- [ ] **P4-04** Write docs/DEVICE-TEST.md with steps and expected outcomes. Cross-check screen off 10+ minutes, swipe away, reboot mid-timer, battery saver alarms after reboot, midnight sessions/streak/recurrence, widget after save and force-stop, theme switching, full seed performance, update survival and exact Vivo menu paths.
- [ ] **P4-05** Reproduce and fix discovered bugs, one scoped commit per issue with regression evidence. Re-run affected device steps.
- [ ] **P4-06** Write docs/TEST-REPORT.md with environment, tested/passed, known broken and unverified cases. Reconcile against suite output and owner results.
- [ ] **P4-07** Produce locally signed release APK. Verify signature, install and update with the same key. Document key location and owner backup requirement, verify secrets are untracked and update report.

Gate requires the owner to run DEVICE-TEST.md personally and use the app daily for a few days.
