# Tower Stack: test report

Version 1.0.0 (versionCode 1) · 2026-12-08. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Perfect drops build the whole tower | `TowerTest` (unit) | **Pass** |
| Off-centre drops are trimmed and the cut falls outside | `TowerTest` | **Pass** |
| Missing the tower costs a star but nothing else | `TowerTest` | **Pass** |
| The swing stays on screen and starts from alternate sides | `TowerTest` | **Pass** (found a swing that left the screen on wide blocks and a block that started already lined up; fixed) |
| Later towers are harder | `TowerTest` | **Pass** |
| Perfect drops build the tower → 3 stars | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| Dropping straight away is trimmed, not perfect | `GameFlowTest` (emulator) | **Pass** |
| Off-centre drops still stack | `GameFlowTest` (emulator) | **Pass** |
| Daily tower, back, parental gate, exit dialog | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (7) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` |

## Not tested yet
A real phone, hearing the sounds (emulator ran without audio), tablets, TalkBack, live ads.
