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
| On-phone flows: perfect level, wrong jar, missed candies, daily + parental gate | `GameFlowTest` (4 tests, compiled) | **Not run yet** (phone not reachable over USB) |
| Store screenshots | `ScreenshotTest` | **Not run yet** |

## Fixed during development
- The test bot tried to put a candy into a jar a rainbow candy had already filled; such candies are now left to roll off (no slip).

## Not tested yet
Everything on a phone (see above), drag on small screens, tablets / Android 13+, TalkBack, live AdMob IDs.
