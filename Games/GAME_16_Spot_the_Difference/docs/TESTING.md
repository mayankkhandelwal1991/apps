# Spot the Difference: test report

Version 1.0.0 (versionCode 1) · 2026-12-08. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Every level (and the daily puzzle) has exactly the right number of real differences, each really changes its spot, nothing else differs | `SpotTest` (unit) | **Pass** |
| Differences never sit on top of each other | `SpotTest` | **Pass** |
| More differences and busier pictures later | `SpotTest` | **Pass** |
| A tap finds each difference once, in either picture | `SpotTest` | **Pass** |
| Hints and stars | `SpotTest` | **Pass** |
| Find every difference on either picture → 3 stars, next level | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| Tapping the same difference twice or empty spots counts nothing | `GameFlowTest` (emulator) | **Pass** |
| Hints cost stars | `GameFlowTest` (emulator) | **Pass** |
| Daily puzzle, parental gate, exit dialog | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (6) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` (first run failed: the level list scrolls to the newest level, so the test tapped an off-screen level 1; fixed in the test) |

## Not tested yet
A real phone, hearing the sounds and spoken count (emulator ran without audio), tablets, TalkBack, live ads.
