# Progress Log

Phase 1 is archived in docs/progress-archive.md. Consult only when needed.

## Phase 2: Part A  [status: in progress]
### P2-00: Review of Phase 1
- Date: 2026-12-18
- What changed (key files): Read instruction.md through section 15, AGENTS.md, docs/PLAN.md, docs/TASKS.md, docs/SETUP.md and progress.md. TASKS.md now explicitly carries the signing, alarm access, diagnostics, identity, restore and owner-check rules. PLAN.md clarifies the Home placeholder and the P2-07 boundary.
- Verified (command and result): `.\gradlew.bat --offline clean :app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest` passed all 74 build tasks on the original Phase 1 code. TabTest passed 1/1. Checked the real signing configuration, manifest, 15-table plan and task text. A Python text audit of both documents and `git diff --check` passed.
- Not verified / needs device test: No recorded owner result for the earlier X300 gate or private key backup. No Android test execution. Proceeding on the owner's explicit Part A request without treating those checks as passed.
- Commit: P2-00: review Phase 1 and align the verification checklist
- Decisions, surprises, blockers: No major blocker. Stable external signing and USE_EXACT_ALARM are present. Diagnostics UI is P2-08, only event_log storage belongs here. Match seedKey alone, archive absent keys, discard former leaf state on branching, validate and safety-copy before atomic restore. Manual file-copy phone checks only.

### P2-01: Room v1, repositories and test wiring
- Date: 2026-12-18
- What changed (key files): Added PrepBuddyApplication and AppContainer, Room/KSP, all 15 v1 tables, StudyDao, StudyRepository, EventDao, EventRepository, domain models, app/schemas/com.prepbuddy.app.data.PrepDatabase/1.json and shared DatabaseTest. Only the schema exists for later feature areas. Updated PLAN, SETUP, TASKS and AGENTS for normal JVM execution of shared AndroidJUnit4 sources.
- Verified (command and result): `.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest --info` succeeded. JVM 5/5 passed with zero skips. TabTest, Robolectric ShellTest and three Robolectric DatabaseTest cases covered tree joins, unique seed keys, foreign keys, transactional rollback and 201 events capped to IDs 2–201 despite timestamps rolling back. Compared exported JSON with PLAN row by row in a script. All 15 tables, 107 columns, types, nullability, primary keys, indexes and foreign keys matched. No destructive fallback.
- Not verified / needs device test: Instrumentation compiled only. No X300 run. There is no prior schema to migrate and no diagnostics screen or event producers yet.
- Commit: P2-01: export Room v1 and test study and event repositories
- Decisions, surprises, blockers: KSP resolution initially failed, so its plugin group now resolves via Maven Central. Removed a PowerShell-split JVM option on retry. Robolectric is test-only. Use testDebugUnitTest directly, without the former private init script.

### P2-02: Seed import and Settings → Re-sync
- Date: 2026-12-18
- What changed (key files): Gradle Sync stages only 01–08 under generated assets. Added pure SeedParser and SeedSync, transactional SeedRepository, first-launch import through StudyViewModel and a Settings route containing Re-sync only. Added SeedTest and file-backed SeedDatabaseTest.
- Verified (command and result): `.\gradlew.bat --offline :app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest` passed. JVM 12/12 passed, zero skips. Six pure SeedTest cases cover backtick and tilde fences, jumps, empty sections, malformed input, Markdown/emoji/number cleanup, slug collisions, idempotency, archive and return, independent changed keys, manual edits and branch transitions. Robolectric SeedDatabaseTest imported the actual assets into Room twice, checked 8 subjects and 133 topics, modified Arrays, added a user row, closed and reopened the database and re-synced. Title override, order, completion and first completion timestamps and the custom row survived. Three DAO tests, shell navigation and TabTest passed again. Python zipfile verified exactly eight packaged Markdown assets, byte-identical to the inputs.
- Not verified / needs device test: Android instrumentation compiled only. No phone launch or on-device Re-sync result. The Settings button interaction will be exercised with Subjects in P2-03.
- Commit: P2-02: seed bundled study files and add manual re-sync
- Decisions, surprises, blockers: The Gradle directory setter required path strings. RoomDatabase here needs explicit close in finally in the persistence test. Corrected both before the passing run. Source text is bundled but never displayed. First-run state is committed with the rows, and a manual re-sync reads all files again.

### P2-03: Progress tracking and signed Part A update
- Date: 2026-12-18
- What changed (key files): domain/Progress.kt, StudyRepository, StudyViewModel, PrepBuddyShell, StudyScreen and StudyDialog implement equal leaf weighting, status timestamps, Subjects, the topic tree, node editing and ordering, confirmed bulk completion and undo. The Home placeholder shows version 0.2.0, counts and overall progress. Settings contains only Re-sync. Increased versionCode to 3 with signing unchanged. Added ProgressTest, extended ShellTest and SeedDatabaseTest, updated docs/PLAN.md and docs/TASKS.md and wrote docs/PART-A-CHECK.md.
- Verified (command and result): `.\gradlew.bat --offline :app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:lintDebug` succeeded. All 20 JVM tests passed with zero failures, errors or skips. The first full run passed 19/20 because the simulated viewport did not contain Arrays. The test now scrolls the lazy list before selecting each item. The ShellTest rerun passed both tests, then the full suite passed including numeric progress-bar assertions.
- Verified (APK): Android Build Tools `apksigner.bat verify --print-certs` confirmed a valid signature matching the original Phase 1 APK. `aapt2.exe dump badging` confirmed Prep Buddy, com.prepbuddy.app, 0.2.0 (3), min 26, target 37 and no INTERNET or storage permissions. Python zipfile compared the eight packaged Markdown assets to the originals byte-for-byte. `Get-FileHash` returned the digest below.
- Not verified / needs device test: No X300 install, launch, visual or touch inspection, force-stop, process restart or on-phone Re-sync. AndroidJUnitRunner did not run. Real Room close/reopen in a JVM simulation is distinct from killing and reopening the phone app. No upgrade migration test applies yet because this is the first schema.
- Commit: P2-03: track leaf progress and edit the Subjects tree
- Decisions, surprises, blockers: In progress changes the derived parent status but contributes zero to the done fraction. Bulk undo restores exact status and timestamp rows. Removed or renamed source keys follow the approved archive rule. Offline lint showed 0 errors, 1 obsolete AndroidX lifecycle registry warning. UnsafeLifecycleWhenUsage and RepeatOnLifecycleWrongUsage were skipped.

## Phase 2: Part A  [status: awaiting owner device check]

### Part A summary
The Phase 1 review (2388b4c), Room (2f90a96), seed import (c9664d9) and P2-03 are locally verified. Stopped after task 3. The rest of Phase 2 remains open. No task/checklist, revision, theme selection, dashboard or Diagnostics feature was built.

### Exact JVM coverage
- Plain JUnit 4 with kotlin.test, 13 passed. TabTest (1) checked ordered navigation. SeedTest (6) checked title cleanup, fences and ignored deeper levels, jumps and duplicate keys, invalid input, repeat sync with edits/removal/return and structural changes. ProgressTest (6) checked empty/untouched, weighting, in-progress behavior, timestamps, confirmed bulk edits and tree changes through sync.
- Robolectric using the shared AndroidJUnit4 sources, 7 passed. DatabaseTest (3) covered constraints/joins, rollback and event pruning. SeedDatabaseTest (2) covered real file import, idempotency, persistence and exact undo of bulk completion and deletion. ShellTest (2) covered navigation and version, then Arrays Done, Strings In progress, topic and subject counts, numeric DSA and overall bar values, Settings → Re-sync and retained statuses.
- Android device tests executed: 0. Instrumentation APK assembled successfully. Manual checklist pending.

### Owner handoff
- App APK: `<repo>\app\build\outputs\apk\debug\app-debug.apk`
- SHA-256: `C72717E0614396B71D894FE8A5FD620EE1374CC87029BA1765B371DD533193B7`
- Follow docs/PART-A-CHECK.md. Copy the APK into Download, open it and choose Update over the existing app. Never uninstall or clear data. Expect Home 0.2.0, 8 subjects and 133 topics. Set Arrays to Done and Strings to In progress. Expect DSA 1/28 and overall 1/133. Force-stop via App info, reopen, then run Settings → Re-sync study material twice. Expect the same counts and statuses.

### Concepts used (teach-back)
- Room generates the SQLite access code from Kotlin entities and DAO queries.
- A transaction commits the whole import together or leaves the previous tree intact.
- A seedKey identifies the source heading even if you edit the display title locally.
- Parents compute their progress from leaves so a small subject cannot outweigh a large one.
- StateFlow sends a new snapshot to Compose when Room data changes, similar to updating React state.

### Open questions
Did the X300 update, reopen and retain both topic statuses after Re-sync? Please record any skipped steps or unexpected counts. No further work has started.

