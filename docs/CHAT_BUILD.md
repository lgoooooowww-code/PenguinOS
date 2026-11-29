# PenguinOS Chat — first CI build

The first Chat build is intentionally a **standalone validation build** of upstream exteraGram Lite ARM64 Debug. It is not yet merged into the PenguinOS host app and is not the final PenguinOS-branded APK.

## One-time GitHub setup

1. Open this repository: https://github.com/lgoooooowww-code/PenguinOS
2. Go to **Settings → Secrets and variables → Actions**.
3. Add two repository secrets:
   - `TELEGRAM_API_ID` — your own numeric API ID from https://my.telegram.org/apps
   - `TELEGRAM_API_HASH` — the API hash shown on that page
4. Do not paste either value into chat, issues, commits, or workflow logs.

The workflow creates a temporary CI signing key and uses a build-only Firebase placeholder. It does not copy exteraGram's signing key or Firebase configuration. The Telegram API credentials are supplied only through GitHub Actions secrets.

## Run

Open **Actions → Build PenguinOS Chat (exteraGram Lite) → Run workflow**, select branch `penguin-chat`, then start it. A push changing this workflow or this document on `penguin-chat` also triggers it.

## What success means

A successful run produces a short-lived artifact named `PenguinOS-Chat-exteraGram-Lite-ARM64-Debug-VALIDATION-ONLY`. This is a standalone exteraGram-based test APK. It still needs device testing for launch, Telegram authorization, chat list, message send/receive, and media. It is not yet integrated with the PenguinOS Compose shell or its Media Library.

## Build environment

- JDK 17
- Android SDK platform 37 and build-tools 36.0.0
- NDK 29.0.14206865
- CMake 4.0.0
- Gradle wrapper from upstream (Gradle 9.4.1)
- Recursive shallow checkout of upstream submodules
