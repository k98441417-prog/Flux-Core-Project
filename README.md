# FLUX-CORE Roleplay Launcher

Native Android launcher built with Kotlin and Jetpack Compose.

## Features
- Landscape-only launcher interface
- Animated FLUX-CORE splash screen
- Local player nickname with DataStore Preferences
- Character registration and editable profile
- CRMP client launch using a configurable `IP:port` address and the `samp://` link scheme
- Honest unavailable-server authorization state
- Server selection, project news, and launcher settings
- Adaptive FLUX-CORE launcher icon

## Build
The project uses Gradle 8.9, Android Gradle Plugin 8.7.3, Kotlin 2.0.21, JDK 17, and Android SDK 35.

Set the hosted server's `IP:port` in launcher settings, install a CRMP client that handles `samp://` links, then use **Запустить CRMP**.

Build locally:

```bash
./gradlew assembleDebug
```

Download the ready-to-install APK from [GitHub Releases](https://github.com/k98441417-prog/Flux-Core-Project/releases/latest/download/app-debug.apk). On Android, open the downloaded file and allow installation from this source if prompted.

GitHub Actions builds the APK at `app/build/outputs/apk/debug/app-debug.apk` and stores it as the `FLUX-CORE-Launcher-APK` build artifact.
