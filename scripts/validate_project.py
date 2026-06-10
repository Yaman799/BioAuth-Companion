from pathlib import Path
import sys
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
required = [
    "settings.gradle.kts",
    "build.gradle.kts",
    "gradle.properties",
    "app/build.gradle.kts",
    "app/src/main/AndroidManifest.xml",
    "app/src/main/java/com/bioauth/companion/MainActivity.kt",
    "app/src/main/java/com/bioauth/companion/data/DemoSettingsStore.kt",
    "app/src/main/java/com/bioauth/companion/data/SecurePairingStore.kt",
    "app/src/main/java/com/bioauth/companion/network/CompanionApiClient.kt",
    "app/src/main/java/com/bioauth/companion/notifications/BioAuthNotificationManager.kt",
    "app/src/main/java/com/bioauth/companion/model/DemoModels.kt",
    "app/src/main/java/com/bioauth/companion/model/PairingModels.kt",
    "app/src/main/java/com/bioauth/companion/ui/screens/OverviewScreen.kt",
    "app/src/main/java/com/bioauth/companion/ui/screens/LiveScreen.kt",
    "app/src/main/java/com/bioauth/companion/ui/screens/AlertsScreen.kt",
    "app/src/main/java/com/bioauth/companion/ui/screens/IntroScreen.kt",
    "app/src/main/java/com/bioauth/companion/ui/screens/PairingScreen.kt",
    "app/src/main/java/com/bioauth/companion/ui/screens/SettingsScreen.kt",
    "app/src/main/java/com/bioauth/companion/ui/components/BioAuthComponents.kt",
    "app/src/main/java/com/bioauth/companion/ui/theme/Theme.kt",
    "app/src/main/res/drawable-nodpi/bioauth_logo.png",
    "app/src/main/res/drawable/ic_launcher_foreground.png",
    "app/src/main/res/raw/bioauth_alert.wav",
    "app/src/main/res/drawable/ic_notification_bioauth.xml",
    "app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml",
    "app/src/main/res/values/strings.xml",
    "app/src/main/res/values/colors.xml",
    "app/src/main/res/values/styles.xml",
    "app/src/main/res/xml/network_security_config.xml",
    "PHASE_12_RELEASE_CANDIDATE_REPORT.md",
    "PHASE_12_TESTING_NOTES.md",
    "README.md",
    "RELEASE_SIGNING_GUIDE.md",
    "STANDALONE_ACCEPTANCE_CHECKLIST.md",
    "build_debug.bat",
    "build_release_unsigned.bat",
]
missing = [p for p in required if not (ROOT / p).exists()]
if missing:
    print("Missing files:")
    for item in missing:
        print(" -", item)
    sys.exit(1)

for xml_file in [
    ROOT / "app/src/main/AndroidManifest.xml",
    ROOT / "app/src/main/res/values/strings.xml",
    ROOT / "app/src/main/res/values/colors.xml",
    ROOT / "app/src/main/res/values/styles.xml",
    ROOT / "app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml",
    ROOT / "app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml",
    ROOT / "app/src/main/res/xml/network_security_config.xml",
]:
    try:
        ET.parse(xml_file)
    except Exception as exc:
        print(f"XML parse failed: {xml_file}: {exc}")
        sys.exit(1)

sound_path = ROOT / "app/src/main/res/raw/bioauth_alert.wav"
if sound_path.stat().st_size < 10000:
    print("Custom notification sound looks too small or missing.")
    sys.exit(1)

