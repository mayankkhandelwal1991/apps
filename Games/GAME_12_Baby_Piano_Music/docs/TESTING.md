# Baby Piano Music: test report

Version 1.0.0 (versionCode 1) · 2026-12-08. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| 10 songs, only keys 0-7, beats 1 or 2, sensible lengths, unique names | `SongTest` (unit) | **Pass** |
| Twinkle melody is right | `SongTest` | **Pass** |
| Following: wrong keys counted, song finishes, star rules | `SongTest` | **Pass** |
| All 24 note sounds exist | `SongTest` | **Pass** |
| On-phone flows: free play all keys / instruments, perfect song, wrong keys, listen + song of the day + gate | `GameFlowTest` (4 tests, compiled) | **Not run yet** (phone not reachable over USB) |
| Store screenshots | `ScreenshotTest` | **Not run yet** |

## Not tested yet
Everything on a phone, listening to every note on a speaker, latency on low-end phones, tablets, TalkBack, live ads.
