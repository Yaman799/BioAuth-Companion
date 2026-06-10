# Phase 11.2 Report - QR Camera Pairing

## Goal

Add real camera-based QR pairing to the Android Companion app while preserving the read-only Desktop API security boundary.

## Android changes

- Added `zxing-android-embedded` dependency.
- Added `Scan QR Code` action in the Pairing screen.
- Android camera permission is requested only when scanning starts.
- Scanned QR content is parsed as the existing BioAuth pairing JSON payload.
- The app validates:
  - `schemaVersion`
  - `type`
  - `desktopName`
  - `host`
  - `port`
  - `fingerprint`
  - `challenge`
  - `expiresAt`
- Valid scanned QR payloads automatically run the existing real Desktop API pairing flow.
- manual JSON fallback remains available as a developer fallback.
- AndroidKeyStore token encryption is unchanged.
- Local Notifications from Phase 10 are unchanged.

## Safety boundary

Phase 11.2 does not add any phone-side control endpoint or privileged command. The phone remains read-only.

The app still cannot:

- Start protection
- Stop protection
- Lock or unlock the desktop
- Delete sessions
- Retrain models
- Modify decisions
- Read raw keyboard or mouse biometric data

## Build/version

- Version code: `11`
- Version name: `1.5.2-phase11-2-network-permission-hotfix`

## Notes

The QR content is the same pairing JSON that Phase 7/8/9 already used manually. QR scanning only removes the copy/paste step.
