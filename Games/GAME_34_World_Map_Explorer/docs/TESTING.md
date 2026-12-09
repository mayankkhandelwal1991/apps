# World Map Explorer: test report

Version 1.0.0 (versionCode 1) · 2026-12-09. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Every pin is in its own place | `WorldTest` (unit) | **Pass** |
| Known spots are right | `WorldTest` | **Pass** |
| Every level has five distinct questions and can be finished | `WorldTest` | **Pass** |
| Wrong tap tells where you are | `WorldTest` | **Pass** |
| Daily journey back and parental gate | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| Landmarks animals and oceans later | `GameFlowTest` (emulator) | **Pass** |
| Finding five continents fills the passport | `GameFlowTest` (emulator) | **Pass** |
| Wrong place says where the plane is | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (5) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` (a repeat of the first question screen was dropped) |

## Not tested yet
A real phone, hearing the sounds (emulator ran without audio), frame rate on low-end phones, tablets, TalkBack, live ads.
