<div align="center">
<img src="design/approved-icon.svg" width="112" alt="PairAura Bluetooth-link icon">

# PairAura

**Your devices. Connected, at a glance.**

Native Android connection popups for your selected earbuds and smartwatch.

[![Latest release](https://img.shields.io/github/v/release/beingshahariar/Budrise-Duo?label=Release)](https://github.com/beingshahariar/Budrise-Duo/releases/latest)
[![Android 16+](https://img.shields.io/badge/Android-16%2B-3DDC84)](https://github.com/beingshahariar/Budrise-Duo/releases/latest)
[![Android CI](https://github.com/beingshahariar/Budrise-Duo/actions/workflows/android-ci.yml/badge.svg?branch=pairaura)](https://github.com/beingshahariar/Budrise-Duo/actions/workflows/android-ci.yml)

**[Download latest APK](https://github.com/beingshahariar/Budrise-Duo/releases/latest)** · [v1.0.6 direct APK](https://github.com/beingshahariar/Budrise-Duo/releases/download/v1.0.6/PairAura-v1.0.6.apk) · [All releases](https://github.com/beingshahariar/Budrise-Duo/releases)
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

## v1.0.7 battery diagnostics (phone-test preview)

Side-specific values require explicit hardware identification; GATT values are read during connection, not continuously streamed. If unavailable, open a selected earbuds device card and record a recent reading only after isolating the chosen bud. Solo checks are last-known values, not simultaneous readings. Unknown values remain unknown; the device-wide battery is separate. Charging case data is out of scope. The [releases page](https://github.com/beingshahariar/Budrise-Duo/releases) lists preview builds; the prior release remains available.

## v1.0.6 highlights

Selected concept #3 navy/cyan Bluetooth-link vector icon, matching monochrome themed icon, and larger earbuds popup artwork without resampling. Watch framing and v1.0.5 behavior retained.

[Changelog](CHANGELOG.md) · [Design](DESIGN.md) · [Testing](TESTING.md) · [Build guide](BUILDING.md) · [Report a bug](https://github.com/beingshahariar/Budrise-Duo/issues/new/choose)

## Build & verification

Java 17, Gradle 8.13, Android SDK 36, AGP 8.13.2, Kotlin 2.2.10 and Compose Material 3. See [BUILDING.md](BUILDING.md) for reproducible commands and release policy.

The [v1.0.6 build](https://github.com/beingshahariar/Budrise-Duo/actions/runs/49353206679) passed CI checks, APK signature and packaged artwork verification. Physical-device behavior is not established by CI alone. See [acceptance checks](PAIRAURA-ACCEPTANCE.md).

The historical repository URL remains Budrise-Duo; the current app is PairAura (`dev.pairaura.app`). Product names identify supported example artwork and do not imply affiliation.
