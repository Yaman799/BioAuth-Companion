# Phase 9 — Android Security + End-to-End Readiness

Patch name: `phase9-android-security-e2e`

## Goal

Prepare the Android companion for secure end-to-end testing with the BioAuth Desktop Companion API. Phase 9 does not add control permissions. The APK remains read-only.

## Added / changed

- Version updated to `1.3.0-phase9-security-e2e`.
- Android now validates the live `/status` payload before rendering it.
- Live status is rejected if:
  - `readOnly` is not true;
  - `mobileSafe` is not true;
  - `transport.controlActionsAllowed` is true;
  - `transport.rawBiometricDataIncluded` is true;
  - blocked sensitive keys appear in the JSON payload.
- Real device token save now requires the expected `bioauth_companion_` prefix.
- Settings includes a Phase 9 Security + E2E readiness card.
- Pairing screen explains the Phase 9 security boundary.

## Blocked sensitive fields

The Android app rejects live status payloads containing fields such as:

- raw keyboard/mouse events;
- keystrokes;
- biometric templates;
- face templates;
- model blobs;
- private keys;
- device tokens;
- token hashes;
- passwords/passcodes;
- authorization/bearer/cookie data.

## Behavior

If the Desktop API is unreachable, token validation fails, token is revoked, or the `/status` payload fails the mobile-safe contract, the app shows Offline/Stale instead of rendering unsafe or stale data as live.

Summary: Phase 9 validates blocked sensitive fields before rendering live status.