## Phase 2: Part A+  [status: awaiting owner device check]
### P2-04: Study content reader
- Date: 2026-12-20
- Review of Part A: Read instruction.md including the amendments, AGENTS.md, docs/PLAN.md, docs/TASKS.md and the previous log. Before changing the app, `.\gradlew.bat --offline clean :app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest` passed 87 build tasks and 20/20 JVM tests on 0.2.0. No prior physical phone result was assumed.
- Material audit: Before choosing a renderer, read all of 01–08 in `"study material/"` as UTF-8 and scanned lines outside fences. Found 8 H1s and 133 H2s, no deeper headings, bold labels, inline code, hard line breaks, 133 interview tables, 28 practice tables, 121 Python fences, 7 JavaScript fences and 5 blockquotes. Links occur in file preambles only. No Markdown lists, italics or images in these modules. React hooks is longest by normalized character count and Union-find by lines.
- What changed (key files): Owner-approved reader scope recorded in instruction.md sections 6, 13 and 15.4, AGENTS.md, PLAN and TASKS. Moved later Phase 2 task IDs forward by one. SeedParser now shares one fence-aware section scan and key generator between import and reading. SeedRepository indexes the packaged notes in memory off the UI thread. domain/Notes.kt handles paragraphs, tables, code, quotations, deeper headings and simple list markers. TopicScreen.kt uses a Compose lazy column, horizontally scrollable tables and unwrapped monospace code. The existing status dialog and progress writes are reused. Keyless topics show “No study notes”. No new dependency, network access, database fields or migrations.
- Verified (command and result): `.\gradlew.bat --offline :app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:lintDebug --continue` succeeded. All 28 JVM tests passed with zero skips. The Android instrumentation APK compiled. Lint reported 0 errors and one existing AndroidX lifecycle registry warning, skipping UnsafeLifecycleWhenUsage and RepeatOnLifecycleWrongUsage.
- Verified (domain): 17 plain JVM tests passed. TopicNotesTest (4) checked same and higher boundaries, nested content, fenced hash lines, empty/duplicate sections, line breaks, lists, quotes and tables. SeedTest (6), ProgressTest (6) and TabTest (1) passed again.
- Verified (simulation): 11 shared AndroidJUnit4 cases passed under Robolectric. DatabaseTest (3) and SeedDatabaseTest (3) covered constraints, rollback, pruning, bulk undo, persistence, all 133 distinct note bodies, actual code/table/quote counts, missing keys, title overrides and a read-only database comparison. ShellTest (5) exercised navigation, Arrays and Strings status changes through the reader, Re-sync, a custom topic with no notes, exact Union-find return position, scrolling React hooks code and table horizontally and retaining the reading area through Activity recreation.
- Verified (package): `apksigner.bat verify --print-certs` matched the 0.2.0 and 0.2.1 signing certificates. `aapt2.exe dump badging` confirmed com.prepbuddy.app version 0.2.1, code 4 and unchanged permissions. Git and SHA-256 comparisons confirmed the same exported Room v1 schema. A Python zipfile comparison found only the eight approved study assets, each byte-identical to its input. app/build.gradle.kts changed only the two version values.
- Not verified / needs device test: No Android instrumentation run, real X300 update, actual user progress comparison, physical rotation, system font changes or device frame-rate measurement. JVM recreation and scroll assertions do not establish smoothness or visual fit on OriginOS.
- Commit: P2-04: read bundled topic notes and update progress in place
- Decisions, surprises, blockers: The first UI run returned Union-find offscreen. Each destination now owns its app bars and insets so the outgoing tree keeps its viewport. Legacy JVM graphics still measured a different return offset and no overflow for a long JavaScript line. Using Robolectric native graphics for real font metrics passed the original position tolerance and horizontal movement assertions. No reader test was skipped or weakened.

### Part A+ handoff
- Debug APK: `<repo>\app\build\outputs\apk\debug\app-debug.apk`
- SHA-256: `F6E90628F53CE47DFBB762A4142D16FB32868BFE54A7E9D0AC2568F15A9C2444`
- Follow docs/PART-A-PLUS-CHECK.md. Record the existing counts, copy the APK into Download, choose Update and compare counts before marking anything. Never uninstall or clear storage. Check full Arrays notes, Union-find return position, React hooks horizontal and vertical scrolling, custom topics, marking Done, rotation and larger fonts.
- Stopped after P2-04. No tasks, checklists, revision, theme, dashboard or new Settings work.

### Concepts used (teach-back)
- A section contains its nested headings and ends just before a sibling or ancestor.
- The seedKey pairs the displayed topic with its original notes even after a local rename.
- Compose creates visible reading blocks lazily and saves list position with the screen.
- Room stores progress. The APK supplies the lesson text, so this update needs no migration.

### Open questions
Did Update preserve the existing X300 counts and did the reading, status, scrolling and accessibility checks pass? Please report any differences with the topic name and step.

## Phase 2: Part B1  [status: in progress]
### Review of Part A+
- Date: 2026-12-20
- Reviewed f1a2e63, instruction.md through §15, AGENTS.md, PLAN, TASKS, SETUP and the entire progress log. The P2-01 through P2-09 rows are consecutive. Reader P2-04 precedes tasks P2-05 and revision P2-06. No renumbering or major issue. The new owner request authorizes only those two tasks.
- Verified: `java -version` and `.\gradlew.bat --version` showed JDK 22.0.2 and Gradle 9.9.4. The sandbox wrapper failed creating its Gradle lock with AccessDeniedException. Using the existing owner cache, `.\gradlew.bat --offline clean :app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:lintDebug` succeeded, 96 actions executed. XML reports show 28/28 JVM tests passed without skips, including 11 shared Robolectric tests. Lint had 0 errors and the existing registry warning. No schema diff.
- Not verified: Android instrumentation compiled only. No previous X300 checklist result recorded. The owner reports real data, so compare the installed counts before and after Update. The phone gate remains open.
- Commit: included with P2-05 to keep exactly two task commits.

### P2-05: Tasks and checklists  [status: complete locally]
- Date: 2026-12-20
- What changed (key files): domain/Tasks.kt, TaskDao, TaskRepository, PrepDatabase, platform/LocalDays, TaskViewModel, TasksScreen, TaskEditor and ChecklistsScreen. Wired the container, Activity, shell and snackbar. Added TasksTest, TaskDatabaseTest and a ShellTest walkthrough. Updated PLAN, TASKS and PART-B1-CHECK.
- Verified: `.\gradlew.bat --offline --max-workers=1 --continue :app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:lintDebug` built the debug and instrumentation APKs. Lint reported zero errors and the existing lifecycle registry warning. The first JVM run passed 34/35. ShellTest.tasksAndChecklistActionsUpdateToday timed out waiting for Notebook after returning to Today. Added a dismiss action, allowed the Reset snackbar to expire in simulated time, checked copy confirmation and count, then scrolled the lazy list to the copied row.
- Verified on rerun: `.\gradlew.bat --offline --max-workers=1 --continue :app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest` succeeded. 35/35 JVM tests passed, zero skipped. Four new plain cases cover leap day, year changes, chosen weekdays, inclusive dates, anchored every-N, missed dates, priority/time ordering and views. Two new Room simulations cover fixed-clock dates, duplicate ticks, close/reopen, undo, run rows and independent copies. The new Compose simulation checks completion, unchecking, Reset and Add to today. Exported v1 JSON has no diff.
- Not verified: Android instrumentation execution, real installation, native date/time picker interactions, real force-stop, system date and zone rollover, font scaling and the X300 checklist remain open.
- Commit: P2-05: build tasks, recurrence and reusable checklists
- Decisions: No schema or dependency change. Upcoming shows the next future match per series. Today's completed tasks can be unticked. Ended rules remain in All. The editor projects ten recent dates from the current rule. Checklist copies retain a source ID and independent titles and state. The version bump belongs to the single B1 handoff in P2-06.

### P2-06: Revision system and 0.3.0 handoff
- Date: 2026-12-20
- What changed (key files): RevisionPolicy.kt, RevisionDao, RevisionRepository, StudyRepository, SeedRepository, PrepDatabase, AppContainer, MainActivity, StudyViewModel, PrepBuddyShell, ReviseScreen and TopicScreen. Added RevisionTest, RevisionDatabaseTest and two ShellTest scenarios. Updated app/build.gradle.kts, PLAN, TASKS and PART-B1-CHECK. P2-05 is 4310a7c.
- Decision overriding §4.3: Enrol existing visible Done leaves **due today** on the first B1 launch. New auto and manual enrolments are due tomorrow. Keep both the backfill and its permanent has-run marker (seed_state ID 2) in one Room transaction even on an empty database. Asset import uses only ID 1. The ENROL lifecycle row survives un-enrolment to remember opt-outs. Only actual ratings count as reviews. Bulk Undo uses generated enrolment IDs to remove just those schedules and associated log rows, preserving any later re-enrolment. No schema change, migration or new dependency.
- First verification attempt: `.\gradlew.bat --offline --max-workers=1 --continue :app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:lintDebug` compiled both APKs and passed 44/45 JVM tests. ShellTest.previouslyDoneArraysOpensNotesAndMediumAdvancesThreeDays timed out at the first next-date assertion after tapping the whole card. Separated the notes target and rating buttons. The test now taps the title and scrolls to assert both dates in the reader. JDK jstat and jcmd Thread.print showed CPU time advancing in the same BidirectionalTextDetector source walk for several minutes with no new report. Stopped only that verified Gradle daemon. The wrapper reported “Gradle build daemon disappeared unexpectedly”. Retried with a fresh daemon and the same lint rules.
- Verified on retry: `.\gradlew.bat --offline --max-workers=1 --continue :app:testDebugUnitTest :app:assembleDebug :app:assembleDebugAndroidTest :app:lintDebug` succeeded in 4m 46s and built both APKs. Lint had zero errors and one existing AndroidX registry warning. UnsafeLifecycleWhenUsage and RepeatOnLifecycleWrongUsage were skipped. XML reports showed 45/45 JVM tests passed with zero skips, 26 plain and 19 shared Robolectric cases.
- New coverage: Five pure tests checked all 15 rating/step cases, both bounds, actual completion date, default Medium, overdue ordering, backfill eligibility and marker, opt-out and undo ranges. Three Room tests checked v1 data across close/reopen, an empty backfill, Re-sync, opt-out before and after completion, stale double taps, 25 new schedules in a mixed 28-leaf subject, exact log and progress restoration, later re-enrolment and branch exclusion. Two Compose simulations checked manual enrolment and opt-out, plus opening backfilled Arrays from Revise on 1 January, tapping Done, a Medium history entry and 4 January due in the reader.
- Verified package: `apksigner.bat verify --verbose` found one valid v2 signer and the `--print-certs` digest matched the original pinned certificate. `aapt2.exe dump badging` confirmed Prep Buddy, com.prepbuddy.app, 0.3.0 (5), min 26 and target 37, no network or storage permissions. Python zipfile found only the eight expected study assets, byte-identical. `git diff --exit-code f1a2e63 -- app/schemas instruction.md "study material"` passed. VersionCode and versionName are the only Gradle changes.
- Not verified: Android instrumentation compiled only. No physical install, progress comparison, Vivo force-stop, clock rollover, touch, scrolling, font scale, rotation or OS process lifecycle checks. The simulated v1 reopen is not a phone update. No migration test applies at unchanged schema v1.
- Commit: P2-06: enrol and schedule topic revisions with transactional bulk undo

