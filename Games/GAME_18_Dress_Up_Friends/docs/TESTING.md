# Dress Up Friends: test report

Version 1.0.0 (versionCode 1) · 2026-12-08. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| The wardrobe has something for every theme in every category a challenge asks for | `DressTest` (unit) | **Pass** |
| Challenges grow and cycle through themes | `DressTest` | **Pass** |
| Dressing right finishes a challenge | `DressTest` | **Pass** |
| Tapping an item wears it, tapping again takes it off | `DressTest` | **Pass** |
| Outfits save and load | `DressTest` | **Pass** |
| Stars | `DressTest` | **Pass** |
| Dressing right for the day → 3 stars | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| "Ready" too soon, then a hint, cost stars | `GameFlowTest` (emulator) | **Pass** |
| Tapping again takes an item off; "Take off all" empties everything | `GameFlowTest` (emulator) | **Pass** |
| Daily outfit, back, parental gate, exit dialog | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (7) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` (after the first run the umbrella, balloon and wand were drawn smaller and the balloon preview re-centred; these shots are from the rerun) |

## Not tested yet
A real phone, hearing the sounds and voice (emulator ran without audio), tablets, TalkBack, live ads.
