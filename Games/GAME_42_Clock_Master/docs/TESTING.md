# Clock Master: test report

Version 1.0.0 (versionCode 1) · 2026-12-09. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Words and digital | `ClockTest` (unit) | **Pass** |
| Minute hand carries the hour | `ClockTest` | **Pass** |
| Every level has five solvable tasks in day order | `ClockTest` | **Pass** |
| Wrong answers are mistakes | `ClockTest` | **Pass** |
| O clock day with buttons | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| Five minute times read and set | `GameFlowTest` (emulator) | **Pass** |
| Drag the long hand to half past | `GameFlowTest` (emulator) | **Pass** (first failed and found a real issue: after a wrong try the hint replaced the asked time; the hint now shows under it) |
| Daily clock back and parental gate | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (5) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` |

## Not tested yet
A real phone, hearing the sounds (emulator ran without audio), frame rate on low-end phones, tablets, TalkBack, live ads.
