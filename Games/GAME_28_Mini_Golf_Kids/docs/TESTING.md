# Mini Golf Kids: test report

Version 1.0.0 (versionCode 1) · 2026-12-09. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Every hole can be sunk near par | `GolfTest` (unit) | **Pass** |
| The same putt gives the same roll | `GolfTest` | **Pass** |
| The ball stays on the course and out of walls | `GolfTest` | **Pass** |
| Sand slows the ball; bumpers boost it | `GolfTest` | **Pass** |
| Gentle taps do nothing; stars follow par | `GolfTest` | **Pass** |
| Straight hole in a putt or two | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| Pulling back moves the ball and counts a putt | `GameFlowTest` (emulator) | **Pass** |
| Bumpers, sand and a mirrored later hole | `GameFlowTest` (emulator) | **Pass** |
| Daily hole, back, parental gate, exit dialog | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (6) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` (a "sunk" shot was dropped: it only ever caught the result card) |

## Not tested yet
A real phone, hearing the sounds (emulator ran without audio), frame rate on low-end phones, tablets, TalkBack, live ads.
