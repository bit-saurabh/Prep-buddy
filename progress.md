# Progress Log

## Phase 1: Plan and scaffold  [status: in progress]
### P1-01: Initialize the log
- Date: 2026-12-18
- What changed (key files): Read instruction.md in full, initialized Git on main and created progress.md with just the requested title.
- Verified (command and result): `git show HEAD:progress.md` printed only `# Progress Log`.
- Not verified / needs device test: No Android project yet.
- Commit: 8808d90
- Decisions, surprises, blockers: No existing .git. Resolved Windows sandbox ownership and index.lock errors by assigning the new .git to the workspace owner. Entries name their task commit by message when the hash is not yet available.

### P1-02: Inspect Windows toolchain
- Date: 2026-12-18
- What changed (key files): Recorded the baseline here. Started local tool setup in .local-tools (excluded from version control).
- Verified (command and result): `java -version` and `javac -version` both 22.0.2, JAVA_HOME points to JDK 22. `where.exe` found no gradle, sdkmanager, emulator or adb on PATH. No SDK in the standard user directory, SDK environment variables, Gradle wrapper or AVD found. `C:\platform-tools\adb.exe version` reported 1.0.41 (37.0.1). `C:\platform-tools\adb.exe devices -l` started the server and listed zero devices.
- Not verified / needs device test: No authorized phone or running emulator. Vivo model and OS unknown.
- Commit: P1-02: record toolchain baseline
- Decisions, surprises, blockers: Sandbox ADB could not create `\.android`. Retried under the Windows owner successfully. Use the Gradle wrapper and an ignored project-local SDK. No global PATH changes.

### P1-03: Inspect all seed inputs and propose mapping
- Date: 2026-12-18
- What changed (key files): docs/PLAN.md records the inventory and proposed mapping. No app parser or seed data added.
- Verified (command and result): `Get-ChildItem -File -Recurse -LiteralPath "study material" | Measure-Object Length -Sum` gave 11 files, 221399 bytes. Read every file via Python Path.read_text (UTF-8) and scanned every line with fence tracking. Modules 01–08 have 8 H1s, 133 H2s, zero H3s and 128 fenced blocks. All fences closed.
- Not verified / needs device test: Mapping awaits owner confirmation. Import and parser tests belong to Phase 2.
- Commit: P1-03: document study material inventory and mapping
- Decisions, surprises, blockers: Propose 141 nodes, 133 leaves. Exclude the recall table, alternate blueprint and writing outline. File 08's heading reads Aptitude and communication.

### P1-04: Architecture, conventions and ordered work
- Date: 2026-12-18
- What changed (key files): Completed docs/PLAN.md, AGENTS.md and docs/TASKS.md. Included package boundaries, 14 proposed tables and indexes, navigation, algorithms, failure handling and phase gates.
- Verified (command and result): Python pathlib/re checks against the Markdown found all 11 real filenames, 14 schema rows and 22 ordered task IDs (8/7/7 across Phases 2–4). Reviewed the design against sections 2–10.
- Not verified / needs device test: Design only. No Room schema generated or feature behavior tested. Owner review pending.
- Commit: P1-04: plan architecture and phase gates
- Decisions, surprises, blockers: Proposed explicit seed rename mappings, dormant leaf history and recoverable Room/DataStore replacement. These are plans for later phases.

