# Prep Buddy: Instruction File (for Codex)

Read this whole file at the start of every phase. It is the single source of truth for the project. If something here conflicts with what you would prefer, follow this file and record the conflict under "Open questions" in `progress.md`. Do not deviate silently.

---

## 0. How we work

- **Owner:** <owner>, final-year CS student. Strong in JavaScript, React and Node. New to Kotlin and Android. He builds this for his own daily use.
- **Roles:** Codex writes and verifies the code. Claude (a separate chat) acts as reviewer and narrator. Between phases the owner pastes `progress.md` into that chat, so `progress.md` must be accurate and readable without any other context.
- **Four phases**, each ending with a gate (section 10). Never start work that belongs to a later phase. Each phase prompt begins by reviewing the previous phase.
- **Honesty rule:** never claim something works unless you ran it. For every task say what you verified (command and result) and what you could NOT verify. "Could not verify on a real device" is a perfectly good answer. A false "done" is not.
- **Prefer simple over clever.** No library, pattern or abstraction without a stated reason in `docs/PLAN.md`.

---

## 1. Product summary

**Prep Buddy** is an offline-first, single-user Android app for tracking placement and interview preparation. It tracks progress through study material, runs study timers, schedules spaced-repetition revision, keeps a streak, and puts a widget on the home screen.

- No backend, no accounts, no cloud sync, no analytics, no ads.
- **Do not request the INTERNET permission.** All data stays on the phone.
- App name: **Prep Buddy**. Default `applicationId`: `com.prepbuddy.app` (confirm with the owner in Phase 1).
- **Target device:** a Vivo phone (the owner calls it "Vivo 300"; confirm the exact model and the Android and OriginOS/Funtouch version in Phase 1). Vivo's OS kills background apps aggressively, so the reliability design in section 7 is not optional.
- The owner's study material is in `study material/` (note the space in the folder name; always quote paths). It is input only. **Never modify files in that folder.**

---

## 2. Locked technical decisions

| Area | Decision |
|---|---|
| Platform | Native Android, **Kotlin** |
| UI | **Jetpack Compose** + Material 3 |
| minSdk / target | minSdk 26. compileSdk and targetSdk: the latest stable at the time |
| Architecture | Single Gradle module `app`. MVVM with unidirectional state (`StateFlow`). Layers: `ui/`, `domain/`, `data/`, `platform/` (alarms, notifications, widget, receivers) |
| Database | **Room** (SQLite). KSP for codegen |
| Settings | **DataStore (Preferences)** |
| Async | Kotlin Coroutines and Flow |
| DI | Manual: an `AppContainer` created in the `Application` class. No Hilt or Koin unless justified in PLAN.md |
| Navigation | Navigation Compose |
| Scheduling | `AlarmManager` for time-critical alarms. `WorkManager` only for non-time-critical housekeeping |
| Widget | **Jetpack Glance** (`androidx.glance`) |
| Charts, rings, heatmap | Hand-drawn with Compose `Canvas`. No chart library unless justified |
| Build | Gradle Kotlin DSL and a version catalog (`gradle/libs.versions.toml`) |
| Tests | JUnit 4 with `kotlin.test` for unit tests. Room DAO and migration tests as instrumented tests |
| VCS | Git. One commit per completed task. Message format: `P2-06: revision scheduler + tests` |

Not allowed: React Native, Flutter, Firebase, network libraries, ad or analytics SDKs.

The owner is probably on Windows. Detect the environment in Phase 1 and use `gradlew.bat` or `./gradlew` accordingly. Report any missing tool (JDK 17+, Android SDK, platform-tools/adb) instead of guessing.

---

## 3. Repository layout