## Phase 2: Part B1  [status: awaiting owner device check]

### Handoff
- Signed debug APK: `<repo>\app\build\outputs\apk\debug\app-debug.apk`
- `Get-FileHash .\app\build\outputs\apk\debug\app-debug.apk -Algorithm SHA256` returned `C58DB758106CF3EBDADC721686EB239FBA0AA570C62E67E790B8489F6E5D4654`.
- Follow [the X300 checklist](docs/PART-B1-CHECK.md). Record existing counts first, copy only the app APK to Download, choose Update and compare the data. Never uninstall or clear storage. Check tasks, recurrence, checklists, backfilled Arrays, notes, ratings, opt-out, force-stop and Undo. **While the clock is moved forward, only LOOK at screens. Do not complete, rate or edit anything, because that saves future dates.** Restore Automatic date and time before any writes.
- Part B1 stops at P2-06. P2-07 and later remain open. No dark mode, dashboard or Settings work.

### Concepts used (teach-back)
- A recurring task stores one rule. The date is part of each tick's key, so tomorrow starts fresh.
- A local calendar date keeps “three days later” independent of clock-hour changes.
- Room commits the backfill and its receipt together. Even zero matching rows count as a completed run.
- Each enrolment has a unique log ID. Undo can distinguish the bulk operation from a later manual enrolment.
- A Flow updates both the queue and the reader from the same persisted schedule.

### Open questions
Did the X300 accept Update, keep the recorded data and pass the B1 checklist? Please report failures or skipped steps and any installer text or unexpected screens.

## Phase 2: Part B2a  [status: in progress]
### Review of Part B1
- Date: 2026-12-20. Reviewed ac36c87, instruction.md through §15, AGENTS.md, PLAN, TASKS, SETUP and progress.md. The owner requests exactly three UI commits. Use P2-07a/b/c to keep Home and Diagnostics at P2-08/09.
- Owner evidence: Five X300 screenshots show 0.3.0, 8 subjects, 3/134 completed, the linked upcoming daily task, filters, picker and checklists. Owner reports functionality working and requests polish. The current count can include custom topics. No evidence of a major fault. No blanket pass for the B1 installation, rollover, force-stop, bulk undo or revision checklist.
- Verified: `java -version` 22.0.2 and `.\gradlew.bat --version` 9.9.4. `.\gradlew.bat --offline --max-workers=2 --continue clean :app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:lintDebug` built both APKs and produced 45/45 passing JVM results in XML (19 simulated, 26 plain, zero skipped). Lint result recorded below. Android instrumentation execution unavailable.
- Commit: included with P2-07a.

- B1 lint follow-up: the combined command exited 1 after the APKs and tests finished. Repeated `jcmd 19036 Thread.print` samples showed BidirectionalTextDetector walking the unit sources without a report. Stopped only that verified stalled daemon with `Stop-Process -Id 19036`. Gradle reported “Gradle build daemon disappeared unexpectedly”. Retry the unchanged checks in the final pass.

### P2-07a: Theme and design system [status: complete locally]
- Date: 2026-12-20
- Files: Theme.kt, ThemeRepository, ThemeViewModel, MainActivity, PrepBuddyApplication, PrepBuddyShell, SeedSettings, StudyScreen, TopicScreen, Gradle catalog and app build, ThemeTest, ShellTest, PLAN and TASKS.
- Verified: `.\gradlew.bat --max-workers=1 --continue :app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest` succeeded with both APKs. XML reports 47/47 JVM passes, zero skips, including 20 Robolectric tests. Contrast checks cover foregrounds, dark and light surfaces, priorities, selection and snackbars at 4.5:1. The Settings simulation selected Dark, Light and System, checked DataStore after each and recreated the Activity. `git diff --exit-code -- app/schemas` clean.
- Decisions: DataStore Preferences 1.2.1 saves only the theme. System is the default. Included explicit fixed roles and status bar contrast. No study data or rule change. Version bump reserved for the single 0.3.1 delivery.
- Unverified: Android instrumentation execution, X300 system bars, cold relaunch, OS switching, physical contrast and rotation. Lint rerun pending.
- Commit: P2-07a: define accessible light and dark themes and persist the selection

### P2-07b: Tasks, checklists and topic links [status: complete locally]
- Date: 2026-12-20. P2-07a is 42b8a75.
- Files: ScreenBar, PrepBuddyShell, TasksScreen, TaskCard, TaskPresentation, TaskEditor, TopicPicker, TaskViewModel, ChecklistsScreen, SeedSettings, StudyScreen, ReviseScreen, TopicScreen, picker themes, filter icon, ShellTest, TaskPresentationTest, PLAN and TASKS.
- Verified: `.\gradlew.bat --offline --max-workers=1 --continue :app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest` initially built both APKs with 49/50 JVM tests passing. ShellTest.tasksAndChecklistActionsUpdateToday timed out waiting for the second copy message at line 184. Moved the snackbar host above the task and checklist buttons to prevent interception. Retried the same command without adding delays. Both APK tasks succeeded. XML showed 50/50 passing, zero skipped, 29 plain and 21 Robolectric. Grouping, clock formats, year changes, hidden-task View, subject search, linked notes, Back and a second Add to today with zero additional copies were exercised.
- Verified: `git diff --exit-code ac36c87 -- app/schemas app/src/main/java/com/prepbuddy/app/domain app/src/main/java/com/prepbuddy/app/data/TaskRepository.kt` clean. No changes to persistence, rule calculation or schema.
- Decisions: All shows only open occurrences. Today still permits unticking. Serialize copy requests and use existing checklist ID plus local date. Any surviving copy, including a completed one, prevents copying that list again that day. Existing duplicates are left alone.
- Unverified: instrumentation execution, actual keyboard and native pickers, rapid X300 taps, clock-format settings, old links and user data across Update, landscape and physical screen fit. Final lint pending.
- Commit: P2-07b: refine task views, checklist navigation and topic linking

