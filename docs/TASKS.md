# Ordered delivery checklist

Section 15 of instruction.md governs this checklist. Follow AGENTS.md for one commit and a section 11 entry per task. Review the preceding phase at each gate. Checked items mean local verification only. Phone checks stay open until the owner reports them. For each task report actual local commands, results, failures and everything that could not run. Keep owner results separate from automated checks. Compile the instrumentation APK where applicable. Android instrumentation is unavailable here. Record local Room/DAO simulations separately. A successful build or manual UI check cannot establish those results.

## Requirements carried through every build

- Keep the single stable signing key outside the repo. Debug and release share the signer pinned in app/build.gradle.kts. Raise versionCode on delivery, verify the certificate against the original, and supply the APK path and SHA-256. The owner installs by file copy only. No debugging bridge or emulator.
- P2-01 creates event_log. P2-09 adds Settings → Diagnostics with Copy, live permission/channel status and the last 200 events. Event producers wait for Phase 3.
- P2-02 uses seedKey only. Preserve matching rows and manual edits. Archive missing keys and start different keys fresh. P2-03 discards a former leaf's independent state when it gains a child and derives parent values from active leaves.
- P3-03 uses USE_EXACT_ALARM on 33+ without a prompt. Cap SCHEDULE_EXACT_ALARM at 32 for Android 12/12L only. P3-06 validates the whole backup, confirms replacement, writes and verifies an automatic safety file and switches all stores atomically. A failure before replacement must preserve current data.

## Phase 1 owner check

