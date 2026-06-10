# Phase 5 Testing Notes

## Build test

Use Android Studio:

```text
Build > Build App Bundle(s) / APK(s) > Build APK(s)
```

Expected debug APK:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Optional release packaging test:

```text
Build > Generate Signed Bundle / APK > APK
```

or command line if Gradle is available:

```bash
gradle assembleRelease
```

## Phone test

1. Install the debug APK or signed release APK.
2. Open the app.
3. Confirm splash screen appears.
4. Confirm bottom navigation appears.
5. Check Home, Live, Alerts, Pair, Settings.
6. Go to Settings and switch scenario manually.
7. Enable Auto Demo Simulation and wait for state changes.
8. Go to Alerts and verify alerts change by scenario.
9. Go to Pairing and validate the valid sample JSON.
10. Tap Validate & Pair.
11. Close and reopen the app.
12. Confirm pairing state persists.
13. Tap Unpair this phone.
14. Validate expired sample JSON and confirm rejection.
15. Confirm no real desktop connection is attempted.
16. Confirm no start/stop/lock/delete/retrain action exists.

## Pass condition

Phase 5 passes when the APK can be built, installed, opened, navigated, and demonstrated as a standalone BioAuth Companion preview with no desktop dependency.