```
prep-buddy/
├─ instruction.md          this file (do not edit without the owner's approval)
├─ AGENTS.md               working rules for Codex (you write it in Phase 1)
├─ progress.md             running log (protocol in section 11)
├─ docs/
│  ├─ PLAN.md              Phase 1
│  ├─ TASKS.md             Phase 1
│  ├─ GAPS.md              Phase 4
│  ├─ DEVICE-TEST.md       Phase 4
│  └─ TEST-REPORT.md       Phase 4
├─ study material/         INPUT ONLY. 01-dsa.md ... 09-one-page-cheat-sheet.md, BLUEPRINT.md, OUTLINE.md
├─ app/                    Android app module
└─ gradle/, build.gradle.kts, settings.gradle.kts, gradlew(.bat), .gitignore
```

The Android project lives at the repo root. Add a proper `.gitignore` (build outputs, `local.properties`, keystores).

---

## 4. Features in detail

### 4.1 Progress tracking
- Hierarchy: **Subject > Topic > Sub-topic**, stored as a generic tree (parent id on each node). The seed produces up to three levels. The user can add, rename, delete and reorder nodes.
- **Status lives on leaf nodes:** `NOT_STARTED`, `IN_PROGRESS`, `DONE`. A leaf is any node with no children.
- **Parents are derived, never stored:**
  - progress = done leaves / total leaves (every leaf weighs the same)
  - parent is `DONE` if all leaves are done, `NOT_STARTED` if none has started, else `IN_PROGRESS`
- Marking a parent as done marks all its descendants done, after a confirmation and with an undo snackbar.
- Store `completedAt` when a leaf becomes `DONE`. Clear it if the status moves back. Stats depend on it.
- Progress bars: overall (Home), per subject (Subjects list), per topic (inside a subject).
- Stats (Stats screen, section 4.8): daily, weekly and monthly study time, topics completed, tasks completed, revisions done.

### 4.2 Checklists and tasks
- **Task fields:** title, notes, priority (`LOW`/`MEDIUM`/`HIGH`), due date (optional), due time (optional), status, `completedAt`, optional link to a subject/topic node, optional checklist id, recurrence rule.
- **Daily to-do ("Today" view)** shows: tasks due today, overdue one-off tasks, and recurring tasks whose rule falls on today. Sorted by priority, then due time. Other views: Upcoming, Overdue, All, Done. Filter by priority.
- **Recurrence:** `NONE`, `DAILY`, `WEEKLY` (chosen weekdays), `EVERY_N_DAYS` (from an anchor date). Each rule has a start date and an optional end date. Monthly recurrence is out of scope.
- **Recurring tasks are not generated by a background job.** The rule is stored once, completions are stored per date (`task_completions(taskId, localDate)`), and the Today list is computed from the rule. A missed occurrence does not pile up; it only appears in history.
- **Reusable checklists:** a named list of ordered items (for example "Pre-interview checklist"). Actions: tick items, **Reset** (untick all and log that a run was completed), **Add to today** (copy the items in as one-off tasks).
- Edit and delete with undo. Overdue one-off tasks stay visible and highlighted until done.

### 4.3 Revision system (spaced repetition)
- Intervals are constants in **one file**: `[1, 3, 7, 14, 30]` days. The confidence deltas live there too.
- Items eligible for revision: leaf nodes. A leaf is **auto-enrolled when it first becomes `DONE`** (setting, default on). The user can enrol or un-enrol any leaf manually.
- Each revision item stores `step` (the index of the interval used for the current due date), `nextDueDate` (local date), `lastRevisedAt` and `lastConfidence`.
- **On enrolment:** `step = 0`, `nextDueDate = enrolment date + 1 day`.
- **On completing a revision** with a rating:
  - `easy` -> `step + 2` (skip one step ahead)
  - `medium` -> `step + 1`
  - `hard` -> `step - 1`
  - Then clamp to `0..4`. `nextDueDate = today + intervals[newStep]`.
  - Count from the day it was actually completed, not from the original due date.
  - At the last step, `medium` stays at 30 days (it keeps repeating).
  - The rating is optional. With no rating, treat it as `medium`.
