# PenguinOS Core 0.1.0

A single-APK Android prototype with a modular home screen.

## Current prototype
- Dark black/purple interface
- Six module entry points: PenguinGram, YouTube, PenguinTok, Media Library, Penguin AI, Penguin Lab
- Bottom navigation: Home, Search, Library, Settings
- Placeholder screens clearly indicate integrations are not connected yet

## Build
Requires JDK 17 and Gradle 8.9:
```bash
gradle assembleDebug
```
APK output: `app/build/outputs/apk/debug/app-debug.apk`

GitHub Actions builds the debug APK on push to `main`/`master` or manual dispatch.

## Important
This is a UI/core prototype, not a working client for Telegram, YouTube, TikTok, or AI. Integrations must use official, permitted APIs and their applicable terms. No API secrets belong in the APK.