### P1-05: Build and exercise the shell
- Date: 2026-12-18
- What changed (key files): Added the root Gradle Kotlin DSL project, wrapper and version catalog, .gitignore, .gitattributes, app manifest, launcher resources, MainActivity, PrepBuddyShell, Tab, Theme, TabTest and ShellTest. Five placeholder destinations only. Tracked the original instructions and all 11 reference files byte-for-byte in this new repository. App identity uses the supplied defaults pending confirmation.
- Verified (command and result): `.\gradlew.bat --version` reported Gradle 9.9.4 on JDK 22.0.2. Used project-local Android SDK 37.2, Build Tools 37.0.0 and Platform Tools 37.0.3. `.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:lintDebug` succeeded. Both APKs built, TabTest passed (1/1) and the refreshed `:app:lintReportDebug --rerun` report shows 0 errors and 5 warnings.
- Verified (JVM navigation): `.\gradlew.bat -I .local-tools/smoke.gradle :app:testDebugUnitTest --info` ran TabTest and ShellTest with temporary Robolectric 4.18.1. Both passed. ShellTest opened MainActivity on Home, tapped Subjects, Tasks, Revise, Timer and Home, and checked selection and visible placeholder content on each. This did not exercise a physical Android installation.
- Verified (packaging): `apksigner.bat verify --verbose` verified one APK v2 signer. `aapt2.exe dump badging` and `dump permissions` confirmed Prep Buddy, com.prepbuddy.app.MainActivity, min 26, target 37, no INTERNET or storage access. `git hash-object --no-filters` matched all 12 input blobs against the index.
- Not verified / needs device test: `adb devices -l` showed no phone. `emulator -accel-check` reported no hypervisor driver. API 26 software boot stayed offline with SwiftShader, then the single-core GPU-off attempt exited -1073741819. No device install, actual launcher rendering, connected instrumentation or Vivo checks. Use an authorized phone or an accelerated emulator.
- Commit: P1-05: build themed five-tab Android shell and test wiring
- Decisions, surprises, blockers: Used a local SDK under .local-tools and ignored local.properties. The Gradle URL probe and Java download timed out. Generated the wrapper with a pinned distribution checksum and populated its cache with the verified ZIP. Resumed two interrupted emulator downloads and verified archive hashes. Gradle initially tried to reinstall the unrecognized 37.2 platform and reported an unaccepted license. Registered the extracted platform using Google's package metadata and license text. No license acceptance recorded. Escaped the drive colon after lint flagged the SDK path.
- Test fix: Transitive Espresso 3.5.0 failed on InputManager.getInstance() before navigation. Pinned test-only Espresso 3.7.0 and switched to the v2 Compose rule. The passing JVM run printed `Invalid ID 0x00000000` to stderr without a failed assertion. Check on-device logs if repeated.

## Phase 1: Plan and scaffold  [status: blocked]
### P1-06: Handoff and owner questions
- Date: 2026-12-18
- What changed (key files): Appended phase summary, device limitations, teach-back and section 14 questions to progress.md.
- Verified (command and result): `git log --oneline -5` showed 8808d90 (log), 6ab3d20 (tools), 25d6bd7 (mapping), 46390c4 (plan) and 75dd2e7 (shell). `git status --short` was empty after the scaffold commit. `Get-FileHash app/build/outputs/apk/debug/app-debug.apk` returned SHA-256 81AFCA74C6DC5EFD7E21AB50F3E8401DEED8D5D86059F87473243E4893E196D5.
- Not verified / needs device test: Owner review, phone launch and AndroidJUnitRunner execution on Android remain open.
- Commit: P1-06: record Phase 1 handoff and owner questions
- Decisions, surprises, blockers: Phase 1 deliverables are ready for review. The gate awaits owner answers and review. No Phase 2 work started.

### Phase summary
A single-module Compose shell with Home, Subjects, Tasks, Revise and Timer, a debug APK, tests, a seed proposal and the remaining phase checklists are ready. No tracking, seed import, data storage or other product features exist yet. From the repo root on this PC with one authorized phone, use:

```powershell
C:\platform-tools\adb.exe install -r .\app\build\outputs\apk\debug\app-debug.apk
C:\platform-tools\adb.exe shell am start -W -n com.prepbuddy.app/.MainActivity
```

### Known issues
- No authorized phone or functioning emulator. Run `.\gradlew.bat :app:connectedDebugAndroidTest` on a test device when available. The local JVM check does not verify installation, device rendering or Android instrumentation.
- Lint reported four version notices (Compose BOM, Activity, Navigation, Kotlin Compose plugin) and one outdated AndroidX lifecycle lint registry. UnsafeLifecycleWhenUsage and RepeatOnLifecycleWrongUsage were skipped. No lifecycle collection logic exists in this shell.
- The SDK and local smoke script are ignored machine-local files. Another checkout needs its own SDK. The Gradle wrapper is committed. The debug APK is an ignored build output.

### Concepts used (teach-back)
- A Kotlin composable resembles a React component. It describes what to show for the current state.
- The Activity hosts Compose and is Android's launch entry point.
- Navigation Compose keeps a back stack like a browser history. The selected tab follows its current route.
- MaterialTheme supplies shared colors and type styles like a React theme provider.
- The Gradle wrapper pins the build tool. The version catalog pins the libraries and plugins.
- A JVM test runs on the computer. An instrumented test installs a second APK and runs on Android.

