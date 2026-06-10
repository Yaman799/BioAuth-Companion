# Phase 12 Testing Notes

## Acceptance checklist

1. Build and install the Android APK.
2. Start BioAuth Desktop.
3. Open `Settings > Mobile Companion`.
4. Start the API and generate a pairing QR.
5. Pair with the phone camera.
6. Confirm Desktop paired count becomes `1`.
7. Confirm Home shows live desktop status.
8. Stop the Desktop API and confirm the phone shows Offline / Stale.
9. Start the API again and confirm the phone reconnects through polling without new pairing.
10. Send a test notification from Settings.
11. Confirm the custom BioAuth alert sound plays.
12. Confirm the app still has no control actions.

## Important note

This release candidate keeps notifications simple. It does not add time-based notification throttling such as “Intruder once every 30 seconds.”
