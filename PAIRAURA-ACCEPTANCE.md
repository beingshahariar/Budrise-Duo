# PairAura acceptance

Use [TESTING.md](TESTING.md) for the current release checklist.

- Empty allowlist and unselected devices: no automatic popup; remove a selected device during a queued/visible event to verify dismissal.
- ICE PRIME and IMIKI HOLO 2: test real connection, disconnection, adapter power-off, reconnection and previews separately.
- Verify real battery availability without fabricated values. Watch must have no battery label.
- Verify image framing, selected Bluetooth-link icon, whole-sheet gestures, timing and accessibility on target hardware.
- Validate CI, APK integrity and signing before publishing; do not treat a successful build as physical-device acceptance.
