# Phase 12 - Release Candidate Polish

## Goal

Polish the Android companion and desktop pairing surface after real QR pairing, live status, security checks, and local notifications were proven on a phone.

## Android changes

- Updated version to `1.6.0-rc1`.
- Removed phase/debug wording from the main UI.
- Simplified Home, Live, Alerts, Pairing, and Settings screens.
- Removed demo sample buttons from the Pairing screen to avoid accidental local-demo pairing.
- Kept QR pairing as the primary path and manual JSON as the fallback.
- Kept local notifications and custom sound.
- Did not add time-based notification throttling.
- Kept AndroidKeyStore encrypted token storage.
- Kept read-only mobile-safe status validation.

## Desktop changes

- Polished the Mobile Companion card wording.
- Removed phase/debug wording from the user-facing companion card.
- Updated API state phase label to `phase12-release-candidate`.
- Added safer Companion API request logging for health, pair, status, live, unpair, denied, and not-found paths.
- Logging avoids tokens and raw pairing challenges.

## Safety boundary

The phone remains read-only. No start/stop protection, unlock, delete sessions, retrain, or promotion endpoints were added.
