# Little Car Racing: test report

Version 1.0.0 (versionCode 1) · 2026-12-08. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Tracks are the same every time; daily changes by date | `TrackTest` (unit) | **Pass** |
| Obstacle rows ≥ 4 apart and always leave a free lane | `TrackTest` | **Pass** |
| No two things on the same spot | `TrackTest` | **Pass** |
| 3 stars reachable on all 30 races (best-path solver), ≥ 15 coins each | `TrackTest` | **Pass** |
| Later races faster, longer, busier; puddles from race 4 | `TrackTest` | **Pass** |
| A race with no steering still finishes (< 90 s on race 30) | `TrackTest` | **Pass** |
| Steering, coins, cone slow-down, boost | `TrackTest` | **Pass** |
| On-phone flows: countdown + finish + unlock, lane buttons, garage lock, daily + parental gate | `GameFlowTest` (4 tests, compiled) | **Not run yet** (phone not reachable over USB) |
| Store screenshots | `ScreenshotTest` | **Not run yet** |

## Not tested yet
Everything on a phone (see above), frame rate on low-end phones, tablets / Android 13+, TalkBack, live AdMob IDs.
