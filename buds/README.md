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

## Licence consequences

Because the Segue Android app (`app/`) links this module, the app is distributed under GPL-3.0 as a
whole. `core/`, `engine/`, `scripts/` and the paper stay under the MIT licence in the repository root.

realme and Buds Air are trademarks of their owners; neither RealBuds nor Segue is affiliated with them.