- **"Due for revision today"** list: everything with `nextDueDate <= today`, most overdue first. Shows how many days overdue and the last rating. Has a "Done" action with the rating chips.
- Keep a `revision_log` (node, date, rating, step before and after) for stats and history.

### 4.4 Timers and study sessions
- **Modes:** Stopwatch, Countdown (presets 15/25/45/60 plus custom), Pomodoro (focus 25, short break 5, long break 15 after 4 focus cycles; all configurable; "auto-start next phase" toggle; optional target number of cycles).
- **One active timer at a time**, app-wide.
- **Assign a session to a subject/topic** when starting (optional; "Unassigned" is allowed). Show recent subjects and remember the last one used.
- **Controls:** start, pause, resume, stop (finish and save), discard.
- **Must keep running with the screen off or the app closed.** Design in section 7.2. In short: elapsed time is derived from stored timestamps, never from a running counter.
- **Only focus time counts as study time.** Breaks are never study time.
- **Session record:** start, end, active duration, mode, optional node, optional note, source (`TIMER` or `MANUAL`), Pomodoro cycle info.
- **Pauses and midnight:** daily totals must be exact when a session crosses midnight, including when it contains pauses. Simplest accepted design: every continuous running interval is one row, and a pause ends a row while a resume starts a new row with the same `groupId`. The history UI groups rows by `groupId`. A pure function `splitByDay(start, end, zone)` splits any interval at local midnight. You may propose something better in PLAN.md, but it must meet the requirement and be unit tested.
- **Manual sessions:** add, edit and delete a session by hand (for when the owner forgot to start the timer).
- Sessions shorter than 1 minute are not saved (ask to discard). Configurable.
- **Session history log:** grouped by day, filter by subject, daily totals.
- Timer screen option "keep screen on while this screen is open" (default off).

### 4.5 Alarms and notifications
Every reminder has: enabled, time, weekdays (where relevant), sound (system default / picked ringtone / silent), vibration (on/off, pattern choice).

| Reminder | Rule | Default |
|---|---|---|
| **Study-start alarm** | User-defined; many allowed; label and optional subject; repeats on chosen weekdays. Loud and exact. | none |
| **Revision reminder** | Daily. Fires only if the due count > 0 at fire time. Text: "N revisions due today". | 08:00 |
| **Timer finished / Pomodoro phase change** | Fires at the exact end of the countdown or phase, even if the app is closed. | always on |
| **"You haven't studied today"** | Fires only if today's study time is 0 at fire time. | 18:00 |
| **Streak at risk** | Fires only if the current streak > 0, today is below the streak threshold, and today is not a rest day. Text includes minutes still needed. | 21:00 |

Rules:
- **Conditional reminders re-check their condition when they fire**, so the check is done in the receiver against the database.
- **Scheduling is idempotent.** A single `ReminderScheduler.rescheduleAll()` computes every alarm from the stored settings. Call it on app start, on boot, after the app is updated, on time or time-zone change, and whenever settings change.
- Use `AlarmManager.setAlarmClock()` for study-start alarms and timer-end alerts (the most reliable on aggressive OEMs, and exempt from Doze). Use `setExactAndAllowWhileIdle()` for the other reminders. Justify any deviation in PLAN.md.
- **Per-reminder sound and vibration:** on Android 8+ these belong to the notification *channel* and cannot be changed after the channel is created. Design around that (for example a channel id derived from the sound and vibration choice, deleting the old channel when it changes) and describe the approach in PLAN.md.
- If the exact-alarm permission is missing, show a visible warning in Settings and fall back to inexact scheduling. Never fail silently.

