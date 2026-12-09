# Recycle Hero: test report

Version 1.0.0 (versionCode 1) · 2026-12-09. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Wrong and missed cost stars | `YardTest` (unit) | **Pass** |
| Every bin has items | `YardTest` | **Pass** |
| Every level has items for its bins only | `YardTest` | **Pass** |
| Daily sort back and parental gate | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| Flick everything into the right bins | `GameFlowTest` (emulator) | **Pass** (first failed: waitForIdle ran the belt to the end of the level before the test could act; the tests now hold the clock and step it) |
| Five bins and a streak | `GameFlowTest` (emulator) | **Pass** |
| Wrong bin and too slow cost stars | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (6) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` |

## Not tested yet
A real phone, hearing the sounds (emulator ran without audio), frame rate on low-end phones, tablets, TalkBack, live ads.
