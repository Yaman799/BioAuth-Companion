# BioAuth Companion APK - Phase 5 Report

## Phase name

Phase 5 - Release Ready Standalone APK

## Goal

Complete the standalone Android version of BioAuth Companion as an APK-ready project before connecting it to BioAuth Desktop.

This phase keeps the application independent. It does not modify the desktop BioAuth project and does not add a real desktop connection.

## App identity

- App name: BioAuth Companion
- Package: com.bioauth.companion
- Version code: 5
- Version name: 1.0.0-standalone
- Language: English
- Platform: Android
- Framework: Kotlin + Jetpack Compose

## Completed functionality

Phase 5 includes everything from previous phases:

- Phase 1 APK shell and navigation
- Phase 2 demo data engine
- Phase 3 pairing mock and secure local token storage
- Phase 4 Android polish and permission readiness

Phase 5 adds release-readiness work:

- Updated version metadata to `1.0.0-standalone`.
- Added standalone release status inside Settings.
- Added release build instructions.
- Added signed APK guide.
- Added standalone acceptance checklist.
- Added unsigned release build scripts.
- Updated project validation for Phase 5.
- Clarified the boundary that real desktop integration starts in Phase 6.

## Security boundary

The app remains read-only and demo-only.

The APK does not:

- Start or stop protection.
- Lock or unlock the desktop.
- Delete sessions.
- Retrain any model.
- Read desktop files.
- Read local desktop databases.
- Send or receive raw biometric keyboard/mouse data.
- Call any BioAuth Desktop API.

The pairing flow is still local/mock. It validates the future pairing JSON contract and stores a generated demo token encrypted with AndroidKeyStore AES/GCM.

## Release build outputs

Debug APK output:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Unsigned release APK output:

```text
app/build/outputs/apk/release/app-release-unsigned.apk
```

Signed release APK should be generated from Android Studio using:

```text
Build > Generate Signed Bundle / APK > APK
```

## Acceptance checklist

The standalone APK should be accepted if:

- It installs on a real Android phone.
- Splash screen appears.
- All five tabs open without crash.
- Demo Mode switcher works.
- Auto Demo Simulation works.
- Scenario changes update Overview, Live, and Alerts.
- Pairing validation accepts valid sample payload.
- Pairing validation rejects expired sample payload.
- Validate & Pair stores encrypted demo token state.
- Unpair clears the local pairing state.
- Closing and reopening the app preserves settings.
- No dangerous control action exists.
- No runtime permission popup appears unless future code explicitly requests it.
- No desktop connection is attempted.

## Known limitations

- The APK binary was not built inside this environment because Android Studio / Android SDK / Gradle are not available here.
- The project is prepared for Android Studio build on your machine.
- Real QR camera scanning is not active yet.
- Real BioAuth Desktop API integration starts in Phase 6.

## Next phase

Phase 6 should add a read-only Companion API to BioAuth Desktop:

```text
GET /api/v1/companion/status
WS  /api/v1/companion/live
```

The API should expose only mobile-safe status payloads. It should not expose raw behavioral biometric data or any control actions in the first integration pass.
