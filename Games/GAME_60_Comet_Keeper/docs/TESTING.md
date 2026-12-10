# Comet Keeper: test report

Version 1.0.0 (versionCode 1) · 2026-12-10. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| A careful pilot wins every level | `SpaceTest` (unit) | **Pass** |
| Calibrate | `SpaceTest` | **Pass** |
| Parking loses the later levels | `SpaceTest` | **Pass** |
| Boosts stop time until chosen | `SpaceTest` | **Pass** |
| The ship stays inside | `SpaceTest` | **Pass** |
| Winning saves stars | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| Back leaves the patrol | `GameFlowTest` (emulator) | **Pass** |
| Parking on a hard patrol loses and retries | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (6) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` |

## Not tested yet
A real phone, hearing the sounds (emulator ran without audio), frame rate on low-end phones, tablets, TalkBack, live ads.
