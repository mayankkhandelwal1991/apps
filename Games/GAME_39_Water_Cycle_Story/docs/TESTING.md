# Water Cycle Story: test report

Version 1.0.0 (versionCode 1) · 2026-12-09. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Stages go in order and snow needs melting | `CycleTest` (unit) | **Pass** |
| Every level completes with three stars | `CycleTest` | **Pass** |
| Wrong actions and answers are mistakes | `CycleTest` | **Pass** |
| Snowy quiz level needs melting | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| Wrong tap gives a hint | `GameFlowTest` (emulator) | **Pass** |
| One cycle fills the duck lake | `GameFlowTest` (emulator) | **Pass** |
| Daily story back and parental gate | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (6) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` (a repeat of the quiz screen was dropped) |

## Not tested yet
A real phone, hearing the sounds (emulator ran without audio), frame rate on low-end phones, tablets, TalkBack, live ads.
