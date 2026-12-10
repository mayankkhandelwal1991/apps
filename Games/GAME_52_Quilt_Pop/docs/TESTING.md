# Quilt Pop: test report

Version 1.0.0 (versionCode 1) · 2026-12-10. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Finishing a row pops it and its buttons | `QuiltTest` (unit) | **Pass** |
| Pieces cannot overlap or leave the quilt | `QuiltTest` | **Pass** |
| A careful player wins almost every level first try | `QuiltTest` | **Pass** |
| Goals grow | `QuiltTest` | **Pass** |
| Winning saves stars and coins and opens the next | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| Map trophies daily and back | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (7) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` |

## Not tested yet
A real phone, hearing the sounds (emulator ran without audio), frame rate on low-end phones, tablets, TalkBack, live ads.