### P2-07c: Cross-screen theme and 0.3.1 handoff [status: complete locally]
- Date: 2026-12-20. P2-07b is b310282.
- Files: Theme, ScreenBar, PrepBuddyShell, StudyScreen, StudyDialog, TopicScreen, ReviseScreen, SeedSettings, ChecklistsScreen, TasksScreen, TaskEditor, night window theme, ShellTest, app/build.gradle.kts, TASKS and PART-B2A-CHECK.
- Verified command: `.\gradlew.bat --offline --max-workers=1 --continue :app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:lintDebug`. The first run built both APKs and completed lint with zero errors and one existing warning. 50/51 JVM tests passed. The new 160% font test flagged Theme. Gave Settings headings full width. `.\gradlew.bat --offline --max-workers=1 --continue :app:testDebugUnitTest --tests com.prepbuddy.app.ShellTest.bothPalettesAtLargeFontKeepMainActionsReachable` then exposed wrap-content paragraph sizing. The semantics paragraph spanned 240 px for a 64 px button label. Replaced the paragraph-width proxy with checks of drawn line edges, line bottoms, complete text length, height and ellipsis. Kept the segment overlap and 48 dp bounds checks.
- The same four-task Gradle command then succeeded in 3m 54s. Debug and instrumentation APKs assembled. XML totals 51/51 JVM tests passed with no skips, 29 plain and 22 shared Robolectric cases. In both palettes at 160% the simulation checked selected labels on Home, Settings, Subjects, Tasks, Checklists, Revise and Timer, segment separation, and 48 dp bounds on four controls. Existing reader and scroll simulations also passed. Lint reported zero errors and one existing ObsoleteLintCustomCheck warning. The AndroidX registry skips UnsafeLifecycleWhenUsage and RepeatOnLifecycleWrongUsage. No lint rules disabled by this pass.
- Verified package: `Get-FileHash .\app\build\outputs\apk\debug\app-debug.apk -Algorithm SHA256` returned `8DDADA23F6A415D96434D6D5C91DC83D6A4C699E3801FD57462D384F7FF4274B`. `apksigner.bat verify --verbose --print-certs` verified one v2 signer and the certificate SHA-256 matched the pin at ac36c87. `aapt2.exe dump badging` confirmed Prep Buddy, com.prepbuddy.app, 0.3.1 (6), no network or storage permissions. `git diff --exit-code ac36c87 -- app/schemas app/src/main/java/com/prepbuddy/app/domain instruction.md "study material"` clean. UI source scan found no explicit colour values or sp sizes outside Theme.kt.
- Decisions: Material controls use a 48 dp minimum. At font scales above 130% the bottom bar keeps accessible names on the five icons and hides the visual labels to avoid wrapping. Theme colours come from the app, including reader tables and code, and native picker styles. Home and Timer remain placeholders. No new Settings beyond Theme.
- Unverified: Android instrumentation execution, X300 Update and comparison of prior user data, native dialogs, keyboard, immediately repeated physical taps, font and contrast across every layout, rotation, system theme changes, real 12/24-hour preferences and process restart. Local simulations and palette calculations are distinct from phone evidence.
- Handoff: signed debug APK at `app/build/outputs/apk/debug/app-debug.apk`. Follow [the X300 checklist](docs/PART-B2A-CHECK.md) by file copy, Update over 0.3.0, compare before writing, then Light, Dark, System and task checks. Never uninstall or clear storage to resolve an update issue. B2a stops here. The Phase 2 device gate remains open.
- Commit: P2-07c: apply the UI system across screens and verify 0.3.1

## Phase 2 · Part B2b
### Review of Part B2a
- 2026-12-20 · 8f9a526. git status clean. Offline :app:assembleDebug :app:testDebugUnitTest passed incrementally, 51/51, no skips. Used the existing user cache after sandbox lock access failed.
- Not verified — no X300 results supplied for 0.3.1. Prior lint had one AndroidX registry warning.

### B2b housekeeping · 2026-12-20 · complete locally
- Moved Phase 1 to docs/progress-archive.md. Phase 2 remains active. Updated AGENTS.md with efficiency rules and quick/full commands.
- gradle.properties enables build cache, parallel execution and configuration cache.
- Offline :app:testDebugUnitTest --tests '*TaskPresentationTest' passed and stored the configuration cache. No init script.
- Not verified — full gate with configuration cache deferred to P2-09. No device execution.
- Commit `B2b: archive Phase 1 and enable incremental Gradle checks`.

### P2-07d · 2026-12-20 · complete locally
- TasksScreen.kt, ChecklistsScreen.kt, ShellTest.kt and docs/TASKS.md. Shared underlined tabs, title counts, priority icon and smaller chips with 48 dp targets.
- Reset horizontal position on pane entry. Kept view, priority, checklist actions and data rules intact.
- Offline :app:testDebugUnitTest filtered to ShellTest opensHome*, hiddenTask*, tasksAnd* and bothPalettes* passed (4 Robolectric cases).
- Checked first-chip bounds, two palettes at 160%, navigation and copy/return behavior.
- Not verified — physical taps or X300 rendering, instrumentation execution. Combined build and lint follow in P2-09.
- Commit `P2-07d: simplify the Tasks and Checklists header`.

### P2-08 · 2026-12-20 · complete locally
- Dashboard.kt, HomeScreen, PrepBuddyShell, TasksScreen, ReviseScreen, SettingsRepository/ViewModel, Activity, Application, gear drawable, ShellTest, DashboardTest, PLAN and TASKS.
- Live leaf counts and due reviews, dated work by date then priority/time, one next open date per series. Undated items stay in All. Resolve DataStore topic ID against current names.
- Offline :app:testDebugUnitTest filtered to DashboardTest and ShellTest dashboard*, opensHome*, previouslyDone*, topicControls* passed 6/8 initially. View all and the last topic were missing after returning Home.
- Pop directly to Home, save on topic open and synchronize assertions with the visible card. Reran only dashboardShortcuts* and topicControls*, both passed. Covered editor updates, shortcuts, reader, progress and re-sync.
- Not verified — real relaunch, device navigation, midnight changes, instrumentation execution. Combined gate follows in P2-09.
- Commit `P2-08: build the live Home dashboard and resume the last topic`.

### P2-09 · 2026-12-20 · complete locally
- app/build.gradle.kts, Application, Activity, SettingsRepository/ViewModel/Screen, EventRepository, RevisionRepository/Policy, domain and platform Diagnostics, DiagnosticsScreen, PrepBuddyShell, ShellTest, DatabaseTest, RevisionDatabaseTest, DiagnosticsTest, SettingsPersistenceTest, PLAN, TASKS and PART-B2B-CHECK.
- Offline :app:testDebugUnitTest filtered to DiagnosticsTest, SettingsPersistenceTest, RevisionTest, autoEnrol*, newestTwo*, diagnostics* and themeSelection* passed 12/13. Plain Windows JVM could not rename a second DataStore write over an existing file. Isolated each preference in a fresh file, closed and reopened it. SettingsPersistenceTest alone passed. Android simulations covered repeated writes.
- Full gate below initially built both APKs and ran lint with 61/62 JVM passes. ShellTest.opensHomeAndSwitchesAllFiveTabs missed “Pick a topic to start” after another test saved a topic. Scoped the settings delegate to AppContainer to isolate test applications. Reran only that method, passed.
- Final gate passed with configuration cache reuse. Auto-enrol defaults on, applies to first Done, and preserves manual choices. Diagnostics refreshes on resume. Reports omit arbitrary text and use recognized codes only.
- Not verified — Android instrumentation execution, X300 permissions, live channel changes, clipboard, preference persistence across real relaunch and event production. No Phase 3 work.
- Commit `P2-09: connect revision settings and private Diagnostics for 0.4.0`.

## Phase 2 close-out · 2026-12-20 · complete locally, owner gate open

### Summary and evidence
- B2a review above. B2b commits 80cee1b (housekeeping), 6c0d33f (header), 6b3be84 (Home) and P2-09 above. Phase 2 covers offline import, tracking, reading, tasks, checklists, revision, themes, Home, Settings and Diagnostics. No new Room schema.
- `.\gradlew.bat --offline --max-workers=1 --continue --console=plain :app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:lintDebug` succeeded in 7m 8s on the final pass. Both APKs assembled. XML totals 62/62 passed, 36 plain JVM and 26 Robolectric, no skips. Lint finished with zero errors and one existing AndroidX warning.
- `git diff --exit-code 8f9a526 -- app/schemas instruction.md "study material"` clean. `apksigner.bat verify --verbose --print-certs` verified one v2 signer. Corrected the verification script to read the tool’s “V2 Signer” label and confirmed the certificate digest matches the original pin at 8f9a526. `aapt2.exe dump badging` confirmed Prep Buddy, com.prepbuddy.app, 0.4.0 (7), no Internet or storage permissions.
- Signed debug APK `app/build/outputs/apk/debug/app-debug.apk`. `Get-FileHash -Algorithm SHA256` returned `D7526D518378C491E7A86BB3430D5EED72DDDDAA0A52DB4EB62472F19C93399C`. [Ten X300 checks](docs/PART-B2B-CHECK.md) cover the file-copy update and B2b flows.

### Known issues and open questions
- ObsoleteLintCustomCheck in the AndroidX lifecycle registry skipped UnsafeLifecycleWhenUsage and RepeatOnLifecycleWrongUsage. No checks disabled locally.
- Not verified — no Android instrumentation run or owner evidence of Update, retained data, card destinations, device appearance, status values or copied report. Prior phone gates remain open. Which X300 steps passed or failed? For failures record installer text or a screenshot and a reviewed Diagnostics copy if relevant.

### Concepts used (teach-back)
- Every visible leaf counts once, even when its subject has several levels.
- A recurring task contributes one next open date. Ticking today does not create overdue copies.
- A saved topic ID follows a rename. Home resolves it against the current tree.
- Turning auto-enrol off keeps existing reviews and manual enrolment available.
- Event IDs keep insertion order when the clock changes. The clipboard report excludes free-form details.

## Phase 2 · Close-out fixes

### P2-10 · 2026-12-20 · complete locally
- Step 0 at c21160c · git status clean. Incremental offline :app:assembleDebug :app:testDebugUnitTest succeeded, 62/62 and no skips. No new owner evidence.
- TopicVisit, TopicScreen, PrepBuddyShell, StudyViewModel, StudyRepository, TopicVisitTest, DatabaseTest and ShellTest. One RESUMED interval of 10 seconds, reset on pause. A manual choice or automatic mark consumes the visit, including after Undo.
- Offline :app:testDebugUnitTest filtered to TopicVisitTest, automaticReading*, readingMarks* and customTopic* passed 6/7 initially. Reading snackbar timed out with Compose time and Android uptime advancing independently.
- Used one lifecycle-bound coroutine delay. TopicVisitTest and readingMarks* rerun passed 5/5. Covered threshold, interruption, leaf status, manual suppression, Undo, custom leaf, exact row restoration and no revision writes.
- Not verified — physical elapsed time, X300 background transitions, instrumentation execution. Combined gate at P2-12.
- Commit `P2-10: mark visible unstarted leaves in progress with Undo`.

