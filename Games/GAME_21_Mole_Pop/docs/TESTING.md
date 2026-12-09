# Mole Pop: test report

Version 1.0.0 (versionCode 1) · 2026-12-09. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Never two things in one hole at once | `MoleTest` (unit) | **Pass** |
| Tapping every mole right gives three stars | `MoleTest` | **Pass** |
| Double taps, empty holes and hedgehogs | `MoleTest` | **Pass** |
| Later levels are harder | `MoleTest` | **Pass** |
| The round ends | `MoleTest` | **Pass** |
| Booping every mole gives three stars | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| Doing nothing still ends the round with one star | `GameFlowTest` (emulator) | **Pass** |
| Hedgehogs are prickly | `GameFlowTest` (emulator) | **Pass** |
| Daily round, back, parental gate, exit dialog | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (4) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` (Play needs at least 2; 4 is enough) |

## Not tested yet
A real phone, hearing the sounds (emulator ran without audio), frame rate on low-end phones, tablets, TalkBack, live ads.
