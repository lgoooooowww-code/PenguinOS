# PenguinOS Chat — upstream integration plan

## Selected upstream

- Project: exteraGram for Android
- Repository: https://github.com/exteraSquad/exteraGram
- Upstream branch inspected: main
- Upstream license: GNU GPL-3.0-or-later, with additional terms in ADDITIONAL_TERMS.md
- Upstream package in its current gradle.properties: com.exteragram.messenger
- Upstream Android build requirements documented by upstream: JDK 17, Android SDK 36, NDK 29.0.14206865, Android Gradle Plugin 9.1; Python 3.11 is needed only for the full edition.
- Candidate initial variant: Lite ARM64 Debug (no Python runtime/plugins), subject to CI validation.

## Integration rules

1. Keep the existing PenguinOS app and Media Library intact while Chat is developed.
2. Develop and validate Chat in this dedicated branch before considering any merge into main.
3. Do not copy upstream API credentials, Firebase configuration, signing keys, or other project secrets. Configure PenguinOS-owned credentials only where required.
4. Preserve upstream copyright and license notices. Include the upstream attribution link and clearly mark PenguinOS as a modified, independent fork in the About/legal screen.
5. Review the additional terms and all bundled third-party licenses before distributing an APK.
6. Do not import AyuGram4A GPL-2.0-only code into this GPL-3.0-or-later codebase without a separate compatibility review. AyuGram feature ideas may be independently implemented where appropriate.
7. Do not include features that bypass Telegram server-side restrictions, undermine other users' privacy, or misrepresent local-only behavior as server-side Premium.
8. Keep Chat isolated from the Compose host app until its standalone build, launch, login, and basic messaging are verified.

## Staged implementation

- Stage 1: inspect upstream submodules, build scripts, app module, manifests, native dependencies, and CI feasibility.
- Stage 2: add the upstream source as a clearly attributed Chat component and configure PenguinOS package identity and branding.
- Stage 3: build the Lite ARM64 Debug APK in GitHub Actions and fix reproducible build failures.
- Stage 4: validate app launch, Telegram authorization, chat list, message send/receive, and media handling on a device.
- Stage 5: connect Chat to the PenguinOS navigation shell without replacing the existing Media Library.

## Current status

This branch currently contains the PenguinOS prototype baseline plus this integration plan. The exteraGram source has not yet been imported, and no Chat APK has been built from it.
