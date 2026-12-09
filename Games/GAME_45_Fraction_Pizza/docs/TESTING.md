# Fraction Pizza: test report

Version 1.0.0 (versionCode 1) · 2026-12-09. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Every level can be served perfectly | `KitchenTest` (unit) | **Pass** |
| Equivalent fractions and compare late | `KitchenTest` | **Pass** |
| Fraction words | `KitchenTest` | **Pass** |
| Wrong cuts and amounts are mistakes | `KitchenTest` | **Pass** |
| Equivalent slices and comparing | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| Daily pizzas back and parental gate | `GameFlowTest` (emulator) | **Pass** |
| Cut top and serve five pizzas | `GameFlowTest` (emulator) | **Pass** |
| Wrong cut and too many slices | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (6) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` |

## Not tested yet
A real phone, hearing the sounds (emulator ran without audio), frame rate on low-end phones, tablets, TalkBack, live ads.
