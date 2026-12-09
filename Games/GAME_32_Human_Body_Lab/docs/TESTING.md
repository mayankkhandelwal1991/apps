# Human Body Lab: test report

Version 1.0.0 (versionCode 1) · 2026-12-09. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Every part is found at its own centre | `ScanTest` (unit) | **Pass** |
| Heart wins inside the chest and outside is nothing | `ScanTest` | **Pass** |
| Every level has four different targets and can be finished | `ScanTest` | **Pass** |
| Looking elsewhere does nothing and hints cost stars | `ScanTest` | **Pass** |
| Lens names other parts and hint costs a star | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| Finding four parts gives three stars | `GameFlowTest` (emulator) | **Pass** |
| Clue by use on later levels and both views | `GameFlowTest` (emulator) | **Pass** |
| Daily check up back and parental gate | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (6) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` |
| Release lint (0 errors) and signed release bundle | `lintRelease` + `bundleRelease` | **Pass** (lint first flagged an unused `BoxWithConstraints`; it is now a plain `Box` with the same layout, after the device run; unit tests rerun and pass) |

## Not tested yet
A real phone, hearing the sounds (emulator ran without audio), frame rate on low-end phones, tablets, TalkBack, live ads.
