# Sky Hop: test report

Version 1.0.0 (versionCode 1) · 2026-12-08. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Every level can be flown without a bump | `FlightTest` (unit) | **Pass** |
| Doing nothing still finishes, with bumps | `FlightTest` | **Pass** |
| Gaps stay reachable | `FlightTest` | **Pass** |
| A flap goes up, gravity comes down | `FlightTest` | **Pass** |
| Later levels are harder | `FlightTest` | **Pass** |
| Nothing moves until the first tap | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| Careful flying reaches the nest | `GameFlowTest` (emulator) | **Pass** |
| Bumping clouds never ends the flight | `GameFlowTest` (emulator) | **Pass** |
| Daily flight, back, parental gate, exit dialog | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (7) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` (the result shot caught the stars mid-animation; the test now waits longer; needs a rerun) |

## Not tested yet
A real phone, hearing the sounds (emulator ran without audio), frame rate on low-end phones, tablets, TalkBack, live ads.
