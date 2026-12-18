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
