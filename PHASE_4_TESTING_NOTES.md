# Phase 5 Testing Notes

## Build
Use Android Studio Build APK. Phase 5 is still a debug-testable standalone APK.

## Install
Transfer `app-debug.apk` to the phone and install it.

## Main checks
- App launches successfully.
- Splash screen appears.
- Logo appears on Overview.
- Bottom navigation works on a small phone screen.
- Back from Live/Alerts/Pair/Settings returns to Home first.
- Demo Mode switcher works.
- Auto simulation changes states every few seconds.
- Pairing JSON valid sample succeeds.
- Expired pairing sample is rejected.
- Pair/unpair state persists correctly.
- No runtime permission popup appears.

## Expected limitations
- No QR camera scanner screen yet.
- No desktop API connection yet.
- No real alerts from BioAuth Desktop yet.
- No signed release APK yet.
