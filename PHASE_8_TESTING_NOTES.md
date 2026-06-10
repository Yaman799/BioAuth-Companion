# Phase 8 Testing Notes

## Manual Android test
1. Build and install the APK.
2. Start BioAuth Desktop.
3. Open Settings > Mobile Companion.
4. Generate LAN pairing JSON.
5. Paste it into the Android Pairing screen.
6. Press Check API.
7. Press Pair with Desktop API.
8. Go to Home, Live, and Alerts.

## Pass condition
- Pairing succeeds and the phone stores an encrypted token.
- Home/Live/Alerts switch to real Desktop API data.
- `GET /api/v1/companion/status` is used for live status polling.
- If the desktop API stops, the APK displays Offline/Stale.
- No raw biometric data, passwords, private keys, or plaintext tokens appear in the UI.
- No desktop control actions are present.

## Desktop validation commands
```bash
python -m py_compile companion/*.py tools/companion_api_phase8_smoke.py desktop_app.py
python tools/companion_api_phase8_smoke.py
python -m pytest -q tests/test_companion_api_phase6.py tests/test_companion_api_phase7.py tests/test_companion_api_phase8.py
```