### 4.6 Streak tracker
- **Streak-day rule:** a local calendar day counts if total focus time >= N minutes. N is configurable, default **30**.
- **Current streak:** consecutive qualifying days ending today if today qualifies, otherwise ending yesterday. Today not being finished yet does not break the streak.
- **Longest streak:** all-time, recomputed from history.
- **Rest day / freeze (optional):** the user can mark a day as a rest day. It does not break the streak and does not add to it. Limit it with a setting (default 1 per week). Document the exact rule in PLAN.md before building it.
- **Calendar heatmap:** the last ~6 months, intensity by minutes studied, tap a day to see its sessions.
- The streak logic is a pure function over `(dailyMinutes, restDays, threshold, today)` and is thoroughly unit tested, including the midnight, rest-day and empty-history cases.

### 4.7 Home screen widget (Android)
- Built with Glance. Shows **current streak**, **time studied today**, **time studied this week**, and a **start/stop button** (if a timer is running it stops and saves; otherwise it starts a stopwatch on the last-used subject).
- Tapping the body opens the app.
- **Updates:** after every session start, stop and save, on midnight rollover, on boot, and on a periodic fallback.
- A widget cannot tick live. When a timer is running, show a "Running" state instead of a frozen counter.
- Two responsive sizes (compact and wide). One widget is enough.
- Data sharing approach (how the widget reads Room or a small snapshot) must be explained in PLAN.md **before** you build it.
- This is the riskiest piece, so it is built last in Phase 3. If it is blocked, stop, report exactly what failed, and propose options. Do not hack around it.

### 4.8 Goals, stats, theming
- **Goals:** daily study target (default 4 h) and an optional weekly target. **Progress rings** on Home (today vs daily goal, this week vs weekly goal). Editable from Home or Settings. Per-subject goals are out of scope.
- **Stats screen:** Day / Week / Month tabs with previous/next navigation. Charts: study time (bars), time by subject, tasks completed, topics completed, revisions done. Weeks start on Monday.
- **Home dashboard:** goal rings, streak card, revisions due (tap opens Revise), tasks left today, quick-start timer, overall progress bar, mini week chart.
- **Dark mode:** Material 3 with the app's own colour scheme. Theme setting: System / Light / Dark. Saved in DataStore. Every screen and the widget must look right in both.

### 4.9 Backup and restore (small, required)
- Settings > Export backup writes **all** data to a versioned JSON file using the Storage Access Framework. Settings > Import backup replaces current data after a confirmation.
- Reason: data is local only, so an uninstall or a phone change would lose everything.
- Include a round-trip unit test (export, wipe, import, compare).

---

## 5. Data and time rules

- Timestamps are **epoch milliseconds (UTC)**. Day bucketing uses a **local-date string `yyyy-MM-dd`** computed with the device zone. The day rolls at local midnight (no custom day start).
- Domain logic takes an injectable **`Clock`** (or `now`/`zone` parameters). **Never** call `System.currentTimeMillis()` or `LocalDate.now()` inside domain logic. This is what makes midnight, streak and revision logic testable.
- Time-zone change or device clock change: recompute "today"; never rewrite history. Clamp negative elapsed time to 0.
- **Room:** `exportSchema = true` and commit the schema JSON. Write explicit migrations. **Never use `fallbackToDestructiveMigration`.** An app update must never wipe the owner's data.
- Repositories sit between the UI and the DAOs. Composables and ViewModels never see SQL or DAOs.
- Seed nodes carry a stable `seedKey` (section 6).

---

## 6. Seed import from `study material/`

