# PairAura design · v1.0.6

![Current Bluetooth-link icon](design/approved-icon.svg)

- Launcher: selected concept #3; navy #0B233F and pale cyan #C8F5FF. Rounded linked shapes frame a Bluetooth symbol. Adaptive foreground and monochrome resources: `pair_link_foreground.xml` and `pair_link_mono.xml`.
- Home / Popups / Settings: Compose Material 3 with dynamic color, light/dark/AMOLED, rounded cards, device management and preview. Stable Material 3 styling, not a claim of full experimental Expressive API migration.
- Popup: selected-device-only overlay, preserved image aspect ratio, connected accent and reddish disconnect tint. Heights 30/35/50/60/75%; top/bottom position. Four-second default, whole-sheet drag, pause on touch. Entry 550 ms, exit 450 ms; navigation 350 ms when motion enabled.
- Watch: Connected or Disconnected, footer Bluetooth on/off, no battery. Earbuds: actual supported battery reading on connection; Bluetooth off footer when disconnected. Labels describe device connection, not a control of phone Bluetooth.
- Artwork: approved 1254 × 1254 sources, decoded PNG without resampling; earbuds popup removes transparent margins only. Custom photos retain framing.
- Respect system permissions, system bar policy, motion preferences and real device limitations.

Prior icon and artwork revisions remain available in Git history and old releases.
