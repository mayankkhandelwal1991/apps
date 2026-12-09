# Weather Maker: test report

Version 1.0.0 (versionCode 1) · 2026-12-09. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Wrong weather and wrong gear | `StudioTest` (unit) | **Pass** |
| Every weather can be reached | `StudioTest` | **Pass** |
| Every level plays perfectly | `StudioTest` | **Pass** |
| Every weather has a recipe | `StudioTest` | **Pass** |
| Wrong weather and wrong gear explain | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| Storms fog and rainbows | `GameFlowTest` (emulator) | **Pass** |
| Daily weather back and parental gate | `GameFlowTest` (emulator) | **Pass** |
| Make five kinds of weather | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (7) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` |

## Not tested yet
A real phone, hearing the sounds (emulator ran without audio), frame rate on low-end phones, tablets, TalkBack, live ads.
