# Sink or Float Lab: test report

Version 1.0.0 (versionCode 1) · 2026-12-09. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Wrong guess still moves on and costs stars | `LabTest` (unit) | **Pass** |
| Every level has five different things and can be aced | `LabTest` | **Pass** |
| Pick answer is the one that sinks or floats | `LabTest` | **Pass** |
| Pick which one sinks on later levels | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| A wrong guess explains and things stay in the tank | `GameFlowTest` (emulator) | **Pass** |
| Daily experiment back and parental gate | `GameFlowTest` (emulator) | **Pass** |
| Five right guesses give three stars | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (6) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` |

## Not tested yet
A real phone, hearing the sounds (emulator ran without audio), frame rate on low-end phones, tablets, TalkBack, live ads.
