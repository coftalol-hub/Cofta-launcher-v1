# Cofta Launcher

Cofta Launcher is an unofficial Android companion launcher for Minecraft Bedrock. It targets Android 11 and newer and is built with Kotlin and Jetpack Compose.

## What works in this build

- Detects the installed Minecraft for Android package and displays its version.
- Opens the installed game through Android's supported app-launch intent.
- Saves server address favorites and launcher preferences locally for offline use.
- Provides theme/accent customization and a crosshair/HUD preview with saved size and position preferences.
- Builds a debug APK in GitHub Actions on pushes to `main`, pull requests, or a manual workflow run.

The APK is published as the `cofta-launcher-debug-apk` workflow artifact.

## Not implemented

This app does **not** install or downgrade Minecraft, install add-ons, join servers directly, authenticate with Microsoft/Xbox, or draw an overlay on top of Minecraft. The HUD controls are local preferences and a launcher-side preview only; Minecraft does not expose its live frame rate, input events, coordinates, or combat state to this app.

Microsoft sign-in requires a registered public-client application and a compliant OAuth authorization-code flow with PKCE, followed by Xbox Live and Minecraft service-token exchange. Those integrations are not configured here. The app never asks for or stores a Microsoft password and does not claim a signed-in state.

Server favorites are address notes. Open Minecraft and use its supported server interface to connect.

## Build

Requirements: JDK 17 and Android SDK platform 35.

```sh
./gradlew assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.
