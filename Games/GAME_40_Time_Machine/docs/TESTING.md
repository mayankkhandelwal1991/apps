# Time Machine: test report

Version 1.0.0 (versionCode 1) · 2026-12-09. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Wrong gaps say early or late | `TimelineTest` (unit) | **Pass** |
| Moments are in order | `TimelineTest` | **Pass** |
| Every level can be sorted perfectly | `TimelineTest` | **Pass** |
| Daily trip back and parental gate | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| Seven moments without years | `GameFlowTest` (emulator) | **Pass** |
| Wrong gap is explained | `GameFlowTest` (emulator) | **Pass** |
| Build the first timeline perfectly | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (4) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` (a shot of the yellow travel flash was dropped) |

## Not tested yet
A real phone, hearing the sounds (emulator ran without audio), frame rate on low-end phones, tablets, TalkBack, live ads.
