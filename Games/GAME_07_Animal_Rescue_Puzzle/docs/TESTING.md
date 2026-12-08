# Animal Rescue Puzzle: test report

Version 1.0.0 (versionCode 1) · 2026-12-08 · device: OPPO CPH1859, Android 9, 1080×2160 (USB).
Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| All 60 levels and 61 daily puzzles start unsolved and are solved by turning the road; fewest-turns count is exact | `LogicTest` (unit) | **Pass** |
| The walking route goes from the animal to the house over neighbouring tiles | `LogicTest` | **Pass** |
| Levels are the same every time; sizes grow; roads wind | `LogicTest` | **Pass** |
| Rocks do not turn or count; four turns bring a tile back | `LogicTest` | **Pass** |
| Rotation and star rules | `LogicTest` | **Pass** |
| Level 1 solved on the phone with the fewest turns → 3 stars → level 2 opens after a restart | `GameFlowTest` | **Pass** |
| One turn short: no win, turn counter correct | `GameFlowTest` | **Pass** |
| Rocks do not turn; Restart resets; Hint costs no turn | `GameFlowTest` | **Pass** |
| Daily rescue played to the end | `GameFlowTest` | **Pass** |
| Back = Pause, Resume, Levels; parental gate; "Leave the game?" | `GameFlowTest` | **Pass** (first run hit the phone's "failed to inject touch" lock flake; passed on rerun) |
| Store screenshots: menu, levels, puzzle, half-joined road with hint, rescued | `ScreenshotTest` | **Pass** |

## Fixed during testing
- Meadow drawn too small on a 5.5" phone → narrower side margins, bigger tiles.

## Not tested yet
Offline start, tablets / Android 13+, TalkBack, live AdMob IDs.
