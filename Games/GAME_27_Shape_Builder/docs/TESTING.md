# Shape Builder: test report

Version 1.0.0 (versionCode 1) · 2026-12-09. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Wrong shape is a mistake wrong turn is a nudge | `BuildTest` (unit) | **Pass** |
| Drops snap to the nearest free slot | `BuildTest` | **Pass** |
| Every level can be built | `BuildTest` | **Pass** |
| Early pieces need no turning later ones do | `BuildTest` | **Pass** |
| Turning shapes keeps their point count | `BuildTest` | **Pass** |
| Pieces stay inside the grid and do not overlap | `BuildTest` | **Pass** |
| Drag and tap to build the house | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| Wrong shape is a mistake and unturned shape is nudged | `GameFlowTest` (emulator) | **Pass** |
| Silhouette level with turning | `GameFlowTest` (emulator) | **Pass** (first failed: the test tapped an already-selected piece, which turns it, so its copy of the board went out of step; the driver now knows the piece is selected) |
| Daily build back and parental gate | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (6) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` (a "built" shot only caught the result card and was dropped; the menu logo was blank at the start of its loop and now always shows a shape) |

## Not tested yet
A real phone, hearing the sounds (emulator ran without audio), frame rate on low-end phones, tablets, TalkBack, live ads.
