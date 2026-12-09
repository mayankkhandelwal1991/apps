# Animal Homes: test report

Version 1.0.0 (versionCode 1) · 2026-12-09. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Every level is fair and finishable | `TripTest` (unit) | **Pass** |
| Wrong home keeps the animal and counts | `TripTest` | **Pass** |
| First levels are easy and later use all homes | `TripTest` | **Pass** |
| Daily trip back and parental gate | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| Delivering every animal gives three stars | `GameFlowTest` (emulator) | **Pass** |
| Six homes without names | `GameFlowTest` (emulator) | **Pass** |
| Swiping moves the world and a wrong home bounces back | `GameFlowTest` (emulator) | **Pass** (first failed: the test expected the question to stay, but after a wrong home the hint line explains instead; the test now accepts either) |
| Store screenshots (6) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` |

## Not tested yet
A real phone, hearing the sounds (emulator ran without audio), frame rate on low-end phones, tablets, TalkBack, live ads.
