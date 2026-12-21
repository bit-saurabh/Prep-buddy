# Prep Buddy implementation plan

## Approved seed mapping

The full UTF-8 scan of all 11 files in `"study material/"` found one H1 in each, no headings deeper than H3 and balanced fences. Counts below exclude fenced content. Display titles here omit the numeric prefix and will also drop emoji and Markdown formatting.

| File | H1 title | H2 | H3 | Fenced blocks |
|---|---|---:|---:|---:|
| 01-dsa.md | DSA patterns | 28 | 0 | 28 |
| 02-oop-and-design-patterns.md | OOP and design patterns | 13 | 0 | 13 |
| 03-dbms-and-sql.md | DBMS and SQL | 14 | 0 | 14 |
| 04-operating-systems-and-networks.md | Operating systems and networks | 13 | 0 | 13 |
| 05-system-design.md | System design | 16 | 0 | 16 |
| 06-web-development.md | Web development | 17 | 0 | 17 |
| 07-ai-engineering.md | AI engineering | 17 | 0 | 17 |
| 08-aptitude-introduction-and-hr.md | Aptitude and communication | 15 | 0 | 10 |
| 09-one-page-cheat-sheet.md | Interview recall sheet | 0 | 0 | 0 |
| BLUEPRINT.md | Interview prep handbook · Blueprint | 6 | 14 | 1 |
| OUTLINE.md | Interview revision outline | 10 | 20 | 0 |

Track 01–08 in file order. H1 becomes a subject, H2 a topic, H3 a sub-topic, ignoring H4 and deeper. That gives 8 subjects, 133 topics, 0 sub-topics, 141 nodes and 133 equally weighted leaves. Arrays and Two pointers are siblings. The questions, tables, practice problems and bold labels in a topic are body text. File 08's title comes from its heading.

Exclude 09 because it condenses the material into a single recall table. BLUEPRINT proposes a different 11-module handbook, including separate OS and networking modules. OUTLINE lists writing progress and repeats content grouped by priority. Its checked boxes say nothing about study completion. Keep these three files as repository references only.

In P2-02 a Gradle Sync task copies only the agreed files from `"study material/"` into generated assets under build/, cleaning that output on input removal. The importer and reader use bundled assets. Neither touches original files. On first launch and Settings → Re-sync, read the complete asset set and run a pure line parser. Track opening backtick or tilde fence and length, skip through a matching close, recognize ATX headings outside it, and retain empty sections. Attach a skipped level to its nearest shallower ancestor (H1 → H3 becomes a topic). Reject missing roots, duplicate roots per file, unreadable assets and malformed input before changing data.

Clean display titles by dropping numeric prefixes, emoji and Markdown formatting while preserving meaningful punctuation, case and source order. Generate seedKey from the cleaned heading path with locale-independent lowercase and punctuation runs collapsed to hyphens, e.g. `dsa-patterns/two-pointers`. Suffix same-parent duplicates in source order with reserved suffixes such as `~2`. User nodes have no seedKey.

Match only by seedKey in a single Room transaction, including archived rows. Update titles for matching keys while retaining local overrides, manual order and existing progress. Restore returning keys. Archive missing keys and exclude them from totals. Preserve custom descendants and their visible ancestry. Insert new keys with fresh progress. A rename, move or duplicate reordering can change a key. Progress stays on the old row and never transfers to a different key. Save the completed import version last. A failed import leaves the previous tree intact. Test two identical imports, missing and returning keys, key changes, manual edits, malformed input, duplicates, empty and skipped sections and hash lines inside both fence types.

## P2-04 · Topic reader

The 2026-12-20 scan of modules 01–08 found eight H1s, 133 H2s, no deeper headings, bold labels, inline code, hard line breaks and five blockquotes. There are 133 two-column interview tables and 28 three-column practice tables, plus 121 Python and seven JavaScript fences. Outline, topic and external links occur only in the module preambles. There are no Markdown lists, italics or images. React hooks has the most characters and Union-find the most lines.

Use a small Compose renderer with no added library or WebView. H2 supplies the topic title. Render paragraphs, emphasis in bold, inline code, quotations, simple list markers when present, pipe tables with aligned wrapping columns, and unwrapped monospace code. Keep table and code scrolling independent. Preserve indentation, blank lines and explicit line breaks. Do not execute code or load external content. No module preamble appears inside a topic.

Use one pure heading scan for both import and slicing. The next heading at the same or a shallower level ends a section. Skip heading-like lines in fenced code. Use the same collision suffixes as import and look up notes by seedKey, independent of local titles and order. Keep the bundled index in memory and parse the selected body off the UI thread. Room stays at v1. A missing key or blank body shows “No study notes”. Report an asset read failure separately.

