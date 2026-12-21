# Testing · v1.0.7 preview

## New battery acceptance (pending physical testing)

- [ ] Reconnect ICE PRIME with listener active; inspect selected device diagnostic and device-wide battery.
- [ ] Test independently labelled BLE readings, unlabelled and duplicate descriptors, and no GATT fallback.
- [ ] With only Left connected, confirm solo check; disconnect, repeat for Right. Reconnect both; last solo checks must remain labelled and must not be presented as live.
- [ ] Check unknown, update, disconnect, removal, and compact popup; validate watch and custom artwork unchanged.
- [ ] Confirm reported readings against actual known device reports. ICE PRIME-specific simultaneous data has not been established.

## Previous v1.0.6 verification

## Verified by GitHub Actions

- [x] Compile, debug unit tests and Android lint.
- [x] APK assembly, signature and ZIP integrity.
- [x] Approved source artwork SHA-256 and packaged original PNGs plus native earbuds popup crop.
- [x] Published release with APK and SHA-256 asset.

Evidence: [v1.0.6 build](https://github.com/beingshahariar/Budrise-Duo/actions/runs/49353206679) · [release v1.0.6](https://github.com/beingshahariar/Budrise-Duo/releases/tag/v1.0.6). 

## Physical Android 16+ checklist (not independently verified)

- [ ] Clean install and update with matching signing identity; permission denial/recovery.
- [ ] Only explicitly selected Bluetooth devices trigger automatic popups.
- [ ] ICE PRIME: actual battery when reported; unknown when unavailable; larger image with no clipping.
- [ ] IMIKI HOLO 2: correct connected/disconnected status, no battery, proper footer and unchanged artwork.
- [ ] Bluetooth adapter off/on, rapid reconnect, queued events, reboot and background listener.
- [ ] Whole-sheet swipe, 4-second timeout, manual mode, all popup heights, top/bottom positioning.
- [ ] Dynamic/light/dark/AMOLED, large fonts, rotation, reduced motion and system navigation insets.
- [ ] Full-color and themed adaptive launcher under different masks.
- [ ] [Download latest APK](https://github.com/beingshahariar/Budrise-Duo/releases/latest) and install on a supported device.

Record Android version, device model, PairAura version, expected/actual behavior and reproducible steps. Do not include Bluetooth MAC addresses or other personal identifiers in public reports.
