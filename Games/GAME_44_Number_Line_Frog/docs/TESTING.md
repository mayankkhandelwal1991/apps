# Number Line Frog: test report

Version 1.0.0 (versionCode 1) · 2026-12-09. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Every round is reachable and levels can be aced | `PondTest` (unit) | **Pass** |
| Off the line and wrong guesses are mistakes | `PondTest` | **Pass** |
| Guess rounds and backward jumps | `PondTest` | **Pass** |
| Catch five bugs with fewest hops | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| Backward jumps on a long line | `GameFlowTest` (emulator) | **Pass** |
| Wrong guess then right | `GameFlowTest` (emulator) | **Pass** (the red note now stays until the next jump (it faded after 0.4 s)) |
| Daily pond back and parental gate | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (6) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` |

## Not tested yet
A real phone, hearing the sounds (emulator ran without audio), frame rate on low-end phones, tablets, TalkBack, live ads.