### Open questions
1. What is the exact Vivo model, Android version and OriginOS or Funtouch OS version?
2. Will the phone be available over USB with debugging enabled and this PC authorized, or should I provide APKs only?
3. Confirm the name **Prep Buddy** and application ID **com.prepbuddy.app** before we build on this identity?
4. Approve 01–08 as eight subjects with 133 H2 leaves and future H3 sub-topics? Keep 09-one-page-cheat-sheet.md, BLUEPRINT.md and OUTLINE.md as references outside the app?
5. Should display titles drop numbering, decorative emoji and Markdown formatting, as in “01 · DSA patterns” → “DSA patterns”?
6. Confirm one rest day per Monday–Sunday week by default, neither adding to nor breaking the streak? Should that still apply if the marked day also meets the study threshold?
7. Is there another SDK or emulator setup on this machine I should use? The initial check found no SDK manager, global Gradle or emulator accelerator. The local wrapper and SDK cover the build. Should future device checks use USB or a separately configured accelerated emulator?
8. Have you reviewed docs/PLAN.md, and are there any changes needed before the Phase 1 gate can close?

## Phase 1: Close-out  [status: in progress]
### P1-07: Stable signing and versioned update
- Date: 2026-12-18
- What changed (key files): app/build.gradle.kts now uses one external PKCS12 configuration for both build types, rejects a different public certificate and raises versionCode from 1 to 2 (0.1.1). Imported the original signer for continuity. The ignored signing.properties and new keystore are private to the Windows owner.
- Verified (command and result): `git check-ignore signing.properties` matched. Checked ACLs and scanned changed files for private configuration. `.\gradlew.bat --offline :app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:lintDebug` succeeded. `.\gradlew.bat --offline :app:testDebugUnitTest :app:assembleRelease` succeeded with 1/1 normal JVM test. `apksigner.bat verify --print-certs` compared in memory confirmed the original APK, new debug APK and release signing check use one identical certificate.
- Not verified / needs device test: No in-place phone install, phone data-retention test, owner backup or restoration on another PC. Release build was a signing check only.
- Commit: P1-07: preserve the APK signer across debug and release
- Decisions, surprises, blockers: The original debug identity is still present in the original Windows debug store. Secure that profile and the two new private files. Changing the key would prevent an ordinary update. The public fingerprint alone cannot sign updates.

### P1-08: Exact alarm access
- Date: 2026-12-18
- What changed (key files): app/src/main/AndroidManifest.xml declares USE_EXACT_ALARM and caps SCHEDULE_EXACT_ALARM at API 32. No receivers or scheduling features added.
- Verified (command and result): Read Android Developers' Schedule alarms, Manifest.permission.USE_EXACT_ALARM and AlarmManager.setAlarmClock references. `aapt2.exe dump badging` and `dump xmltree` showed both declarations with the cap, com.prepbuddy.app, min 26, target 37 and no INTERNET or storage permission. `.\gradlew.bat --offline -I .local-tools/smoke.gradle :app:testDebugUnitTest` passed both TabTest and ShellTest on the JVM.
- Not verified / needs device test: No runtime permission, alert, OS delivery, channel or OriginOS behavior tested. Alarms remain Phase 3.
- Commit: P1-08: declare version-specific exact alarm access
- Decisions, surprises, blockers: Core user-visible timers and study alarms justify precision. No request screen on Android 13+. Only Android 12/12L need the older permission flow. Notification consent is separate.

### P1-09: Rebuild instructions and license handoff
- Date: 2026-12-18
- What changed (key files): docs/SETUP.md explains Windows prerequisites, the manual platform 37.2 registration from Google metadata, clean SDK setup, private signing restore, build checks and APK file copy. Added local Google command-line tools only to the ignored SDK.
- Verified (command and result): Compared downloads with Google's published archive checksums. The 24.0 sdkmanager compatibility script ignores --licenses. `sdkmanager.bat --help` from 20.0 listed interactive --licenses and --sdk_root. `Test-Path .local-tools/sdk/licenses` returned False. No acceptance command was run.
- Not verified / needs device test: No clean-machine rebuild, owner license acceptance, file transfer or installation on the X300.
- Commit: P1-09: document clean SDK setup and private signing recovery
- Decisions, surprises, blockers: Use the exact 20.0 command in SETUP.md for owner review. The current build used the existing local SDK and offline dependency cache.

