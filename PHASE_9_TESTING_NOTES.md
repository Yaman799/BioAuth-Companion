# Phase 9 Android Testing Notes

## Build

Use Android Studio:

```text
Build > Build App Bundle(s) / APK(s) > Build APK(s)
```

Expected APK path:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Manual E2E checklist

1. Install the Phase 9 APK.
2. Start the Phase 9 Desktop project.
3. Start Companion API from the Desktop Mobile Companion card.
4. Generate pairing JSON from Desktop.
5. Paste the JSON into Android Pairing.
6. Press **Validate**.
7. Press **Check API**.
8. Press **Pair with Desktop API**.
9. Open Home / Live / Alerts.
10. Confirm real Desktop status appears.
11. Stop the Desktop API or disconnect Wi-Fi.
12. Confirm Android shows Offline/Stale.
13. Start the API again and confirm status recovers.
14. Press **Unpair from desktop**.
15. Confirm status reads fail until paired again.

## Security pass conditions

- The token is never shown in the UI.
- Pairing state says AndroidKeyStore encryption is active.
- Invalid/revoked token becomes Offline/Stale.
- The app renders only mobile-safe/read-only snapshots.
- No control buttons exist for starting/stopping protection, deleting sessions, unlocking, or retraining.
