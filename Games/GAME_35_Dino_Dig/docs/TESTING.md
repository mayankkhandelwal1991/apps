# Dino Dig: test report

Version 1.0.0 (versionCode 1) · 2026-12-09. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Rock needs two brushes and wrong slots count | `DigTest` (unit) | **Pass** |
| Bones never overlap and fit the grid | `DigTest` | **Pass** |
| Brushing uncovers every bone then building finishes | `DigTest` | **Pass** |
| Wrong place is a mistake | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| Daily dig back and parental gate | `GameFlowTest` (emulator) | **Pass** |
| Rocky late dig without ghosts | `GameFlowTest` (emulator) | **Pass** |
| Dig and build the trex gives three stars | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (6) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` |

## Not tested yet
A real phone, hearing the sounds (emulator ran without audio), frame rate on low-end phones, tablets, TalkBack, live ads.