### P2-11 · 2026-12-20 · complete locally
- FloatingActionList, TasksScreen, ChecklistsScreen, PrepBuddyShell and ShellTest. Tasks, checklist overview and checklist detail now scroll behind bottom-right controls. Measured action height sets the end padding. Snackbars sit above controls.
- Moved filter side padding inside the scroll area. Checked other screens. Home’s Add task scrolls with content, and no other list had a fixed bottom action band.
- Offline :app:testDebugUnitTest filtered to ShellTest lastRow*, tasksAnd*, hiddenTask* and bothPalettes* passed 4/4.
- Simulated 80 rows with last row above controls and list extending below, snackbar clearance and repeat copy, edge-to-edge filter viewport with All fully visible and both palettes at 160%.
- Not verified — X300 insets, physical scroll and tap behavior, instrumentation execution. Combined gate at P2-12.
- Commit `P2-11: float list actions and extend task filters to the edge`.

### P2-12 · 2026-12-20 · complete locally
- RevisionPolicy, Dashboard, ReviseScreen, TaskPresentation, RevisionQueueTest, ShellTest, app/build.gradle.kts and docs/TASKS.md. Active leaves only, future dates ordered by due date then ID. First five open notes, full enrolment count retained.
- Offline :app:testDebugUnitTest filtered to RevisionQueueTest, RevisionTest, DashboardTest, TaskPresentationTest, opensHome* and previouslyDone* passed 15/15. Covered empty, mixed, year boundary, ties, cap, rollover and tapping Upcoming.
- `.\gradlew.bat --offline --max-workers=1 --continue --console=plain :app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:lintDebug` passed once in 5m 31s. Both APKs built. XML totals 72/72 (43 plain JVM, 29 Robolectric), zero skips. Lint 0 errors, 1 existing warning.
- `git diff --exit-code c21160c -- app/schemas instruction.md "study material"` clean. `apksigner.bat verify --verbose --print-certs` verified one v2 signer matching the pin at c21160c. `aapt2.exe dump badging` confirmed Prep Buddy, com.prepbuddy.app 0.4.1 (8).
- Not verified — Android instrumentation execution, real X300 Update and retained data, lifecycle timing, list gestures and upcoming navigation. AndroidX ObsoleteLintCustomCheck skipped UnsafeLifecycleWhenUsage and RepeatOnLifecycleWrongUsage.
- Commit `P2-12: show the next revision and upcoming topics in 0.4.1`.

