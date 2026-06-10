# Phase 10 Testing Notes

## Build test

1. Open the project in Android Studio.
2. Run Gradle sync.
3. Build APK:

```text
Build > Build App Bundle(s) / APK(s) > Build APK(s)
```

Expected APK:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Notification permission test

1. Install the APK on Android 13+.
2. Open the app.
3. Accept the notification permission prompt.

Pass condition: Android allows BioAuth Companion to show notifications.

If the prompt was denied, enable notifications manually in Android app settings.

## Test notification button

1. Open BioAuth Companion.
2. Go to Settings.
3. Find `Local Notifications + Sound`.
4. Tap `Send test notification`.

Pass condition: a BioAuth test notification appears and the custom sound plays.

## Real Desktop API notification test

1. Pair the phone with BioAuth Desktop using Pairing JSON.
2. Confirm the app shows `Real Desktop API`.
3. Trigger a status state from the desktop side:
   - Suspicious
   - Intruder
   - Technical Failure
   - Stop Desktop API to cause Offline/Stale

Pass condition: the phone creates a local notification with the BioAuth custom sound.

## No-spam test

Leave the app connected while the same unchanged alert continues to poll.

Pass condition: the app does not create a new notification every 3 seconds for the same unchanged alert.

## Security test

Confirm that no new control action appears in the APK.

Pass condition: there is still no Start Protection, Stop Protection, Unlock, Delete Sessions, or Retrain action in Android.
