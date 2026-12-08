# ABC Tracing: test report

Version 1.0.0 (versionCode 1) · 2026-12-08. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| All 62 glyphs fit the box and can be traced perfectly stroke by stroke | `TraceTest` (unit) | **Pass** |
| Must start at the start dot; jumping ahead / wandering does not count | `TraceTest` | **Pass** |
| Slips lower the stars; lifting halfway can resume or restart | `TraceTest` | **Pass** |
| Letter of the day is valid | `TraceTest` | **Pass** |
| Trace A perfectly (3 stars), next is B | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| Strokes in order: wrong stroke first does nothing, half a stroke then restart | `GameFlowTest` (emulator) | **Pass** |
| Wandering off costs a star (lowercase a); number 8 perfect | `GameFlowTest` (emulator) | **Pass** |
| Letter of the day, crayon choice saved, speak button, parental gate, exit dialog | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (6) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` |

Bugs found by the emulator run and fixed: a crash when the finished picture started at size 0 (radial gradient
radius 0); starting a half-done line again from the green dot did nothing.

## Not tested yet
A real phone (the OPPO was not reachable over USB), hearing the spoken words (emulator had no audio), tablets, TalkBack, live ads.
