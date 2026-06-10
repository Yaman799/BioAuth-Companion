# Phase 1 Report — Native Android APK Shell

## Decision

Qt Creator is currently blocked, so Phase 1 was converted from Qt/QML to a native Android Studio project using Kotlin and Jetpack Compose.

## Implementation summary

The project implements a standalone **BioAuth Companion** Android app shell with the package name `com.bioauth.companion`. It is intentionally isolated from the BioAuth Desktop project.

## Included screens

1. Overview
2. Live
3. Alerts
4. Pairing
5. Settings

## Demo state engine

A local demo state model is implemented in:

```text
app/src/main/java/com/bioauth/companion/model/DemoModels.kt
```

Available demo states:

- Protected
- Warning
- Intruder Demo
- Offline
- Technical Failure

The Settings screen allows switching between these states.

## Pairing preview

The Pairing screen includes manual JSON validation for the future pairing payload schema. It checks:

- `schemaVersion`
- `type`
- `host`
- `port`
- `fingerprint`
- `challenge`
- `expiresAt`
- expiration time

It does not connect to the desktop app.

## Safety boundary

This phase does not include any action that can weaken BioAuth Desktop security. The app cannot:

- Start protection
- Stop protection
- Delete sessions
- Retrain models
- Approve users
- Override lock behavior
- Read raw keyboard or mouse biometric signals

## Build output target

This package is a source project prepared for Android Studio. Building it should produce:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Next phase

Phase 2 should add persistence for demo settings and a cleaner local demo engine. Phase 3 can add secure token storage and QR scanner foundation.
