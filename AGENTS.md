# Prep Buddy working agreement

Read instruction.md completely at the start of every phase. Section 15 supersedes conflicting earlier rules. Every session read AGENTS.md, docs/PLAN.md, docs/TASKS.md and the latest progress.md. See docs/SETUP.md for machine setup. Further edits to instruction.md need owner approval. Never edit the contents of `"study material/"`. Quote paths containing spaces.

## Workflow and evidence

- Stay in the requested phase. The owner authorized Phase 2 Part A+ for P2-04 only. The prior device result remains unrecorded. Never start the next phase early. Re-run previous local checks and review owner evidence at the start of Phases 2–4. Follow task order and commit once per task, e.g. `P2-06: revision scheduler + tests`. Never rewrite history.
- Append a section 11 entry to progress.md for each task. Include status, ID, date, files, commands with actual outcomes, a specific list of checks that could not run, commit reference and decisions or blockers. Use a unique commit subject when the hash is pending. Close a phase with summary, previous review when applicable, known issues, 4–6 teach-back lines and open questions. Put unresolved decisions there. Report the exact command, error, attempts and options on a blocker. Stop on a widget blocker.
- Local completion requires a successful build, relevant passing JVM tests, instrumentation compilation and an accurate log. Run local simulations where available. A compiled test, simulated UI and owner-confirmed phone result are distinct evidence. Never report an unavailable test as passed. Keep each device gate open until the owner supplies results.
- Target **Prep Buddy** / `com.prepbuddy.app`, vivo X300, OriginOS 7, Android 17. No developer options, debugging bridge, connected test execution, device logs or emulator. Never request them. The only install method is APK file copy. Every handoff includes path, SHA-256 and an owner checklist with exact actions and expected results. Use [SETUP](docs/SETUP.md) for file transfer and [TASKS](docs/TASKS.md) for manual checks. Ask for screenshots, installer text and later copied Diagnostics when useful. Never recommend uninstalling or clearing data to fix a failed update.

## Build and signing

Windows PowerShell from the checkout, wrapper, compatible JDK (tested 22), SDK 37.2 and Build Tools 37.0.0. Only the owner can accept SDK licenses. Never automate acceptance. Keep machine paths and credentials private.

```powershell
java -version
.\gradlew.bat --version
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:lintDebug
Get-FileHash .\app\build\outputs\apk\debug\app-debug.apk -Algorithm SHA256
& ".\.local-tools\sdk\build-tools\37.0.0\apksigner.bat" verify --verbose .\app\build\outputs\apk\debug\app-debug.apk
```

From P2-01, testDebugUnitTest includes the shared AndroidJUnit4 tests via Robolectric. Run the wrapper directly without a local init script. Maintain instrumented tests for Room, migrations, real seed import and navigation and document their unexecuted status.

Every debug and release APK must use the original identity in the external PKCS12 referenced by ignored signing.properties. Preserve the fingerprint check and raise versionCode on every delivery. If signing fails, stop and restore the private backup. Never create a replacement signer, print signing configuration, put the key path in logs or progress.md, or commit private files, local SDKs or APKs. Verify the output signature before handoff.

## Development conventions

Use idiomatic Kotlin, one app module, Compose Material 3, Navigation Compose, Gradle Kotlin DSL and a version catalog. Justify dependencies and patterns in PLAN.md. Comment surprising platform behavior. No INTERNET, analytics, cloud backup, backend or broad storage permission.

Use ui → ViewModel/StateFlow → repositories → Room/DataStore. Keep domain pure, inject time and isolate platform APIs. Use manual AppContainer wiring. Keep SQL and DAOs out of UI. Use UTC milliseconds, local ISO dates and Monday weeks. Commit Room schemas and explicit migrations. Never use destructive fallback. Test pure logic and keep screens accessible at system font scale.

- Seed 01–08 only, eight subjects and 133 H2 leaves. Drop numbering, emoji and Markdown formatting. Keep 09, BLUEPRINT and OUTLINE as references. Match seedKey only, archive missing keys and start new keys without transferred progress. Derive parents solely from current leaves.
- One marked rest per Monday–Sunday week. Meeting the threshold counts first. Otherwise a marked day bridges the streak without adding a day.
- USE_EXACT_ALARM on 33+ with no request screen. SCHEDULE_EXACT_ALARM and special access only on 31–32. Retain setAlarmClock for study and timer alerts, notification consent and visible scheduling fallback.
- Plan Settings → Diagnostics with Copy and live permissions/channels. Phase 2 creates event_log capped at 200 and its screen. Phase 3 records alarm schedule, due time, firing, suppression reasons, timer transitions, reconcile outcomes and widget refreshes.
- Restore only after full validation, confirmation and an automatic verified safety file. Switch all stores together atomically. Keep the prior data on failure. Do not build interrupted-launch recovery.