- Read **every** file first and inspect its real heading structure before deciding anything.
- **Proposed mapping** (confirm or correct in PLAN.md after reading the files): `01` to `08` each become a **Subject** (H1 title). H2 becomes a **Topic**. H3 becomes a **Sub-topic**. H4 and deeper do not become nodes. If a topic has no H3, the topic itself is the leaf.
- `09-one-page-cheat-sheet.md`, `BLUEPRINT.md` and `OUTLINE.md` are probably reference or planning documents, not trackable subjects. Read them for context, propose what to do with each, and ask the owner if it is unclear.
- **`#` lines inside fenced code blocks are not headings.** The parser must handle this and must be a pure function with unit tests (duplicate titles, empty sections, code fences, odd heading jumps like H1 then H3).
- The files are bundled into app assets (a Gradle `Copy` task or a documented script). The originals are never modified.
- **Import runs on first launch**, plus a "Re-sync study material" button in Settings.
- **Idempotent and non-destructive:** nodes are matched by `seedKey` (slug of the heading path, for example `dsa/arrays/two-pointers`). Re-sync inserts new nodes, updates titles, and **never resets or deletes progress**. Nodes that disappear from the source are marked archived, not deleted.
- Display the bundled Markdown body of each topic in the app as specified in section 15.4.

---

## 7. Android platform requirements

### 7.1 Permissions and manifest
- `POST_NOTIFICATIONS` (Android 13+), requested in context (for example when the first reminder is enabled), not at launch.
- `SCHEDULE_EXACT_ALARM` (Android 12+), checked with `canScheduleExactAlarms()`, with a button that opens the system exact-alarm settings.
- `RECEIVE_BOOT_COMPLETED`, `VIBRATE`.
- `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` only if used.
- `USE_FULL_SCREEN_INTENT` only if a full-screen alarm screen is added (not by default).
- No INTERNET. No storage permissions (use the Storage Access Framework).
- Receivers: `BOOT_COMPLETED`, `MY_PACKAGE_REPLACED`, `TIME_SET`, `TIMEZONE_CHANGED`, all of which call `rescheduleAll()`.

### 7.2 Timer reliability design
- Persist the timer in a single-row `timer_state` table: mode, status (`IDLE`/`RUNNING`/`PAUSED`), `runningSince`, `accumulatedMs`, subject, Pomodoro phase and cycle, planned end.
- `elapsed = accumulatedMs + (now - runningSince)` while running. A UI ticker (`delay` loop) only redraws. It is never the source of truth.
- A countdown or Pomodoro phase end is registered with the OS as an exact alarm when it starts or resumes, and cancelled or recomputed on pause, stop or edit. When the alarm fires while the app is closed, the receiver updates the stored state and posts the alert.
- On app open or resume, **reconcile**: derive the correct current state from stored timestamps with a pure function, in case an alarm was missed (for example the phone was off).
- While running, show an **ongoing notification** that uses the system chronometer (`setUsesChronometer`, `setWhen`) with Pause and Stop actions. The system draws the ticking time, so no foreground service is needed. **Do not add a foreground service by default.** If real-device testing shows the timer or notification gets killed, report it and propose a justified fix (foreground service type and permission).
- Wall-clock time is the source of truth (it survives reboot). Document the limits in PLAN.md (user changes the clock, reboot mid-timer).

### 7.3 Vivo / OriginOS reliability screen (Settings > "Make reminders reliable")
Build a guided screen with a live status for each item and a button for each:
1. Notification permission and the app's notification settings.
2. Exact-alarm permission.
3. Battery optimization exemption (`ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` or the list screen).
4. A written checklist for the Vivo-specific toggles: auto-start, allowing background activity or high background power consumption for the app, and locking the app in the recents screen. Menu names differ between Funtouch and OriginOS versions, so write generic wording and verify the exact path on the owner's phone in Phase 4. Try known Vivo settings intents inside `try/catch` and fall back to the app-details screen.

### 7.4 Notification channels
Create channels for: timer ongoing (low importance, silent), timer finished, study alarm, revision reminder, daily nudge, streak at risk. Sound and vibration rules are in section 4.5.

---

## 8. Screens and navigation

Bottom bar, five tabs: **Home, Subjects, Tasks, Revise, Timer**.
Reached from Home: Stats, Streak and heatmap, Goals, Settings.

