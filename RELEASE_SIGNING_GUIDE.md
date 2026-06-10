# Release Signing Guide

Use this guide when you want a cleaner APK for sharing or presentation.

## Recommended path in Android Studio

1. Open the project folder in Android Studio.
2. Wait for Gradle sync to finish.
3. Go to:

```text
Build > Generate Signed Bundle / APK
```

4. Choose:

```text
APK
```

5. Create a new keystore if this is your first release:

```text
Key store path: choose a safe local folder
Password: choose a strong password
Alias: bioauth-companion-release
Validity: 25+ years is common for testing/internal release
```

6. Choose build variant:

```text
release
```

7. Finish the wizard.

## Expected output

Android Studio will show a notification with a `locate` button.

The output is usually under:

```text
app/build/outputs/apk/release/
```

## Important safety note

Keep the `.jks` file and passwords safe. Do not upload them into ChatGPT, GitHub, or public folders.

If you lose the keystore, future updates signed with a different key may not install over the existing app on the same phone.

## Debug APK vs signed release APK

Debug APK:

- Good for your own testing.
- Built quickly from Android Studio.
- Signed automatically with a debug key.

Signed release APK:

- Better for sharing or demo delivery.
- Uses your own release keystore.
- Should be used for more serious testing.
