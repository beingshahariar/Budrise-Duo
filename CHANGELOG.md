# Changelog

## 1.0.9 — reconnect and repeated battery report recovery
- Accept the Android-protected HFP event without an unnecessary sender-permission filter; support documented string-array and AOSP integer-array arguments.
- Observe HFP profile connections in addition to ACL, preserve closely ordered early battery callbacks and invalidate old reports on disconnect. Only reports from the current guided check can be automatically recorded.
- Distinguish waiting for connection from waiting for battery; offer a retry and an optional manual Android-displayed reading marked manual, never falsely marked live or automatically measured.
- Physical device testing remains necessary; no new side-specific protocol has been demonstrated.

## 1.0.8 — HFP battery and guided solo checks
- Listen to the public Apple-compatible HFP battery event (`+IPHONEACCEV`) observed on ICE PRIME; decode its 10% steps, including repeated reports. The event provides one device-wide value, not an independent side or case reading.
- Show the source of the last device battery report; keep the Android system broadcast and standard GATT fallback.
- Guide separate Left/Right solo checks with a two-minute window, a new observed connection, fresh battery report and explicit user confirmation. Never reuse a previous connection's reading.
- No private bug report contents, addresses or unrelated device data are stored in the repository. Phone-test verification still required.

## 1.0.7 — battery diagnostics phone-test preview
- Independent battery readings only when explicitly identified by a readable Battery Level user-description; unlabelled services are never assigned by order.
- Read multiple standard battery services without cancelling on a device-wide battery broadcast.
- Optional user-confirmed solo checks, timestamped and clearly labelled; they are not simultaneous readings.
- Battery diagnostic summary, separate side values and device-wide fallback. ICE PRIME protocol remains unverified.

## [1.0.6](https://github.com/beingshahariar/Budrise-Duo/releases/tag/v1.0.6)
- Selected #3 Bluetooth-link adaptive vector launcher and matching monochrome glyph.
- Native 905 × 1028 earbuds popup crop; original 1254 × 1254 source retained. Watch and custom-photo framing unchanged.

## [1.0.5](https://github.com/beingshahariar/Budrise-Duo/releases/tag/v1.0.5)
- Larger popup image area, four-second default replacing the old three-second option.
- Connected/Disconnected status and Bluetooth on/off footer for watches; earbuds battery on connect and Bluetooth off on disconnect.
- Preserve queued disconnect events around adapter power-off.

## [1.0.4](https://github.com/beingshahariar/Budrise-Duo/releases/tag/v1.0.4)
- Selected high-resolution earbuds/watch artwork and premium orbit launcher (subsequently replaced in 1.0.6).
- Regular GitHub release and direct APK link.

## [1.0.3](https://github.com/beingshahariar/Budrise-Duo/releases/tag/v1.0.3)
- Bottom-edge insets, 30% height option, red disconnect tint, whole-sheet swipe and watch Dismiss footer.

## [1.0.2](https://github.com/beingshahariar/Budrise-Duo/releases/tag/v1.0.2)
- Earbuds-only supported battery readings, standard BLE fallback, device artwork and settings improvements.

## [1.0.1](https://github.com/beingshahariar/Budrise-Duo/releases/tag/v1.0.1)
- Compose dashboard, three tabs, custom pictures, animated half-height popup.

## [1.0.0](https://github.com/beingshahariar/Budrise-Duo/releases/tag/v1.0.0)
- Initial selected-device popup phone-test build.

All entries describe published builds; physical device acceptance remains distinct from CI verification.
