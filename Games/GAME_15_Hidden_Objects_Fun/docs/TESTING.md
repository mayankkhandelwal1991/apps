# Hidden Objects Fun: test report

Version 1.0.0 (versionCode 1) · 2026-12-08. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Every level (and daily) places all things inside the scene with no overlaps; decoys never share a target's kind | `HuntTest` (unit) | **Pass** |
| Later levels: more things to find, more decoys, smaller | `HuntTest` | **Pass** |
| A tap finds each thing once | `HuntTest` | **Pass** |
| Hints point at something not found yet and lower the stars | `HuntTest` | **Pass** |
| Daily hunt is stable for a day | `HuntTest` | **Pass** |
| Find everything → 3 stars, next level | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| Tapping empty spots and decoys finds nothing | `GameFlowTest` (emulator) | **Pass** |
| Hints show one thing and cost stars | `GameFlowTest` (emulator) | **Pass** |
| Daily hunt, parental gate, exit dialog | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (6) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` |

## Fixed because of these tests
- The hint counter and the to-find list did not update after a find or a hint (the change was only read while
  drawing, so the screen never recomposed). Found on the emulator; fixed and re-run: pass.
- A drawing helper used a vararg of `Offset` (not allowed by Kotlin for value classes); replaced.

## Not tested yet
A real phone, hearing the sounds and spoken names (emulator ran without audio), tablets, TalkBack, live ads.
