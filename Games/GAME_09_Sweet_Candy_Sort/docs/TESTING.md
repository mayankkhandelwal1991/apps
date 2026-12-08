# Sweet Candy Sort: test report

Version 1.0.0 (versionCode 1) · 2026-12-08. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Every level can be finished with 3 stars by a perfect player, in 8-150 s | `BeltTest` (unit) | **Pass** |
| Levels grow slowly (jars, candies, speed); distinct jar colours; rainbow from level 10; daily is stable | `BeltTest` | **Pass** |
| Only colours still needed are made | `BeltTest` | **Pass** |
| Missed candies come back and count as slips | `BeltTest` | **Pass** |
| Wrong jar bounces back; full jar is not a slip | `BeltTest` | **Pass** |
| A held candy stops; rainbow fits any jar | `BeltTest` | **Pass** |
| Star rules | `BeltTest` | **Pass** |
| Flows: perfect level, wrong jar, missed candies, daily + parental gate | `GameFlowTest` (4 tests) on emulator (Pixel 4, Android 10), 2026-12-08 | **Pass** (the belt never lets Compose go idle, so the tests hold the test clock and step it) |
| Store screenshots (5) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` |

## Fixed during development
- The test bot tried to put a candy into a jar a rainbow candy had already filled; such candies are now left to roll off (no slip).

## Not tested yet
A real phone and hearing the sounds (emulator ran without audio), drag on small screens, tablets / Android 13+, TalkBack, live AdMob IDs.
