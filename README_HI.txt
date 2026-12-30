CARROM X AIM — Android source project

This ZIP contains Android source code, not a precompiled APK.

Features:
- Movable floating overlay panel.
- Aim Line: manually position two handles to show a direction line.
- Coin → Pocket: manually position two handles to show a direction line.
- Bank Shot: manually set start/end handles; the guide displays a reflected path to the right-side wall.
- Close overlay button.

Limitations:
- The app does not read the Carrom Pool screen or automatically detect coins, striker, pockets, or board edges.
- It does not modify the game, automate shots, bypass anti-cheat, or guarantee wins.
- Guide lines are manually adjusted practice aids.
- Android's "Display over other apps" permission is required.

Build the APK with GitHub Actions:
1. Extract this ZIP.
2. Create a new GitHub repository.
3. Upload the CONTENTS of the extracted folder to the repository root (not the ZIP file).
4. Make sure .github/workflows/android-build.yml is uploaded too.
5. Open the repository's Actions tab and enable Actions if prompted.
6. Select "Build Android APK" and tap "Run workflow", or push a commit to main.
7. When the run finishes, open it and download the artifact "Carrom-X-Aim-debug-apk".
8. Extract that downloaded artifact ZIP. It contains app-debug.apk.
9. Install app-debug.apk. On first launch, allow "Display over other apps", return to the app, and tap Start.

If Android blocks installation, enable "Install unknown apps" for the browser or file manager used.
Only install APKs you built yourself and trust.
