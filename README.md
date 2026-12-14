# Budrise Duo

Native Android 16+ connection popups for earbuds and smartwatches. Planned first stable release: **v1.0.0**.

![Approved icon](design/approved-icon.svg)

## Status
Reconstructed Android source is on main, built from scratch with native Java, AndroidX and a Material 3 theme. This is not the original implementation. Build and physical-device verification remain mandatory. No final APK has been released.

## Features in source
- Approved adaptive/themed launcher icon; home, popup controls and categorized settings.
- Bluetooth ACL connect/disconnect monitoring, known-device matching and bonded-device mapping; foreground service and optional reboot restart.
- Connection overlay queue, duplicate-event suppression, dismiss gesture, real battery broadcasts or unknown status, previews and configurable timeout.
- Light/dark/AMOLED/system themes, wallpaper accent option and optional motion. Full Material 3 Expressive Compose migration is not included.
- Original artwork can be imported directly from the supplied old APK via Settings > Import original device artwork. SHA-256 is checked against both original PNGs. Final release requires bundling both PNGs in app/src/main/assets.

## Build and release
- Android SDK 36, Gradle 8.13, JDK 17, minSdk 36.
- Run gradle testDebugUnitTest lintDebug assembleDebug or see [GitHub Actions](https://github.com/beingshahariar/Budrise-Duo/actions).
- Debug CI artifacts are development builds only. If artwork is missing, import it from the original APK; final release must bundle it.
- Stable release requires verified original images, persistent signing secrets, and the [physical-device checklist](TESTING.md). The tag-triggered workflow produces a draft only; publish it after review.
- New application ID dev.budrise.duo is intentional for clean installation without the original signing key; it does not replace the old app in-place. Disable the old app's listener if running the new one.

[GitHub Releases](https://github.com/beingshahariar/Budrise-Duo/releases) — planned v1.0.0.
