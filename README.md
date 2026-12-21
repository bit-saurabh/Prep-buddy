# Prep Buddy

Prep Buddy is an offline Android study tracker for interview preparation. It bundles eight subjects and 133 topics and keeps study time, tasks and revision history together on one phone.

## What you can do

- Read the bundled notes, add your own topics and track progress across each subject.
- Plan recurring tasks, run reusable checklists and rate scheduled reviews.
- Use a stopwatch, countdown or Pomodoro timer. Add manual sessions and inspect daily, weekly and monthly charts.
- Set goals, track streaks and mark a weekly rest day.
- Schedule study alarms and conditional reminders, inspect local Diagnostics and control a stopwatch from a resizable home-screen widget.
- Follow the system theme or choose light or dark. Export and restore a versioned JSON backup.

## How it works

The single Kotlin app uses Jetpack Compose, Material 3 and Navigation Compose. Screens collect StateFlow from ViewModels. Repositories coordinate Room and Preferences DataStore. Pure Kotlin functions calculate schedules, progress and local-day totals. AppContainer connects these pieces to AlarmManager, notifications, Glance and Android receivers. See [the design](docs/PLAN.md) and [requirements audit](docs/GAPS.md).

## Build and test

Follow [Windows setup and signing](docs/SETUP.md) first. Both builds require the original private signing identity. A public checkout alone cannot sign an update. Use the checked-in wrapper from PowerShell.

```powershell
.\gradlew.bat :app:assembleRelease
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:lintDebug
```

The JVM task includes local Robolectric simulations. The Android test APK is compiled separately. See [test results](docs/TEST-REPORT.md) and [phone checks](docs/DEVICE-TEST.md). Install the signed app by file copy over the existing installation.

## Privacy

There is no network permission, account, analytics service or automatic cloud backup. Data stays on the device. You control exports and clipboard copies. Keep plain-text JSON backups private and choose local storage. A running timer's study title can appear on the lock screen.

## Screenshots

| Home | Topic reader | Timer | Widget |
|---|---|---|---|
| Add Home screenshot | Add reader screenshot | Add timer screenshot | Add widget screenshot |

## Licence

No licence has been chosen.
