# MonoMemo

Minimalist, offline, single-note Android app inspired by Mononote. Independent project, MIT licensed.

## Features
- One note, automatic local saving, Polish and English UI.
- Optional silent ongoing notification showing note text on the lock screen, subject to OS settings.
- Resizable native home-screen and supported lock-screen widget.
- Experimental low-brightness ambient screen with clock and pixel shifting. Not native AOD: it keeps the display awake, uses additional battery and does not eliminate OLED burn-in risk.
- No account, analytics or ads. Internet access is used only for GitHub updates.

Android does not provide a universal public API for arbitrary text on native AOD. Some devices show only a notification icon. Note content may be visible to others; do not store secrets.

## Build
Android 8+; SDK 35, JDK 17, Gradle 8.9. Run `gradle :app:assembleDebug` or open in Android Studio. APK: `app/build/outputs/apk/debug/app-debug.apk`. GitHub Actions builds and uploads the MonoMemo-debug artifact. Debug signing keys may vary across runners.

## Test checklist
Verify saving, widget updates, permission denial, lock-screen visibility, reboot, ambient dimming and exit, and native AOD on the target device. Version 0.2.0 is a prototype; device tests pending.


## Samsung Galaxy A52 / One UI
A dedicated transparent lock/AOD widget declares the Android keyguard category and experimental Samsung widget metadata (targetHost=lockAndAod, monotone and small sizes). Edit the lock screen and select MonoMemo; alternatively add via Good Lock / LockStar. Native AOD rendering remains controlled by Samsung; not verified on A52. No root or simulated media playback. The widget shows note text publicly.
References: https://developer.android.com/reference/android/appwidget/AppWidgetProviderInfo and https://github.com/manaratalmuslim/OneUI-LockScreen-Widgets (community metadata research).

## Updates
The app checks the official GitHub Releases endpoint periodically over unmetered connections (switchable), and manually on demand. It downloads only the named APK, checks size, available SHA-256 digest, package, increasing version code and installed signer. Android requires user confirmation to install. Publishing on main creates a GitHub Release for each new version. Debug builds without a persistent signing key cannot reliably update each other. Configure repository Actions secrets MONOMEMO_KEYSTORE_BASE64, MONOMEMO_STORE_PASSWORD, MONOMEMO_KEY_ALIAS and MONOMEMO_KEY_PASSWORD with a dedicated private keystore before relying on upgrades. Never commit the keystore. Switching signer requires a one-time clean install; back up note text first. Version 0.2.0 may need clean install if 0.1.0 used a different debug key.

## 0.2.1: Galaxy A52 / LockStar compatibility
Galaxy A52 stock firmware ends at Android 14 / One UI 6.1. Use the standard "MonoMemo - LockStar / home" widget via Good Lock > LockStar; the compact complication widget is experimental and may target newer One UI releases. Remove/re-add widgets after upgrading. The refresh button reports bound IDs and saved character count. Native AOD rendering is still unverified and may not support third-party note text on One UI 6.1. No privileged FaceWidget API is used.
