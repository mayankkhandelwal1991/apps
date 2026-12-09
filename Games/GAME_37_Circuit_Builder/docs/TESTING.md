# Circuit Builder: test report

Version 1.0.0 (versionCode 1) · 2026-12-09. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Extra taps cost stars | `BoardTest` (unit) | **Pass** |
| An open switch breaks the circuit | `BoardTest` | **Pass** |
| Rotation goes clockwise | `BoardTest` | **Pass** |
| Every level starts broken and solves in minimum taps | `BoardTest` | **Pass** |
| Daily circuit back and parental gate | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| Switch must be closed | `GameFlowTest` (emulator) | **Pass** |
| Light the first bulb with fewest turns | `GameFlowTest` (emulator) | **Pass** |
| Extra turns cost a star | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (6) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` |

## Not tested yet
A real phone, hearing the sounds (emulator ran without audio), frame rate on low-end phones, tablets, TalkBack, live ads.
