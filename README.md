# PairAura
Version 1.0.3 — phone-testing candidate.

Home / Popups / Settings, original approved launcher icon, selected-device-only overlays and 50% default bottom sheet. DayPick motion: 550 ms entry, 450 ms exit, 350 ms navigation; drag anywhere on the sheet, release to dismiss or settle back. Auto-dismiss pauses during touch. Earbuds only display real battery readings (system broadcast or bounded standard BLE Battery Service read when supported); watch shows connection status without battery. Unknown stays unknown. Device-specific Change/Reset picture from Home. Settings grouped into Appearance, Connection popups, Preview, System integration and About.

Default PNGs are made from 480px copies of the supplied original photos, with transparent cutouts and mild edge refinement to 640px. No high-resolution detail is invented. Full-resolution user cutouts can also be imported using Change device picture. Android 16+; Compose Material 3 stable styling. Physical testing and persistent signing remain pending. Debug-signed updates may need reinstall. CI publishes a prerelease only after lint, unit tests and APK signature checks pass.

[Releases](https://github.com/beingshahariar/Budrise-Duo/releases)

### v1.0.3
Watch: Dismiss for connected/disconnected/off. Earbuds: real reported battery when connected, Dismiss when disconnected. Red disconnect/off tint, whole-sheet swipe, bottom navigation inset treatment, 30% height option. Android/OEM system bar policy may still control the navigation strip. Real-device confirmation required.
