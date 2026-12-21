# Cofta Launcher — Android starter project

This is the starter Android Studio project for Cofta Launcher. It includes a green-themed launcher-style UI, feature toggles, and a GitHub Actions workflow that builds a debug APK.

## Build on GitHub (phone-friendly)
1. Upload the **contents** of this folder to the root of your GitHub repository (keep the `.github` folder).
2. Commit the files to the `main` branch.
3. Open the repository on GitHub and tap **Actions**.
4. Open **Build Cofta Launcher APK**. If needed, tap **Run workflow**.
5. When the run finishes, open it and download the **Cofta-Launcher-APK** artifact.

## Important prototype limits
- This is an Android app starter/prototype, not a working Minecraft launcher yet.
- It does not include Microsoft/Xbox authentication, Minecraft game files, server joining, or in-game HUD injection.
- The crosshair, attack-indicator and CPS switches currently demonstrate the settings UI only. Connecting them to Minecraft requires a supported game/mod integration.
- The downloaded debug APK is for testing. A release APK needs signing before public distribution.
