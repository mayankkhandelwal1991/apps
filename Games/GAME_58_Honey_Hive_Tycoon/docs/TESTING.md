# Honey Hive Tycoon: test report

Version 1.0.0 (versionCode 1) · 2026-12-10. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Save and load | `HiveTest` (unit) | **Pass** |
| Buying many costs the same as one by one | `HiveTest` | **Pass** |
| Away is capped and needs helpers | `HiveTest` | **Pass** |
| Numbers are short | `HiveTest` | **Pass** |
| The game keeps moving | `HiveTest` | **Pass** |
| Queens make the next hive faster | `HiveTest` | **Pass** |
| Tapping buying and hiring work | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| Helpers work while away | `GameFlowTest` (emulator) | **Pass** |
| A new queen starts a fresh hive | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (6) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` |

## Not tested yet
A real phone, hearing the sounds (emulator ran without audio), frame rate on low-end phones, tablets, TalkBack, live ads.
