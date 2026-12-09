# Rocket Lander: test report

Version 1.0.0 (versionCode 1) · 2026-12-09. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| The autopilot delivers every level gently | `FlightTest` (unit) | **Pass** |
| Pads are separate and on screen | `FlightTest` | **Pass** |
| Falling fast bounces; a gentle touch lands | `FlightTest` | **Pass** |
| The same holds give the same flight | `FlightTest` | **Pass** |
| A landed rocket waits, then lifts off | `FlightTest` | **Pass** |
| A gentle landing delivers the parcel | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** (first failed: the test pilot waited for the rocket to move, but it only starts on the first touch; the test now taps once to start) |
| Dropping without the engine bounces, then lands | `GameFlowTest` (emulator) | **Pass** |
| Windy three-pad flight with a sliding pad | `GameFlowTest` (emulator) | **Pass** |
| Daily flight, back, parental gate, exit dialog | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (7) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` |

## Not tested yet
A real phone, hearing the sounds (emulator ran without audio), frame rate on low-end phones, tablets, TalkBack, live ads.
