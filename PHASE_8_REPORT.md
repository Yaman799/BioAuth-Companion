# Phase 8 - Live Desktop Status Integration

## Goal
Connect the Android BioAuth Companion app to the real read-only Desktop Companion API status endpoint after Phase 7 pairing.

## Android changes
- Added `fetchStatus()` to `CompanionApiClient`.
- Polls `GET /api/v1/companion/status` every 3 seconds after real pairing.
- Maps the Desktop JSON contract into the existing Overview, Live, and Alerts screens.
- Shows Offline/Stale when the API is unreachable, instead of showing old data as live.
- Keeps the encrypted device token in AndroidKeyStore-backed storage and does not display it.

## Desktop changes
- Extended the mobile-safe status snapshot with `readOnly`, `mobileSafe`, and `transport` metadata.
- Kept all companion endpoints read-only except pairing/unpairing.
- Added Phase 8 tests and smoke validation for the `/status` live snapshot contract.

## Safety boundary
The APK cannot start protection, stop protection, delete sessions, retrain models, unlock the desktop, change BioAuth decisions, or access raw keyboard/mouse biometric data.

## Main endpoint
`GET /api/v1/companion/status` with `Authorization: Bearer <device_token>`.

## Result
Phase 8 makes the APK a real live viewer for BioAuth Desktop status while preserving the read-only companion security model.
