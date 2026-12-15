# Sfreedom Buds Manager

A dark, minimal Android companion prototype for realme Buds Wireless 5 Lite.

## Version 0.2.0
- Redesigned interface with an original in-app headphone mark.
- Checks the Android paired-device list for a realme neckband (requires Bluetooth Connect permission on Android 12+).
- Reports paired-device detection honestly; this basic check does not prove the neckband is currently connected.
- Shows battery as unavailable unless Android exposes a reading. No battery percentage is fabricated.
- Includes a shortcut to Android Accessibility settings.

## Hardware/API limits
The app cannot independently power down either wired earpiece using standard Android APIs. Left/right audio balance only changes audio levels and does not prove electrical shutdown or battery savings. Battery reporting depends on what the neckband firmware and Android expose.

## Build
GitHub Actions builds a debug APK and publishes a prerelease on pushes to main or manual workflow runs.