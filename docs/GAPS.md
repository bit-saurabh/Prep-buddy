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
| Replacing a due Once alarm | partial | ReminderScheduler.rebuild removes a future candidate even if the old delivery was suppressed. |
| §§4.5, 7.4 Alert channels and vibration patterns | partial | Alerts and ReminderRepository support sound and vibration on/off. No pattern picker. [Sound](DEVICE-TEST.md#o3) |
| §7.3 OriginOS reliability | partial | SettingsLinks and ReliabilityScreen use standard settings with app-details fallback. Vendor-specific deep links and exact menu names unconfirmed. [Record paths](DEVICE-TEST.md#m2) |
| §15.3 Local bounded Diagnostics | done | EventRepository, DiagnosticsTest, DiagnosticsScreen. Live channel totals and blocked count per PLAN P2-09, UTC and redacted Copy. [Compare events](DEVICE-TEST.md#m4) |
| §§4.6, 15.2 Streak, threshold before rest, heatmap | done | StreakTest, StreakScreen. [Rollover](DEVICE-TEST.md#o1) |
| §4.7 Compact and wide widget, actions and refresh | done | StudyWidget, WidgetUpdates, WidgetTest. Launcher period supplies fallback. [Session and force stop](DEVICE-TEST.md#m5), [rollover](DEVICE-TEST.md#o1) |
| §4.8 Home, goals, charts, theme | partial | DashboardTest, GoalTest, StatsTest, ThemeTest, PrepBuddyShell. Week bars live in Stats. Home lacks a separate mini week chart. [Appearance](DEVICE-TEST.md#m6) |
| §§4.9, 15.2 Backup and restore | done | BackupValidation, BackupRepository, BackupTest. Verified safety copy and rollback for ordinary failures. No cross-file crash recovery. [Round trip](DEVICE-TEST.md#m7) |
| §8 Navigation, action placement, empty and long lists | partial | TabTest, ShellTest, FloatingActionList. TopicPicker, Streak day details and Stats subject rows compose eagerly. [Layout](DEVICE-TEST.md#o2) |
| §§9–12, 15.1 Release and verification | partial | [Report](TEST-REPORT.md), [setup](SETUP.md). [Owner gate](DEVICE-TEST.md#o4) remains open. |

A separate dashboard chart, a vibration editor and speculative vendor integrations are outside this no-new-features pass.
