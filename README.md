# Swipe Clean

Swipe Clean is an Android app for reviewing recent photos and videos one at a time, keeping media on-device and requiring Android confirmation before deleting selected items.

## Project

- **App name:** Swipe Clean
- **Package:** `com.swipeclean.app`
- **Platform:** Android 11+
- **Stack:** Kotlin, Jetpack Compose, Android MediaStore
- **Privacy:** No account, server, network permission, or media uploads

## Features

- Review recent images and videos with swipe gestures or accessible buttons.
- Swipe right to keep an item; swipe left to add it to the deletion review.
- Inspect selected files and potential space savings before proceeding.
- Confirm deletion through Android's system confirmation dialog.
- Process media locally; nothing is uploaded.

## Build and run

1. Install Android Studio, JDK 17, Android SDK Platform 35, and Android Build-Tools 36.
2. Open this folder in Android Studio and allow Gradle sync to finish.
3. Run the `app` configuration on an Android 11+ device or emulator.

From PowerShell, build a debug APK with:

```powershell
.\gradlew.bat :app:assembleDebug
```

The APK is written to `app\build\outputs\apk\debug\app-debug.apk`.

## Scope

Documents are not included yet; they should be added through Android's Storage Access Framework in a separate flow. The MVP intentionally has no backend.

## License

No license has been assigned yet. Contact the repository owner before reusing or distributing this project's code.
- Requests access to photos and videos through Android's media permissions.
- Shows recent images and videos one at a time, with swipe gestures and accessible action buttons.
- Adds left-swiped items to a review queue; swiping never deletes anything immediately.
- Shows a deletion review with estimated space savings, then uses Android's system delete-confirmation flow.
- Keeps all media processing on-device. There is no account, network access, or upload service.

Documents are not included yet; they should be added through Android's Storage Access Framework in a separate flow.

## Build

Open this folder in Android Studio with JDK 17 and Android SDK Platform 35 installed, then sync the Gradle project and run the `app` configuration on an Android 11+ device or emulator. From PowerShell, build with `.\gradlew.bat :app:assembleDebug`.
