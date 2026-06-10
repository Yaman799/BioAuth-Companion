# BioAuth Companion APK — Phase 2 Report

## Phase name

Phase 2 — Demo Data Engine

## Goal

Convert the standalone Phase 1 APK shell into a stronger demo app that simulates realistic BioAuth runtime states without connecting to BioAuth Desktop.

## Completed work

- Added a richer local demo model in `DemoModels.kt`.
- Added scenarios: Protected, Warning, Suspicious, Intruder Demo, Offline, Technical Failure, and Profile Not Ready.
- Added scenario-specific risk, decision, trust label, profile readiness, runtime state, connection state, and status details.
- Added scenario-specific alerts.
- Added an empty alert state when the app is in Protected mode.
- Added Live Event Log cards.
- Added session summary data.
- Added persistent demo settings through `DemoSettingsStore.kt` using SharedPreferences.
- Added Demo Mode ON/OFF switch.
- Added Auto Demo Simulation switch that cycles scenarios every few seconds.
- Added Reset demo settings action.
- Kept the app fully standalone and read-only.

## Files changed or added

- `app/src/main/java/com/bioauth/companion/MainActivity.kt`
- `app/src/main/java/com/bioauth/companion/data/DemoSettingsStore.kt`
- `app/src/main/java/com/bioauth/companion/model/DemoModels.kt`
- `app/src/main/java/com/bioauth/companion/ui/components/BioAuthComponents.kt`
- `app/src/main/java/com/bioauth/companion/ui/screens/OverviewScreen.kt`
- `app/src/main/java/com/bioauth/companion/ui/screens/LiveScreen.kt`
- `app/src/main/java/com/bioauth/companion/ui/screens/AlertsScreen.kt`
- `app/src/main/java/com/bioauth/companion/ui/screens/SettingsScreen.kt`
- `app/src/main/java/com/bioauth/companion/ui/screens/PairingScreen.kt`
- `README.md`

## Acceptance criteria

- The app remains buildable as a standalone Android Studio project.
- The package remains `com.bioauth.companion`.
- The app name remains `BioAuth Companion`.
- All main screens remain available: Overview, Live, Alerts, Pairing, Settings.
- Settings can switch scenarios manually.
- Auto Demo Simulation can cycle states automatically.
- Settings are remembered after reopening the app.
- The app does not connect to Desktop BioAuth.
- The app does not expose control actions.
- The app clearly states that all states are local simulation data.

## Next phase recommendation

Phase 3 — Pairing Mock + Secure Storage Foundation.

Recommended next work:

- Add secure local token mock storage.
- Improve pairing payload validation.
- Add paired/unpaired state.
- Add unpair action.
- Keep QR camera scanning for the next phase after the storage foundation is stable.
