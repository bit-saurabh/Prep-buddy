# Prep Buddy verification

## Local evidence

| Build or pass | Result | Scope |
|---|---|---|
| 0.7.0 (12), previous gate | 138/138 passed, 0 skipped | 83 plain JVM, 55 Robolectric. Debug and Android test APKs built. |
| Phase 4 entry | Gradle successful, 52 up to date | Incremental debug assembly and unit task reused existing outputs. |
| E2 regression | 1 of 5 initially failed | Delayed Once delivery removed an edited future alarm. Reproduced before fixing. |
| E2 after fix | 24/24 passed, 0 skipped | Eight suites including scheduler simulation, DST, 10,000 recurring tasks, layout, countdown, widget, stats and streak. |

Counts are per invocation. Filtered checks overlap the full suite. Room, packaged seeds and Compose tests run locally with Robolectric. The Android test APK gives compilation coverage only. Room v1 is still the sole schema, so there is no migration pair to execute.

## Phone evidence

The owner reports that the Phase 1, 2 and 3 checklists passed on the vivo X300. This supersedes the pending wording in older handoffs. No individual times or screenshots were supplied here. The [Phase 4 checks](DEVICE-TEST.md) and follow-up daily use remain unrun. No on-device instrumentation ran.

## Known limits

- The app uses wall time across reboot. Clock edits, delayed unlock, power settings and force-stop can affect timing or delivery. A launcher may retain a stale view until reopening. Real paths, visibility, audio, clipboard, scrolling and file-picker behavior need the phone.
- Restore handles ordinary write failures with a verified safety copy and settings rollback. It cannot provide a shared crash commit for Room and DataStore. Avoid interrupting restore. A custom ringtone may need reselection.
- See [audit and lint dispositions](GAPS.md) for the absent Home mini chart, vibration pattern selection, vendor settings and skipped lifecycle checks. Clean-machine instructions were reviewed against the checkout, without provisioning a second machine.
