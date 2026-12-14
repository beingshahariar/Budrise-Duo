# Build and release guide

## Requirements

- JDK 17, Gradle 8.13 (installed separately; this repository currently has no Gradle wrapper).
- Android SDK platform 36 and build-tools 36.0.0; accepted SDK licenses.
- Python 3 and Pillow (CI installs 11.3.0 if absent).

From the repository root, using Bash:

```sh
python3 -m pip install Pillow==11.3.0
sha256sum -c artwork/SHA256SUMS
python3 artwork/prepare.py
gradle --no-daemon testDebugUnitTest lintDebug assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`.

## Release flow

`pairaura` is the release branch; `main` is the default source/documentation branch. CI validates either branch and publishes from `pairaura` only. The workflow derives the version from `app/build.gradle` and will not overwrite an existing release. Update versionName/versionCode and CHANGELOG before a new release; sync main after verifying the release. Do not move published tags.

The optional persistent signing configuration uses repository secrets named PAIRAURA_KEYSTORE_BASE64, PAIRAURA_STORE_PASSWORD, PAIRAURA_KEY_ALIAS and PAIRAURA_KEY_PASSWORD. Never commit a keystore or password. If no persistent key is configured, CI publishes a debug-signed phone-test APK. Signing continuity is not guaranteed for ephemeral debug keys.

Check signature and SHA-256; then complete the real-device checks in TESTING.md. Existing releases stay available at [Releases](https://github.com/beingshahariar/Budrise-Duo/releases).
