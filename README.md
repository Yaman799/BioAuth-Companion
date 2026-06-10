# BioAuth Companion Android

Version: `1.6.0-rc1`

BioAuth Companion is a read-only Android companion for BioAuth Desktop. It can pair with the desktop over the local network, read the mobile-safe `/status` snapshot, show Overview / Live / Alerts, and send local phone notifications with the custom BioAuth alert sound.

## What is included

- QR camera pairing with BioAuth Desktop.
- Manual pairing JSON fallback.
- Real Desktop API status polling.
- Offline / stale state handling.
- Local notifications with `bioauth_alert.wav`.
- Encrypted device token storage through AndroidKeyStore.
- Demo Mode for standalone presentations.
- No control actions from the phone.
- No Firebase or cloud relay.

## Build debug APK

Open the project in Android Studio and use:

```text
Build > Build App Bundle(s) / APK(s) > Build APK(s)
```

The APK is usually generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Or run:

```bash
./build_debug.sh
```

On Windows:

```bat
build_debug.bat
```

## Pairing test

1. Start BioAuth Desktop.
2. Open `Settings > Mobile Companion`.
3. Press `Start API`.
4. Press `Generate pairing QR`.
5. Open this Android app.
6. Go to `Pair`.
7. Press `Scan QR Code` or use `Pair with Desktop` after pasting manual JSON.
8. After pairing, open `Home`.

Expected result:

```text
Desktop connected
Online / Live status
```

If the phone browser can open `/api/v1/companion/health` but the app reports `EPERM`, open Android App info for BioAuth Companion and allow Wi-Fi / network access.

## Safety boundary

The Android app is read-only. It cannot start or stop protection, unlock the machine, delete sessions, retrain the model, or change desktop security decisions. The desktop `/status` response is checked before display, and the app rejects unsafe mobile payloads.

## Notifications

Local notifications are generated on the phone from the current status snapshot. Firebase/FCM is not used.

The project intentionally does not add time-based notification throttling in this release candidate.