Screens (at least): Home, Subjects list, Subject detail and topic tree, Add/Edit node, Tasks (Today/Upcoming/Overdue/All/Done), Task editor, Checklists list and detail, Revise (due list), Revision history, Timer (mode picker, running state, Pomodoro state), Session history, Manual session editor, Stats, Streak/heatmap, Goals, Reminders list and editor, Settings (theme, streak rule, Pomodoro defaults, intervals shown read-only, reliability screen, backup/restore, re-sync study material).

UX basics: empty states with a clear next action, undo for destructive actions, system font scaling respected, content descriptions on icon buttons, one-handed reach (primary actions in the lower half).

---

## 9. Testing and verification

**Pure logic must have unit tests** (JUnit, injectable clock):
revision scheduler (every rating at every step, clamping), recurrence (daily, weekly, every-N across month and year edges), progress math, seed parser, elapsed-time math, Pomodoro cycle derivation and reconcile, `splitByDay` (including multi-day and exact-midnight cases), streak calculation (rest days, threshold changes, empty history), backup round trip.

**Instrumented tests:** Room DAOs, migrations (once a v2 exists), and the seed import against the real files.

**Manual/device tests** are listed in `docs/DEVICE-TEST.md` (Phase 4). The owner runs them on his phone. Provide a debug APK and the exact install command (`adb install -r ...`) whenever possible.

**What "verified" means:** a command you ran (build, test, lint, emulator or device run) and its real result. Code that merely compiles is not verified behaviour. Anything you could not run (real alarms after reboot, Vivo background kills, widget on his launcher) goes in "Not verified / needs device test".

---

## 10. Phases and gates

### Phase 1: Plan and scaffold (no features)
Deliver:
1. Toolchain report (JDK, Android SDK, Gradle, adb, connected device or emulator) and anything missing.
2. `progress.md` created, containing **only** the title line `# Progress Log`.
3. A full read of `study material/` and the proposed seed mapping.
4. `docs/PLAN.md`: architecture, package structure, **full Room schema** (tables, columns, keys, indexes), screens and navigation, and for each hard feature (timer, reminders, streak, widget, spaced repetition, seed import, backup) exactly how it will work and what can go wrong.
5. `AGENTS.md`: conventions, build/test/run commands, definition of done, the honesty rule.
6. `docs/TASKS.md`: ordered, numbered checklists for Phases 2 to 4 (ids like `P2-01`). Each item is small and states how it will be verified.
7. Scaffold: the app builds, launches with a Compose shell (theme, five-tab navigation with placeholder screens), unit-test and instrumented-test wiring works, first commit.
8. Open questions at the end of `progress.md` (section 14). Do not guess.

**Gate:** the app installs and opens on the owner's phone (or you provide a working debug APK), he has read `PLAN.md`, and the open questions are answered.

### Phase 2: Core build
Deliver, in order, one commit each: Room schema v1 and repositories; seed import and re-sync; progress tracking UI with progress bars; tasks and checklists with recurrence; revision system and Due list; theme system with dark mode; Home dashboard (progress and revisions only for now); Settings basics. Plus all the unit tests for the pure logic in this phase.

**Gate:** on the phone, the owner sees his subjects pre-filled, marks topics, ticks recurring tasks, sees revisions come due, and dark mode works. Unit tests pass.

### Phase 3: Time-based and native features
Deliver, in this order, one commit each, verifying after each:
1. Timer engine (stopwatch, countdown, Pomodoro) with the persisted-timestamp design.
2. Study sessions: subject assignment, history, manual sessions, midnight split.
3. Notifications and alarms, permissions, and the Vivo reliability screen.
4. Streaks, heatmap, rest day.
5. Goals with progress rings, and the Stats screen.
6. Backup and restore.
7. Home screen widget (last, riskiest).

**Gate:** start a timer, lock the phone for 10 minutes, and the time is correct on return. Alarms fire. The streak and heatmap are right. The widget updates after a session.

