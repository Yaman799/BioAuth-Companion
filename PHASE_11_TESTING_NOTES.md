# Phase 11.2 Testing Notes - QR Camera Pairing

## Basic QR pairing test

1. Start BioAuth Desktop Phase 11.2.
2. Open Settings > Mobile Companion.
3. Generate LAN pairing QR.
4. Install and open the Android Phase 11.2 APK.
5. Open the Pair tab.
6. Tap `Scan QR Code`.
7. Approve camera permission if prompted.
8. Scan the Desktop QR.
9. Pass condition: Pairing succeeds; the app validates the payload, pairs with Desktop API, and shows `Paired` / `Real Desktop API`.

## expired QR test

1. Generate a QR.
2. Wait until it expires.
3. Scan it.
4. Pass condition: the phone rejects the payload and does not store a token.

## manual fallback test

1. Copy the Desktop pairing JSON manually.
2. Paste it into the Pairing screen.
3. Tap `Validate`, `Check API`, and `Pair with Desktop API`.
4. Pass condition: manual pairing still works.

## Permission denial test

1. Deny camera permission when Android asks.
2. Pass condition: the app shows a clear message and manual JSON remains available.

## Real status test

1. Pair by QR.
2. Open Overview / Live / Alerts.
3. Pass condition: the app reads `GET /api/v1/companion/status` from the paired Desktop API and does not show stale protected data as live when the Desktop API is stopped.

## Local notification regression test

1. Pair with Desktop API.
2. Keep Local Security Notifications enabled.
3. Trigger Suspicious, Intruder, Technical Failure, or Offline/Stale state.
4. Pass condition: the phone creates a local notification with the BioAuth custom sound.
