# Bubble Brigade: test report

Version 1.0.0 (versionCode 1) · 2026-12-10. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Calibrate | `YardTest` (unit) | **Pass** |
| Every level can be won with three stars | `YardTest` | **Pass** |
| Paths join up and leave room | `YardTest` | **Pass** |
| Doing nothing loses and one machine is not enough later | `YardTest` | **Pass** |
| Building selling and upgrading | `YardTest` | **Pass** |
| Winning saves stars | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| Upgrade sell and back | `GameFlowTest` (emulator) | **Pass** |
| Losing lets you try again | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (6) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` |

## Not tested yet
A real phone, hearing the sounds (emulator ran without audio), frame rate on low-end phones, tablets, TalkBack, live ads.