Use the [file-copy procedure](SETUP.md#install-by-file-copy) on the vivo X300, Android 17 and OriginOS 7. These steps are pending owner verification.

- [ ] Copy the new app-debug.apk to Download, open it in the file manager and choose Update over the first shell or Install on a new phone. Expect success without uninstalling. Long-press Prep Buddy → App info and look for version 0.1.1. Report which install path you used.
- [ ] Tap Open. Expect **Prep Buddy**, Home selected and “This screen is a placeholder.” No permission request should appear.
- [ ] Tap Subjects → Tasks → Revise → Timer → Home. After each tap expect the matching heading and highlighted tab, the placeholder and no crash.
- [ ] Swipe the app away from Recents and reopen from the book icon. Expect Home and five readable labels. Report any clipping or wrong destination with a screenshot.
- [ ] Review PLAN.md, back up the private signing files as described in SETUP.md and report pass/fail or skipped for each phone step. The owner decisions in section 15 replace the old questions. Wait for the owner before starting Phase 2.

## How to use later checks

Only perform a row when that phase's APK includes its screen. Use Update and keep app data. For failed checks record the APK version, actual steps, expected and observed times, screenshots and, when available, Settings → Diagnostics → Copy. Review copied text before sharing it. Rows marked “Owner, unrun” are phone checklists. Tests under “Local” are also pending until recorded in progress.md.

## Phase 2 · Core build

For Part A use the [vivo X300 update, progress and persistence checklist](PART-A-CHECK.md). Checked boxes record local verification only. Part A+ is P2-04 only. The later tasks have been renumbered.

- [x] **P2-01** Build Room v1, KSP, repositories and the manual container, including event_log. **Local** — compare exported schema, compile DAO and transaction tests, and exercise the cap with 201 events including identical timestamps and clock rollback. Expect IDs 2–201. **Owner, unrun** — open the updated shell twice. Expect no startup error. Internal keys, pruning and transactions cannot be verified visually.
- [x] **P2-02** Bundle only 01–08 and import or re-sync by seedKey. **Local** — test fences, empty/jumped headings, duplicates, title cleanup, unchanged keys, archive/removal, new keys with no transfer and two imports of the full corpus. **Owner, unrun after P2-03** — open Subjects and count topics by module. Expect 28, 13, 14, 13, 16, 17, 17 and 15. Open Settings → Re-sync twice. Expect 8 subjects, 133 topics, clean titles and no reference documents or duplicates.
- [x] **P2-03** Tree edits, derived progress and undo. **Local** — test leaf-only totals, adding the first child, timestamps and bulk undo. **Owner, unrun** — on untouched DSA mark Arrays done. Expect 1/28. Re-sync and reopen. Expect Arrays still done. Confirm bulk completion and tap Undo. Expect the earlier count. Add a test topic, give it a child and mark that child done. Expect the branch to count only its child.
- [x] **P2-04** Offline Topic reader from bundled assets, matched by seedKey. **Local** — test same-level and higher boundaries, nested content, fences, empty sections, duplicates, actual notes, status changes, custom topics and return position. Compare v1 schema and signer. **Owner, unrun** — follow the [vivo X300 Part A+ checklist](PART-A-PLUS-CHECK.md) for file-copy update, retained progress, reading, scrolling, rotation and font scaling.
- [x] **P2-05** Tasks, recurrence, filters and checklists. **Local** — test recurrence boundaries, Today, dated ticks, reopen, reset, copy and undo. **Owner, unrun** — follow [Part B1 tasks and checklists](PART-B1-CHECK.md) on the X300.
- [x] **P2-06** Revision scheduling, due list, notes and history. **Local** — test every step and rating, clamping, due order, backfill marker, opt-out and exact bulk undo. **Owner, unrun** — follow [Part B1 revision and rollover checks](PART-B1-CHECK.md). Existing Done leaves start due today. New ones start due tomorrow. While a test clock is advanced, only look at screens. Restore automatic time before any writes.
- [x] **P2-07a** B2a theme system, System/Light/Dark with DataStore. **Local** — contrast, selection and recreation. **Owner** — compare all screens and system mode on the X300.
- [x] **P2-07b** B2a task panes, topic links, checklist controls and friendly dates. **Local** — grouping, filtering, picker, copy protection and navigation. **Owner** — check the same flows with real data.
- [x] **P2-07c** B2a cross-screen UI, large fonts and 0.3.1. **Local** — both palettes, touch sizes, navigation, reader, build, tests, instrumentation compilation, lint, schema and signer. **Owner** — follow the [B2a update and visual checklist](PART-B2A-CHECK.md).
- [x] **P2-07d** B2b Tasks header. **Local** — underline tabs, priority icon, first-chip bounds, title count and checklist actions. **Owner** — check the header and switch panes on the X300.
- [x] **P2-08** Home dashboard with app name, Settings, date, progress and breakdown, Tasks today including overdue, Revisions due, Continue studying, next three dated open tasks, View all and Add task. **Local** — test aggregation, live updates, editor, restored panes, last-topic path and shortcuts. **Owner** — compare Home counts and headings with Subjects, Tasks and Revise. Open notes again from Home and verify edits after reopening.
- [x] **P2-09** Settings and Diagnostics, version 0.4.0 (7). **Local** — verify DataStore, automatic and manual revision behavior, 200-event cap and order, live status rows, empty state, restricted Copy format and app signing. **Owner, unrun** — use the [ten-step B2b checklist](PART-B2B-CHECK.md) for all three tasks.

Gate requires passed local tests and owner confirmation of the subject, task, revision, theme and Diagnostics steps.

### Phase 2 close-out fixes · 0.4.1 (8) · vivo X300 checks pending

1. [Copy the APK](SETUP.md#install-by-file-copy) to Download, open it and choose Update over the existing app without uninstalling.
2. Open a Not started leaf topic and leave it visible for about 12 seconds. Expect In progress and “Marked In progress”.
3. Tap Undo. Expect Not started to remain after another 12 seconds on the same screen.
4. Open a Done topic for about 12 seconds. Expect Done to stay unchanged.
5. In Tasks and Checklists, check that the list runs behind the floating button with no blank band. Scroll to the end and check the last row clears the button.
6. Open Revise → Due. With no enrolments expect Browse subjects. With only future reviews expect the next date and count. Tap an Upcoming entry to open its notes.

## Phase 3 · Time and platform

### Part A · Timer engine · 0.5.0 (9) · vivo X300 checks pending

Use [file copy](SETUP.md#install-by-file-copy) and the hash in [progress.md](../progress.md). Run these checks on the same local day with the one-minute save minimum. This build has no timer alerts.

1. Copy `app/build/outputs/apk/debug/app-debug.apk` to Download. Tap the file, choose **Update**, then **Open**. Check an existing task and topic. On an install conflict stop and report the exact installer text and installed version. Keep the app and its data.
2. Open Timer, note **Today**, select Stopwatch and start alongside a reference clock. Lock for 10 minutes, unlock and compare. Expect about 10 minutes elapsed.
3. Tap **Pause** for 30 seconds. Expect no change. Tap **Resume** and let it run for another minute. Expect about 11 minutes, excluding the pause.
4. Tap **Stop**. Expect **Finished**, **Session saved** and an increase of about 11 min in Today. Tap **Done**. The total should stay put.
5. Choose Countdown → Custom, enter 2 and tap Apply → Start. Lock for 3 minutes. Unlock and open Timer. Expect **Finished**, 02:00 saved and Today up exactly 2 min. Tap Done, leave and return. Expect no second finish or extra minutes.
6. Open Pomodoro options. Set focus and short break to 1 min each, long break every 4 cycles, auto-start on and target blank. Apply, start and lock. Return just after 5 minutes, before minute 6. Expect short break, cycle 3. Tap Stop during that break. Expect 3 min saved and counted once. Tap Done.
7. In Subjects → DSA patterns → Arrays, tap **Study this topic**. Expect Timer with Arrays selected and **Start** available. It should stay idle.
8. Open Home → Settings → Diagnostics. Check for TIMER_STARTED, TIMER_PAUSED, TIMER_RESUMED, TIMER_STOPPED and RECONCILE results. Report any mismatch with the step, screenshot and copied Diagnostics.

### Part B · Session history · 0.5.1 (10) · vivo X300 checks pending

Use [file copy](SETUP.md#install-by-file-copy) and the SHA-256 in [progress.md](../progress.md). Run after 00:10 with the test interval free. Compare changes against the original daily totals.

1. Copy `app/build/outputs/apk/debug/app-debug.apk` to Download. Open it and choose **Update**. Expect existing data to remain. On an installer conflict, keep the existing app and data and report the exact text and installed version.
2. Open **Timer → History**. Check the times and active durations of earlier timer sessions. Use **Load earlier** for dates beyond 30 days.
3. Open a timer session that had a pause. Expect one entry for that day, each focus interval in details and no paused time in the total. Tap **Close**.
4. Tap **+ Session**. Set the start date to yesterday, start 23:50, end 00:10. Tap **Unassigned → Select subject → DSA patterns → Select topic → Whole subject**. Save. Expect 10 additional minutes on each day and a Manual label.
5. Open the test entry → **Edit**. Change Start to 00:05, check the start date is today and Save. Expect only 5 additional minutes today and yesterday back to its original total.
6. Tap **Filter by subject → DSA patterns**. Expect only DSA sessions and totals. **Clear filter** restores all subjects.
7. Try **+ Session** today from 00:06 to 00:09. Expect a refusal naming the conflicting Manual session. Cancel. Totals should be unchanged.
8. Open the test entry → **Delete**. Tap **Undo** and expect the entry and its five minutes back. Delete it again and let Undo expire. Verify History and Timer → Today return to the original totals.

### Parts C+D · 0.6.0 (11) · vivo X300 checks pending

Use [file copy](SETUP.md#install-by-file-copy) and the hash in [progress.md](../progress.md). Set test times one at a time. Save the original settings to restore afterward.

1. Copy `app/build/outputs/apk/debug/app-debug.apk` to Download. Choose **Update**, open Prep Buddy and check your sessions. Keep the app and data on any failure and report the installer text.
2. In Home → Settings → Make reminders reliable, check notification access, exact alarms, battery status and last fire. Read the OriginOS checklist. The app cannot see vendor switches.
3. Tap **Send a test notification now** and allow notifications when prompted. Expect one immediate test. If blocked, use Notification settings and retry.
4. Tap **Test alarm in 1 minute**, lock and wait. Expect one alert. Reopen Reliability and check Last alarm fired.
5. In Settings → Reminders, add a named study alarm three minutes ahead for today’s weekday with a subject, sound and vibration. Lock. Expect the alert. Tap it to open Timer with the subject selected.
6. Start a two-minute Countdown and lock past its end. Expect one alert only. Open Timer, verify Finished and 02:00 saved, tap Done and reopen. No repeat.
7. Set Pomodoro to one minute focus, one minute short break, auto-start on and target two. Lock. Expect phase alerts at minutes one and two, then a finish at three. Expect two focus minutes.
8. Start Stopwatch. After one minute tap Pause in the notification. Expect a frozen time. Resume, then Stop from the notification. Expect a saved session and no ongoing notification.
9. Set Revision two minutes ahead. Expect the due count and a tap to open Revise only with due items. With zero due check Diagnostics for NO_DUE_ITEMS.
10. Set the nudge two minutes ahead after studying. Expect ALREADY_STUDIED in Diagnostics. Repeat on a day before studying. Expect a notification opening Timer.
11. In Settings set the threshold to one minute. Open Home’s streak card, compare current and longest with History and tap today to inspect sessions. A qualifying day counts even if marked rest.
12. Mark a below-threshold day this week as rest. It bridges without adding a day. Try a second mark and expect refusal. Unmark. With a positive streak and today below threshold, set risk two minutes ahead. Expect remaining minutes and a tap to Streak. A rest day suppresses it.
13. Tap the Home goal ring. Set daily to one minute and a weekly target. Check reached and Monday totals. Disable weekly and expect one ring. Start studying should open an idle timer with the last subject when no session is active.
14. Set a study alarm five minutes ahead. Reboot and unlock once before it is due, then lock. Expect one alert. Check Settings → Diagnostics for boot, scheduled count, firing and posting. Restore settings and remove test alarms.

Report step numbers, expected versus actual times, screenshots and copied Diagnostics for any mismatch.

### Parts E+F+X · 0.7.0 (12) · vivo X300 checks pending

Use [file copy and Update](SETUP.md#install-by-file-copy). Only these changes need checking here. Do Stats first on a day with no saved study.

1. **Stats** — Tap Home’s goal ring → Daily → 240 → Apply. In Timer → History → + Session, choose a subject and an elapsed hour today. Save. Expect a quarter ring (60 / 240 min). Open Home → Stats → Day. Tap the subject bar for 60 min. Check Week starts Monday and Month includes that hour once. Try Previous and Next.
2. **Countdown** — In Timer → Countdown, scroll to 00:00:00. Expect Start disabled. Tap adjacent numbers to set 00:01:15, start and allow notifications. After the next check, finish, tap Done and reopen Countdown. Expect 00:01:15 ready.
3. **Lock screen** — While counting down, lock the phone. Look for a quiet running card, readable title, system clock, Pause and Stop. Pause, resume and let it finish. Expect one finish alert and no running card. Check Settings → Make reminders reliable → Show on lock screen opens notification settings.
4. **Alarms** — In Timer → Alarms → + Alarm, save Every day, Mon/Wed/Fri and a labelled Once alarm with a subject two minutes ahead. Check next times. Toggle one off/on, delete another and tap Undo. Once should ring once, turn off and open idle Timer with its subject on tap. Smart reminders should show only the three conditional reminders.
5. **Backup, disposable data only** — In Settings → Backup, export. Add a task and change theme. Import the file, check the summary and cancel. Both changes should remain. Import and confirm. Both should revert. Export the newest safety copy, then Restore it and confirm. Both changes should return.
6. **Widget** — Long-press Home → Widgets → Prep Buddy. Place, resize and tap the body for Home. Compare streak and both totals. Tap Start, expect Running, wait past the save minimum and tap Stop. Expect one stopwatch entry on the last subject and refreshed totals. Force-stop Prep Buddy in phone settings. Note whether the widget is grey or stale. Reopen the app and expect it to refresh.

Report the step, expected and actual result, screenshots and copied Diagnostics for any mismatch. Stop on installer errors and send the exact text. Keep the existing app and its data.

### Phase 3 tasks

- [ ] **P3-01** Timer state machine, transitions and reconcile events. **Local** — use fake time for pause, resume, missed phases, targets and duplicate callbacks. **Owner, unrun** — start a stopwatch alongside a reference clock. Lock for 10 minutes, unlock, pause for 30 seconds and resume. Expect about 10 active minutes before resume. Reopen and inspect Diagnostics for start, pause, resume and reconcile results.
- [ ] **P3-02** Assignment, history, focus intervals and manual edits. **Local** — test exact midnight, multi-day spans, DST and pauses. **Owner, unrun** — add a manual DSA interval 23:50 yesterday to 00:10 today. Expect 10 minutes on each day. Edit to 00:05 and filter by DSA. Expect five minutes today. Remove the test entry. Stop a new stopwatch before one minute and expect a discard prompt.
- [ ] **P3-03** Alarm scheduling, notification controls, reliability and event producers. **Local** — test API 26–30, 31–32 and 33+ access branches, conditional suppression, repeated rescheduling and denied notifications. **Owner, unrun** — enable a study alarm for today's weekday three minutes ahead. Allow notifications, lock and wait. Expect one alert and no exact-alarm prompt. Run a two-minute countdown and expect a single end alert. Check Diagnostics for kind, due time and firing. With study already recorded, set the zero-study reminder two minutes ahead. Expect no nudge and a suppression reason. Change a channel's sound or vibration, return to Diagnostics and compare the updated status. Disable test reminders.
- [ ] **P3-04** Streaks, rest dates and heatmap. **Local** — test threshold-first counting, empty history, missed dates, Monday boundary and edits. **Owner, unrun** — use three recent dates with no prior time. Set threshold 30. Add 30 minutes on the first and last dates, mark the middle date as rest. Expect a two-day run. Add 30 minutes on the marked date. Expect three days and a matching heatmap entry. Try a second mark in the same Monday–Sunday week. Expect refusal. Undo test changes.
- [ ] **P3-05** Goals, rings, remaining Home cards and Stats. **Local** — test optional goals, denominators and week/month boundaries. **Owner, unrun** — set a four-hour goal and add an hour on an otherwise empty day. Expect 25% on Home and 60 minutes for that subject in Stats. Navigate Day, Week and Month back and forward. Expect the hour included once in each applicable range and weeks starting Monday.
- [ ] **P3-06** SAF backup and restore. **Local** — compare complete export/wipe/import data, inject invalid references, malformed JSON, safety-file errors and interrupted writes. Expect either the complete old pair or the complete replacement. **Owner, unrun** — use disposable test data. Export, add a task, change theme and cancel import. Expect both changes retained. Confirm import of the export. Expect the earlier task list and theme together, plus a readable automatic pre-import safety copy. Select that safety copy to restore the test changes. Never overwrite the only backup.
- [ ] **P3-07** Glance widget and refresh events last. **Local** — test snapshot values, refresh reasons and duplicate action handling. **Owner, unrun** — long-press the launcher → Widgets → Prep Buddy. Place it, resize from compact to wide and tap its body. Expect Home. Start from the widget, wait over a minute and stop. Expect Running, then saved totals and matching Diagnostics refresh entries. Repeat in each theme. Stop and report any blocker and options.

Gate requires owner evidence of locked timing, alert delivery, correct streak and heatmap, and a widget update after save.

## Phase 4 · Verification and hardening only

- [ ] **P4-01** Audit instruction.md including section 15 against PLAN and code. **Local** — map requirements to evidence in GAPS.md. **Unrun** — flag each unsupported phone claim and link its manual step.
- [ ] **P4-02** Fill test gaps. **Local** — run all available JVM suites and build the instrumented APK including DAO, seed and applicable migration tests. Count skips and failures. **Unrun** — identify all Android-only cases. Use P4-07 for owner-visible upgrade behavior only.
- [ ] **P4-03** Fix actionable lint findings. **Local** — rerun lint and affected tests and explain warnings. **Owner, unrun** — repeat each affected checklist step on the fixed APK and compare the stated outcome.
- [ ] **P4-04** Write DEVICE-TEST.md using the above checks and the extended checklist below. **Local** — trace every section 10 case to steps and expected results. **Owner, unrun** — execute them on the X300 and record actual OriginOS paths.
- [ ] **P4-05** Fix reproduced bugs separately. **Local** — add a failing regression test then verify it passes. **Owner, unrun** — update, repeat the original failing taps and confirm the expected result with screenshots or Diagnostics.
- [ ] **P4-06** Write TEST-REPORT.md with build IDs, local results, owner observations, known failures and missing evidence. **Local** — reconcile totals against reports. **Unrun** — keep unanswered owner cases open.
- [ ] **P4-07** Produce the release APK with the same external signer and increased versionCode. **Local** — verify signature, signer continuity, hash and Git exclusions. **Owner, unrun** — back up data, record a task, theme and session total, copy the release APK and choose Update. Reopen and compare all three values. Expect no reset. Stop on an install conflict.

### Extended Phase 4 owner checklist

- [ ] Start a stopwatch, swipe the app away and lock for at least 10 minutes. Reopen and compare against an independent clock. Expect elapsed wall time excluding pauses. Repeat across a reboot, unlock and reopen. Expect reconciliation without duplicate sessions.
- [ ] Enable battery saver. Schedule an alarm 10 minutes ahead, reboot, unlock and leave the app closed. Expect one alert at the selected time. Open Diagnostics and compare scheduled, fired and any suppressed events. Restore battery settings.
- [ ] Start focus at 23:55, pause at 23:58, resume at 00:02 and stop at 00:07. Expect approximately three and five minutes on adjacent dates. Check the prior day's threshold, a fresh daily task and widget totals after rollover.
- [ ] In phone Settings → Apps → Prep Buddy, force-stop the app after a widget update. Reopen manually and save another session. The widget can be stale while stopped. Expect it to refresh after reopening and saving.
- [ ] Open Make reminders reliable. Follow each notification and battery link and record the actual OriginOS menu names. Inspect auto-start, background activity and Recents lock. Return after each change and compare live status. Do not infer a vendor switch state the app cannot read.
- [ ] Repeat the theme checks and open all eight subjects. Scroll through DSA, re-sync twice and reopen. Expect responsive lists, unchanged progress and all 133 original topics. Record delays or crashes.

Gate requires the owner's completed checklist and several days of daily use.
