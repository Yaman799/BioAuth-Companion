# BioAuth Companion APK - Phase 5 Report

## Phase name
Android Polish + APK Readiness Shell

## Goal
Improve the standalone Android APK so it behaves more like a real mobile application while still staying disconnected from BioAuth Desktop.

## Important boundary
Phase 5 does not connect to BioAuth Desktop, does not call any desktop API, does not change the desktop project, and does not add control actions such as start protection, stop protection, delete sessions, or retrain model.

## Completed work
- Updated app version to `1.0.0-standalone`.
- Added Android splash screen theme.
- Kept app name as `BioAuth Companion`.
- Kept package name as `com.bioauth.companion`.
- Added future permission declarations for Camera and Notifications.
- Added optional camera hardware feature declaration.
- Kept the app standalone with no network integration.
- Added Back button behavior: pressing Back inside a non-Home tab returns to Home first.
- Improved bottom navigation labels for smaller phone screens.
- Added visible Phase 5 badge in the Overview header.
- Added Android readiness information inside Settings.
- Updated Pairing screen wording to clarify that QR camera scanning is not active yet.
- Preserved AndroidKeyStore AES/GCM encrypted demo token behavior from Phase 3.
- Preserved Demo Mode switcher and Auto Demo Simulation from Phase 2.
- Preserved all existing screens: Overview, Live, Alerts, Pairing, Settings.

## Permissions
Declared only:
- `android.permission.CAMERA`
- `android.permission.POST_NOTIFICATIONS`

The app does not request these permissions at runtime in Phase 5. They are prepared for future QR scanner and notification work.

## What to test on phone
1. Build APK from Android Studio.
2. Install APK on Android phone.
3. Confirm splash screen appears briefly.
4. Confirm Overview opens normally.
5. Confirm bottom navigation works.
6. Go to Live, Alerts, Pair, or Settings, then press Back.
7. Confirm Back returns to Home instead of immediately exiting.
8. Confirm Demo Mode switcher still works.
9. Confirm Auto Demo Simulation still cycles states.
10. Confirm Pairing validation and local pair/unpair still work.
11. Confirm no real desktop connection is attempted.
12. Confirm no runtime permission popup appears in Phase 5.

## Acceptance criteria
- APK builds from Android Studio.
- App installs on a real Android phone.
- Splash screen works.
- Navigation works.
- Back behavior is improved.
- Demo Engine still works.
- Secure local pairing mock still works.
- App remains read-only and standalone.
- No BioAuth Desktop files are modified.

## Next phase
Phase 5 should prepare the project for release-ready APK delivery:
- release build notes
- signed APK instructions
- version checklist
- smoke test checklist
- final README cleanup
- delivery package structure
