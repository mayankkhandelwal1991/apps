# Fruit Match Mania: test report

Version 1.0.0 (versionCode 1) · 2026-12-08 · device: OPPO CPH1859, Android 9, 1080×2160 (USB).
Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| A greedy bot wins all 60 levels and 31 daily puzzles within the move limits | `LogicTest` (unit) | **Pass** |
| 200 dealt boards: no ready-made lines, at least one move | `LogicTest` | **Pass** |
| 200 moves in a row: board always full, cascades end with no line left | `LogicTest` | **Pass** |
| A line of 5 makes a rainbow fruit | `LogicTest` | **Pass** |
| Worst-move play loses level 1 (so the device test below reaches the lose screen) | `LogicTest` | **Pass** |
| Star rule | `LogicTest` | **Pass** |
| Level 1 won on the phone with real taps (test mirrors the engine); level 2 open after restart | `GameFlowTest` | **Pass** |
| A swap that matches nothing swaps back and costs no move | `GameFlowTest` | **Pass** |
| Running out of moves shows "Out of moves", Try again restarts with full moves | `GameFlowTest` | **Pass** |
| Daily fruit starts; Back = Pause; Resume; Menu | `GameFlowTest` | **Pass** |
| Parental gate and "Leave the game?" dialog | `GameFlowTest` | **Pass** |
| Store screenshots: menu, level map, play, popping moment, win | `ScreenshotTest` | **Pass** |

## Found and fixed during testing
- First move limits were far too loose early (bot needed 1-5 of 17 moves) and impossible from level 31 (six fruit kinds)
  → goals rebalanced, five kinds at most, limits calibrated per level by the bot.

## Not tested yet
Swipe gestures by a real finger (tests tap; swipe shares the same swap code), rewarded "+5 moves" with a real ad,
offline start, tablets / Android 13+, TalkBack, live AdMob IDs.
