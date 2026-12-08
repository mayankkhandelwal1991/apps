# Baby Piano Music: test report

Version 1.0.0 (versionCode 1) · 2026-12-08. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| 10 songs, only keys 0-7, beats 1 or 2, sensible lengths, unique names | `SongTest` (unit) | **Pass** |
| Twinkle melody is right | `SongTest` | **Pass** |
| Following: wrong keys counted, song finishes, star rules | `SongTest` | **Pass** |
| All 24 note sounds exist | `SongTest` | **Pass** |
| Free play: every key of all three instruments | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| Play a song perfectly → 3 stars, next song | `GameFlowTest` (emulator) | **Pass** |
| Wrong keys cost stars but the song goes on | `GameFlowTest` (emulator) | **Pass** |
| Listen demo, song of the day, parental gate, exit dialog | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (7) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` |

## Not tested yet
A real phone (the OPPO was not reachable over USB), listening to every note on a speaker, latency on low-end phones, tablets, TalkBack, live ads.
