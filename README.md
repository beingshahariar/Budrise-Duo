<div align="center">
<img src="design/approved-icon.svg" width="112" alt="PairAura Bluetooth-link icon">

# PairAura

**Your devices. Connected, at a glance.**

Native Android connection popups for your selected earbuds and smartwatch.

[![Latest release](https://img.shields.io/github/v/release/beingshahariar/Budrise-Duo?label=Release)](https://github.com/beingshahariar/Budrise-Duo/releases/latest)
[![Android 16+](https://img.shields.io/badge/Android-16%2B-3DDC84)](https://github.com/beingshahariar/Budrise-Duo/releases/latest)
[![Android CI](https://github.com/beingshahariar/Budrise-Duo/actions/workflows/android-ci.yml/badge.svg?branch=pairaura)](https://github.com/beingshahariar/Budrise-Duo/actions/workflows/android-ci.yml)

**[Download latest APK](https://github.com/beingshahariar/Budrise-Duo/releases/latest)** · [v1.0.6 direct APK](https://github.com/beingshahariar/Budrise-Duo/releases/download/v1.0.6/PairAura-v1.0.6.apk) · [v1.0.9 battery preview](https://github.com/beingshahariar/Budrise-Duo/releases/tag/v1.0.9) · [All releases](https://github.com/beingshahariar/Budrise-Duo/releases)
</div>

## Features

- Connection cards for explicitly selected Bluetooth devices, with a four-second default timeout, adjustable height, whole-sheet swipe and animated dismissal.
- Real reported earbuds battery percentage when supported; no invented readings. Smartwatch shows connection state only.
- Connected and disconnected color accents; Bluetooth on/off footer for watches and Bluetooth off on earbuds disconnect.
- Material 3 Compose dashboard (Home, Popups, Settings), dynamic colors, light/dark/AMOLED modes and adaptive/themed launcher icon.
- High-resolution transparent artwork for ICE PRIME and IMIKI HOLO 2, plus custom device pictures. Earbuds popup uses a native-pixel crop for larger display.

## Install & setup

1. Open the [latest release](https://github.com/beingshahariar/Budrise-Duo/releases/latest), download the APK and install on Android 16 (API 36) or later.
2. Pair your devices in Android Bluetooth settings.
3. Open PairAura; grant Nearby devices and Display over other apps permissions. Enable notifications if needed.
4. Add and classify only the devices you want, enable the listener, then use Popups to preview and customize.

These are phone-test builds, not Play Store distributions. Current v1.0.6 is debug-signed; updates may require reinstall if signing identities differ. Uninstalling removes local settings. Use the checksum asset for integrity verification.

## v1.0.9 battery diagnostics (phone-test preview)

Side-specific values require explicit hardware identification; GATT values are read during connection, not continuously streamed. ICE PRIME's observed HFP `+IPHONEACCEV` reports one device battery in 10% steps. The app listens for that public Android event and retains the Android system broadcast and GATT fallback. Open a selected earbuds device card, choose Check Left alone or Check Right alone, put both buds away, then remove just the chosen bud. Confirm after the app receives a fresh report on the new ACL or HFP connection (within two minutes). If Android does not issue a new report, you may separately enter the battery shown by Android with only the chosen earbud connected; this is clearly labelled manual and may reflect Android's cache. Solo checks are last-known values, not simultaneous readings. Unknown values remain unknown; the device-wide battery is separate. Charging case data is out of scope. The [releases page](https://github.com/beingshahariar/Budrise-Duo/releases) lists preview builds; the prior release remains available.

## v1.0.6 highlights

Selected concept #3 navy/cyan Bluetooth-link vector icon, matching monochrome themed icon, and larger earbuds popup artwork without resampling. Watch framing and v1.0.5 behavior retained.

[Changelog](CHANGELOG.md) · [Design](DESIGN.md) · [Testing](TESTING.md) · [Build guide](BUILDING.md) · [Report a bug](https://github.com/beingshahariar/Budrise-Duo/issues/new/choose)

## Build & verification

Java 17, Gradle 8.13, Android SDK 36, AGP 8.13.2, Kotlin 2.2.10 and Compose Material 3. See [BUILDING.md](BUILDING.md) for reproducible commands and release policy.

The [v1.0.6 build](https://github.com/beingshahariar/Budrise-Duo/actions/runs/49353206679) passed CI checks, APK signature and packaged artwork verification. Physical-device behavior is not established by CI alone. See [acceptance checks](PAIRAURA-ACCEPTANCE.md).

The historical repository URL remains Budrise-Duo; the current app is PairAura (`dev.pairaura.app`). Product names identify supported example artwork and do not imply affiliation.
