@echo off
setlocal
cd /d %~dp0
where gradle >nul 2>nul
if errorlevel 1 (
  echo Gradle command was not found.
  echo Open this folder in Android Studio and press Run, or install Gradle and Android SDK.
  exit /b 1
)
gradle assembleDebug
