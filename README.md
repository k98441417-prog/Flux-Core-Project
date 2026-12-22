# FLUX-CORE Launcher Alpha 0.1

Native Android launcher starter built with Kotlin and Jetpack Compose.

## Build APK using GitHub Actions
1. Upload the contents of this folder to the root of your GitHub repository.
2. Open the **Actions** tab.
3. Select **Build Android APK** and press **Run workflow** (or wait for the push or pull request build).
4. Open the completed workflow run and download the artifact `FLUX-CORE-Launcher-debug-APK`.
5. Extract the artifact ZIP; install `app-debug.apk` on an Android device.

## Important limitations
This is an interface prototype, not a finished game launcher. Login is local demonstration UI only; server data is sample text; game launching, backend authentication, patch downloads, file integrity checks, and anti-cheat are not implemented. The APK has not been built or device-tested in this package.
