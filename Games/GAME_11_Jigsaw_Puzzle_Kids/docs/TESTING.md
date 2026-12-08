# Jigsaw Puzzle Kids: test report

Version 1.0.0 (versionCode 1) · 2026-12-08. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Neighbouring pieces fit (knob ↔ hole) and borders are flat, all 30 levels | `JigsawTest` (unit) | **Pass** |
| Puzzles grow from 4 to 20 pieces; all 12 pictures are used | `JigsawTest` | **Pass** |
| Pieces start in the tray, inside the play area | `JigsawTest` | **Pass** |
| Snapping only near the right place; tray drops are not mistakes; stars | `JigsawTest` | **Pass** |
| Daily puzzle is stable for a date | `JigsawTest` | **Pass** |
| On-phone flows: drag all pieces, wrong drop, ghost toggle, daily + parental gate | `GameFlowTest` (4 tests, compiled) | **Not run yet** (phone not reachable over USB) |
| Store screenshots | `ScreenshotTest` | **Not run yet** |

## Not tested yet
Everything on a phone (see above), tablets / Android 13+, TalkBack, live ads.
