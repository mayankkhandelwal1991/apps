# GK Quiz Adventure: test report

Version 1.0.0 (versionCode 1) · 2026-12-09. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Same level same rolls | `TripTest` (unit) | **Pass** |
| Wrong answers cost stars and rolling waits for the answer | `TripTest` | **Pass** |
| Bank is well formed | `TripTest` | **Pass** |
| Every level reaches the finish perfectly | `TripTest` | **Pass** |
| Roll to the trophy answering everything | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** (first failed and found an accessibility issue: the dark layer behind the question was "clickable", which merged the whole card into one node (TalkBack would read it as one disabled button); it now just swallows taps) |
| Wrong answers show the right one | `GameFlowTest` (emulator) | **Pass** |
| Hard questions late | `GameFlowTest` (emulator) | **Pass** |
| Daily adventure back and parental gate | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (7) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` |

## Not tested yet
A real phone, hearing the sounds (emulator ran without audio), frame rate on low-end phones, tablets, TalkBack, live ads.
