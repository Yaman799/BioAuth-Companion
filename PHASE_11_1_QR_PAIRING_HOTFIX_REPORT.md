# Phase 11.1 Report - QR Pairing Hotfix

## Why this hotfix exists
A field test showed that scanning the QR could return to the Android app while the Desktop still showed paired devices = 0 and Home remained Offline. The confusing part was that an old Local demo pairing could remain visible even when the real `/pair` request failed or never reached Desktop.

## Fixes
- QR scan now clears any previous Local demo pairing before attempting real pairing.
- QR scan now performs `GET /health` before `POST /pair`.
- The app only marks itself paired after Desktop returns a real `deviceToken`.
- Failure messages now explicitly say whether the QR was valid but the Desktop API was unreachable or rejected pairing.
- The local demo button is renamed to `Advanced: Save local demo only` to avoid confusing it with real pairing.

## Expected success path
1. Desktop: Generate LAN pairing QR.
2. Android: Pair > Scan QR Code.
3. Android: health check succeeds.
4. Android: POST `/api/v1/companion/pair` succeeds.
5. Desktop paired device count becomes 1 after refresh.
6. Android Pair tab mode becomes `Real Desktop API`.
7. Android Home reads live status instead of showing stale/offline demo state.
