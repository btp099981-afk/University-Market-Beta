# SANAD Android Implementation Plan
Version: 0.1

## Decision
Android is the first native release target. The existing web prototype is a companion and a functional reference, not the Android application itself.

## Proposed stack
- Kotlin
- Jetpack Compose + Material 3
- Navigation Compose
- Appwrite REST API for Auth and permitted data operations; persist session cookies encrypted with Android Keystore, and never ship server API keys
- DataStore for non-sensitive preferences (locale, theme)
- Room only for explicitly approved offline public cache/drafts
- Android Sharesheet for sharing public request/profile/group URLs
- Android App Links for verified deep links
- WorkManager only for retryable, user-visible background sync tasks

Versions must be selected from currently supported stable releases when the Android project is scaffolded; pin them in Gradle version catalog and CI.

## App modules
- app: navigation, lifecycle, app entry point.
- core: design system, localization, networking, error/result types.
- feature-auth: sign-up, sign-in, profile setup.
- feature-home: feed and discovery.
- feature-help: requests, offers, lifecycle.
- feature-community: groups, Q&A and public resources.
- feature-messaging: private conversations and safety controls.
- feature-credits: ledger and available rewards.
- feature-profile: profile, settings, privacy.
- core-testing: fakes, fixtures and test utilities.

Start as a single Gradle app module with feature packages if this materially reduces build complexity; split modules only when justified.

## First Android milestone
1. Create clean Gradle/Kotlin project in `android/` without changing the live web root.
2. Add bilingual strings and RTL/LTR support.
3. Add app theme, navigation shell and Android Back behavior.
4. Add Appwrite client configuration through build config placeholders (public endpoint/project ID only; no server key).
5. Implement auth and profile flows.
6. Add instrumented smoke tests and CI debug build.
7. Only then implement help request/offer screens.

## Definition of done
A clean CI checkout builds a debug APK, unit tests pass, the app launches on a real/emulated device, Arabic/English navigation works, and auth/profile flows work against SANAD's own Appwrite project. No release APK or store-ready claim until signing, privacy, permissions, legal review and release testing are complete.


## Play and personalized game discovery
- Add a Play destination with a compact curated catalogue, not a wall of empty game tiles.
- Phase 1 games: medical term matching, medical word puzzle, memory pairs and a general logic puzzle. Keep the first three shipped games fully playable before public release.
- Ask optional explicit interests (medical quizzes, anatomy/physiology, cases, word games, logic, memory, casual, multiplayer); include Skip and editable preferences.
- Recommend by selected interests, chosen difficulty and session length; explain each recommendation and provide reset/disable controls.
- Use original or properly licensed content. Keep games offline-capable and low-data.
- Multiplayer and leaderboards stay hidden until authenticated invitations, server-validated scores and moderation are implemented.
- Game completion must never be represented as a clinical credential or diagnosis.
- Add unit tests for preference ranking, disabled personalization and multiplayer readiness.