### Phase 2 fixes handoff · owner gate open
- Review at P2-10. Completed the reader (1164978), list controls (f121bc1) and Revise (P2-12) only. No Phase 3 work.
- Signed debug APK `app/build/outputs/apk/debug/app-debug.apk`. `Get-FileHash -Algorithm SHA256` returned `846768D9A003434A4F002160E0B281E3DD9062429791AFAFD8CAA4610F2D3AFB`.
- Open question — which of the [six X300 checks](docs/TASKS.md#phase-2-close-out-fixes--041-8--vivo-x300-checks-pending) pass on the phone? Prior device gates remain open.

### Concepts used (teach-back)
- Pausing cancels the reader delay. Returning starts a fresh visible interval.
- A visit remembers a manual choice or automatic mark, so Undo cannot restart its timer.
- A list can scroll behind floating controls and still leave room to reveal its last row.
- The upcoming preview has five places. The enrolment total counts every active schedule.

### P3-A-M1 · 2026-12-20 · complete locally
- AGENTS.md, docs/CHECKPOINT.md, domain/Timer.kt and TimerTest.kt. Authorized Part A only. Prior X300 checks remain open.
- Step 0 reviewed the requested sections. `git status --short --branch` clean at dbd632a. Wrapper cache access denied in sandbox, retried with cache access.
- Offline single-worker `.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest` succeeded (52 up-to-date).
- Offline `.\gradlew.bat :app:testDebugUnitTest --tests '*TimerTest'` passed 6/6. Covered rollback, pause, planned ends, manual/auto catch-up, target, repeat calls, DST and midnight.
- Waiting represents the next unstarted phase. The target ends on focus. Only continuous focus intervals are emitted.
- Not verified — persistence, UI, instrumentation execution and phone timing.
- Commit `P3-A-M1: derive timer transitions and local day splits`.

### P3-A-M2 · 2026-12-20 · complete locally
- TimerDao, TimerRepository, TimerPreferences, TimerViewModel, PrepDatabase, AppContainer, MainActivity, LocalDays and Diagnostics. Room v1 unchanged.
- Added TimerRepositoryTest and updated SettingsPersistenceTest, DiagnosticsTest and ShellTest for the new opening event.
- Offline `.\gradlew.bat :app:testDebugUnitTest` filtered to TimerRepositoryTest, SettingsPersistenceTest, DiagnosticsTest and ShellTest.diagnosticsCopiesStartupReconciliation passed 12/12 in 3m 10s.
- Simulated midnight, resume, cutoff, discard, late and repeated finishes, stale actions, focus-only Pomodoro and safe copied results. `git diff --exit-code dbd632a -- app/schemas` clean.
- Apply the minimum to total focus across the group. Room retains short drafts until discard. Log separately after commit to protect session writes.
- Not verified — physical process death, real clipboard and time changes, instrumentation execution and Timer tab.
- Commit `P3-A-M2: persist timer groups and reconcile on resume`.

### P3-A-M3 · 2026-12-20 · complete locally
- TimerScreen, TimerOptions, MainActivity, PrepBuddyShell, TopicScreen, TopicPicker, strings, ShellTest, TimerPresentationTest and app/build.gradle.kts. Version 0.5.0 (9).
- Offline `.\gradlew.bat :app:testDebugUnitTest` filtered to TimerPresentationTest and ShellTest opensHome*, bothPalettes*, studyThisTopic*, timerDisplays*, notesAllow*, hiddenTask* passed 7/7.
- Simulated tab, linked notes without starting, Finished length, Today, Done, both palettes at 160% and task picker navigation. Verified formatting around second and hour boundaries.
- Kept the display clock stable across a day change. Filtered ShellTest openStopwatch*, timerDisplays* and bothPalettes* passed 3/3 including 02:05 elapsed and 1 min today.
- Notes select the next session if already active. Only a visible Timer can keep the screen awake. Defaults persist independently of active settings.
- Not verified — real lock, screen-on behavior, physical keyboard/layout, instrumentation execution, final gate and APK signature.
- Commit `P3-A-M3: connect Timer controls and topic study shortcut in 0.5.0`.

### P3-A-M4 · 2026-12-20 · complete locally
- docs/TASKS.md, docs/CHECKPOINT.md and progress.md. [Eight X300 checks](docs/TASKS.md#part-a--timer-engine--050-9--vivo-x300-checks-pending). Stopped after Part A.
- `.\gradlew.bat --offline --max-workers=1 --console=plain --continue :app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:lintDebug` passed once in 5m 29s. Both APKs built. XML 89/89 (52 plain JVM, 37 Robolectric), zero skips. Lint 0 errors, 1 existing warning.
- `apksigner.bat verify --verbose --print-certs` verified one v2 signer matching the dbd632a pin. `aapt2.exe dump badging` confirmed Prep Buddy, com.prepbuddy.app 0.5.0 (9).
- `Get-FileHash -Algorithm SHA256` on `app/build/outputs/apk/debug/app-debug.apk` returned `FFC0B6455173D4A5E7C18B0E769282FD22DA89EA97172175B749EDBA782834FA`.
- `git diff --exit-code dbd632a -- app/schemas instruction.md "study material" app/src/main/AndroidManifest.xml` clean. No alerts in this part.
- Not verified — Android instrumentation execution, X300 update and data retention, physical clock, lock, clipboard, screen-on and notes shortcut. AndroidX ObsoleteLintCustomCheck skipped UnsafeLifecycleWhenUsage and RepeatOnLifecycleWrongUsage. Prior phone gates remain open.
- Commit `P3-A-M4: verify the signed timer APK and record X300 checks`.

### Review of Part A · 2026-12-20
- Checkpoint complete through deb4574. Clean Git status. Offline `.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest` succeeded in 21s (52 up-to-date). X300 results remain open.

### P3-B-M1 · 2026-12-20 · complete locally
- domain/Sessions.kt, data/SessionRepository.kt, PrepDatabase, TimerRepository, SessionAggregationTest and SessionDatabaseTest. Part A review above.
- Offline `.\gradlew.bat :app:testDebugUnitTest` filtered to SessionAggregationTest, SessionDatabaseTest, TimerRepositoryTest, ShellTest.openStopwatch* and ShellTest.timerDisplays* passed 13/13 in 2m 43s.
- Checked midnight, DST, clipped date ranges, pauses, subject descendants, Unassigned, empty days, 10,000 intervals, Room paging and Today. `git diff --exit-code 346f8d2 -- app/schemas` clean.
- Reused splitByDay. Pages load whole saved groups, then clip per-day totals. Today also counts current draft intervals and live focus once.
- Not verified — history UI, manual writes, instrumentation execution and real X300 totals.
- Commit `P3-B-M1: aggregate focus intervals by day and subject`.

### P3-B-M2 · 2026-12-21 · complete locally
- MainActivity, AppContainer, PrepBuddyShell, TasksScreen, TopicPicker, SessionViewModel, SessionHistoryScreen, ShellTest and SessionPresentationTest.
- Offline `.\gradlew.bat :app:testDebugUnitTest` filtered to SessionPresentationTest and ShellTest historyShows*, opensHome*, bothPalettes*, studyThisTopic*, hiddenTask* and tasksAnd* passed 7/7 in 2m 14s.
- Simulated one 10 min entry across a 15 min paused group, interval details, empty history, notes shortcut back to Timer and both palettes at 160%. Checked midnight and day labels.
- Shared Tasks pane controls and floating list geometry. Subject filtering uses the topic picker in subject-only mode. Load earlier widens the range by 30 local dates.
- Not verified — phone scrolling, physical filter taps, instrumentation execution and the M3 editor and actions.
- Commit `P3-B-M2: show paged session history and interval details`.

### P3-B-M3 · 2026-12-21 · complete locally
- SessionEdits, SessionEditor, SessionViewModel, SessionHistoryScreen, TaskEditor, SessionRepository, TimerRepository, Diagnostics, AppContainer, build.gradle.kts and tests. Version 0.5.1 (10).
- Offline `.\gradlew.bat :app:testDebugUnitTest` filtered to SessionEditsTest, SessionDatabaseTest, TimerRepositoryTest, DiagnosticsTest and ShellTest history*, manualEditor*, hiddenTask* passed 24/24 in 3m 53s. Removed two redundant null assertions for the final build.
- Tested future, length, DST, midnight edits, touching, clashes with drafts/live focus, pause gaps, stale edits, atomic group Undo, event privacy, Finished and Today. Simulated a named clash and snackbar restoration.
- Multi-interval timers permit assignment and note changes only, for the whole group. Single timers retain their source. Undo rechecks for new overlaps.
- An earlier end time crosses midnight. Moving an overnight start to 00:05 before a 00:10 end keeps the end date and gives five minutes.
- Not verified — vivo date/time pickers, filter gestures, physical data retention and instrumentation execution.
- Commit `P3-B-M3: validate manual sessions and edit or undo whole groups`.

### P3-B-M4 · 2026-12-21 · complete locally
- docs/TASKS.md, docs/CHECKPOINT.md and progress.md. [Eight X300 checks](docs/TASKS.md#part-b--session-history--051-10--vivo-x300-checks-pending). Stopped after Part B.
- `.\gradlew.bat --offline --max-workers=1 --console=plain --continue :app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:lintDebug` passed once in 6m 34s. Both APKs built. XML 109/109 (64 plain JVM, 45 Robolectric), zero skips. Lint 0 errors, 1 existing warning.
- `apksigner.bat verify --verbose --print-certs` verified one v2 signer matching the 346f8d2 pin. `aapt2.exe dump badging` confirmed Prep Buddy, com.prepbuddy.app 0.5.1 (10).
- `Get-FileHash -Algorithm SHA256` on `app/build/outputs/apk/debug/app-debug.apk` returned `9B2DC77F262F5A6A23FEEF967D701AF37933EF040F7F67A43EFEBBCF5148A6A4`.
- `git diff --exit-code 346f8d2 -- app/schemas instruction.md "study material" app/src/main/AndroidManifest.xml` clean. No Part C work.
- Not verified — Android instrumentation execution, X300 update, retained sessions, real time pickers, filter and Undo gestures. AndroidX ObsoleteLintCustomCheck skipped UnsafeLifecycleWhenUsage and RepeatOnLifecycleWrongUsage. Prior device gates remain open.
- Commit `P3-B-M4: verify the 0.5.1 APK and document X300 session checks`.

### Review of Part B · 2026-12-21
- Checkpoint complete through 13a5e95. Clean Git status. Offline `.\gradlew.bat :app:testDebugUnitTest` succeeded in 40s (35 up-to-date). X300 results pending.

### P3-CD-M1 · 2026-12-21 · complete locally
- Streak, StudyDays, PrepDatabase, Home, Settings, StreakScreen, wiring, PLAN and StreakTest.
- Offline `gradlew.bat :app:testDebugUnitTest` filtered to StreakTest SessionDatabaseTest ShellTest.opensHome* passed.
- Covered Monday, rest precedence, incomplete today, edits, threshold, Room history and Home smoke. DataStore allows zero or one new mark.
- Not verified — Heatmap gestures and contrast on phone, Android instrumentation execution and real X300 behavior.
- Commit `P3-CD-M1: calculate streaks and show weekly rest marks`.

### P3-CD-M2 · 2026-12-21 · complete locally
- Targets, DayRepository, GoalControls, Home shell, TimerViewModel, GoalTest and ShellTest.
- Offline `gradlew.bat :app:testDebugUnitTest` filtered to GoalTest ShellTest.opensHome* ShellTest.bothPalettes* ShellTest.dashboard* passed.
- Covered Monday cutover, fractional minutes, zero, exceeded and unset goals plus Home navigation and 160% palettes. Shortcut preserves active sessions.
- Not verified — Physical ring rendering and preference changes, Android instrumentation execution and real X300 behavior.
- Commit `P3-CD-M2: add daily and weekly goal rings and study shortcut`.

### P3-CD-M3 · 2026-12-21 · complete locally
- PLAN Notifications and alarms (written first), manifest, Alarms, ReminderDao, ReminderScheduler, Alerts, Consent, wiring, Diagnostics and AlarmTest.
- Offline `gradlew.bat :app:testDebugUnitTest` filtered to AlarmTest DiagnosticsTest ShellTest.diagnostics* ShellTest.opensHome* passed.
- Checked weekdays, repeat calculation, channel identity, API precision, denied and blocked cases and simulated startup report. API 37 sources linked in PLAN. Inexact fallback tracked.
- Not verified — OS delivery, power limits, consent and channels, Android instrumentation execution and real X300 behavior.
- Commit `P3-CD-M3: schedule one-shot alarms and request notification consent`.

### P3-CD-M4 · 2026-12-21 · complete locally
- RemindersScreen, SettingsViewModel, navigation, ReminderConditions, Conditions and tests, scheduler and app wiring.
- Offline `gradlew.bat :app:testDebugUnitTest` filtered to ConditionsTest AlarmTest RevisionQueueTest ShellTest.opensHome* passed.
- Verified revision due and nudge rules, risk at threshold, zero streak, rest exclusion and remaining minutes. Daily defaults off. Home smoke passed.
- Not verified — Ringtone availability, notification taps, scheduled delivery, Android instrumentation execution and real X300 behavior.
- Commit `P3-CD-M4: configure reminders and recheck study conditions at delivery`.

### P3-CD-M5 · 2026-12-21 · complete locally
- TimerAlerts, TimerRepository, TimerViewModel, Alerts, ReminderScheduler, manifest, AppContainer and timer tests.
- Offline `gradlew.bat :app:testDebugUnitTest` filtered to TimerAlertsTest TimerRepositoryTest TimerTest ShellTest.openStopwatch* passed.
- Fake-clock alarm registration, cancellation, static pause, actions, stale generation and concurrent open/receiver passed. One alert callback and one saved interval. No foreground service.
- Not verified — Actual notification sound, swipe, locking and OS chronometer, Android instrumentation execution and real X300 behavior.
- Commit `P3-CD-M5: guard timer deadlines and publish chronometer controls`.

### P3-CD-M6 · 2026-12-21 · complete locally
- ReliabilityScreen, SettingsLinks, Consent, SettingsViewModel, Alerts, ReminderScheduler, Diagnostics, shell and AlarmIntegrationTest.
- Offline `gradlew.bat :app:testDebugUnitTest` filtered to AlarmIntegrationTest DiagnosticsTest ShellTest.diagnostics* ShellTest.reliability* passed.
- Fixed the test compile error by calling ShadowAlarmManager’s static setter. Simulated an immediate post, one-minute AlarmClockInfo, repeated reschedule, countdown arm/cancel, paused actions and notification removal. Diagnostics count comes from successful registrations.
- Not verified — Actual settings links, OriginOS toggles, vibration and locked alarm, Android instrumentation execution and real X300 behavior.
- Commit `P3-CD-M6: add reliability checks and live alarm diagnostics`.

### P3-CD-M7 · 2026-12-21 · complete locally
- app/build.gradle.kts, docs/TASKS.md, docs/CHECKPOINT.md and progress.md. [14 X300 checks](docs/TASKS.md#parts-cd--060-11--vivo-x300-checks-pending). Stopped after C+D.
- Sole M7 gate `.\gradlew.bat --offline --max-workers=1 --console=plain --continue :app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:lintDebug` passed in 8m 5s. XML 122/122 (74 plain JVM, 48 Robolectric), zero skips. Android tests compiled.
- Lint 0 errors and 2 warnings. AndroidX ObsoleteLintCustomCheck skipped UnsafeLifecycleWhenUsage and RepeatOnLifecycleWrongUsage. Alerts.kt has a KTX toUri style suggestion.
- `apksigner.bat verify --verbose --print-certs` verified one v2 signer matching 96d8ef8. `aapt2.exe dump badging` confirmed Prep Buddy com.prepbuddy.app 0.6.0 (11), SCHEDULE capped at 32 and no INTERNET. `git diff --exit-code 96d8ef8 -- app/schemas instruction.md "study material"` clean.
- `Get-FileHash -Algorithm SHA256` on `app/build/outputs/apk/debug/app-debug.apk` returned `C5B7419DF7BD8F72DFC69D12E9AAFA89EEBB037D40C6A65FEA0EA2362014D02C`.
- Not verified — instrumentation execution, X300 retention, vendor switches, notification access, real Doze timing, sound, duplicate behavior, conditional delivery and reboot. Earlier phone gates open.
- Commit `P3-CD-M7: verify 0.6.0 and record vivo alert checks`.
## Review of Part C+D · 2026-12-21
Checkpoint complete at 8d77442, git status clean. Incremental .\gradlew.bat :app:testDebugUnitTest passed in 42s with cache access after sandbox lock denial. Not verified: phone results.

### P3-EFX-M1 · 2026-12-21 · complete locally
- TimerScreen, CountdownPicker, Countdown, Timer, TimerDao, TimerPreferences, TimerViewModel and affected tests. Room durationMs already supports seconds.
- Idle wheels have centred snap, tap, range and step actions. Start uses only a settled nonzero selection. Successful countdown starts remember seconds with legacy minute fallback.
- ` .\gradlew.bat --offline --max-workers=2 :app:testDebugUnitTest` with --tests for CountdownTest TimerTest TimerRepositoryTest SettingsPersistenceTest TimerPresentationTest ShellTest.countdownWheelStepsWithoutDragging TimerAlertsTest AlarmIntegrationTest SessionDatabaseTest passed in 3m 17s.
- Covered every legal second, invalid bounds, initial and remembered duration, existing timer and session simulations and a Compose adjustment.
- Not verified — physical flings, TalkBack, font scales, X300 persistence or instrumentation execution.
- Commit `P3-EFX-M1: set countdown seconds with accessible snap wheels`.


### P3-EFX-M2 · 2026-12-21 · complete locally
- Alerts, ReminderScheduler, TimerAlerts, TimerDao/Repository, AppContainer, ReliabilityScreen, PLAN and notification tests.
- Checked Android API 37 channel and builder docs. New DEFAULT channel with null sound and vibration off. Public standard progress layout includes study title. Reliability opens app notification settings.
- `.\gradlew.bat --offline --max-workers=2 :app:testDebugUnitTest --tests *TimerAlertsTest --tests *AlarmIntegrationTest --tests *ConditionsTest` passed in 1m 48s.
- Simulated pause, resume, reopen, discard, channel and chronometer. Checked wording for breaks and completion.
- Not verified — physical lock screen, actual sound, settings routing, OEM layout or instrumentation execution.
- Commit `P3-EFX-M2: replace the silent timer channel and use standard progress controls`.

### P3-EFX-M3 · 2026-12-21 · complete locally
- Alarms, Conditions, ReminderRepository/Scheduler, AppContainer clock, RemindersScreen, shell, pane switch, view models, alarm and navigation tests.
- Zero weekday mask means Once for study alarms only. Serialized changes, delivery and rescheduling. Also remove the next candidate when open coincides with delivery. Alarm taps preserve live or unsaved sessions.
- `.\gradlew.bat --offline --max-workers=2 :app:testDebugUnitTest` with --tests AlarmTest AlarmIntegrationTest ConditionsTest ShellTest.studyThisTopicPreselectsWithoutStarting ShellTest.opensHomeAndSwitchesAllFiveTabs passed in 2m 48s after fixing a shadowed weekday name.
- Fake clock and Robolectric covered week and year changes, enable, disable, duplicate rebuild, overdue Once, deletion and tab switching.
- Not verified — X300 consent, picker, Undo timing, actual ringing, notification routing and instrumentation execution.
- Commit `P3-EFX-M3: move study alarms to Timer and support one-shot scheduling`.

### P3-EFX-M4 · 2026-12-21 · complete locally
- Stats domain, SessionRepository and DAO, SessionViewModel, StatsScreen, shell, StatsTest and ShellTest.
- Use SessionWindow aggregation and the saved history stream, local timestamps for leaf and single tasks, recorded dates for recurring tasks and revision logs. Averages include every day in range.
- `.\gradlew.bat --offline --max-workers=2 :app:testDebugUnitTest --tests *StatsTest --tests *SessionAggregationTest --tests *ShellTest.statsOpensOnWeek` passed in 3m 6s.
- Checked midnight and hourly slices, Unassigned and root totals, Monday and year rollover, month lengths, zero days, local counts and Home navigation.
- Not verified — X300 chart taps, large type, real goal ring percentage, palettes and instrumentation execution.
- Commit `P3-EFX-M4: chart saved study and completions by calendar period`.

### P3-EFX-M5 · 2026-12-21 · complete locally
- BackupFormat, BackupValidation, BackupSql, BackupRepository/SettingsStore, BackupScreen, app wiring, scheduler, Diagnostics, PLAN and BackupTest. Stats query now excludes ENROL lifecycle records.
- All 14 data tables plus settings. SAF, private last three, checked read-back before replacement. Serialize timer and scheduler, gate settings publication and compensate failed commits. No shared crash recovery across files.
- `.\gradlew.bat --offline --max-workers=2 :app:testDebugUnitTest` with --tests BackupTest SettingsPersistenceTest DiagnosticsTest StatsTest DatabaseTest AlarmIntegrationTest passed in 4m 48s.
- Robolectric Room round trip, full wipe, alarms, revision counts, private restore/export, retention, malformed/truncated/newer data, references, failed copy and injected settings failure with rollback. Settings fault fixture uses in-memory DataStore.
- Not verified — actual SAF providers, X300 import/restore, storage exhaustion, picked ringtone availability and instrumentation execution.
- Commit `P3-EFX-M5: validate and restore complete backups with verified safety copies`.

### P3-EFX-M6 · 2026-12-21 · complete locally
- PLAN Widget first, version catalog, app Gradle, manifest and XML, StudyWidget, WidgetUpdates, Widget, app hooks, TimerRepositoryTest and WidgetTest.
- Stable Glance 1.2.0. Text and solid colour, Home link, current streak and saved minutes, generation checked stopwatch or Stop. Preserve short and unfinished sessions for review. Inexact midnight and launcher 30 minute fallback.
- `.\gradlew.bat --max-workers=2 :app:testDebugUnitTest --tests *WidgetTest` resolved Glance and passed in 10m 17s. Offline filtered WidgetTest TimerRepositoryTest SessionDatabaseTest SettingsPersistenceTest DiagnosticsTest AlarmIntegrationTest passed in 2m 24s.
- Checked zero, midnight, running, week boundary, refresh codes and duplicate/stale start and stop with the Room repository.
- Not verified — real launcher rendering, resizing, cold callbacks, large fonts, actual widget refresh timing, force stop or instrumentation execution.
- Commit `P3-EFX-M6: connect the responsive Glance widget to saved study and timer actions`.

### P3-EFX-M7 · 2026-12-21 · complete locally
- app/build.gradle.kts, docs/TASKS.md, docs/CHECKPOINT.md and progress.md. [Six new owner checks](docs/TASKS.md#parts-efx--070-12--vivo-x300-checks-pending).
- Sole full gate `.\gradlew.bat --max-workers=1 --continue :app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:lintDebug --console=plain` passed in 12m 54s. XML 138/138 (83 plain JVM, 55 Robolectric), zero skipped. Instrumentation compiled.
- Lint 0 errors, 12 warnings. AndroidX skipped UnsafeLifecycleWhenUsage and RepeatOnLifecycleWrongUsage. Other warnings cover dependency versions, two API 31 widget attributes, wheel recomposition and Uri KTX.
- `apksigner.bat verify --verbose --print-certs` confirmed one v2 signer matching the original fingerprint. `aapt2.exe dump badging` verified Prep Buddy com.prepbuddy.app 0.7.0 (12), exact access cap at 32 and no INTERNET. `git diff --exit-code 9bd796f -- app/schemas instruction.md "study material"` clean.
- `Get-FileHash -Algorithm SHA256` on `app/build/outputs/apk/debug/app-debug.apk` returned `1263F707B69AB8764798EB667F4BC6157C46D6B91A30907ED49371D4B8EF33E0`.
- Not verified — instrumentation execution, X300 in-place update, lock-screen visibility, physical controls, alarm delivery, Stats rendering, SAF storage and launcher behavior. Earlier gates remain open.
- Commit `P3-EFX-M7: verify and hand off the signed 0.7.0 update`.
## Phase 3 · local handoff complete · owner verification pending

**Summary.** E+F+X completes the local Phase 3 scope through the widget. No migration or signing change. Only the X300 can establish actual installation, lock-screen delivery, background timing, picker and launcher behavior. Phase 4 has not started.
**Previous review.** The earlier Phase 2 and Phase 3 local suites were included in the final gate. The Part C+D checkpoint was complete at entry. Its incremental unit build held up. Prior owner gates remain open. The reported silent notification prompted a replacement timer channel.
**Known issues.** AndroidX omitted two lifecycle checks. Wheel scrolling may cause frequent recomposition. OriginOS may hide or delay notifications and widget updates. Short sessions need review in Timer. Replacement compensates ordinary failures across two files and has no interrupted-launch recovery. A custom ringtone may need reselection.

**Concepts used**
- A snap list centres one row. Its position gives the selected number without maintaining a second counter.
- A notification channel keeps its original importance. A new channel ID lets the app choose new defaults.
- Room transactions group changes. A mutex holds back settings updates until the matching database commit finishes.
- StateFlow publishes the latest value to each screen. The session aggregator clips intervals at local boundaries before summing them.
- A launcher renders a Glance snapshot. A generation number lets the repository reject a second tap from an outdated view.

**Open questions.** Does the ongoing timer stay visible and quiet when locked? Does the X300 refresh after resizing, saving and reopening after force stop? Record the six new checks and outstanding earlier results before the next phase.

## Review of Part E+F+X
2026-12-21 · M7 c5bd1c2 complete, `git status` clean. After sandbox cache and signing access issues, `.\gradlew.bat --offline --no-daemon :app:assembleDebug :app:testDebugUnitTest` succeeded (52 up to date). Owner reports Phases 1–3 passed. Not verified — new Phase 4 checks.

## Phase 4 · E1 · audit product requirements and device evidence [complete]
- Date 2026-12-21
- Files — docs/GAPS.md, docs/CHECKPOINT.md and progress.md.
- Verified — Read instruction.md including §15 and PLAN. git grep and rg traced screens, tests, manifest, receivers and v1 schema. Existing debug lint report showed 12 warnings.
- Decisions — Flagged stale Once replacement, eager lists, absent miniature week chart and vibration pattern controls. Phone anchors reserved for E3.
- Not verified — Phase 4 X300 steps, actual notification timing, launcher, installer and picker. No instrumentation execution.
- Commit `P4-E1: audit product requirements and device evidence`

## Phase 4 · E2 · preserve rescheduled alarms and bound list rendering [complete]
- Date 2026-12-21
- Files — ReminderScheduler, Alerts, CountdownPicker, TopicPicker, StreakScreen, StatsScreen, widget resources, alarm/task tests and docs/GAPS.md.
- Verified — `gradlew.bat --offline :app:testDebugUnitTest` filtered to AlarmIntegrationTest and AlarmTest reproduced the missing replacement (1/5 failed). After the fix, alarm, countdown, stats, streak, task, widget and four ShellTest filters passed 24/24. XML and git grep confirmed five permissions, v1 export, no destructive calls.
- Decisions — Fixed four debug lint warnings in source, documented eight. Reviewed all floating actions and list empty states. Tested 10,000 tasks and DST gap/overlap.
- Not verified — X300 layout, timing, touch, instrumentation execution and final lint until E4.
- Commit `P4-E2: preserve rescheduled alarms and bound list rendering`

## Phase 4 · E3 · document the X300 checks and clean signing setup [complete]
- Date 2026-12-21
- Files — README.md, docs/DEVICE-TEST.md, docs/TEST-REPORT.md and docs/SETUP.md.
- Verified — PowerShell compared all 11 audit link anchors with checklist headings (zero missing), counted modules and located their longest sections. Checked commands and property names against the wrapper and app build. `git diff --check` passed.
- Decisions — Owner reports Phases 1–3 passed. M3 and M4 overlap, midnight and longer observation are optional. Counts distinguish prior full suite from E2 filters.
- Not verified — Fresh machine provisioning, Phase 4 X300 install, timing, menus, scroll, SAF, clipboard, widget, daily use and instrumentation execution.
- Commit `P4-E3: document the X300 checks and clean signing setup`

## Phase 4 · E4 · signed 1.0.0 (13) [complete]
- 2026-12-21 · app/build.gradle.kts, .gitignore, docs/GAPS.md, docs/TEST-REPORT.md, checkpoint, privacy edits below. Commit `P4-E4: verify and deliver signed 1.0.0 build 13`.
- `gradlew.bat --offline :app:testDebugUnitTest --tests '*SeedTest' --tests '*SeedDatabaseTest'` passed 9/9, confirming 8 subjects and 133 topics after redaction.
- `.\gradlew.bat --offline --no-daemon --max-workers=2 --continue --console=plain :app:assembleRelease :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:lintDebug` passed in 12m 30s. 140/140 passed, zero skipped, lint 0 errors and 8 documented warnings. Minification off to keep tested code paths.
- `apksigner.bat verify --verbose --print-certs` verified one v2 signer on both builds and equal SHA-256 certificate digests against the hash-checked 0.7.0 APK. `aapt2.exe dump badging` confirmed com.prepbuddy.app 1.0.0 (13), no INTERNET or storage. WorkManager adds ACCESS_NETWORK_STATE, WAKE_LOCK and FOREGROUND_SERVICE.
- `Get-FileHash -Algorithm SHA256` · `app/build/outputs/apk/release/app-release.apk` · `39987F72176F0B940B016705A92F10DE034AB15C49EA8C914153847F9FD5E365`.
- Not verified — X300 update, real alarms, reboot, widget, menus, midnight, theme, scrolling, backup, daily use and instrumentation execution. See docs/DEVICE-TEST.md.

### E4 privacy review

`git grep` found the owner name in instruction.md §0, one absolute root in BLUEPRINT, three APK paths in progress.md and five path occurrences across four lines in docs/progress-archive.md. Used `<owner>`, `<repo>` and `<sdk>`. No personal email matches. `git check-ignore` and `git ls-files` confirmed local properties, signing files, keystores, .local-tools, APKs and outputs ignored and untracked. Git history may still contain names, paths and author metadata. Publish a fresh repository from reviewed tracked files only, excluding .git and all ignored material.

[Exact before and after lines on this PC](.local-tools/phase4-private-lines.md) are kept outside Git so the old personal values do not return to the public log. PowerShell compared both replacements against HEAD and `git diff --numstat` confirmed exactly one line per protected file. Preserved BLUEPRINT's two trailing spaces for its Markdown line break.

| File and line | Before in private comparison | After |
|---|---|---|
| instruction.md 9 | [Owner line](.local-tools/phase4-private-lines.md#L5) | `- **Owner:** <owner>, final-year CS student. Strong in JavaScript, React and Node. New to Kotlin and Android. He builds this for his own daily use.` |
| study material/BLUEPRINT.md 4 | [Root line](.local-tools/phase4-private-lines.md#L14) | `` **Root** `<repo>` `` |

### Install 1.0.0 over the existing app

1. Finish any timer. In Settings → Backup tap Export backup, choose a local file and expect “Backup exported.”
2. Record a topic status, a task, theme, goal and session total. Note a future alarm time and the widget's totals.
3. Compare the release file's SHA-256 above, then [copy it to Download](docs/SETUP.md#install-by-file-copy). Stop on a mismatch.
4. Tap the APK in the phone file manager and choose Update. If blocked, record the installer text and keep the app and data intact.
5. Open Settings → About. Expect Prep Buddy 1.0.0 (build 13). Check the recorded theme and goal.
6. Open Subjects, Tasks and Timer → History. Expect the same status, task and total.
7. Check Timer → Alarms and Settings → Diagnostics. Expect the same enabled time and a schedule after update. Confirm one alert when due.
8. Tap the existing widget to reach Home. Save a stopwatch session over the minimum. Expect one History group and updated totals. Continue with [the full checks](docs/DEVICE-TEST.md).

## Phase 4 · C0 · freeze the study tree and cache lazy reader blocks [complete]
- Date 2026-12-21
- Files — seed-keys.txt, seed-v1 fixtures, ContentStructureTest, TopicNotesTest, SeedDatabaseTest, app build, SeedParser, SeedRepository, TopicScreen, PLAN and CONTENT-NOTES.
- Verified — `gradlew.bat --offline :app:testDebugUnitTest` with ContentStructureTest, SeedTest, SeedDatabaseTest, TopicNotesTest and two ShellTest filters passed 19/19. Median 5,250-word slice 2.473 ms and parse 2.482 ms.
- Decisions — H4 and lists already parsed. Improved wrapping and lazy reuse, cached topic blocks. All 141 keys frozen. Enforce 500 words on every edited or finished topic. Only unchanged short originals beyond the batch boundary are exempt during 1.0 drafting.
- Not verified — Actual phone frame timing, memory, instrumentation execution and remaining content. No APK build in C0.
- Commit `P4-C0: freeze the study tree and cache lazy reader blocks`

## Phase 4 · C1 · expand Big O, Arrays and Strings for style review [complete]
- Date 2026-12-21
- Files — `"study material/01-dsa.md"` through Strings, ContentStructureTest, docs/CONTENT-NOTES.md and checkpoint.
- Verified — `python -` executed 6/6 blocks plus 101 pair sizes, 19,530 arrays and text edge cases. `gradlew.bat --offline :app:testDebugUnitTest` filtered to ContentStructureTest, SeedTest, SeedDatabaseTest, TopicNotesTest and ShellTest.topicControlsUpdateAllLevelsAndSurviveResync passed 18/18. `git diff --check` passed.
- Decisions — 870 / 908 / 931 words. Preamble and Hashing onward unchanged. Last key `dsa-patterns/strings`. WAITING FOR OWNER: style approval. Read the Markdown and reply “approved” or send edits.
- Not verified — Style approval, actual X300 reading, remaining 130 topics, instrumentation execution and 1.1.0. No sample APK requested.
- Commit `P4-C1: expand Big O, Arrays and Strings for style review`
