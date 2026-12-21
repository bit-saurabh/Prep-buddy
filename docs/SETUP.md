# Windows setup and updates

Use PowerShell at the checkout root. The app targets the vivo X300 on OriginOS 7 and Android 17. Commands below assume an SDK in the ignored `.local-tools\sdk`. Substitute the actual SDK root if it lives elsewhere.

## Clean machine

1. Install Git and a compatible JDK (tested with 22.0.2). Set JAVA_HOME to its directory, add its bin to PATH and check `java -version` and `javac -version`. Clone with the tracked wrapper JAR. Run `.\gradlew.bat --version` for Gradle 9.9.4. No global Gradle is needed.
2. Install the SDK via Android Studio's SDK Manager or [Google's command-line tools](https://developer.android.com/tools/sdkmanager). Install platform 37.2 and Build Tools 37.0.0. Only the owner may review and accept SDK licences. The command-line example uses the 20.0 tools directory. Adjust that component to the installed version.
3. Set ANDROID_HOME for the current shell. If using the command line, review licences interactively before building. Never script the answers. If a compatibility launcher skips review, use SDK Manager's interactive UI.

```powershell
$env:ANDROID_HOME = (Resolve-Path ".\.local-tools\sdk").Path
$manager = "$env:ANDROID_HOME\cmdline-tools\20.0\bin\sdkmanager.bat"
& $manager "--sdk_root=$env:ANDROID_HOME" --licenses
& $manager "--sdk_root=$env:ANDROID_HOME" "platforms;android-37.2" "build-tools;37.0.0" "platform-tools"
```

4. To persist the location, create ignored `local.properties` in the checkout root with `sdk.dir=<sdk>`. Replace the placeholder with an absolute path using forward slashes. Remove stale overrides if moving the SDK.
5. Restore the private signing setup below **before** configuring the app. The first build needs dependency downloads, including the Robolectric runtime. Subsequent checks can use `--offline` once the dependencies are cached.

## Signing continuity

Recover the owner's original external PKCS12 from its private backup. Keep it outside the checkout. Restore the separately backed-up, ignored root `signing.properties`. It must contain four Java properties. Use an absolute store path with forward slashes, the original alias and the corresponding credentials. Preserve any necessary Java properties escaping.

```properties
storeFile=<external-pkcs12>
storePassword=<private-store-password>
keyAlias=<original-alias>
keyPassword=<private-key-password>
```

Keep these values private. The public certificate fingerprint check in app/build.gradle.kts applies to both builds. A different key cannot update the owner's installation. If the check fails, stop and restore the private backups. Never replace the key or relax the check. Keep `com.prepbuddy.app` and increase versionCode on each delivery.

## Build and verify

```powershell
.\gradlew.bat :app:assembleRelease :app:testDebugUnitTest :app:assembleDebugAndroidTest :app:lintDebug
$apk = ".\app\build\outputs\apk\release\app-release.apk"
$tools = "$env:ANDROID_HOME\build-tools\37.0.0"
& "$tools\apksigner.bat" verify --verbose $apk
& "$tools\aapt2.exe" dump badging $apk | Select-String "^package:|^uses-permission"
Get-FileHash $apk -Algorithm SHA256
```

Expect BUILD SUCCESSFUL, a verified signer, the intended package and version, and no internet or storage permission. The checksum identifies this particular file. See app/build/reports for tests and lint. AndroidJUnit4 sources run under Robolectric locally and compile into the Android test APK. Only the app APK goes on the phone. For a local debug build use `:app:assembleDebug` and `app\build\outputs\apk\debug\app-debug.apk`.

## Install by file copy

1. Compare the release APK's SHA-256 with the [handoff](../progress.md). Stop on a mismatch. Export a private backup from the installed app if available.
2. Unlock the X300, connect a data cable and choose **File transfer** in the USB notification. In File Explorer go to This PC → vivo X300 → internal storage → Download. Copy the APK there and wait for completion.
3. Disconnect. In the phone file manager open Downloads and tap the copied release APK. If asked, allow installation only from this file manager for this update. Leave security checks enabled.
4. Choose **Update** over the installed app. For a first install only, choose **Install**. On a conflict or downgrade warning, stop and record the exact installer message and installed version. Keep the app and its storage intact.
5. Open Prep Buddy. Expect Home and your existing records. Revoke temporary install permission if granted. Follow [the device checklist](DEVICE-TEST.md).

## Historical SDK registration

The initial build used checksum-checked Google archives unpacked under the local SDK. The legacy scan did not recognize the minor platform in `platforms\android-37.2`. The local package.xml was assembled from Google's repository2-3.xml entry for platforms;android-37.2, revision 2, including its type, revision, display name and license reference/text. That registered an existing platform. It did not write an SDK license acceptance. Build Tools 37.0.0 and Platform Tools 37.0.3 were also installed locally. The Gradle wrapper distribution was verified against the official SHA-256 and populated from the downloaded ZIP after a timeout. The repository contains the wrapper and checksum. These local setup steps are historical. Use the SDK manager for a fresh install.
