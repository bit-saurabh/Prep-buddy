# Prep Buddy setup and updates

Use PowerShell from the checkout root. This is a single Android app for the vivo X300 on OriginOS 7 and Android 17. No developer options, bridge connection or emulator is needed. Copy only the app APK to the phone.

## Install by file copy

1. On the PC, locate `app\build\outputs\apk\debug\app-debug.apk`. Run `Get-FileHash .\app\build\outputs\apk\debug\app-debug.apk -Algorithm SHA256` and compare it with the hash in the current handoff. Stop on a mismatch. The Android test APK is a separate build artifact.
2. Unlock the X300, connect a data cable, and choose **File transfer** in the USB notification. In Windows File Explorer open This PC → vivo X300 → internal storage → Download. Copy the app APK there. Wait for the copy to finish and disconnect.
3. On the phone open the file manager → Downloads and tap the new APK. If Android requests permission to install from this source, allow only this file manager for this install, then return to the installer. Leave security checks enabled. Menu labels may differ on OriginOS.
4. Choose **Update** if Prep Buddy is installed, otherwise **Install**. Keep the existing app and its data. If Android reports a conflict, downgrade or blocked install, stop and report the exact message and installed version. Never uninstall or clear storage to fix an update.
5. Tap **Open**. Expect Prep Buddy on Home. Use the current build’s checklist in [TASKS.md](TASKS.md). Revoke temporary install permission afterward if granted.

## This PC and owner license review

The ignored SDK root is `.local-tools\sdk` under this checkout. The owner's license review command from the repository root is

```powershell
& ".\.local-tools\sdk\cmdline-tools\20.0\bin\sdkmanager.bat" "--sdk_root=$PWD\.local-tools\sdk" --licenses
```

Read each agreement yourself. Answer interactively only if you agree. No script should supply answers. Command-line Tools 20.0 was installed alongside 24.0 because the latter's compatibility script treats `--licenses` as a no-op. The 20.0 help lists interactive review. See Google's [SDK Manager instructions](https://developer.android.com/tools/sdkmanager#accept-licenses) and [SDK terms](https://developer.android.com/studio/terms). No agreement was accepted by the assistant.

The initial build used checksum-checked Google archives unpacked under the local SDK. The legacy scan did not recognize the minor platform in `platforms\android-37.2`. The local package.xml was assembled from Google's repository2-3.xml entry for platforms;android-37.2, revision 2, including its type, revision, display name and license reference/text. That registered an existing platform. It did not write an SDK license acceptance. Build Tools 37.0.0 and Platform Tools 37.0.3 were also installed locally. The Gradle wrapper distribution was verified against the official SHA-256 and populated from the downloaded ZIP after a timeout. The repository contains the wrapper and checksum. These local setup steps are historical. Use the SDK manager for a fresh install.

## Rebuild on a clean Windows machine

1. Check out the repository including the wrapper JAR. Install a compatible JDK (tested with 22.0.2), point JAVA_HOME at the JDK directory and put its bin on PATH. Check `java -version`, `javac -version` and `.\gradlew.bat --version` (Gradle 9.9.4). No global Gradle installation is required.
2. Install Android Studio or Google's [command-line tools](https://developer.android.com/studio#command-tools). In SDK Manager, choose the SDK location and enable **Show Package Details**. For the commands below use `.local-tools\sdk` in the checkout, or substitute your SDK path. Install Android SDK Command-line Tools 20.0 under `cmdline-tools\20.0`. Review the agreements yourself. Use the command above if any are pending.
3. Install platform 37.2, Build Tools 37.0.0 and platform-tools via SDK Manager or run the following after the owner reviews the terms. Accept any further prompts personally. The environment variable works for the current PowerShell session. An ignored local.properties can persist the SDK location.

```powershell
$env:ANDROID_HOME = (Resolve-Path ".\.local-tools\sdk").Path
& "$env:ANDROID_HOME\cmdline-tools\20.0\bin\sdkmanager.bat" "--sdk_root=$env:ANDROID_HOME" "platforms;android-37.2" "build-tools;37.0.0" "platform-tools"
```

For a new local.properties use `sdk.dir=C\:/path/to/your/sdk` with the actual absolute path, escaped drive colon and forward slashes. On a clean checkout this file is absent. A stale sdk.dir can override your selected SDK.

4. Restore the original private PKCS12 keystore outside the checkout and the separate private signing.properties backup to the project root. Restrict access to your Windows account. Edit only storeFile in that file if the path changed, using an absolute path with forward slashes. Preserve storePassword, keyAlias and keyPassword. Confirm `git check-ignore signing.properties` returns just the filename. Never print the contents, add them to Git or send them with the APK.
5. Build with internet access for the first dependency downloads. No SDK license automation is part of these commands.

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:lintDebug
& "$env:ANDROID_HOME\build-tools\37.0.0\apksigner.bat" verify --verbose .\app\build\outputs\apk\debug\app-debug.apk
Get-FileHash .\app\build\outputs\apk\debug\app-debug.apk -Algorithm SHA256
```

Expect BUILD SUCCESSFUL, a verified signature and a per-build SHA-256. Review app/build/reports for failures and warnings. Compiling the instrumentation APK does not run Android tests. From P2-01, testDebugUnitTest also runs the shared AndroidJUnit4 cases under Robolectric. Allow the first test run to download the Android JVM runtime from Maven Central. No local init script is needed. Owner verification always follows the manual checklist.

## Signing continuity

The first APK was signed with this PC's Android debug certificate. To preserve updates, the matching private key and certificate were imported into a new owner-only PKCS12 with a random password. The original debug keystore remains another copy of the same key with standard debug protection. Protect that original Windows profile as well. This identity is for private sideloading only. Google's [signing guide](https://developer.android.com/studio/publish/app-signing#debug-mode) describes the limits of debug certificates.

Keep the external keystore and signing.properties in separate secure backups before moving PCs. The exact local keystore location was provided to the owner privately in the handoff. The tracked fingerprint is public and cannot replace a key. Both build types share the same signing configuration. If private configuration is absent or the signer changes, the build stops. Restore the original files. Do not generate a replacement or change the fingerprint to get past this check. Keep com.prepbuddy.app, raise versionCode for every delivered APK and use Update. A matching signature permits an in-place update. Data survival also requires non-destructive migrations and owner verification.

For a signing check, `.\gradlew.bat :app:assembleRelease` creates `app\build\outputs\apk\release\app-release.apk`. Verify that artifact with the same apksigner command using its path. Only the debug APK is for this handoff.
