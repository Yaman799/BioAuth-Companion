# Phase 7 Report - Real Pairing Integration

## Goal

Connect the Android pairing screen to the BioAuth Desktop Companion API without giving the phone any control over protection decisions.

## Implemented

- Added `CompanionApiClient.kt` using `HttpURLConnection`.
- Added `GET /api/v1/companion/health` health check from Android.
- Added `POST /api/v1/companion/pair` challenge exchange from Android.
- Added `POST /api/v1/companion/unpair` remote revoke request from Android.
- Added real token storage path in `SecurePairingStore.saveRealPairing`.
- Kept AndroidKeyStore + AES/GCM encryption.
- Added persistent local Android device ID for pairing.
- Updated pairing UI with:
  - Validate
  - Check API
  - Pair with Desktop API
  - Save local demo
  - Unpair from desktop
  - Clear local pairing only
- Added `INTERNET` permission.
- Enabled local-LAN HTTP cleartext only for Phase 7 Desktop API pairing.
- Updated version to `1.1.0-phase7-real-pairing`.

## Security boundary

The APK remains read-only. It cannot:

- Start BioAuth protection.
- Stop BioAuth protection.
- Delete sessions.
- Retrain models.
- Unlock or lock the desktop.
- Modify security decisions.
- Receive raw keyboard/mouse biometric data.

The device token is never displayed in UI and should not be logged. It is encrypted locally by AndroidKeyStore AES/GCM.

## Known limitation

Phase 7 still uses manual JSON paste. Real QR camera scanning is not included in this phase. Live status integration is also not included; it starts in Phase 8.

## Acceptance criteria

- Android validates Phase 6/7 pairing payloads.
- Android rejects expired payloads.
- Android can reach Desktop health endpoint.
- Android can exchange a challenge through `POST /api/v1/companion/pair`.
- Android stores the returned token encrypted.
- Android can request `POST /api/v1/companion/unpair`.
- No plaintext device token is saved or shown.
- No dangerous control action exists.


## Phase 8 note
This project was advanced to Phase 8 with live read-only Desktop `/status` polling after real pairing.