text_checks = {
    "app/build.gradle.kts": ["com.bioauth.companion", "compose = true", "buildConfig = true", "1.6.0-rc1", "versionCode = 14", "kotlinx-coroutines-android", "zxing-android-embedded"],
    "app/src/main/AndroidManifest.xml": ["android.permission.INTERNET", "networkSecurityConfig", "usesCleartextTraffic=\"true\"", "android.permission.CAMERA", "android.permission.POST_NOTIFICATIONS"],
    "app/src/main/java/com/bioauth/companion/MainActivity.kt": ["installSplashScreen", "IntroScreen", "BackHandler", "PairingScreen(", "onSaveRealPairing", "loadDeviceTokenOrNull", "fetchStatus", "createDisconnectedRealSnapshot", "BioAuthNotificationManager", "requestNotificationPermissionIfNeeded", "showTestAlert"],
    "app/src/main/java/com/bioauth/companion/data/SecurePairingStore.kt": ["AndroidKeyStore", "AES/GCM/NoPadding", "saveRealPairing", "loadDeviceTokenOrNull", "Real Desktop API", "deviceToken", "deviceToken prefix is invalid"],
    "app/src/main/java/com/bioauth/companion/network/CompanionApiClient.kt": ["/health", "/pair", "/status", "/unpair", "Authorization", "Bearer", "bioauth_companion_", "HttpURLConnection", "fetchStatus", "validateMobileSafeStatusContract", "BLOCKED_STATUS_KEYS", "explainNetworkException", "EPERM"],
    "app/src/main/java/com/bioauth/companion/notifications/BioAuthNotificationManager.kt": ["NotificationChannel", "CHANNEL_ID", "bioauth_alert", "ic_notification_bioauth", "POST_NOTIFICATIONS", "eventFromSnapshot", "Real Desktop API", "Suspicious", "Intruder", "Technical Failure", "Offline"],
    "app/src/main/java/com/bioauth/companion/model/DemoModels.kt": ["createRealStatusSnapshot", "createDisconnectedRealSnapshot", "Real Desktop API", "Live /status polling"],
    "app/src/main/java/com/bioauth/companion/model/PairingModels.kt": ["bioauth_companion_pairing", "desktopId", "baseUrl", "expiresAt", "host == \"0.0.0.0\"", "Pair with Desktop"],
    "app/src/main/java/com/bioauth/companion/ui/screens/PairingScreen.kt": ["Connect Phone", "Scan QR Code", "ScanContract", "RequestPermission", "Pair with Desktop", "Check", "Unpair", "Encrypted locally"],
    "app/src/main/java/com/bioauth/companion/ui/screens/SettingsScreen.kt": ["Demo", "Notifications", "Send test notification", "BioAuth alert chime", "Read-only companion", "Raw biometric data"],
    "README.md": ["1.6.0-rc1", "QR camera pairing", "Local notifications", "bioauth_alert.wav", "Pair with Desktop", "Firebase", "does not add time-based notification throttling"],
    "PHASE_12_RELEASE_CANDIDATE_REPORT.md": ["Release Candidate Polish", "Removed phase/debug wording", "Did not add time-based notification throttling", "phase12-release-candidate"],
}
for rel, needles in text_checks.items():
    content = (ROOT / rel).read_text(encoding="utf-8")
    for needle in needles:
        if needle not in content:
            print(f"Missing expected text {needle!r} in {rel}")
            sys.exit(1)

for rel in [
    "app/src/main/java/com/bioauth/companion/MainActivity.kt",
    "app/src/main/java/com/bioauth/companion/ui/screens/PairingScreen.kt",
    "app/src/main/java/com/bioauth/companion/network/CompanionApiClient.kt",
    "app/src/main/java/com/bioauth/companion/notifications/BioAuthNotificationManager.kt",
]:
    content = (ROOT / rel).read_text(encoding="utf-8")
    forbidden = ["println(deviceToken", "Log.d(\"token", "Text(result.deviceToken", "token = result.deviceToken"]
    for item in forbidden:
        if item in content:
            print(f"Potential token leak pattern {item!r} detected in {rel}")
            sys.exit(1)

combined_ui = "\n".join((ROOT / p).read_text(encoding="utf-8") for p in [
    "app/src/main/java/com/bioauth/companion/ui/screens/OverviewScreen.kt",
    "app/src/main/java/com/bioauth/companion/ui/screens/LiveScreen.kt",
    "app/src/main/java/com/bioauth/companion/ui/screens/PairingScreen.kt",
    "app/src/main/java/com/bioauth/companion/ui/screens/SettingsScreen.kt",
])
for unwanted in ["Phase 11.2", "Network Permission Hotfix", "Valid sample", "Expired sample", "Advanced: Save local demo only", "Release Readiness", "Next Integration"]:
    if unwanted in combined_ui:
        print(f"Unpolished UI text remains: {unwanted}")
        sys.exit(1)

print("BioAuth Companion Phase 12 release candidate Android validation passed.")
