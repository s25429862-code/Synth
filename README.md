# Synth

Synth is a lightweight Android game-launcher interface and Luau workspace.

## Current milestone

- Dark purple Jetpack Compose interface
- Home, Editor, Library, and Settings screens
- Local Luau text editor draft
- GitHub Actions workflow that builds a debug APK

## Build

Open the project in Android Studio, or run:

```bash
gradle assembleDebug
```

The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

## Scope

Synth can launch Roblox through the official Roblox app in a future milestone and can provide local script editing and sandbox learning tools. It does not inject code into Roblox, bypass Roblox protections, or execute scripts inside Roblox games.

## Requirements

- JDK 17
- Android SDK 35
- Gradle 8.9
