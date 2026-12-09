# Balance Scale: test report

Version 1.0.0 (versionCode 1) · 2026-12-09. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Heavier rounds and mistakes | `ScaleTest` (unit) | **Pass** |
| Too much then take off balances | `ScaleTest` | **Pass** |
| Every level is solvable perfectly | `ScaleTest` | **Pass** |
| Balance five loads | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| Mystery box on late levels | `GameFlowTest` (emulator) | **Pass** |
| Overshoot then take a block off | `GameFlowTest` (emulator) | **Pass** |
| Daily balance back and parental gate | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (7) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` |

## Not tested yet
A real phone, hearing the sounds (emulator ran without audio), frame rate on low-end phones, tablets, TalkBack, live ads.
