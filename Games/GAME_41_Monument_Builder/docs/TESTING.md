# Monument Builder: test report

Version 1.0.0 (versionCode 1) · 2026-12-09. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Supports wrong spots and decoys are mistakes | `BuildTest` (unit) | **Pass** |
| Every level builds perfectly | `BuildTest` | **Pass** |
| Every monument is buildable and inside its box | `BuildTest` | **Pass** |
| Decoy piece and country quiz | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| Daily monument back and parental gate | `GameFlowTest` (emulator) | **Pass** |
| Build the pyramid bottom up | `GameFlowTest` (emulator) | **Pass** |
| Top piece first needs support | `GameFlowTest` (emulator) | **Pass** (the red note now stays until the next right piece (it faded after 0.4 s)) |
| Store screenshots (5) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` (a "built" shot matched the quiz shot and was dropped) |

## Not tested yet
A real phone, hearing the sounds (emulator ran without audio), frame rate on low-end phones, tablets, TalkBack, live ads.
