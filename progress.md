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
