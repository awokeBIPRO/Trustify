# Trustify

A self-contained Android **Panic & Decoy Mode** app — no second launcher required.

## Features

- **Convincing Decoy Phone Mode**: Hand over a clean, boring phone with harmless decoy photos (bundled + your own selected photos), mundane SMS conversations, everyday notes, recent calls, a working calculator, working clock/stopwatch, and realistic Android settings — while your real gallery, messages, and apps stay hidden.
- **Unified Dual-PIN Lockscreen**: One authentic Android lockscreen accepts both your **Real PIN** (unlocks Trustify / exits back to your real phone) and your **Decoy PIN** (boots directly into the clean decoy phone with zero visual tell).
- **Fake "Phone is Off" Dead Screen**: Pitch-black OLED-friendly dead screen that ignores random taps and back presses, waking only when you perform your secret tap/hold pattern (default: **Tap - Tap - Hold - Tap**).
- **1-Tap Quick Settings Tile & App Shortcuts**: Trigger Decoy Mode, Fake Off, or the Unified Lockscreen directly from Android Quick Settings or long-pressing the app icon.
- **Screen Pinning Support**: Keeps snooping friends inside Decoy Mode until you use your secret exit gesture + Real PIN.

## Secret Exit from Decoy Mode

1. Long-press the **top-left status bar clock** on the Decoy Home Screen, **OR**
2. Open **Settings → About phone** and tap **Build number** 5 times.
3. Enter your **Real PIN** on the Unified Lockscreen.

## Builds (GitHub Actions)

Every test and production APK is built and consistently signed using the persistent keystore stored in GitHub Actions Secrets (`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`) via `.github/workflows/android-build.yml`:
- Push to `main` or manually trigger **Android Build (APK)** from the **Actions** tab to download `trustify-debug-apk` and `trustify-release-apk`.
- Push a version tag (e.g. `v1.0.0`) to automatically create a GitHub Release with attached APKs.
