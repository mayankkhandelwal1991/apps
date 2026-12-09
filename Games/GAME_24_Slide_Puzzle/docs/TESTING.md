# Slide Puzzle: test report

Version 1.0.0 (versionCode 1) · 2026-12-09. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Every level starts shuffled and can be solved | `BoardTest` (unit) | **Pass** |
| Only tiles in line with the gap move | `BoardTest` | **Pass** |
| Tapping across a row slides several tiles | `BoardTest` | **Pass** |
| Boards and shuffles grow | `BoardTest` | **Pass** |
| Lots of moves lowers the stars | `BoardTest` | **Pass** |
| Solving in few moves gives three stars | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| Tiles away from the gap don't move | `GameFlowTest` (emulator) | **Pass** |
| 4×4 with peek and numbers | `GameFlowTest` (emulator) | **Pass** |
| Daily puzzle, back, parental gate, exit dialog | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (7) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` |

## Not tested yet
A real phone, hearing the sounds (emulator ran without audio), frame rate on low-end phones, tablets, TalkBack, live ads.