### Phase 4: Verify and harden (no new features)
Deliver: full review of the code against `PLAN.md` and this file with `docs/GAPS.md`; missing tests added and the whole suite green; lint run and real issues fixed; `docs/DEVICE-TEST.md` (a manual checklist for a real phone: timer with screen off 10+ minutes, app swiped away, reboot mid-timer; alarms after reboot with battery saver on; midnight rollover for sessions, streak and recurring tasks; widget after a session ends and after force-stop; dark/light switching; the full seed dataset for performance; data survives an app update; the Vivo settings path verified); fixes for bugs found; `docs/TEST-REPORT.md` (tested, passed, known broken); and a **release APK** signed with a local keystore that is **not committed** (document where the keystore is; the owner must back it up, because updates need the same signing key).

**Gate:** the owner runs `DEVICE-TEST.md` himself, then uses the app daily for a few days.

---

## 11. `progress.md` protocol

Create it in Phase 1 containing only `# Progress Log`. After that, **append** entries; never rewrite history. Keep it accurate enough for Claude to review without seeing the code.

Per task:

```
## Phase N: <name>  [status: in progress | complete | blocked]
### P2-06: <task title>
- Date:
- What changed (key files):
- Verified (command and result):
- Not verified / needs device test:
- Commit:
- Decisions, surprises, blockers:
```

At the end of each phase add:
- **Phase summary:** what is done and what is not.
- **Review of the previous phase:** what you re-ran, what held up, what you fixed (from the second phase on).
- **Known issues.**
- **Concepts used (teach-back):** 4 to 6 short lines explaining the key Kotlin/Android ideas used in this phase (for example "why elapsed time is derived from timestamps"), written for someone strong in JS/React who is new to Android. The owner uses this to understand the code, not just run it.
- **Open questions** for the owner.

---

## 12. Working rules and definition of done

- Read `AGENTS.md`, `docs/PLAN.md`, `docs/TASKS.md` and the latest `progress.md` at the start of each session.
- Work through tasks in order. One task, one commit. Do not batch.
- A task is **done** only when: it builds, its tests exist and pass, you ran the feature (emulator or device when possible), and `progress.md` has the entry with the verified and not-verified lists.
- Do not start the next phase's work early. Do not add features that are not in this file.
- If a decision is needed and this file does not cover it, **ask in `progress.md` > Open questions** and continue with other tasks. Do not invent requirements.
- Do not edit `instruction.md` or anything in `study material/`.
- If you hit a blocker, stop, report exactly what failed (command, error, what you tried), and propose options.
- Keep code idiomatic and boring. Comment the non-obvious Android behaviour (why an alarm type was chosen, why a receiver reschedules), not the obvious.

---

## 13. Out of scope (do not build)

Backend, accounts, cloud sync, iOS, Play Store release, social features, AI features, per-subject goals, monthly recurrence, task due-date notifications, multiple widgets, tablet layouts.

---

## 14. Questions to ask in Phase 1

Put these (and any others you find) at the end of `progress.md` after Phase 1:

1. Exact phone model, Android version, and OriginOS/Funtouch version.
2. Is the phone available over USB with debugging on, or should you only produce an APK?
3. Confirm the `applicationId` (`com.prepbuddy.app`) and app name.
4. Seed mapping: which files become subjects, and what happens to `09-one-page-cheat-sheet`, `BLUEPRINT` and `OUTLINE`.
5. Should heading text be cleaned (numbering, emoji, markdown formatting) when it becomes a node title?
6. Rest-day rule: confirm the default of one per week and that it neither breaks nor adds to the streak.
7. Anything in the toolchain that is missing or outdated on this machine.

## 15. Amendments (approved by the owner)

Approved 2026-12-18. This section takes precedence over earlier conflicting instructions, including the old device workflow, phase gates and questions. All other requirements stand.

### 15.1 Identity, installation and verification

