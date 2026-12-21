# Prep Buddy 1.0.0 on the vivo X300

OriginOS 7 · Android 17 · APK file copy only. These checks are pending. Record the build, local time, outcome and any delay for each ID. If a check fails, keep your data, take a screenshot and copy Settings → Diagnostics if available. Share only information you are comfortable sharing. Diagnostics times use UTC.

## Must run (about 30 minutes)

M3 and M4 share a ten-minute wait. Allow extra time for file transfer or a slow restart. Use a daytime test window clear of existing alarms.

### M1

**Update over the debug build.** On 0.7.0 finish any timer. Note a completed topic, a task, theme, goal, today's minutes, enabled alarm and widget. From Home → Settings → Backup → Export backup save a private local JSON. Expect “Backup exported.” Verify the APK hash and [copy the release](SETUP.md#install-by-file-copy). Tap **Update**. Stop on any conflict and record the installer text. Keep the installed app and its storage. Open Settings → About and expect 1.0.0 (build 13). Compare each recorded value and the widget. Nothing should reset.

### M2

**Record the real menus.** Open Settings → Make reminders reliable. Allow notifications for the test, follow Notification settings and the battery link, then return. Check that live rows reflect the phone, exact alarms show Allowed without a request, and Send a test notification now produces one notification. Open the phone's app and battery settings and the Recents card menu. Write down the actual labels, including unavailable choices. Note the old settings before changing any. Allow background use and auto-start for this test if available. Leave the card unlocked for the swipe test.

| Switch | Actual path | Original → test state |
|---|---|---|
| Auto-start | | |
| Background activity or high power use | | |
| Recents lock | | |

### M3

**Set up M4 first.** In Timer → Timer choose Stopwatch, note the wall time and tap Start. Lock briefly and check for a quiet ticking notification. Unlock, swipe Prep Buddy away from Recents and reboot while the stopwatch runs. Unlock once, leave the app closed, then lock for at least ten minutes. After the alerts in M4, reopen Timer. Expect elapsed time close to the full wall-clock interval, including the reboot. Pause for 15 seconds, resume, then Stop. Expect one saved group in History, excluding the pause. Check the notification clears. Record missing lock-screen controls separately.

### M4

**Alarms after reboot with battery saver.** Before M3 turn on battery saver, record existing reminder settings and set Timer → Alarms → + Alarm → Time to ten minutes ahead, label “Reboot check”, choose Once, enable and Save. Set Settings → Reminders → Revision reminder to twelve minutes ahead and enable it. Note the Revise due count. Start M3 immediately. Expect one study alert at its time and Once switched off afterwards. Expect one revision alert with the current count if any are due. With zero due, expect no revision alert and a NO_DUE_ITEMS event. Compare scheduled and fired times in Diagnostics, including BOOT and any suppression. Record delays, duplicate alerts or missing posts. Restore original reminder and battery settings and remove only the test alarm.

### M5

**Widget.** Check M3's saved minutes in Home and on the launcher. Add Prep Buddy via the launcher widget picker if needed. Resize from compact to wide and tap the body to open Home. Expect streak, today and Monday-week totals in both sizes. With no active timer, use widget Start, wait beyond the save minimum and tap Stop once. Expect Running, then updated saved totals and a single new group. In phone Settings → Apps → Prep Buddy choose Force stop. A stale or grey widget while stopped is possible. Open Prep Buddy manually and save another stopwatch session over the minimum. Expect the widget to become usable and update again.

### M6

**Appearance and real notes.** In Settings → Appearance try Light, Dark and System. Reopen the app and expect the last choice to persist. Restore the original choice when finished. In Subjects open each row below, scroll to the end and back, pan code and tables sideways, and return to the same tree position. Expect responsive scrolling, readable contrast and no cut-off labels. Reading an untouched topic can move it to In progress. Re-sync twice from Settings and expect matching progress and custom edits to remain. Counts are for original topics only.

| Subject | Topics | Longest body in 1.0 by characters |
|---|---:|---|
| DSA | 28 | Union-find |
| OOP | 13 | Low-level design |
| DBMS | 14 | Transactions and ACID |
| OS and networks | 13 | CPU scheduling |
| System design | 16 | Replication and consistency |
| Web | 17 | React hooks |
| AI | 17 | Tool calling and agents |
| Aptitude and communication | 15 | Self-introduction |

### M7

**Round trip.** Finish all timers and export a **fresh** private backup after M6. Note the theme and task count. Add only a disposable task called “After export” and change the theme. Select Import backup and the new file, review its date and counts, then Cancel. Expect the task and changed theme to remain. If there have been no other edits since export, repeat and tap Import. Expect the original theme and count, no disposable task, unchanged earlier sessions and alarms, and a new entry under Safety copies. If the preview is unexpected, cancel and keep your current data.

## Optional

### O1

**Real midnight.** Note the daily threshold, current streak, week's minutes, rest marks and today's saved minutes. Create and tick a daily task. Start a stopwatch at 23:55, pause at 23:58, resume at 00:02 and stop at 00:07. Check History and Home → Stats → Day either side of midnight. Expect about three minutes before and five after, with no paused minutes. The daily task should return unchecked. Yesterday adds a streak day if it qualified, otherwise a marked rest preserves it and a miss breaks it. An unfinished today does not break it. Check the widget's new date totals after saving. On Monday its week starts again. Record any rollover delay.

### O2

**Size and navigation.** Increase system text size. Scroll long Tasks, Checklists, checklist items, Timer → Alarms and History lists. Expect rows to pass behind the floating buttons with no fixed blank strip and the last item fully reachable. Open a long topic and rotate. Check code, tables and status. Rate one due item Medium in Revise and check the next interval in History or Upcoming. Restore text size.

### O3

**Controls and sound.** Start a countdown over one minute, turn the screen off, use Pause and Resume on the notification, and wait for zero. Expect a quiet ongoing notification and one finish alert. Try the one-minute test alarm with the phone locked. Check sound and vibration against the system channel settings. Record overrides.

### O4

**Daily use.** For several days compare streak, task recurrence, scheduled times, revisions, session totals and the widget. Record which optional checks ran, dates and any discrepancies. This evidence closes the phone review.
