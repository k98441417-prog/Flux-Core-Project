# FLUX-CORE ROLEPLAY Launcher

Android launcher for FLUX-CORE ROLEPLAY, built with Kotlin and Jetpack Compose. The UI is locked to landscape, uses the FLUX-CORE artwork for its launcher icon and animated loading screen, and stores the character nickname locally on the device.

## Build APK using GitHub Actions
Push to `main`/`master`, open a pull request targeting those branches, or run **Build Android APK** manually from the Actions tab. The workflow builds the debug variant and uploads `app-debug.apk` as the `FLUX-CORE-Launcher-debug-APK` artifact.

## Current service integration
Character nicknames are stored locally. Server status, player counts, news, and authentication require backend services that are not configured; missing server data is shown as **Нет данных**, and game login remains disabled until an authentication server is connected.
