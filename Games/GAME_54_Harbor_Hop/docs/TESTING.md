# Harbor Hop: test report

Version 1.0.0 (versionCode 1) · 2026-12-10. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Careless sending loses later levels | `HarborTest` (unit) | **Pass** |
| Seats match animals | `HarborTest` | **Pass** |
| Every level can be won with three stars | `HarborTest` | **Pass** |
| Levels grow | `HarborTest` | **Pass** |
| A sensible player wins most levels | `HarborTest` | **Pass** |
| Winning saves stars and coins and opens the next | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| Losing lets you try again | `GameFlowTest` (emulator) | **Pass** |
| Map trophies daily and back | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (7) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` |

## Not tested yet
A real phone, hearing the sounds (emulator ran without audio), frame rate on low-end phones, tablets, TalkBack, live ads.
