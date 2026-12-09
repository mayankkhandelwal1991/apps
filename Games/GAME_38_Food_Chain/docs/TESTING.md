# Food Chain: test report

Version 1.0.0 (versionCode 1) · 2026-12-09. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Arrows must grow from the end to the right eater | `ChainTest` (unit) | **Pass** |
| Every level has its whole chain and spread out cards | `ChainTest` | **Pass** |
| Later levels have distractors and long chains | `ChainTest` | **Pass** |
| Drag arrows to build the field chain | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** (first failed and found a real bug: a drag that started on a card never reached the scene, so arrows could only be made by tapping; fixed) |
| Wrong eater is explained and costs a star | `GameFlowTest` (emulator) | **Pass** (the wrong-arrow note now stays pink until the next arrow (it faded after 0.4 s)) |
| Long pond chain with labels | `GameFlowTest` (emulator) | **Pass** |
| Daily chain back and parental gate | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (6) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` |

## Not tested yet
A real phone, hearing the sounds (emulator ran without audio), frame rate on low-end phones, tablets, TalkBack, live ads.
