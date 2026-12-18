# Prep Buddy 0.2.0 · Part A phone check

For the vivo X300 on OriginOS 7, Android 17. These are owner checks. Use the **app** APK only. Start with the existing Prep Buddy shell installed. Never uninstall it or clear its storage. The counts assume an untouched first import. If you have already edited this version, record the initial counts and check changes relative to them.

## Update and first launch

- [ ] On the PC locate `app\build\outputs\apk\debug\app-debug.apk`. In PowerShell from the repo root run `Get-FileHash .\app\build\outputs\apk\debug\app-debug.apk -Algorithm SHA256`. Expect the same digest as the Part A handoff. Rename the copy on the phone to `PrepBuddy-0.2.0.apk` if an older file has the same name.
- [ ] Unlock the X300, connect the data cable and select **File transfer**. In File Explorer open This PC → vivo X300 → internal storage → Download. Copy the APK there. Wait for completion and disconnect.
- [ ] Open the phone's file manager → Downloads. Tap the new APK and allow this source temporarily if prompted. Choose **Update**. Expect success over Prep Buddy without removing it. If Android offers only a new install over an existing app, reports a conflict or blocks it, stop and report the exact text. Keep the old app and its data.
- [ ] Tap **Open**. Wait for loading to finish. Expect Home, **Version 0.2.0**, **8 subjects · 133 topics** and **0 / 133 done**. No permission prompt is required. Restore the file manager’s previous install permission if changed.
- [ ] Tap **Subjects**. Expect eight subject rows, no cheat sheet or planning documents, and the same overall count. Scroll through the rows. Their starting totals in order are **28, 13, 14, 13, 16, 17, 17, 15**.

## Progress at every level

- [ ] Open **DSA patterns**. Expect **0 / 28 done**. Tap **Arrays** → **Done**. Expect a full bar on Arrays, **1 / 1 done**, and the DSA bar at **1 / 28 done**.
- [ ] Tap **Strings** → **In progress**. Expect the new status and **0 / 1 done** for Strings. Only Done fills the bar. DSA stays at **1 / 28**.
- [ ] Tap **‹ Subjects**. Expect DSA marked In progress with **1 / 28** and the overall count **1 / 133**. Tap **Home**. Expect the same overall count. At one completion the overall fill is deliberately small.
- [ ] Return to **Subjects → DSA patterns**. Choose **Mark subject done**. First cancel and confirm the count stays at 1. Repeat and confirm **Mark all done**. Expect **28 / 28**. Immediately tap **Undo**. Expect Arrays Done, Strings In progress and **1 / 28** again. If you miss Undo, record your current counts for the remaining steps.

## Force-stop, reopen and re-sync

- [ ] Leave the app. Long-press the Prep Buddy launcher icon → App info → **Force stop** and confirm. If labels differ, find Prep Buddy through Settings → Apps. Do not tap storage or data clearing. Open Prep Buddy from the launcher. Expect Home **1 / 133**, DSA **1 / 28**, Arrays Done and Strings In progress.
- [ ] On Home tap **Settings → Re-sync study material**. Wait for **Study material is up to date.** Tap **Back to Home**. Expect **8 subjects · 133 topics** and **1 / 133 done**. Repeat Re-sync once. Check DSA again. Expect no duplicate rows and unchanged statuses.
- [ ] Optional tree check after the counts above. In DSA choose **+ Topic**, enter **Practice**, then **Save**. Scroll to Practice → three dots → **Add sub-topic**. Add **A** and **B** underneath Practice. Mark A Done. Expect Practice **1 / 2**, DSA **2 / 30**, overall **2 / 135**. Delete Practice from its menu and confirm to return to the original totals.

Report the APK version and pass, fail or skipped for each section. Include the exact step, observed count and screenshot for discrepancies. Diagnostics and the other feature areas have not been built in this part.
