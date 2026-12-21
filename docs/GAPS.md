# Phase 4 requirements audit

Status covers the implementation in this checkout. Phone checks are pending even where the implementation is complete. Section 15 and subsequent owner decisions take precedence. Evidence uses source basenames under `com.prepbuddy.app`.

| Requirement | Status | Evidence and device check |
|---|---|---|
| §§1–3, 13, 15.1 Offline, single app, manual DI, no cloud, SDK 26–37 | done | app/build.gradle.kts, PrepBuddyApplication, AndroidManifest.xml, data_extraction_rules.xml. [Update](DEVICE-TEST.md#m1) |
| §§5–6, 15.2 Seed, stable keys, archive and re-sync | done | SeedParser, SeedSync, SeedDatabaseTest. [Eight subjects](DEVICE-TEST.md#m6) |
| §§4.1, 5 Leaf progress, tree edits, bulk undo, UTC, Room | done | StudyRepository, ProgressTest, DatabaseTest, PrepDatabase, schemas/…/1.json. No v2 migration yet. [Continuity](DEVICE-TEST.md#m1) |
| §§6, 15.4 Offline topic reader, status and back | done | TopicScreen, TopicNotesTest, ShellTest. [Scale and scrolling](DEVICE-TEST.md#m6) |
| §4.2 Tasks, recurrence, completion history and reusable checklists | done | TasksTest, TaskPresentationTest, TaskDatabaseTest. [Midnight](DEVICE-TEST.md#o1) |
| §4.3 Rating, due queue, manual and first Done enrolment | done | RevisionPolicy, RevisionTest, RevisionDatabaseTest. PLAN B1 makes existing Done due today once. [Review](DEVICE-TEST.md#o2) |
| §§4.4, 7.2 Stopwatch, Pomodoro, focus intervals, manual history | done | TimerTest, TimerRepositoryTest, SessionAggregationTest, SessionDatabaseTest. [Reboot](DEVICE-TEST.md#m3), [midnight](DEVICE-TEST.md#o1) |
| Countdown presets and low importance ongoing channel | changed by owner decision | E+F+X M1–2 use CountdownPicker and silent DEFAULT in Alerts. [Lock screen](DEVICE-TEST.md#m3) |
| §§4.5, 7.1, 15.3 Precision, consent, boot, smart conditions | done | AndroidManifest.xml, Consent, ReminderScheduler, AlarmIntegrationTest, ConditionsTest. [Reboot with saver](DEVICE-TEST.md#m4) |
| Study alarm moved to Timer, includes Once | changed by owner decision | E+F+X M3, RemindersScreen. [Delivery](DEVICE-TEST.md#m4) |
| Replacing a due Once alarm | done | AlarmIntegrationTest reproduced a lost replacement. ReminderScheduler now removes a candidate only when the original was consumed. |
| §§4.5, 7.4 Alert channels and vibration patterns | partial | Alerts and ReminderRepository support sound and vibration on/off. No pattern picker. [Sound](DEVICE-TEST.md#o3) |
| §7.3 OriginOS reliability | partial | SettingsLinks and ReliabilityScreen use standard settings with app-details fallback. Vendor-specific deep links and exact menu names unconfirmed. [Record paths](DEVICE-TEST.md#m2) |
| §15.3 Local bounded Diagnostics | done | EventRepository, DiagnosticsTest, DiagnosticsScreen. Live channel totals and blocked count per PLAN P2-09, UTC and redacted Copy. [Compare events](DEVICE-TEST.md#m4) |
| §§4.6, 15.2 Streak, threshold before rest, heatmap | done | StreakTest, StreakScreen. [Rollover](DEVICE-TEST.md#o1) |
| §4.7 Compact and wide widget, actions and refresh | done | StudyWidget, WidgetUpdates, WidgetTest. Launcher period supplies fallback. [Session and force stop](DEVICE-TEST.md#m5), [rollover](DEVICE-TEST.md#o1) |
| §4.8 Home, goals, charts, theme | partial | DashboardTest, GoalTest, StatsTest, ThemeTest, PrepBuddyShell. Week bars live in Stats. Home lacks a separate mini week chart. [Appearance](DEVICE-TEST.md#m6) |
| §§4.9, 15.2 Backup and restore | done | BackupValidation, BackupRepository, BackupTest. Verified safety copy and rollback for ordinary failures. No cross-file crash recovery. [Round trip](DEVICE-TEST.md#m7) |
| §8 Navigation, action placement, empty and long lists | done | TabTest, ShellTest, FloatingActionList. TopicPicker, Streak day details and Stats subject rows now use lazy items. [Layout](DEVICE-TEST.md#o2) |
| §§9–12, 15.1 Release and verification | partial | [Report](TEST-REPORT.md), [setup](SETUP.md). [Owner gate](DEVICE-TEST.md#o4) remains open. |

A separate dashboard chart, a vibration editor and speculative vendor integrations are outside this no-new-features pass.

## E2 checks

- Tasks, Checklists (both levels), Alarms and History share FloatingActionList. Buttons overlay the list with measured end padding so its last row can clear wrapped actions. Other forms scroll with their actions. Check final space and touch targets on the phone.
- Study, revision, tasks, sessions, alarms, events and the reader use lazy rows and empty states. Home limits upcoming tasks to three. Safety copies are capped at three, Diagnostics at 200 and recurrence previews at ten. Large collections still take memory in repository snapshots.
- The source manifest has five permissions, no INTERNET or storage and non-exported receivers. RestoreReceiver handles boot, update, time, zone and exact access changes. SettingsLinks limits exact requests to API 31–32. PrepDatabase exports the tracked 15-table v1 with no destructive fallback.

- The 1.0.0 merged release manifest also contains WAKE_LOCK, ACCESS_NETWORK_STATE and FOREGROUND_SERVICE from AndroidX work-runtime 2.7.1, plus the app's signature-only receiver permission. No INTERNET or storage grant, and no app-defined foreground timer service.

## Lint triage

Moved widget cell dimensions to xml-v31, deferred wheel position reads to semantics and individual rows, and used toUri for selected sounds. The release gate confirmed eight remaining debug lint warnings and zero errors.

| Warning | Disposition |
|---|---|
| ObsoleteLintCustomCheck / incompatible lifecycle lint registry | AndroidX skipped UnsafeLifecycleWhenUsage and RepeatOnLifecycleWrongUsage. No project suppressions. Recheck with a compatible toolchain. |
| Compose BOM 2026.09.00 | Keep the UI set used for phone verification. A BOM upgrade changes multiple renderers. |
| Activity Compose 1.12.4 | Retain the tested Activity host and saved-state behavior. |
| Navigation Compose 2.9.7 | Leave back-stack restoration on the tested version pending a dedicated upgrade check. |
| Lifecycle runtime Compose 2.9.4 | Keep aligned with ViewModel Compose. A newer release is not proven to resolve the skipped lint checks here. |
| Lifecycle ViewModel Compose 2.9.4 | Upgrade together with the lifecycle runtime and recheck recreation. |
| DataStore Preferences 1.2.1 | Hold the persistence dependency used in backup rollback tests. |
| Kotlin Compose plugin 2.3.21 | Change the compiler in a coordinated Kotlin, KSP and AGP upgrade. |
