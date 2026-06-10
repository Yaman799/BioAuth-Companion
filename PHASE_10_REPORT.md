# Phase 10 - Local Notifications + Custom Sound

## Goal

Add local on-device notifications with a custom BioAuth alert sound to the BioAuth Companion APK without adding Firebase, cloud relay, or any new desktop control permissions.

## Summary

Phase 10 keeps the Android app paired to the real Desktop Companion API and continues reading mobile-safe `/status` snapshots. When a paired desktop reports Suspicious, Intruder, Technical Failure, or Offline/Stale, the phone creates a local Android notification.

## Added Android files

- `app/src/main/java/com/bioauth/companion/notifications/BioAuthNotificationManager.kt`
- `app/src/main/res/raw/bioauth_alert.wav`

## Updated Android files

- `app/build.gradle.kts`
- `app/src/main/AndroidManifest.xml`
- `app/src/main/java/com/bioauth/companion/MainActivity.kt`
- `app/src/main/java/com/bioauth/companion/data/DemoSettingsStore.kt`
- `app/src/main/java/com/bioauth/companion/ui/screens/SettingsScreen.kt`
- `README.md`
- `scripts/validate_project.py`

## Behavior

- Creates a high-importance Android notification channel.
- Uses the custom `bioauth_alert.wav` notification sound.
- Requests `POST_NOTIFICATIONS` on Android 13+.
- Adds a Settings switch for local notifications.
- Adds a Settings test notification button.
- Sends notifications only from Real Desktop API snapshots, not from normal standalone demo mode.
- Deduplicates notification keys so the same unchanged alert is not spammed every polling cycle.

## Security boundary

The APK remains read-only.

Not allowed:

- Start protection
- Stop protection
- Delete sessions
- Retrain model
- Unlock desktop
- Receive raw keyboard/mouse biometric data
- Receive token hashes, private keys, templates, passcodes, or model blobs

## Firebase decision

Firebase/FCM is intentionally not used in Phase 10. Local notifications are simpler and safer for the current LAN-based desktop companion workflow.

## Acceptance criteria

- App builds as an Android Studio project.
- Notification permission prompt appears on Android 13+.
- Settings contains `Local Notifications + Sound`.
- `Send test notification` shows a notification and plays the custom sound.
- Real Desktop API Suspicious/Intruder/Technical Failure/Offline/Stale states trigger a local phone notification.
- No cloud relay or Firebase dependency is added.
