# MonoMemo

Minimalist, offline, single-note Android app inspired by Mononote. Independent project, MIT licensed.

## Features
- One note, automatic local saving, Polish and English UI.
- Optional silent ongoing notification showing note text on the lock screen, subject to OS settings.
- Resizable native home-screen and supported lock-screen widget.
- Experimental low-brightness ambient screen with clock and pixel shifting. Not native AOD: it keeps the display awake, uses additional battery and does not eliminate OLED burn-in risk.
- No account, network permission, analytics or ads.

Android does not provide a universal public API for arbitrary text on native AOD. Some devices show only a notification icon. Note content may be visible to others; do not store secrets.

## Build
Android 8+; SDK 35, JDK 17, Gradle 8.9. Run `gradle :app:assembleDebug` or open in Android Studio. APK: `app/build/outputs/apk/debug/app-debug.apk`. GitHub Actions builds and uploads the MonoMemo-debug artifact. Debug signing keys may vary across runners.

## Test checklist
Verify saving, widget updates, permission denial, lock-screen visibility, reboot, ambient dimming and exit, and native AOD on the target device. Version 0.1.0 is a prototype; device tests pending.