Subjects → subject tree → Topic uses the row ID for navigation and the persisted seedKey for notes. Keep the tree entry and its saved list state on the back stack. A lazy reading column and independently scrollable wide blocks use system-scaled text. Status remains available as you scroll and invokes the same progress actions, including confirmation and undo for branches. See [the owner checklist](PART-A-PLUS-CHECK.md).

## Architecture and boundaries

Phase 1 ships just a single Activity, Compose Material 3 theme and Navigation Compose shell. The confirmed name is Prep Buddy and the application ID is com.prepbuddy.app. The target phone is the vivo X300 running OriginOS 7 and Android 17. Minimum API 26 supports java.time directly. Target the latest stable major API 37 and compile against 37.2. Kotlin DSL and the version catalog pin builds. AGP provides Kotlin support, the matching Compose compiler transforms composables, the Compose BOM aligns UI/test artifacts and Activity Compose hosts the UI. JUnit 4 with kotlin.test exercises the JVM contract. AndroidJUnitRunner, AndroidX JUnit and Compose testing exercise the actual Activity and semantics.

Planned packages within the single app module under com.prepbuddy.app follow the data flow below.

- **ui/** contains theme, navigation and one package per screen group. Screens render immutable StateFlow state collected with lifecycle awareness. Events go to a ViewModel, which survives rotation and delegates writes. Keep transient selection in saved state and persistent state in storage.
- **domain/** holds pure Kotlin models and functions for tree math, recurrence, revision, time splitting, reconciliation, streaks and backup validation. Pass Clock or now and zone explicitly for repeatable tests. No device APIs, DAOs or direct wall-clock calls here.
- **data/** contains Room entities, DAOs, migrations, Preferences DataStore, asset and JSON adapters and repositories. Repositories own transactions, map database rows to models and expose Flow reads and suspend writes. Coroutines keep disk work off the main thread. Room provides constraints, atomic updates and observable local queries. KSP generates checked DAO implementations. DataStore persists small preferences independently of history.
- **platform/** owns AlarmManager, notification channels, receivers, Glance, settings intents and noncritical WorkManager jobs. A manual AppContainer on the Application shares one database, preferences store, repositories, clock and schedulers across UI and background entry points. No DI framework. Construct these as needed in later phases.
- No network, cloud backup, analytics, accounts or storage permission. The owner can explicitly export via the document picker or copy a diagnostic report to the system clipboard. Draw charts, goal rings and heatmap on Compose Canvas to avoid a chart dependency.

## Room v1 design

P2-01 defines all 15 tables in v1. Only study data, seed state and the event log need access in Part A. Future features get their own repositories when implemented. I = SQLite INTEGER (Long ids and epoch ms, Int counters, 0/1 flags), T = TEXT (including named enums and local ISO yyyy-MM-dd dates). Columns are required unless marked ?. PK = primary key, U = unique index, IX = ordinary index, FK targets use id unless qualified. A single id PK is generated except for fixed singleton keys. Composite PKs and unique indexes enforce identity. Index lists below are exhaustive beyond PKs. Foreign key deletes restrict by default. Archive referenced records to preserve history. Child-only records marked cascade are removed with their owner. Replace data in dependency order on confirmed restore.

| Table | Columns and keys | Foreign keys and additional indexes |
|---|---|---|
| nodes | id I PK, parentId I?, title T, titleOverride T?, position I, seedKey T?, archived I, deletedAt I? | parentId → nodes, U(seedKey), IX(parentId,position) |
| leaf_progress | nodeId I PK, status T, completedAt I?, firstDoneAt I? | nodeId → nodes cascade, IX(completedAt) |
| seed_state | id I PK (1 for assets, 2 for revision backfill), assetVersion T, importedAt I | none |
| checklists | id I PK, name T, deletedAt I? | none |
| checklist_items | id I PK, checklistId I, position I, title T, checked I | checklistId → checklists cascade, IX(checklistId,position) |
| checklist_runs | id I PK, checklistId I, completedAt I | checklistId → checklists, IX(checklistId,completedAt) |
| tasks | id I PK, title T, notes T, priority T, dueDate T?, dueMinute I?, status T, completedAt I?, nodeId I?, checklistId I?, rule T, startDate T?, endDate T?, weekdayMask I?, everyNDays I?, deletedAt I? | nodeId → nodes, checklistId → checklists, IX(nodeId), IX(checklistId), IX(status,dueDate), IX(rule,startDate), IX(completedAt) |
| task_completions | taskId I, localDate T, completedAt I, PK(taskId,localDate) | taskId → tasks cascade, IX(localDate), IX(completedAt) |
| revision_items | nodeId I PK, step I, nextDueDate T, lastRevisedAt I?, lastConfidence T? | nodeId → nodes cascade, IX(nextDueDate) |
| revision_log | id I PK, nodeId I, localDate T, revisedAt I, rating T, stepBefore I, stepAfter I | nodeId → nodes, IX(nodeId,revisedAt), IX(localDate) |
| timer_state | id I PK fixed 1, mode T, status T, groupId T?, runningSince I?, accumulatedMs I, nodeId I?, phase T?, cycle I, plannedEnd I?, durationMs I?, focusMs I?, shortBreakMs I?, longBreakMs I?, longEvery I?, autoStart I, targetCycles I?, generation I | nodeId → nodes, IX(nodeId) |
| sessions | id I PK, groupId T, startAt I, endAt I, activeMs I, mode T, nodeId I?, note T?, source T, phase T?, cycle I?, saved I | nodeId → nodes, IX(nodeId,startAt), IX(groupId,startAt), IX(saved,startAt,endAt) |
| reminders | id I PK, kind T, enabled I, label T, nodeId I?, minuteOfDay I?, weekdayMask I?, soundKind T, soundUri T?, vibrate I, vibrationPattern T, channelVersion I | nodeId → nodes, IX(nodeId), IX(kind,enabled) |
| rest_days | localDate T PK | none |
| event_log | id I PK AUTOINCREMENT, occurredAt I, eventType T, alarmKind T?, dueAt I?, reason T?, detail T? | none, newest by id using the PK |

Use epoch ms for every instant, local minutes 0–1439 for wall times and Monday as weekday mask bit zero. Validate enums, singleton ids, inclusive dates, positive repeat periods, tree acyclicity and valid ranges on every write and restore. Preferences DataStore holds system/light/dark selection, auto-enrol, streak threshold, goal minutes, Pomodoro defaults, minimum save duration, screen-on preference and last subject. Keep active phase parameters in Room so changing defaults cannot invalidate a running alarm. Export Room schema JSON and commit it from v1. Require explicit migrations, migration fixtures and tests for every future version. Never use destructive fallback.

## Navigation and core behavior

In Part A the app imports from the packaged assets on first launch. A single Room join exposes a consistent tree snapshot through Flow. The ViewModel keeps a StateFlow for the UI. The pure domain layer computes counts from active leaves and derives parent state. One Room transaction applies each edit and stores only changed rows. Undo for a delete or bulk completion restores the previous rows and timestamps if they have not changed since the action. Re-sync retains intentionally deleted rows as hidden and preserves manual position and title overrides. The Home placeholder displays the build version and one overall progress bar. Tracked details and the full owner test are in [PART-A-CHECK.md](PART-A-CHECK.md).

Home, Subjects, Tasks, Revise and Timer are top-level destinations. Start at Home, keep a single copy of each tab with saved state, and pop details before leaving a tab. Respect font scaling, label icons, expose chart summaries, keep actions in reach and give each future empty screen a next action.

- Home → Stats, Streak/heatmap, Goals, Settings. Part A keeps the Home placeholder with version and overall progress only. Due count waits for P2-08. Later add rings, streak, tasks left, quick timer and mini week chart. Settings → reminders list/editor, reliability, theme, revision options/read-only intervals, streak, goals, Pomodoro, session defaults, re-sync, Diagnostics and backup.
- Subjects → subject detail/topic tree → node editor. Add, rename, reorder or remove with undo. Derive parents from active descendant leaves, never persist aggregate status. All done means DONE, all untouched means NOT_STARTED, otherwise IN_PROGRESS. Ratios count each leaf once. On adding the first child, the former leaf immediately stops contributing its own status and leaves the revision queue. Derive its status exclusively from the children. Keep historical session and revision logs. Do not carry earlier leaf state forward if the node later loses its last child. Confirm bulk completion, update leaves and enrolments transactionally and offer undo restoring prior values. Record completedAt only upon entering DONE, clear it on reversal and retain firstDoneAt.
- Tasks → Today/Upcoming/Overdue/All/Done and priority filter → task editor or checklists → list/detail. Today combines today's one-offs, unfinished overdue one-offs (highlighted) and matches for today's recurrence. Order high priority first then earliest time, untimed last. Use NONE, DAILY, WEEKLY by weekday mask or EVERY_N_DAYS by date difference from start modulo N within inclusive bounds. Store one-off status on tasks and recurring ticks only in task_completions. Infer missed dates in history, never queue catch-up work. Checklist Reset logs a run and unticks atomically. Add to today copies ordered items into independent one-offs. Support edit/delete undo.
- Revise → due list and history. Timer → mode, running or Pomodoro display, history by day and subject → manual editor. See algorithms below.

### P2-05 · Task views

Default new one-offs to today and allow clearing the date. Today keeps today's checked items available for unticking. Overdue contains unfinished one-offs only. Upcoming projects the next future match per rule. All includes undated tasks and ended rules. Done includes dated ticks. Show the last ten past matches in the editor, computed from the current rule. Editing a rule retains its dated ticks. Changing to recurrence clears the one-off status. Room relations read each task or checklist with its children in one transaction. Soft-delete tasks and lists to preserve references. Undo restores prior values. Reset writes a run and clears ticks together. A lifecycle-bound date receiver refreshes local days on resume, midnight and time or zone changes, with no background generation.

### P2-06 · Revision enrolment and upgrade decision

The B1 owner request overrides §4.3 for existing Done leaves only. Enrol those leaves at step zero **due today** on the first launch with this update. First-time Done transitions and manual enrolments start **due tomorrow**. The default-on preference value, intervals and rating deltas live together in domain/RevisionPolicy.kt. Date calculations use the current device zone and an injected clock.

Keep Room v1 unchanged. The seed_state table holds two independent imports. Asset sync continues to read and write only ID 1. ID 2 with version revision-done-v1 is the durable “has run” marker, saved in the same transaction as the backfill even for zero matches. This prevents a restart between writes and requires no new store or library. Include both IDs in future restore validation.

Use revision_log.rating = ENROL with steps 0 → 0 to identify a new schedule. The generated log ID is unique even when timestamps coincide. Retain this event on un-enrol so manual removal before first Done is remembered. History and future revision totals count only actual ratings. Store real step indices from zero and display step numbers starting at one. The first Done transition checks both firstDoneAt and previous enrolments. Never reset existing schedules on bulk completion. A transaction writes the progress changes, new schedules and events. Undo owns the new enrolment IDs and their reviews up to the next enrolment of that same node. Preserve any later manual schedule and unrelated history. Only visible leaves appear in Due. Becoming a branch removes the schedule and preserves history.

## Time, failures and recovery

**Shared time rules.** Store UTC epoch ms. Use the device zone to project instants to local dates, and store calendar choices as yyyy-MM-dd. On time or zone change re-evaluate today, alarms, live totals and the next midnight. Leave historical instants and recorded local dates intact. Sum durations before converting to minutes. Weeks start Monday.

**Revision.** Put intervals [1, 3, 7, 14, 30] and deltas easy +2, medium +1, hard −1 together in one policy file. Enrol only active leaves manually or on first DONE by default. Step 0 is due one local day after enrolment. Unenrol removes the schedule, keeping its log. List due dates through today oldest first, with overdue days and last rating. A Done action defaults to medium, clamps the new step to 0–4, adds its interval to actual completion day and writes before/after and rating atomically. Guard against double taps using the displayed due date and step in the update. Test every combination including overdue and repeated 30-day reviews.

**Timer.** Serialize transitions through the singleton row. Stopwatch is open-ended. Countdown uses 15/25/45/60 minutes or custom. Pomodoro snapshots configurable 25/5/15 minute focus/short/long phases, long after four focus cycles, auto-start and optional target. Use accumulatedMs plus max(0, now − runningSince) only when running, capped at a timed phase boundary. UI delay loops only redraw. Pause closes an interval, resume starts another, discard removes drafts and stop commits the group. Cancel or replace the end alarm on every change. Match the generation and deadline in a transactional receiver so late or duplicate callbacks cannot advance twice.

Reconcile on startup, resume, boot and alarm delivery. Derive missed boundaries chronologically from planned ends, close each focus interval exactly once, stop at a manual transition or target and otherwise advance to the correct phase. A powered-off phone cannot alert while off. Wall time survives reboot but a forward edit can inflate time or expire phases and a backward edit can delay them. Clamp negative differences. Use a silent ongoing system chronometer with adjusted base, Pause and Stop actions. No default foreground service. Investigate real Vivo failures before proposing a service type or permission. Keep-screen-on is opt-in and scoped to the visible timer.

**Session accuracy.** One row per uninterrupted focus interval, groupId across pauses. Keep drafts until save, exclude breaks, and sum only persisted focus plus any active focus once for live totals. Record TIMER or MANUAL, optional subject/topic and note, phase and cycle. Offer recent/last subject and Unassigned. Ask to discard below the configurable one-minute cutoff. Manual add/edit/delete validates positive intervals. For splitByDay(start,end,zone), take [cursor,min(end,next local date atStartOfDay(zone))) repeatedly until cursor reaches end. No fixed 24-hour assumption or empty midnight row. For example, 23:50–23:55 and 00:05–00:20 count 5 and 15 minutes. Group history per day and groupId, filter by subject and show totals.

**Alarms.** One ReminderScheduler.rescheduleAll() reconciles expected stable PendingIntent identities by kind and id against previously scheduled ids, cancels stale ones and replaces the next instance of each. Run on start, settings or timer writes, BOOT_COMPLETED, MY_PACKAGE_REPLACED, TIME_SET and TIMEZONE_CHANGED. Compute weekday and daily times in the current zone. Resolve a missing local time to the next valid instant and deliver once on an overlap. Use AlarmManager.setAlarmClock for loud weekday study starts (many, optional subject, label) and timer/phase deadlines to prioritize delivery under Doze. Use setExactAndAllowWhileIdle for conditionals. WorkManager is reserved for best-effort housekeeping.

Receivers use bounded goAsync work, re-read enabled status and conditions from storage at fire time and schedule the next occurrence even when suppressed. Revision at 08:00 requires due count > 0. The 18:00 nudge requires zero study today. At 21:00 require a live streak, a shortfall and no rest day, reporting minutes remaining. Timer-end alerts stay enabled. Use six channel families for silent low-priority ongoing, timer end, study alarm, revision, nudge and streak. Version alert channel ids per reminder when default/picked/silent sound or vibration switch/pattern changes. Create the new channel first and retire unused old versions. Preserve system overrides, surface revoked ringtone access and blocked channels.

### Exact alarms and Make reminders reliable

The signed APK is for personal file-copy installs only. The user-facing alarm clock, countdown and Pomodoro alerts require precision as core functionality. Sideloading alone does not grant exact-alarm privileges. The manifest declares both version-specific permissions now. Scheduling, notifications, receiver code and reliability UI remain P3-03.

| Device API | Access and reliability UI |
|---|---|
| 26–30 | No exact-alarm special access or request. |
| 31–32 (Android 12/12L) | SCHEDULE_EXACT_ALARM with android:maxSdkVersion="32". Check canScheduleExactAlarms() before use. If missing, warn, offer ACTION_REQUEST_SCHEDULE_EXACT_ALARM, recheck on resume and reschedule after grant. |
| 33+ including the X300 | USE_EXACT_ALARM is automatically granted. No special-access prompt, request intent or permission button. Show actual scheduling capability as read-only status. |

If an exact call fails, catch SecurityException, warn visibly, record the reason and fall back to inexact setAndAllowWhileIdle. A scheduled event alone never proves delivery. In Phase 3 request POST_NOTIFICATIONS in context on 33+, declare VIBRATE and RECEIVE_BOOT_COMPLETED. Show live notification permission, app/channel blocks and battery optimization status with links to notification settings and the exemption list. Provide written steps for auto-start, background/high power and locking recent apps on OriginOS 7. Guard vendor intents and fall back to app details. The owner will record exact menu labels following P4-04. Force-stop or vendor restrictions may delay delivery until reopen.

Android references checked 2026-12-18 include [exact alarm grants](https://developer.android.com/develop/background-work/services/alarms#exact), [the API 32 cap](https://developer.android.com/reference/android/Manifest.permission#USE_EXACT_ALARM) and [AlarmManager.setAlarmClock](https://developer.android.com/reference/android/app/AlarmManager#setAlarmClock(android.app.AlarmManager.AlarmClockInfo,%20android.app.PendingIntent)).

### Settings → Diagnostics

P2-01 creates event_log and a repository. Insert and prune in the same transaction, retaining the newest 200 IDs, even with duplicate timestamps or a clock rollback. Read in descending id order. P2-09 adds a screen with readable local timestamps, an empty state and **Copy**. Query live notification permission, exact-alarm capability, battery exemption, and each channel's existence, enabled/blocked state, importance, sound and vibration on open and resume. Display unavailable and not-yet-created states explicitly. Copy only the displayed status and bounded event list as plain text on a tap. Keep task titles, notes, ringtone URIs, credentials and other personal content out of the report.

In P3-01 record timer transitions and reconcile results (including unchanged or corrected states). In P3-03 record alarm scheduling with kind, due time and precision, receiver firing, and suppression with reason. Record widget refresh triggers and outcomes in P3-07. Use short structured details. Logging failure must not interrupt an alarm or timer. Test pruning, reason fields and report redaction locally. Owner checks in TASKS.md cover actual delivery and clipboard results.

**Streak and stats.** Use a pure function over daily focus minutes, rest dates, threshold (30 minutes default) and today. Scan consecutive local dates, including gaps. Evaluate the threshold first. A qualifying day adds one even when marked for rest. Otherwise a marked day bridges the streak and adds zero. Permit one mark per Monday–Sunday week, enforced when marking. Re-evaluate after session edits. Today below threshold is still open, so scan backward from yesterday if needed. Earlier missed non-rest days break the chain. Recompute longest across history after edits and threshold changes. Empty history yields zero. Test week boundaries, midnight, consecutive rests and gaps. Heatmap covers about six months and opens daily sessions. Daily goal defaults to four hours, weekly optional. Hide an unset weekly ring and guard zero denominators. Day/week/month stats navigate both ways and chart focus by day and subject, completed leaves, one-off and dated task completions, and revision logs.

**Backup.** Export through SAF CreateDocument as versioned UTF-8 JSON with schema version, every table (including archives, seed metadata, drafts and logs) and all preferences. Use kotlinx.serialization for typed Kotlin DTOs and JVM round-trip tests. Serialize writers during snapshot and replacement. Read the entire OpenDocument input and validate schema, complete fields, references, unique IDs and keys, cycles, ranges, timestamps, limits and preference types before asking for confirmation. Reject invalid or unsupported input unchanged. After confirmation atomically write a separate, dated safety JSON file from the current complete data to private storage. Close, re-read and validate it before proceeding. Show its location and make it selectable for manual restore. Abort on any safety-copy error.

Room and Preferences DataStore have separate transaction boundaries. To switch them together, build the replacement database and preferences in a fresh private directory while the current pair remains live. Validate both, flush and close the staged stores. Under the common storage lock, atomically replace the small file selecting the active directory using a same-filesystem rename. Open both stores from that same selection. A failure before the switch leaves the current pair intact. Each launch reads one active selection, with no half-imported pair. Retain the verified safety file. Rebind observers, reconcile timers, channels, alarms and widgets after success. External ringtone URIs may need reselection. Test round trips, cancellation, truncated files, write failures and all-or-nothing visibility across both stores.

**Widget, last in Phase 3.** One responsive compact/wide Glance widget reads a consistent Room snapshot via the same repositories, plus preferences, on update. Show streak, today/week focus, and Running while active. Body opens Home. An action callback checks current timer generation, stops and saves or starts a stopwatch on the last subject. Avoid duplicate taps and route required short-session confirmation into the app. Refresh on start, stop, save, other total changes, boot and local midnight, with periodic WorkManager fallback. The launcher cannot tick live and may cache stale views. Test both sizes, themes, force-stop recovery and action races. If blocked, stop and document the exact failure and options before further work.

## Signing and owner verification

The stable signing key for the original APK signer was preserved in an external PKCS12 keystore. The ignored signing.properties holds its location, alias and passwords. The wrapper build checks the public certificate fingerprint and uses this same configuration for debug and release. Missing signing material must stop the build. Preserve the application ID, signing identity and data across updates. Increase versionCode with every delivered update. Back up the keystore and credentials separately. Follow [SETUP.md](SETUP.md) for clean installation, license review, signing recovery and file-copy steps.

The X300 has no developer options. This PC lacks an emulator hypervisor. Use only APK file copy, local JVM tests, lint and package checks. Compile the Android test APK and record device execution as unavailable. The owner follows the steps in [TASKS.md](TASKS.md) and reports actual results. Log what was and was not run for every task. Phase 1 remains **awaiting owner device check**. No subsequent phase starts automatically.

## Phase 1 verification choices

The shell uses one light color scheme and an adaptive book icon. Theme selection stays in P2-07. The manifest disables automatic backup and excludes app data from system transfer to keep owner-controlled SAF exports as the planned transfer path.

The Compose test rule uses Espresso for UI synchronization. Pin Espresso 3.7.0 for tests because transitive 3.5.0 failed on InputManager during the JVM launch check. P2-01 makes Robolectric a test-only dependency and includes the AndroidJUnit4 sources in JVM tests. This exercises Room, Android assets and the shell without maintaining duplicate test logic. The same sources compile into the Android test APK for later hardware use. The JVM suite uses Robolectric native graphics so scrolling tests measure actual text widths and line heights. The Room plugin exports schemas and KSP generates database implementations. Lifecycle Compose provides lifecycle-aware state collection and the ViewModel host.

## UI system

P2-07a defines both complete Material palettes, type scale, shapes and Space in ui/Theme.kt. Use surface for cards, background for pages, primary for actions, secondaryContainer for selection and inverseSurface for snackbars. Pair each fill with its on-colour. Use labelled priority ink and never rely on colour alone. Timer, stats, heatmap and rings should reuse these roles with readable values and accessible summaries. Allow wrapping and scrolling at system font scale and keep targets at least 48 dp.

Preferences DataStore persists the theme choice asynchronously through the application container and ThemeViewModel. System follows the phone and an explicit choice also sets system bar icon contrast. No Room preference table, schema change or separate theme library is needed.

### B2a task presentation

P2-07b supersedes the old All screen description. All groups open items by Overdue, Today, Upcoming and No date, retaining priority and time order. Done remains separate. The existing domain query still includes checked tasks and ended rules. Filtering is display-only. Tasks and Checklists share a selector. The topic picker uses current tree IDs, including subjects, with a searchable list under one subject. Checklist taps serialize in the ViewModel, checking for any existing non-deleted same-day copy by checklist ID before requesting a copy. Undo or removing all copies permits copying again. No additional stored flags are required.

### P2-08 · Home dashboard

Home combines the live study tree, task book, revision schedules and local day using a pure dashboard projection. It shares leaf filtering with Revise. Order dated open work by date, then priority and time. Each recurrence contributes its next unchecked date only. Undated items remain in All. Home shortcuts select Today or All explicitly and clear any stale checklist or priority filter. The editor is shared with Tasks.

SettingsRepository reuses the existing settings DataStore. Save only the last opened topic ID and resolve its current path against the visible tree so renames appear immediately and missing topics lead to Subjects. No new library or Room change.

### P2-09 · Settings and Diagnostics

Store auto-enrol beside theme and last topic. Default it on. Consult it on first Done, including bulk changes, and before initial backfill. Switching off leaves existing schedules and manual controls intact. Turning it back on affects future first completions. Read the displayed intervals from RevisionPolicy.

On each Diagnostics resume, query notification permission, channel counts, exact-alarm capability and battery optimization independently. An unreadable service shows “not available”. No permission requests or scheduling. Room still prunes by insertion ID in the append transaction. Show events in descending ID order and UTC. Exclude details from the display model. Clipboard reports accept only known codes, numeric IDs, instants, app build and typed status values. Unknown event types become EVENT and unknown reasons and kinds are omitted. No Phase 3 producers.

### Rest day setting
Allow zero or one new rest mark per Monday–Sunday week (default one). Only this week is editable, including future dates. Turning off new marks preserves previous marks and permits removal this week. A qualifying mark counts first. Otherwise it bridges without adding a day.

## Notifications and alarms

Reviewed Android Developers for API 37 on 2026-12-21.
- [Notification permission](https://developer.android.com/develop/ui/views/notifications/notification-permission) applies from 33. Explain POST_NOTIFICATIONS at the first timer start or reminder enable. Refusal leaves all study data usable.
- [Exact alarms](https://developer.android.com/develop/background-work/services/alarms/schedule) use USE_EXACT_ALARM for core alarm/timer functions from 33. Only 31–32 use SCHEDULE_EXACT_ALARM special access. Check capability and fall back visibly to inexact idle delivery on failure.
- Use one immutable next occurrence per identity. Study starts, test alarms and phase ends use [setAlarmClock](https://developer.android.com/reference/android/app/AlarmManager#setAlarmClock(android.app.AlarmManager.AlarmClockInfo,%20android.app.PendingIntent)) with a show intent. Revision, nudge and streak use setExactAndAllowWhileIdle. Evaluate conditions at delivery and arm the next local occurrence.
- [Broadcast exemptions](https://developer.android.com/develop/background-work/background-tasks/broadcasts/broadcast-exceptions) include BOOT_COMPLETED, time set and zone change. Rebuild after boot and MY_PACKAGE_REPLACED, on app open and settings changes. Receive after user unlock with RECEIVE_BOOT_COMPLETED. Do short goAsync work and finish promptly.
- [Android 17 background launch restrictions](https://developer.android.com/about/versions/17/behavior-changes-17) apply. Use direct activity PendingIntents on taps. No background UI or foreground service. [Boot service limits](https://developer.android.com/about/versions/15/behavior-changes-15) also apply. Restricted power modes, force stop, reboot before unlock or OEM policies can delay or prevent delivery.
- [Channels](https://developer.android.com/develop/ui/views/notifications/channels) keep user overrides. Use silent running, finished, study, revision, nudge and risk families. Derive child IDs from reminder identity, sound, vibration and version. Create replacements before deleting obsolete channels. A revoked tone URI or blocked channel can prevent sound.
- Serialize schedule changes and record active identities separately in private Preferences DataStore. Match occurrence and consume it once. Repeated rescheduling replaces matching PendingIntents. Log codes and due times only.
- Timer guard uses the Room singleton generation and planned end. Only the transaction advancing that boundary emits a post, whether invoked by open or receiver. Ignore stale callbacks. A stable notification identity replaces an existing post. Room and the OS cannot commit atomically, so process death between commit and notify can lose an alert. Avoid replaying obsolete phases after downtime.

## Timer lock screen · Android 17 / API 37 (checked 2026-12-21)

[Channel importance](https://developer.android.com/develop/ui/compose/notifications/channels) is fixed when submitted. Create timer-progress-v2 at DEFAULT and retire base-RUNNING. [Channel sound and vibration](https://developer.android.com/reference/android/app/NotificationChannel#setSound(android.net.Uri,%20android.media.AudioAttributes)) are configured before registration. Although Android recommends sound at this level, progress updates explicitly use null sound and disabled vibration. Finish alarms retain their own channel.
Use the [system builder](https://developer.android.com/reference/android/app/Notification.Builder) with public visibility, progress category, ongoing and alert-once flags, a running chronometer or static paused value, and generation-checked actions. This exposes the selected study title on the lock screen. User and OriginOS settings still control visibility. [Target 37 changes](https://developer.android.com/about/versions/17/behavior-changes-17) do not override channel preferences.

## Backup format 1

Android JsonReader and JsonWriter stream a fixed table and column allowlist with typed scalars, explicit nulls, application and format versions and counts. Only application-defined names enter bound SQL on Room’s transaction thread. Keep enrolment rows but exclude them from Stats. Preserve references by restoring nodes parent-first. Store all user settings including inactive defaults, using null for an unset key. OS permissions, the derived alarm ledger, Diagnostics and private safety files stay on this installation.
Preview retains validated values so the picker file cannot change after consent. Confirmation serializes timer, scheduler, Room and preference writes. Verify a flushed, synced private safety copy by decoding and comparing it before replacing tables. Write DataStore as the final operation in the Room transaction, withhold publication until commit, and restore the old settings on commit failure. Refresh alarms and reconcile after success. This covers ordinary write failures. Separate files have no shared crash commit and the owner excluded interrupted-launch recovery.

## Widget

One [Glance AppWidget 1.2.0](https://developer.android.com/jetpack/androidx/releases/glance) provider uses [responsive sizes](https://developer.android.com/develop/ui/compose/glance/build-ui#sizemode-responsive) for compact and wide layouts. This Jetpack dependency supplies the launcher bridge, actions and resize handling. No chart or image dependency.
Read the shared day summary, streak, settings and persisted timer. Show saved minutes for today and Monday week and a static Running label. The body targets Home. Buttons carry the displayed generation and desired action. The repository serializes commands and rejects stale taps. Preserve unsaved focus and the app’s minimum-save rule.
Request refresh on timer transitions, manual session writes including Undo, rest or target changes, restore, open, local midnight, boot, package replacement, time and zone changes. Schedule a local rollover when a widget exists. The launcher update period is a delayed fallback. Log reasons and actions without study text.
[Android 17 target 37](https://developer.android.com/about/versions/17/behavior-changes-17#memory-limit-widget) bounds widget bitmap memory per instance across layouts. Use text, solid shapes and the app palettes only. Avoid bitmaps. A failed update can leave the previous view. Recompute from the stores at the next trigger.
[Force stop](https://developer.android.com/about/versions/15/behavior-changes-all#stopped-state) cancels pending intents and can leave a disabled or grey widget until the owner opens the app. Doze and OriginOS may delay periodic or inexact rollover work. No background ticking or bypass.

## Phase 4 reader verification

For the approved 01–08 expansion, keep the original corpus as test-only fixtures and compare ordered keys, raw heading titles and preserved blocks to the real input. Each immutable SeedSection caches parsed blocks on first access to avoid parsing on each return to the screen. Re-sync replaces the index. LazyColumn uses the block class for compatible item reuse. See [content notes](CONTENT-NOTES.md) for timing and limits. No new dependency or storage format.
