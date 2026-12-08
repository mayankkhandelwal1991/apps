# Dot to Dot Pictures: test report

Version 1.0.0 (versionCode 1) · 2026-12-08. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| 30 pictures fit the box; no two dots closer than 0.065 | `DotsTest` (unit) | **Pass** (it caught dots too close in Boat, Train, Umbrella and a back-to-front Moon; fixed) |
| Bigger puzzles later, letter labels from level 21 | `DotsTest` | **Pass** |
| Joining in order, wrong and repeated dots, stars | `DotsTest` | **Pass** |
| Closest-dot hit test; picture of the day valid | `DotsTest` | **Pass** |
| Tap every dot in order → 3 stars, next picture | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| Slide one finger through the dots | `GameFlowTest` (emulator) | **Pass** |
| Wrong dot costs a star, first dot again does nothing | `GameFlowTest` (emulator) | **Pass** |
| Picture of the day, parental gate, exit dialog | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (7) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` |

## Not tested yet
A real phone, hearing the counting voice (emulator had no audio), tablets, TalkBack, live ads.
