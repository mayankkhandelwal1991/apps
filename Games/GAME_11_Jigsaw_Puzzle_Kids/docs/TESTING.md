# Jigsaw Puzzle Kids: test report

Version 1.0.0 (versionCode 1) · 2026-12-08. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Neighbouring pieces fit (knob ↔ hole) and borders are flat, all 30 levels | `JigsawTest` (unit) | **Pass** |
| Puzzles grow from 4 to 20 pieces; all 12 pictures are used | `JigsawTest` | **Pass** |
| Pieces start in the tray, inside the play area, never overlapping | `JigsawTest` | **Pass** |
| Snapping only near the right place; tray drops are not mistakes; stars | `JigsawTest` | **Pass** |
| Daily puzzle is stable for a date | `JigsawTest` | **Pass** |
| Drag every piece into place → 3 stars, next puzzle | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| Piece dropped in the wrong place stays loose and costs a star | `GameFlowTest` (emulator) | **Pass** |
| Ghost picture toggle is remembered | `GameFlowTest` (emulator) | **Pass** |
| Daily puzzle, back, parental gate | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (6) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` |

Bugs found by the emulator run and fixed: pieces in the tray overlapped (a touch grabbed the wrong piece);
a piece ran ahead of the finger while shrunk in the tray (the drag was measured inside the scaled layer);
moving the dragged piece to the top re-ordered the composition and could cancel the drag; tray pieces cast
square shadows.

## Not tested yet
A real phone (the OPPO was not reachable over USB), tablets / Android 13+, TalkBack, live ads.
