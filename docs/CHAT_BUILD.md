# PenguinOS Chat — first CI build

The first Chat build is intentionally a **standalone validation build** of upstream exteraGram Lite ARM64 Debug. It is not yet merged into the PenguinOS host app and is not the final PenguinOS-branded APK.

## Build modes

- If Telegram API secrets are configured, the workflow creates a login-enabled validation APK using those credentials.
- If they are not configured, the workflow still compiles using dummy values. The resulting **COMPILE-ONLY / NO-LOGIN** APK is only for checking that the app compiles and launches; Telegram authorization will not work.

## Optional one-time GitHub setup for Telegram login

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

A successful run produces one of these short-lived artifacts:
- `...LOGIN-ENABLED` — has your Telegram API credentials, but still requires device testing.
- `...COMPILE-ONLY-NO-LOGIN` — compilation check only; do not expect Telegram sign-in to work.

Both are standalone exteraGram-based test APKs. Neither is yet integrated with the PenguinOS Compose shell or its Media Library. Device testing is still needed for launch, Telegram authorization (login-enabled mode), chat list, message send/receive, and media.

The CI workflow uses the SDK command-line tools already present on the hosted runner, then installs the exact SDK/NDK/CMake packages. This avoids an obsolete SDK Manager `tools` package requested by an older setup action.

## Build environment

- JDK 17
- Android SDK platform 36 and build-tools 36.0.0 (CI aligns the upstream `compileSdkVersion` to 36 because the upstream README requires SDK 36 while its module currently says 37)
- NDK 29.0.14206865
- CMake 4.0.0
- Gradle wrapper from upstream (Gradle 9.4.1)
- Recursive shallow checkout of upstream submodules
