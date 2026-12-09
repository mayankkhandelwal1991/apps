# Maze Explorer: test report

Version 1.0.0 (versionCode 1) · 2026-12-08. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Every maze (and daily) is perfect: one route between any two cells, walls agree from both sides, edges closed, 3 distinct stars never behind home | `MazeTest` (unit) | **Pass** (caught stars that could only be reached through home, which ends the maze; fixed) |
| Mazes grow from 4×5 | `MazeTest` | **Pass** |
| Walking only through open walls, collecting all stars, getting home | `MazeTest` | **Pass** |
| Footprints shrink when walking back | `MazeTest` | **Pass** |
| Hint points along the way home | `MazeTest` | **Pass** |
| Collect all stars with the arrow buttons, then home → 3 stars, next maze | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| Walking into a wall does nothing | `GameFlowTest` (emulator) | **Pass** |
| Dragging one finger along the path gets home | `GameFlowTest` (emulator) | **Pass** |
| Hint, daily maze, parental gate, exit dialog | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (6) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` (first run tapped a level the list had scrolled past; fixed in the test) |

## Not tested yet
A real phone, hearing the sounds and voice (emulator ran without audio), tablets, TalkBack, live ads.
