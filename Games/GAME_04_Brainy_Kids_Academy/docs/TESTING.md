# Brainy Kids Academy: test report

Version 1.0.0 (versionCode 1) · 2026-12-08 · device: OPPO CPH1859, Android 9, 1080×2160 (USB).
Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| 4 subjects × 3 levels × 300 seeds: 10 questions each, exactly one right option, 3-4 distinct options | `QuestionsTest` (unit) | **Pass** |
| Every sum / product / division answer is correct, never negative, division exact; counting answer = pictures shown | `QuestionsTest` | **Pass** |
| Easy stays small (count ≤ 5, sums ≤ 10); memory boards are all pairs; daily quiz same for everyone and valid | `QuestionsTest` | **Pass** |
| Star rules (quiz and memory) | `QuestionsTest` | **Pass** |
| Medium locked at first; perfect Counting Easy lesson → 3 stars saved → Medium opens after app restart | `GameFlowTest` on the phone | **Pass** |
| 3 wrong taps in Times Easy → lesson continues → 2 stars | `GameFlowTest` | **Pass** |
| Memory Easy board finished → 3 stars | `GameFlowTest` | **Pass** |
| Back in a lesson = Pause; Resume; Leave lesson → lesson list | `GameFlowTest` | **Pass** |
| Daily quiz played to the end | `GameFlowTest` | **Pass** |
| Parental gate (wrong answer stays, Back cancels) and "Leave the game?" dialog | `GameFlowTest` | **Pass** |
| Store screenshots: menu, lessons, plus with pictures, right-answer moment, memory, pattern, win | `ScreenshotTest` | **Pass** |
| Release lint (`lintRelease`) | 0 errors | **Pass** |
| Signed release bundle (R8 + resource shrinking) | `app-release.aab`, 7.2 MB | **Pass** |
| Release APK installs and launches on the phone, test banner shows, no crash in logcat | manual | **Pass** |

## Found and fixed during testing
- Easy counting lessons had only 5 questions (the no-repeat check ignored picture and colour) → fixed, caught by the unit test.
- Long patterns (8 items) did not fit one row and squeezed the "?" box → long patterns now wrap onto two rows with bigger pictures.

## Not tested yet
Offline start, interstitial frequency in real play, tablets / Android 13+, TalkBack, live AdMob IDs (none yet).
