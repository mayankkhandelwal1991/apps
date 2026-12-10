# Wiggle Out: test report

Version 1.0.0 (versionCode 1) · 2026-12-10. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Worms never overlap and are connected | `WormTest` (unit) | **Pass** |
| Levels are puzzles and grow | `WormTest` | **Pass** |
| Three bumps lose | `WormTest` | **Pass** |
| Every level can be cleared without a bump | `WormTest` | **Pass** |
| Levels are repeatable | `WormTest` | **Pass** |
| Winning saves stars and coins and opens the next | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| Losing lets you try again | `GameFlowTest` (emulator) | **Pass** |
| Map trophies daily and back | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (7) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` |

## Not tested yet
A real phone, hearing the sounds (emulator ran without audio), frame rate on low-end phones, tablets, TalkBack, live ads.
