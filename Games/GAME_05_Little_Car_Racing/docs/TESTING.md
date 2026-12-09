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
| Countdown, "GO!" clears once the race is on, race to the finish, next race unlocked | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** (caught "GO!" never hiding: the countdown effect was cancelled by its own phase change; fixed) |
| Lane buttons change lanes and stop at the road edge | `GameFlowTest` (emulator) | **Pass** |
| Garage: a locked car can't be picked, an unlocked one can and is remembered | `GameFlowTest` (emulator) | **Pass** |
| Daily race, back, parental gate, exit dialog | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (6) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` |

## Not tested yet
A real phone, hearing the sounds (emulator ran without audio), frame rate on low-end phones, tablets / Android 13+, TalkBack, live AdMob IDs.
