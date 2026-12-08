# Bubble Pop Friends: test report

Version 1.0.0 (versionCode 1) · 2026-12-08 · device: OPPO CPH1859, Android 9, 1080×2160 (USB).
Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| A bot frees every chick on all 60 levels and 21 daily puzzles within the shot limits | `LogicTest` (unit) | **Pass** |
| Three of a colour pop and a chick hanging below falls and counts as freed | `LogicTest` | **Pass** |
| Every aim angle lands on the grid; paths stay between the walls; shallow shots bounce | `LogicTest` | **Pass** |
| The next bubble is always a colour on the board | `LogicTest` | **Pass** |
| Worst-angle play loses level 1 (so the device test reaches the lose screen) | `LogicTest` | **Pass** |
| Level 1 won on the phone by real touches; shots counter matches the mirrored game after every shot | `GameFlowTest` | **Pass** |
| Swap button: after a swap the shot gives the same result as the mirrored game | `GameFlowTest` | **Pass** |
| Running out of shots → "Out of bubbles!" → Try again restores all shots | `GameFlowTest` | **Pass** |
| Daily bubbles starts; Back = Pause; Resume; Menu | `GameFlowTest` | **Pass** |
| Parental gate and "Leave the game?" dialog | `GameFlowTest` | **Pass** |
| Store screenshots: menu, levels, aiming guide, pop moment, win | `ScreenshotTest` | **Pass** |

## Fixed during testing
- Chicks inside bubbles were too small to see well on a 5.5" phone → drawn larger.
- 🫧 (bubbles emoji, 2021) is missing on older phones → help and logo use other symbols / drawn art.

## Not tested yet
Real finger dragging (tests touch and lift at one point; dragging uses the same code), rewarded "+5 bubbles" with a real ad,
offline start, tablets / Android 13+, TalkBack, live AdMob IDs.