- **Prep Buddy** uses `com.prepbuddy.app`. The owner's phone is a **vivo X300, OriginOS 7, Android 17**. The app is sideloaded for personal use and will never go to Google Play.
- Developer options are unavailable. Use APK file copy only. No USB debugging, adb, connected Android tests, logcat or emulator. This PC has no hypervisor. Build the instrumentation APK for compilation coverage. Run available JVM tests, local simulations, lint and artifact checks. Distinguish each from real device evidence.
- For every task log commands and results plus exactly what could not run. Supply an owner checklist with concrete taps, inputs and expected results for each phone check. Preserve earlier log entries as history only. The new Phase 1 status is **awaiting owner device check** until the owner confirms the checklist. Later gates also require owner evidence. Do not start the next phase automatically.
- Provide the debug APK path, SHA-256 and file-copy instructions. Install as an update, retain data and never advise uninstalling to resolve a signing mismatch. Use one stable external signing keystore for debug and release, with location and credentials in a gitignored local file. Back up both privately. Never commit or print keys or passwords. Keep the keystore path out of logs and progress.md. Increase versionCode for each delivered update.
- Document clean setup and any manual SDK registration in docs/SETUP.md. Only the owner may accept license agreements.

### 15.2 Data decisions

- Seed 01–08 from `"study material/"` as eight subjects with 133 H2 leaf topics. Keep 09, BLUEPRINT and OUTLINE as repository references only. Remove numbering, emoji and Markdown formatting from display titles. Keep the fence and heading-depth rules in section 6.
- Identity is the seedKey alone. Archive a missing key. A different key starts a new node without transferred progress, even after a source rename or move. Preserve matching rows and user nodes. A leaf gaining children ceases to count as a leaf. Derive branch progress from children. Do not build dormant leaf history, key translations or review flags.
- Allow one marked rest day per Monday–Sunday week. Test the study threshold first. A qualifying day counts normally even when marked. A below-threshold rest day adds zero and preserves the streak.
- Validate the complete versioned backup before changing anything. After confirmation create and verify an automatic safety copy file, then atomically replace all data including preferences. Abort on validation or safety-copy failure. Preserve the old data on failed replacement. Keep atomic writes, explicit migrations and round-trip tests. No pending marker or interrupted-launch recovery protocol.

### 15.3 Alarm access and diagnostics

- Declare USE_EXACT_ALARM for API 33+ where core user-facing alarms and timers need precision. Android grants this automatically. No exact-alarm request flow on the X300. For API 31–32 only, declare SCHEDULE_EXACT_ALARM capped at maxSdkVersion 32, check access and offer system settings if needed. Earlier supported versions need neither flow. Keep the visible inexact fallback on scheduling failure. Notification consent remains separate.
- Keep setAlarmClock for study starts and timer or phase ends, and setExactAndAllowWhileIdle for conditional reminders. Follow the Android sources linked in docs/PLAN.md. The manifest declarations belong in close-out. Scheduling and receivers remain Phase 3.
- Add Settings → Diagnostics with a local Room event_log capped at the newest 200 events, live permission and notification channel status, and a Copy button. Build storage and screen in Phase 2. In Phase 3 log alarm scheduling with kind and due time, firing, suppression with reason, timer transitions, reconcile results and widget refreshes. No network reporting.

### 15.4 Study content reader (owner-approved 2026-12-20)

P2-04 is the offline Topic reader for the bundled modules 01–08. This reverses the previous exclusions in sections 6 and 13. Remaining Phase 2 tasks move forward one number. Part A+ ends after P2-04.

- Tap a topic to read its entire section and change its status using existing progress rules. Back returns to the previous tree position. User-created topics show “No study notes” and keep their controls.
- Slice Markdown by heading level outside fences, retain deeper content and use the same seedKey and duplicate ordering as import. Use only bundled assets. No Room schema change, source edits or network access.
- Use a small Compose renderer for the source formats, including horizontally scrolling tables and monospace code. Respect font scaling and rotation. Test slicing, key matching and reader behavior locally. The owner checks real scrolling, font size and update continuity on the X300.
