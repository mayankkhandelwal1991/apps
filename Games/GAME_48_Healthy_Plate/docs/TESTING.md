# Healthy Plate: test report

Version 1.0.0 (versionCode 1) · 2026-12-09. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Every level can be filled perfectly | `KitchenTest` (unit) | **Pass** |
| Treats and overfilling are mistakes | `KitchenTest` | **Pass** |
| Snack round | `KitchenTest` | **Pass** |
| Fill four healthy plates | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| Daily lunch back and parental gate | `GameFlowTest` (emulator) | **Pass** |
| Treats and too much are oops | `GameFlowTest` (emulator) | **Pass** |
| Full plate with dairy and a snack round | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (7) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` (retaken after the plate labels were fixed (they were cut to 5 letters: "Prote", "Veget")) |

## Not tested yet
A real phone, hearing the sounds (emulator ran without audio), frame rate on low-end phones, tablets, TalkBack, live ads.
