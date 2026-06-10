# Standalone Acceptance Checklist

Use this checklist before moving to Phase 6.

## Build

- [ ] Android Studio opens the project.
- [ ] Gradle sync completes.
- [ ] Debug APK builds.
- [ ] Optional: signed release APK builds.

## Install

- [ ] APK installs on a real Android phone.
- [ ] App opens from launcher.
- [ ] App name is BioAuth Companion.
- [ ] Icon appears correctly.

## Screens

- [ ] Home opens.
- [ ] Live opens.
- [ ] Alerts opens.
- [ ] Pair opens.
- [ ] Settings opens.
- [ ] Back button returns to Home before exit.

## Demo engine

- [ ] Demo Mode switcher works.
- [ ] Protected scenario works.
- [ ] Warning scenario works.
- [ ] Suspicious scenario works.
- [ ] Intruder Demo scenario works.
- [ ] Offline scenario works.
- [ ] Technical Failure scenario works.
- [ ] Profile Not Ready scenario works.
- [ ] Auto Demo Simulation cycles states.
- [ ] Settings persist after close/reopen.

## Pairing mock

- [ ] Valid sample JSON validates.
- [ ] Expired sample JSON is rejected.
- [ ] Validate & Pair stores paired state.
- [ ] Paired state persists after close/reopen.
- [ ] Unpair clears paired state.
- [ ] Demo token is reported as encrypted.

## Safety

- [ ] No real desktop connection occurs.
- [ ] No raw biometric data is shown.
- [ ] No start protection action exists.
- [ ] No stop protection action exists.
- [ ] No lock/unlock action exists.
- [ ] No delete session action exists.
- [ ] No retrain model action exists.

## Ready for Phase 6

- [ ] Standalone APK is stable enough for demo.
- [ ] Mobile data contract direction is clear.
- [ ] Pairing contract validation is ready for future QR/API integration.


## Phase 8 note
This project was advanced to Phase 8 with live read-only Desktop `/status` polling after real pairing.
