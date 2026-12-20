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
