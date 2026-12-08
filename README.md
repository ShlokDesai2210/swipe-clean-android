# Swipe Clean — your ad-free storage cleanup companion

![Swipe Clean logo](branding/swipe-clean-logo.svg)

**A free, ad-free Android storage cleaner prototype.** Review recent photos and videos one at a time: swipe to keep what matters, mark unwanted items for review, then let Android ask before anything is deleted.

[Download v0.1.0 APK](https://github.com/ShlokDesai2210/swipe-clean-android/releases/download/v0.1.0/app-debug.apk) · [View all releases](https://github.com/ShlokDesai2210/swipe-clean-android/releases) · [Star the project](https://github.com/ShlokDesai2210/swipe-clean-android) · [Share feedback](https://github.com/ShlokDesai2210/swipe-clean-android/issues/new) · [Connect on LinkedIn](https://www.linkedin.com/in/shlokdesai2210/)

> **Prototype v0.1.0:** Swipe Clean is an early build for testing, not yet available on Google Play. It currently reviews photos and videos only. Please review every selection carefully before confirming deletion.

## What it does

- **Swipe through recent media:** review on-device photos and videos in a focused, full-screen flow.
- **Keep or mark for deletion:** swipe right to keep; swipe left to add an item to your review list. Buttons are available too.
- **Review before cleanup:** see selected files and their estimated total size before taking action.
- **Delete with Android's confirmation:** Swipe Clean never immediately deletes an item from a swipe.
- **Optional weekly reminder:** enable a local reminder in Support. It is not based on app visits and needs Android notification permission.
- **Support without ads:** the prototype has no ads or subscriptions. Visit the GitHub project or connect with the developer if you find it useful.

## Download and try it

1. [Download the v0.1.0 prototype APK](https://github.com/ShlokDesai2210/swipe-clean-android/releases/download/v0.1.0/app-debug.apk) from GitHub.
2. On your Android phone, open the downloaded APK and allow installation from that source if Android asks.
3. Open Swipe Clean and choose photo/video access. You can turn on notifications later from the Support screen.
4. Review the deletion list carefully. Android presents a final confirmation before deleting selected items.

**Requirements:** Android 11 or newer. This prototype is distributed as a debug-signed APK for sideload testing; it is not a Google Play release.

## Private by design

- Media stays on your device; there is no media upload, account, or backend.
- The app has no ad SDK, subscription, analytics SDK, or `INTERNET` permission.
- Weekly reminders are optional, local WorkManager jobs. You control the notification permission and can turn reminders off at any time.
- GitHub and LinkedIn links open in your browser.

## Current prototype limits

- Photos and videos only; document cleanup is not included.
- Media discovery is limited to the most recent 500 accessible items.
- No duplicate detection, cloud sync, or automated cleanup.
- As an early prototype, the interface and behavior may change based on feedback.

## Feedback and support

Tell us what was useful, confusing, or missing in [GitHub Issues](https://github.com/ShlokDesai2210/swipe-clean-android/issues/new). You can also [star the repository](https://github.com/ShlokDesai2210/swipe-clean-android) or [connect on LinkedIn](https://www.linkedin.com/in/shlokdesai2210/). The app is intended to stay ad-free and subscription-free.

## Build from source

1. Install Android Studio, JDK 17, Android SDK Platform 35, and Android Build-Tools 36.
2. Open this repository in Android Studio and let Gradle sync finish.
3. Run the `app` configuration on an Android 11+ device or emulator.

From PowerShell:

```powershell
.\gradlew.bat :app:assembleDebug
```

The APK is generated at `app\build\outputs\apk\debug\app-debug.apk`.

## Project details

- **App:** Swipe Clean
- **Application ID:** `com.swipeclean.app`
- **Technology:** Kotlin, Jetpack Compose, Android MediaStore, WorkManager
- **Status:** prototype v0.1.0
- **License:** No open-source license has been assigned. Contact the repository owner before reusing or distributing the code.
