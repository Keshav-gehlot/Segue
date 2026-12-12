# buds: realme Buds control protocol

This module is the Bluetooth control protocol code (`proto/`) of **RealBuds**, an open-source companion
app for realme Buds Air 8, by its author at <https://github.com/rafsanbasunia/realbuds-oss>.
It is copied from commit `2008d7b` and is licensed under the **GNU General Public License v3.0**
([LICENSE](LICENSE)). It is not Segue's own work.

Segue uses it in its Earbuds tab, to show battery and wear state and to set the earbud features that
affect handoff measurements (auto play/pause, game mode).

## Changes from the original

- `BudsClient.kt`: removed `BudsState.budWear()`, a drawing helper that referred to RealBuds' UI classes.
- `Commands.kt`: removed `Feature.glyph`, which referred to RealBuds' UI icons.
- Moved from `app/src/main/java/` to this Android library module (`src/main/kotlin/`); package names are unchanged.

Nothing else was changed. RealBuds' UI, adaptive-ANC code and app resources were not copied.

## Observed on our Buds Air 8 (RealBuds log, 12 Dec 2026)

From one log exported by the RealBuds app on the test earbuds. Device addresses in that log are not
recorded here.

- **LHDC (feature 24) and Spatial audio (feature 27) cannot be on together.** The earbuds accept either
  write (status 0) and then report the other one off, four times in a row. This is the firmware's rule;
  no app can keep both on.
- **Notification subtype 0x06 lists the devices the earbuds know**: per device a 6-byte address, three
  status bytes, a length and a NUL-terminated name. RealBuds does not decode it. In the log the middle
  byte changed from 00 to 02 and the last from 00 to 01 for the phone in use, which suggests
  "connected" and "playing". **Not confirmed**: it needs a log taken while playback moves between two
  devices (AUTOPILOT task 20).
- JSON diagnostics (subtype F4) include Bluetooth link-drop records per bud (`bt_acl`, `btad` with an
  HCI reason code; one drop had reason 8, connection timeout).
- The first SPP connection attempt can fail with a socket read error; a retry succeeded.

## Licence consequences

Because the Segue Android app (`app/`) links this module, the app is distributed under GPL-3.0 as a
whole. `core/`, `engine/`, `scripts/` and the paper stay under the MIT licence in the repository root.

realme and Buds Air are trademarks of their owners; neither RealBuds nor Segue is affiliated with them.
