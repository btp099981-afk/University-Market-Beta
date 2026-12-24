# SANAD Android app

Native Android application built with Kotlin and Jetpack Compose. This is not a WebView wrapper.

- Application ID: `com.bilzavo.sanad`
- Min SDK: 24
- Compile SDK: Android 37.2
- Target SDK: 36
- Initial version: 0.1.0
- UI: Arabic RTL / English LTR
- Backend: dedicated SANAD Appwrite project; no Clinova database sharing
- Authentication: Appwrite REST email/password with session cookies encrypted by Android Keystore; no API key in the APK

## Implemented foundation

- Native navigation and Android system back handling.
- Sign-in and registration UI with student name, field of study and optional university.
- Public student profiles and sign-out.
- Authenticated help-request publishing and a live public request feed.
- Student answers linked to help requests.
- Public student directory and private peer-to-peer messages with participant-only row permissions.
- Offline starter games and locally saved play interests.

## Not implemented yet

- Study groups and group rooms.
- A server-verified reward ledger and rewarded-ad integration.
- Push notifications.
- Media uploads and file sharing.
- Payment processing.

These are intentionally not represented by fake buttons or client-only credit changes. Groups and rewards need server-side authorization and anti-abuse controls; ads, push and payments also need their provider accounts and credentials. Network-backed features require an internet connection; the starter games and saved play preferences work locally.

## Validation status

The CI workflow runs unit tests and assembles a debug APK, then uploads the APK as a short-lived GitHub Actions artifact. The newest changes must pass CI before they are treated as release-ready. The current build is still under validation; this is not a Play Store release.

Build from the repository root with:

`gradle --no-daemon test assembleDebug`

APK output:

`app/build/outputs/apk/debug/app-debug.apk`
