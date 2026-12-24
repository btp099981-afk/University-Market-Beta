# SANAD Android app

Native Android foundation built with Kotlin and Jetpack Compose. This is not a WebView wrapper.

- Application ID: `com.bilzavo.sanad`
- Min SDK: 24
- Compile/target SDK: 36
- Initial version: 0.1.0
- UI direction: bilingual Arabic RTL / English LTR
- Current milestone: navigation shell and design foundation only.

The first screen currently contains illustrative content and a clearly marked sample request. Authentication, Appwrite integration, real request creation, groups, messaging, credits and sharing are not yet wired into this Android shell.

Build from the repository root with:
`gradle test assembleDebug`

The APK output (after a successful build) is:
`app/build/outputs/apk/debug/app-debug.apk`
