# Approved redesign

- Launcher: Midnight Blue #19283E, Ice Blue #B4D0FF, Mint #83E6C1, earbuds + watch. Adaptive and monochrome resources are required.
- Home: Material 3 Expressive style, listener status, paired earbuds/watch cards, actual battery status, add-device action and navigation to popup controls and settings.
- Popups: original earbuds.png and watch.png unmodified, centered with preserved aspect ratio, clear connected/disconnected state, actual available battery data, auto-dismiss and swipe only when implemented. No fake values.
- Settings: Appearance (system/light/dark/AMOLED, dynamic colors, motion), Popups (duration, preview, disconnect), System integration (permission and listener status), About (version, repository, releases). Respect accessibility and edge-to-edge insets.
- Preserve original connection/disconnection logic, boot handling and device classification. Use the existing UI framework where appropriate; a Compose migration is optional and must not break system overlay behavior.
