# FLUX-CORE Roleplay Launcher

Native Android launcher built with Kotlin and Jetpack Compose.

## Features
- Landscape-only launcher interface
- Animated FLUX-CORE splash screen
- Local player nickname with DataStore Preferences
- Character registration and editable profile
- Honest unavailable-server authorization state
- Server selection, project news, and launcher settings
- Adaptive FLUX-CORE launcher icon

## Build
The project uses Gradle 8.9, Android Gradle Plugin 8.7.3, Kotlin 2.0.21, JDK 17, and Android SDK 35.

Run:

```bash
gradle assembleDebug
```

GitHub Actions builds the APK and publishes `app/build/outputs/apk/debug/app-debug.apk` as `FLUX-CORE-Launcher-APK`.