## Phase 1: Plan and scaffold  [status: awaiting owner device check]
### P1-10: Approved amendments and manual verification
- Date: 2026-12-18
- What changed (key files): Appended approved section 15 to instruction.md. Updated docs/PLAN.md, docs/TASKS.md and AGENTS.md for the vivo X300 (OriginOS 7, Android 17), file-copy installation, manual test evidence and the confirmed Prep Buddy identity. All earlier device commands and open questions above are historical and superseded by section 15.
- Verified (command and result): Python pathlib, re and git show checks confirmed the original instructions and log remain prefixes, 15 planned tables, all 11 source filenames and 22 ordered future task IDs with explicit unrun checks. `git diff --check` passed. `Get-FileHash .\app\build\outputs\apk\debug\app-debug.apk -Algorithm SHA256` produced the digest below.
- Not verified / needs device test: No phone, emulator, connected instrumentation or device logs used. All phone checks below are for the owner. No future feature behavior was tested.
- Commit: P1-10: apply owner amendments and manual Phase 1 gate
- Decisions, surprises, blockers: Approved eight subjects and 133 leaf topics. Keep 09, BLUEPRINT and OUTLINE as references. Clean numbering, emoji and Markdown. Archive missing seed keys, start different keys fresh and count only actual leaves. One rest mark per Monday–Sunday week, with threshold qualification taking precedence. Validate imports, verify an automatic safety file and switch both stores atomically. Plan event_log and Diagnostics in Phase 2, then event producers in Phase 3.

### Phase summary
Phase 1 close-out is ready for the owner. Commits 0a2178c, 0f337ca and d29b532 cover signing, exact-alarm declarations and setup. The APK still contains only the themed five-tab shell. No Phase 2 work started. No licenses accepted.

- Debug APK: `C:\Users\Admin\Desktop\prep-buddy\app\build\outputs\apk\debug\app-debug.apk`
- SHA-256: `7E8C29F4AEDFDAE6166EABD83013A3264C6D4DD8BB0A2610993D56BE3427CB90`
- The account owner can review SDK terms manually from the repository root using `& ".\.local-tools\sdk\cmdline-tools\20.0\bin\sdkmanager.bat" "--sdk_root=$PWD\.local-tools\sdk" --licenses`. This is a PC setup step, independent of installing the APK.

### Known issues
- The owner installs by file copy only. JVM navigation passed and Android tests compiled. Actual Android instrumentation did not run. No experience on the X300 is inferred from JVM results.
- Lint reported zero errors and five warnings. Four concern dependency versions. Two AndroidX lifecycle checks were skipped by one obsolete lint registry warning.
- The original debug keystore still contains the signing identity. Protect it too. Private signing backup and a real install or update are unconfirmed.

### Concepts used (teach-back)
- Android compares the signer and package ID when you update an installed app.
- A higher versionCode tells Android this APK is newer. versionName is the label you see.
- A file hash identifies this exact APK. Two updates can have different hashes and the same signer.
- Alarm timing access and permission to display notifications are separate.
- A JVM simulation can check navigation. The owner checks what the phone installer and launcher do.

### Phase 1 gate checklist
- [x] Owner confirmed device, installation method, app identity, seed mapping, title cleanup and rest rule.
- [x] Debug APK built, hash recorded, signature matched the original, local tests passed and Android test APK compiled.
- [ ] Owner reviews the amended docs/PLAN.md and privately backs up the external keystore and ignored signing.properties.
- [ ] On the unlocked X300 select USB File transfer. Copy only app-debug.apk into internal storage → Download. Open the copied file from the phone's file manager, allow this source only if prompted and choose Update or Install. Expect version 0.1.1 and no conflict. On failure stop and report the exact message. Never uninstall or clear storage.
- [ ] Tap Open. Expect Home and the Prep Buddy title without permission prompts. Tap Subjects → Tasks → Revise → Timer → Home. Each tap should highlight the selected tab and show its heading and placeholder.
- [ ] Swipe away from Recents, reopen the book icon and confirm Home, five readable labels and no crash. Return any temporary installer permission to its prior state.
- [ ] Owner reports which checks passed, failed or were skipped. Keep Phase 1 awaiting owner device check until confirmed.

### Open questions
Did the X300 install or update and pass the shell checks above? Please report any differing screen text or installer message. No further product decisions are pending from section 14.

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
- App APK: `C:\Users\Admin\Desktop\prep-buddy\app\build\outputs\apk\debug\app-debug.apk`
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
- Debug APK: `C:\Users\Admin\Desktop\prep-buddy\app\build\outputs\apk\debug\app-debug.apk`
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
- Signed debug APK: `C:\Users\Admin\Desktop\prep-buddy\app\build\outputs\apk\debug\app-debug.apk`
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
