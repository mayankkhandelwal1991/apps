# Happy Pet World: test report

Version 1.0.0 (versionCode 1) · 2026-12-08. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Needs drop per hour and never below the floor (30 days away) | `PetTest` (unit) | **Pass** |
| Reopening within 15 minutes loses nothing; half an hour loses 4 food | `PetTest` | **Pass** |
| Clock going backwards changes nothing | `PetTest` | **Pass** |
| Food / bath / play / sleep effects; no coins for a full pet | `PetTest` | **Pass** |
| Wish shows the lowest need | `PetTest` | **Pass** |
| Shop needs coins and level; no double buy; cannot wear unowned items | `PetTest` | **Pass** |
| Daily gift once a day; save / load round trip | `PetTest` | **Pass** |
| On the phone (OPPO CPH1859, Android 9): adopt a kitten named Luna, kept after restart | `GameFlowTest` | **Pass** |
| On the phone: feeding fills hunger and gives a coin | `GameFlowTest` | **Pass** |
| On the phone: scrubbing with a finger makes bubbles and washes the pet | `GameFlowTest` | **Pass** |
| On the phone: play catch, then sleep restores energy | `GameFlowTest` | **Pass** |
| On the phone: shop buys and wears a hat; locked crown cannot be bought | `GameFlowTest` | **Pass** |
| Daily gift once a day, Back, parental gate | `GameFlowTest` on emulator (Pixel 4, Android 10), 2026-12-08 | **Pass** (all 6 flow tests re-run on the emulator: pass) |
| Store screenshots (7) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` |

## Fixed during development
- Handlers kept an old copy of the pet (patting after a purchase would have undone it) → they read the latest pet.
- Each reopen lost a point to rounding → short visits are ignored and losses are rounded.

## Not tested yet
Hearing sounds and music on a real phone (emulator ran without audio), tablets / Android 13+, TalkBack, live AdMob IDs.
