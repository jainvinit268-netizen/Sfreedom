# Buds Battery Manager

An experimental Android companion app for checking Android audio settings and investigating battery reporting from the realme Buds Wireless 5 Lite.

## Current prototype (0.1)
- Opens Android Accessibility settings so you can inspect whether your phone exposes left/right audio balance.
- Explains the difference between muting an audio channel and physically powering down a speaker.
- Does not yet read the neckband's battery level or control either speaker independently.

## Important hardware limitation
The two earpieces are part of one wired neckband system. An app can only control what Android and the neckband firmware expose. Setting audio balance to one side is not proof that the other driver is electrically powered off or that battery life improves. We must measure this on the actual device.

## Build
GitHub Actions builds a debug APK on pushes to `main` or when manually started from the Actions tab.
