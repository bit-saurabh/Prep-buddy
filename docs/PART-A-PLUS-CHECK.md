# Prep Buddy 0.2.1 · vivo X300 reader check

These are owner checks for OriginOS 7 and Android 17. Record pass, fail or skipped for each section. If a check fails, record the screen, topic, expected value and actual result. A screenshot is helpful. No developer options are needed.

## 1. Update without losing progress

- [ ] Before installing, open the existing app. Write down the overall count (for example **1 / 133**), DSA count and the current statuses of Arrays and Strings. Note any custom topic or renamed title. Take a screenshot.
- [ ] On the PC, run `Get-FileHash .\app\build\outputs\apk\debug\app-debug.apk -Algorithm SHA256` from the repo root. Expect `F6E90628F53CE47DFBB762A4142D16FB32868BFE54A7E9D0AC2568F15A9C2444` for the delivered APK. Stop on a mismatch.
- [ ] Connect the unlocked phone by data cable and choose **File transfer**. Copy only `app\build\outputs\apk\debug\app-debug.apk` into This PC → vivo X300 → internal storage → Download. Name the copy `PrepBuddy-0.2.1.apk` so you can identify it. Disconnect after the copy finishes.
- [ ] Open the phone’s file manager → Downloads → PrepBuddy-0.2.1.apk. If prompted, temporarily allow installation from that file manager. Choose **Update**, then **Open**. Restore the prior installer permission. If Update is unavailable or the package conflicts, stop and report the message. **Do not uninstall, clear storage or reset progress.**
- [ ] Expect **Version 0.2.1** on Home. Compare the numerator and denominator with your screenshot. Open Subjects → DSA patterns and compare the original marks and names. An update must leave them unchanged.

## 2. Full notes and wide content

- [ ] Tap **Arrays** in DSA patterns. The reader should open with the saved status at the top, a **Must-know** cue and an explanation of Kadane’s algorithm. Merely reading must not mark it done.
- [ ] Scroll down. Check the Python block starts with `def best_sum(a):`, preserves indentation and ends with `return best`. Expect **Cost**, **Watch for**, a five-row interview table and a separate five-row practice table. The next topic, Strings, must not appear in these notes.
- [ ] On the practice table swipe left to see **One-line hint** and back right to see **Practice**. Check the last row pairs **First Missing Positive** with **Hard** and “Use valid values as home indices.” The whole table should pan together while the surrounding text stays put. Wide screens may fit the entire table.
- [ ] Use **Back**, scroll to **Union-find** near the end of DSA and note the visible rows. Open it, scroll down through the long Python example to **Swim in Rising Water**, then use Android’s back gesture. Expect the same tree rows at the same position.
- [ ] Return to Subjects, open **Web development → React hooks** and scroll from top to bottom repeatedly. This is the longest topic by normalized character count. Check for smooth vertical movement and no jumps or clipped text. Swipe left on the JavaScript block to see the ends of the long lines, then right to see their indentation. Expect the last interview row **Avoid an effect when?**
- [ ] Open **Aptitude and communication → Self-introduction**. Expect a visually distinct quotation with bracketed prompts, followed by the interview table.

## 3. Mark progress from the reader

- [ ] Return to DSA patterns. Choose Arrays if unfinished, otherwise another unfinished leaf. Note the starting status and totals. Tap the status button → **In progress**. Expect the new status and the same completed count. Tap the status button again → **Done**. The button should show Done.
- [ ] Return to the tree, Subjects and Home. Expect the leaf bar full, and the DSA and overall completed counts each up by exactly one with unchanged denominators. For example, 1 / 133 becomes 2 / 133. Close and reopen the app and check the saved status. Restore the original status via the same control if this was only a test.
- [ ] In DSA tap **+ Topic**, enter **Reader test**, tap **Save** and open the new row. Expect **No study notes**. Change it to In progress and return. Expect its status to persist. Remove only this temporary row via its options menu → Delete → Delete. Expect the original denominator again.

## 4. Rotation and font size

- [ ] Enable auto-rotate. Open React hooks, scroll partway down, rotate to landscape and back. Expect the same topic, status and reading area without a crash, duplicate text or a jump to Home. Check that Back still returns to the tree.
- [ ] In the phone’s Settings search for **Font size**. Note the original setting, increase it one or two steps and return to Arrays. Expect larger, wrapping text, readable status options, aligned table rows, scrollable code and no cut-off controls. Check portrait and landscape. Restore your original font and rotation settings.
