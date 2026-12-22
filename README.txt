Build without Android Studio (GitHub Actions)

1. Sign in to GitHub and create a new EMPTY repository.
2. Upload all files and folders from this ZIP to the repository (keep .github/workflows/build.yml).
3. Open the repository's Actions tab.
4. Select "Build dummy package APK" and click "Run workflow".
5. When the run finishes, open it and download the "DummyPlayStore-APK" artifact.
6. Extract the downloaded artifact ZIP; it contains app-debug.apk.
7. Install on your own device:
   adb install app-debug.apk

Verify:
   adb shell pm path com.android.vending

Uninstall:
   adb uninstall com.android.vending

This is a non-functional placeholder only. It may satisfy simple package-presence
checks. It cannot impersonate Google's signing certificate, Play Store services,
installer source, licensing, or Play Integrity. Do not rely on it for security
or payment-related apps.
