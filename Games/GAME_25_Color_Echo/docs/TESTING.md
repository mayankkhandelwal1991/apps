# Color Echo: test report

Version 1.0.0 (versionCode 1) · 2026-12-09. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Every level can be echoed perfectly | `EchoTest` (unit) | **Pass** |
| Rounds grow by one note | `EchoTest` | **Pass** |
| A wrong bird replays the same round | `EchoTest` | **Pass** |
| Later levels are harder | `EchoTest` | **Pass** |
| Echoing the whole song gives three stars | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| Taps while listening are ignored; a wrong bird replays | `GameFlowTest` (emulator) | **Pass** |
| Six birds on a late level, replay button | `GameFlowTest` (emulator) | **Pass** |
| Daily song, back, parental gate, exit dialog | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (6) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` (a "Bravo" shot was dropped: it only ever caught the result card) |

## Not tested yet
A real phone, hearing the sounds (emulator ran without audio), frame rate on low-end phones, tablets, TalkBack, live ads.
