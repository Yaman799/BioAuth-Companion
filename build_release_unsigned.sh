#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
if ! command -v gradle >/dev/null 2>&1; then
  echo "Gradle command was not found. Open this folder in Android Studio and use Build > Generate Signed Bundle / APK, or install Gradle and Android SDK."
  exit 1
fi
gradle assembleRelease
