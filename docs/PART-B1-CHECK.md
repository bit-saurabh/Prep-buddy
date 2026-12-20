# Prep Buddy 0.3.0 · vivo X300 owner checks

OriginOS 7, Android 17. All boxes are pending phone checks. Use normal automatic date and time for every action below. Write down today's date as D. Keep a screenshot of any unexpected result, the version and step.

## Update and compare · no date change

- [ ] Before copying, open the installed app. Record Home's progress, DSA patterns counts, Arrays status, one other status and any custom topic. Use your actual counts. Arrays must already be Done before this update for the Arrays backfill check. If it is not Done, use another previously completed leaf for that check. Do not change progress just to match these examples.
- [ ] On the PC compare the SHA-256 in the latest progress.md handoff with `Get-FileHash .\app\build\outputs\apk\debug\app-debug.apk -Algorithm SHA256`. Stop if different. Follow [file transfer](SETUP.md#install-by-file-copy). Unlock the X300, connect USB, select File transfer and copy only that app-debug.apk to internal storage → Download. Wait for copying to finish.
- [ ] File Manager → Downloads → tap the new APK → **Update**. If prompted, allow this file manager temporarily, then revoke that permission afterwards. If Update is missing or blocked, stop and report the exact installer text and installed version. **Never uninstall or clear data.**
- [ ] Tap Open. Expect Home version 0.3.0. Compare Home, Subjects → DSA patterns, the recorded topics and custom data before making changes. Expect the same counts, statuses and notes. Stop on any discrepancy.

## Tasks · no date change

- [ ] Tap Tasks → + Task. Type “Read chapter”, notes “Examples”, choose Priority → High, keep Repeat → None and Due date D, set Due time to 09:00. Tap Topic, search Arrays, select the DSA entry and Save. Expect it in Today with the time and link. Tap the row to verify details and Cancel.
- [ ] Create “Late” the same way with yesterday's due date and Medium. Expect it highlighted in Today and Overdue. Tap the checkbox. Expect it to leave Overdue and appear in Done. Untick there. Expect it back in Today and Overdue.
- [ ] Add “Daily drill” using Repeat → Daily, Start date D and no end. Add “Weekly drill” using Weekly, choose today's weekday and the weekday two days later, start D. Add “Third day” using Every N days, enter 3 and select start D and end D+6. Save each. Expect all three in Today. Under Upcoming expect their next dates D+1, D+2 and D+3 respectively.
- [ ] Today → All priorities → High shows only the high priority example among these. Return to All priorities. Make an undated task with Clear beside Due date. Find it in All. Edit its title, Save and immediately tap Undo. Expect the original title. Reopen it, scroll to Delete task and tap Undo. Expect it restored.
- [ ] Tick Daily drill in Today. See it in Done, untick it, verify Today shows it unchecked and tick it once more. Long-press the Prep Buddy icon → App info → Force stop → confirm. Reopen from the icon → Tasks → Today. Expect the tick on Daily drill for D, other rules intact and Late still highlighted. Untick Daily drill and tick again for the rollover check.

## Reusable lists · no date change

- [ ] Tasks → Checklists → + Checklist. Enter “Interview bag” and Save. Open it, tap + Item, type “Pen”, Save, then add “Paper”. Tick both and tap Reset. Both boxes clear. Undo restores both. Reset again.
- [ ] Tap Add to today once → All checklists → Back to tasks → Today. Expect Pen and Paper once each in that order, both unticked. Tick Pen. Reopen Interview bag. Its Pen stays unchecked. Edit Paper to “Notebook” and Save. Today's copy stays Paper. Delete the checklist and tap Undo. Reopen it and check its order and ticks.

## Revision · no date change

Do these on the real date. For the examples below D is the day of the action. If you wait until later to rate an item, count from the day you actually rate it.

- [ ] Open **Revise** on the first day after installing. Expect every previously Done, visible leaf, including Arrays if previously Done, due today. In-progress and untouched topics should be absent. If you waited a day, expect the overdue count instead. The oldest due dates come first. Initial last rating is None. Tap History and expect no completed reviews on first use. Return to Due.
- [ ] Tap the **DSA patterns › Arrays** title, away from the buttons. Expect the Arrays notes, the existing Done status and “In revision · Next due” with the backfill date. Tap Back. Expect Revise. Tap **Done** on that row. Arrays should disappear from Due. History should show one Medium review, Step 1 → 2. Open Subjects → DSA patterns → Arrays. Expect Last rating Medium and next due **D+3**. For example, a review on 20 December is due on 23 December.
- [ ] In Subjects → DSA patterns → + Topic create “B1 check”. Tap that topic, confirm “No study notes” and “Not in revision”, then tap its status → Done. Expect “In revision · Next due” **D+1**. Back → Revise. Expect B1 check absent today. Leave it enrolled until the rollover check if doing that check.
- [ ] Create another temporary topic “B1 opt out”. In its notes tap Enrol. Expect tomorrow's date. Tap Un-enrol. Expect Not in revision. Mark it Done, change it to In progress, then Done again. Expect it to stay out. Force stop via App info and reopen. Check the same topic. Expect Not in revision and no duplicate Arrays entry in History. Progress should still show the two temporary completions.
- [ ] Note the current Revise due list, history and Arrays next date. In DSA patterns record the count and find an untouched topic with no revision schedule. Tap **Mark subject done** → **Mark all done**, then immediately **Undo** in the snackbar. Expect the original count. Reopen the untouched topic and expect Not in revision. Check Arrays still has the same date and B1 opt out is still out. Compare both Due and History with the recorded lists. All should match. New enrolments are due tomorrow, so today's due count alone cannot prove Undo.

## Rollover only · requires a different date

Waiting for the real dates is fine. The following alternative is optional. Finish all writes above while the real clock is active.

**While the clock is moved forward, only LOOK at screens. Do not complete, rate or edit anything, because that saves future dates.** Do not tick, reset, enrol, un-enrol, re-sync or perform bulk actions either. Only navigate and read.

- [ ] For the optional simulation first note the current clock settings. Search phone Settings for Date & time, turn off Automatic date and time and advance just the date to D+1. Leave the time zone unchanged. Reopen Prep Buddy. Expect Tasks → Today to show a fresh unticked Daily drill, no Weekly drill or Third day, and the unfinished Late one-off. Yesterday's daily tick remains in Done. Expect Revise to show B1 check due, B1 opt out absent and Arrays still absent.
- [ ] If waiting for real dates, check Weekly drill on D+2 and Third day and Arrays on D+3. With no further ratings, Arrays should show Medium. Any older overdue topics should appear first.
- [ ] **Immediately restore Automatic date and time** after the optional simulation, even if a check fails. Verify the actual date and time, reopen Prep Buddy and confirm the original Today and Revise lists before making any changes.

On the correct real date, remove only your temporary test topics, tasks and checklist if desired. Deleting the checklist leaves copied tasks independent. Report each pass, failure or skip, any changed counts and screenshots of unexpected screens. No device logs are needed.
