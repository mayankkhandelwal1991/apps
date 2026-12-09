# Solar System Explorer: test report

Version 1.0.0 (versionCode 1) · 2026-12-09. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Wrong orbit bounces and counts | `MissionTest` (unit) | **Pass** |
| Every level is solvable and sane | `MissionTest` | **Pass** |
| Early levels have no quiz and later ones have all planets | `MissionTest` | **Pass** |
| Last planet opens the quiz then answers finish | `MissionTest` | **Pass** |
| All eight planets by dragging | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| Daily mission back and parental gate | `GameFlowTest` (emulator) | **Pass** |
| Placing three planets gives three stars | `GameFlowTest` (emulator) | **Pass** |
| Wrong path shows the right number then quiz | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (6) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` |

## Not tested yet
A real phone, hearing the sounds (emulator ran without audio), frame rate on low-end phones, tablets, TalkBack, live ads.
