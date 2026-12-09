# Fishing Fun: test report

Version 1.0.0 (versionCode 1) · 2026-12-08. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Every level (and daily) can be finished perfectly | `PondTest` (unit) | **Pass** |
| There is always a wanted fish to catch | `PondTest` | **Pass** |
| Wrong fish and boots are mistakes | `PondTest` | **Pass** |
| Orders get harder | `PondTest` | **Pass** |
| Fish start spread out in their lanes | `PondTest` | **Pass** (added after the device run below) |
| Fish wrap around | `PondTest` | **Pass** |
| Catch the order → 3 stars | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| Boots and wrong fish are splashes | `GameFlowTest` (emulator) | **Pass** |
| Pattern level counts down | `GameFlowTest` (emulator) | **Pass** (first run failed: two fish overlapped and the tap hit the wrong one; spawns now spread out; fixed) |
| Daily catch, back, parental gate, exit dialog | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (7) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` |

## Not tested yet
A real phone, hearing the sounds and voice (emulator ran without audio), tablets, TalkBack, live ads.
