# Phase 5.1 Testing Notes

## Build test

Build from Android Studio:

```text
Build > Build App Bundle(s) / APK(s) > Build APK(s)
```

Expected debug APK:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Phone smoke test

1. Install the APK on an Android phone.
2. Open the app.
3. Confirm the Android splash appears.
4. Confirm the intro screen appears after splash.
5. Confirm the shield logo appears in the center.
6. Confirm `BioAuth` types gradually.
7. Confirm `Bio` is white and `Auth` is green.
8. Confirm the app automatically enters the Home screen.
9. Confirm all tabs still work.
10. Confirm no new permission prompt appears.

## Pass condition

Phase 5.1 passes when the startup animation runs once on app launch and the rest of the standalone APK behavior remains unchanged.
