# BioAuth Companion Phase 11.2 — Network Permission / EPERM Hotfix

## Goal
Fix and diagnose the Android-side `socket failed: EPERM (Operation not permitted)` failure seen after valid QR/manual pairing payload validation.

## Context
The phone browser can reach `http://<desktop-ip>:39081/api/v1/companion/health`, so Wi-Fi, LAN IP, Windows Firewall, and Desktop API reachability are likely OK. The app failure happens before the Desktop receives `POST /api/v1/companion/pair`, which indicates Android blocked the app socket or an old APK without network permission is still installed.

## Changes
- Kept explicit `android.permission.INTERNET`.
- Added `android.permission.ACCESS_NETWORK_STATE`.
- Added `android.permission.ACCESS_WIFI_STATE`.
- Kept local-LAN cleartext enabled for the development Companion API through `usesCleartextTraffic=true` and `network_security_config.xml`.
- Improved Android error text for EPERM so the screen tells the user to reinstall the new build and allow Wi-Fi/network access for BioAuth Companion.
- Version bumped to `1.5.2-phase11-2-network-permission-hotfix`.

## No Security Weakening
- No control endpoints added.
- No Desktop code changed.
- Pairing remains read-only.
- Device token still stored encrypted locally.
- QR payload still contains only a short-lived challenge, not a device token.

## Field Test Steps
1. Uninstall the old BioAuth Companion app from the phone.
2. Install the new Phase 11.2 APK build.
3. On Android, open App info > Data usage / Network access and allow Wi-Fi for BioAuth Companion if the phone provides this option.
4. Open the Desktop health URL in the phone browser and verify JSON is returned.
5. Generate a fresh LAN QR/JSON from Desktop.
6. Scan QR or paste Manual JSON.
7. `Paired device count` should become `1`.
