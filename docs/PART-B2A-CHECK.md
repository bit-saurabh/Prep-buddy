# Prep Buddy 0.3.1 · Part B2a on vivo X300

Android 17, OriginOS 7. These are owner checks, pending until reported. Use normal automatic date and time. Compare existing data before adding temporary items. If a row needs test data, return to it after the walkthrough.

## Update and check continuity

- [ ] In 0.3.0, screenshot Home counts, two subject/topic statuses, Tasks with all priorities (including a recurring task, its next date, linked topic and ticks), a checklist, Revise due and History and a topic's next due date. Compare on the same day. Your own counts take precedence over the original 133 bundled topics.
- [ ] Compare the SHA-256 in the handoff with `Get-FileHash .\app\build\outputs\apk\debug\app-debug.apk -Algorithm SHA256`. Stop on a mismatch. Follow [file transfer](SETUP.md#install-by-file-copy). Unlock, select USB File transfer, copy only app-debug.apk to internal storage → Download, disconnect, then File Manager → Downloads → app-debug.apk → Update. Revoke temporary installer permission after use. If Update is missing or fails, stop and share the exact installer text. Never uninstall or clear storage.
- [ ] Open and expect Home version 0.3.1. Before writing anything, compare the screenshots with current Home, Subjects, topic notes, Tasks, Done, Checklists, Revise and History. Open existing tasks and cancel. Expect unchanged counts, statuses, dates, rules, notes, links and ticks. Compare completed work in Done and active work in All. Stop on unexplained data differences.

## Two visual passes

Start Home → Settings → Theme → Light. Repeat the entire table in Dark. The palette and system bar icons should change immediately. Swipe Prep Buddy away in Recents, reopen it from the launcher, then verify the choice sticks. Expect legible green and neutral surfaces, visible borders, mint selections and no lavender or purple tint. Check the bottom navigation and system bars on each screen.

| Screen and action | Expected | Light | Dark |
|---|---|---|---|
| Home → Settings → Back, Timer → Home | Only Home shows the brand. Existing placeholders remain. Settings has Theme and Re-sync. | [ ] | [ ] |
| Subjects → DSA patterns → Arrays → status, then dismiss | Bars, row numbers, labels, options, menus and status dialog readable. Back preserves position. | [ ] | [ ] |
| Web development → React hooks | Scroll both ways through tables and code. Check emphasis, inline code, headers, row stripes and quotes where present. | [ ] | [ ] |
| Tasks → + Task, open date, time, repeat and topic pickers, then Cancel. Open existing task and its menu. | Controls, keyboard, cancellation and selected values are clear. Check the High, Medium and Low text labels with red, amber and blue-grey. | [ ] | [ ] |
| Tasks → Checklists → list → item editor → Cancel | Progress, ticks, buttons and Reset explanation legible. | [ ] | [ ] |
| Revise → Due → notes if available → Back → History | Ratings, due dates, empty actions and cards readable. No review required. | [ ] | [ ] |
| Trigger a temporary task edit and Undo in each mode | Message, action and dismiss icon remain distinct and the prior value returns. | [ ] | [ ] |

- [ ] Select System. Switch the phone between Light and Dark and return to Prep Buddy. Expect it to follow. Increase the phone font to a large setting and repeat each row, including portrait and landscape with the keyboard. Check long labels and notes. Above 130% font scale, the bottom bar switches to five icons with accessibility labels. Verify each destination by tapping it. Scroll to reach all actions and restore phone preferences.

## Task and checklist walkthrough

Use temporary items only. If a state requires changing real work, mark it skipped.

1. Open Tasks from a fresh launch. Expect All selected. Scroll the single row sideways through All, Today, Upcoming, Overdue and Done. Check the count of open tasks. Use Filter to select High and then All priorities. Select Upcoming, switch to Checklists and back using the two adjoining buttons. Expect Upcoming retained, with + Task and + Checklist at the lower right of the respective lists.
2. With Upcoming active, tap + Task. Type “B2a notes”, add three lines of notes, choose High and keep today. Tap Link a topic → Select subject → DSA patterns → Select topic. Expect Whole subject first. Search “Prefix”, choose Prefix sums and expect “DSA patterns › Prefix sums” in the editor. Reopen, verify the checkmark and change subjects to check that topics are scoped. Return without changing the link. Save. Expect “Task added for Today.” and View. Tap View. Expect Today, the saved task and a two-line note preview.
3. Tap the topic chip. Expect Prefix sums notes. Back returns to Tasks. Tap the card outside the chip to edit. Tap the link → Select topic or the selected topic → Whole subject. Expect just the subject name. Reopen the field → Remove link. Expect Link a topic. Relink Prefix sums, try Clear link and link it once more before saving. Use the three-dot menu to edit the title and tap Undo. Then choose Delete and tap Undo. Expect the original task restored each time.
4. Create examples due two days ago, today, tomorrow, later this year, next year and one with Due date → Clear. Choose different priorities and times. All groups open work as Overdue, Today, Upcoming, No date, with high priority first then earliest time. Expect “2 days overdue”, Today, Tomorrow, weekday and date, and a year only outside the current year. Check the phone's preferred time format. Mark one done and expect it only in Done when comparing All and Done. Untick to restore.
5. Create “B2a repeat” with Repeat → Daily and tomorrow as start date. Check Upcoming. Expect a repeat symbol, “Due tomorrow” and a disabled checkbox. Tapping it must leave tomorrow unticked.
6. In Checklists create “B2a bag” and add “Pen” and “Paper”. Tick one. Back should show 1/2 done. Open it, read the Reset explanation, tap Reset then Undo. Expect the tick restored. Tap Add to today twice quickly, then once more. Expect two added in total and no duplicate copies. Check Today for exactly one of each. Reopen and try again on the same date. Expect zero added.
7. Where available, check empty screens. All → Add task opens the editor. Today → View upcoming selects Upcoming. An unmatched priority → Clear filters returns to All. Checklists → Create checklist opens the name dialog. Revise → Browse subjects opens Subjects. Empty History → View due opens Due. Cancel any unused editors. Remove only temporary tasks and lists when done. Copied tasks are independent.

## Report back

- Update result, version, unchanged counts and any differing task, link or revision.
- Pass, fail or skipped for each row and numbered step, including both colour modes.
- For every cut-off, overlapping, faint, purple or hard-to-tap element, list screen → exact label, mode, system font size, orientation, keyboard open/closed, steps and screenshot.
- Report copy counts after repeated taps, View destination, time format, any incorrect navigation and exact installer or error text. No device logs needed.
