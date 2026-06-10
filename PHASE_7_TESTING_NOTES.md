# Phase 7 Testing Notes

## Build test

Open in Android Studio and build:

```text
Build > Build App Bundle(s) / APK(s) > Build APK(s)
```

Pass condition: APK builds successfully.

## Phone smoke test

1. Install APK on Android phone.
2. Open the app.
3. Confirm the BioAuth startup animation still appears.
4. Open Pairing tab.
5. Tap `Valid sample`, then `Validate`.
6. Expected: payload is valid.
7. Tap `Expired sample`, then `Validate`.
8. Expected: payload is rejected.

## Desktop API pairing test

1. Start BioAuth Desktop Phase 7.
2. Open Settings and find the Mobile Companion card.
3. Click `Generate LAN pairing JSON`.
4. Copy the JSON payload.
5. Paste it into Android Pairing tab.
6. Tap `Validate`.
7. Tap `Check API`.
8. Expected: Desktop API is reachable.
9. Tap `Pair with Desktop API`.
10. Expected: Android says pairing completed and status becomes Paired / Real Desktop API.
11. Close and reopen the app.
12. Expected: pairing state persists and token is still reported as encrypted.
13. Tap `Unpair from desktop`.
14. Expected: Desktop revokes the token and Android clears local state.

## Failure checks

- If `Check API` fails, confirm phone and PC are on the same Wi-Fi/LAN.
- Confirm the JSON host is a LAN IP, not `127.0.0.1` or `0.0.0.0`.
- Confirm Windows Firewall allows the selected port.
- Confirm the pairing JSON has not expired.
- Confirm the challenge was not already used.

## Pass condition

Phase 7 passes when a real Android phone can exchange a Desktop-generated challenge for a token, store it encrypted, persist pairing state, and revoke/clear pairing without exposing token plaintext or adding control permissions.


## Phase 8 note
This project was advanced to Phase 8 with live read-only Desktop `/status` polling after real pairing.
