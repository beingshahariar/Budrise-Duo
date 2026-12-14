# PairAura
**Make connections yours.** Native Android 16+ • v1.0.0 phone-test candidate.

![Approved earbuds and smartwatch icon](design/approved-icon.svg)

This branch is a fresh implementation using native Java/Material 3 UI. Full Compose/Material 3 Expressive migration and physical-device verification are not yet complete.

PairAura starts with an empty device allowlist. Explicitly add a paired device in Devices; unselected devices do not trigger popups. The original concept uses a 380 ms entry and 250 ms exit, with reduced motion and queue filtering.

The two supplied device images are resized to 192 px for the test build, stored as verified WebP files and converted to PNG by CI. The full-size source files can be substituted in a later build.

Application ID: dev.pairaura.app. The workflow only publishes the first v1.0.0 as a clearly labeled prerelease after compilation, unit tests, lint, APK signature checks and bundled-art checks pass. If no release keystore is configured, this is debug-signed; future updates may require uninstalling it. Real phone testing is pending.

[Releases](https://github.com/beingshahariar/Budrise-Duo/releases)
