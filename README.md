# Dummy Play Store

Minimal Android placeholder package (`com.android.vending`) for testing and basic compatibility on de-Googled custom ROMs without GApps.

## What it does
- Registers the `com.android.vending` package with configurable `versionCode` (default `80000000`) and `versionName` (default `1.0.0-stub`).
- Targets Android 15 (`targetSdk 35`, `minSdk 23`) with zero external dependencies.
- Handles common `market://` intents cleanly by validating parameters and forwarding only to `https://play.google.com/store/...` in the default browser (avoiding `ActivityNotFoundException` crashes):
  - `market://details?id=<package>`
  - `market://search?q=<query>[&c=apps|books|movies|music]`
  - `market://developer?id=<name>`
  - `market://apps` and `market://apps/collection/<id>`
  - `market://webstoreredirect?uri=https://play.google.com/store/...`
- Stays launcher-less and excluded from Recents.

## Limitations
This is a placeholder stub only. It **cannot**:
- Impersonate Google's signing certificate.
- Pass Play Integrity, SafetyNet, or hardware attestation.
- Provide Google Play Services (`com.google.android.gms`), Play Billing, Play Licensing, or Google sign-in.
- Retroactively change the installer source recorded for already-installed apps.
- Install over an existing, differently-signed `com.android.vending` package.

For broader open-source compatibility on custom ROMs without GApps, consider **microG Companion** (formerly FakeStore).

## Build with GitHub Actions
1. Open the **Actions** tab and select **Build dummy package APK**.
2. Click **Run workflow** (optionally override `version_code`, `version_name`, or enable `publish_release` on `main`).
3. Download the `DummyPlayStore-APK` artifact from the finished run (or from **Releases** when published).

### Optional consistent release signing
By default, CI builds a debug-signed APK. To keep the same signing key across builds so updates install cleanly without uninstalling first, add these repository secrets:
- `KEYSTORE_BASE64` — base64-encoded JKS/PKCS12 keystore
- `KEYSTORE_PASSWORD`
- `KEY_ALIAS`
- `KEY_PASSWORD`

When all four secrets are present, CI automatically builds a signed release APK.

## Install & verify (on your own device)
```bash
adb install DummyPlayStore-debug.apk
# Verify package presence and version
adb shell dumpsys package com.android.vending | grep -E "versionCode|versionName|enabled"
# Test market:// intent handling
adb shell am start -a android.intent.action.VIEW -d "market://details?id=org.mozilla.firefox"
adb shell am start -a android.intent.action.VIEW -d "market://search?q=firefox"
# Uninstall
adb uninstall com.android.vending
```

You can also inspect package visibility, version code, `market://` resolution, and signing certificate with [PlayStoreDiagnosticSimulator](https://github.com/EvilLord99/PlayStoreDiagnosticSimulator).

## License
MIT — see [LICENSE](LICENSE).
