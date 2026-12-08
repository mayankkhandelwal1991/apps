# Color Sort Kids: test report

Version 1.0.0 (versionCode 1) · 2026-12-08 · device: OPPO CPH1859, Android 9, 1080×2160 (USB).
Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| All 150 levels generate the same board every time and are solvable; daily puzzles solvable; pour rules; stars | `./gradlew :app:testDebugUnitTest` (`LevelsTest`, 4 tests) | **Pass** |
| Parental gate: wrong answer keeps it closed, Back cancels, Share also gated | `GameFlowTest` on the phone | **Pass** |
| Back on the menu asks "Leave the game?", Stay returns | `GameFlowTest` | **Pass** |
| Back inside a level opens Pause; solving level 1 saves 3 stars; after closing and reopening the app level 2 is open | `GameFlowTest` | **Pass** |
| Full play of level 23 to a 3-star win, daily puzzle + hint, menu and level select render | `ScreenshotTest` (store screenshots) | **Pass** |
| Release lint (`lintRelease`) | 0 errors (warnings: KTX style hints, unused brand colours) | **Pass** |
| Signed release bundle (`bundleRelease`, R8 + resource shrinking) | `app-release.aab`, 7.0 MB | **Pass** |

## Manual on the phone
| Check | Result |
|---|---|
| Debug install, first launch: splash → How to play → menu | Pass |
| Google test banner loads on the menu (online) | Pass |
| Release APK (minified) installs, launches, no crash in logcat, test banner shows | Pass |

## Fixed during testing
- Rate / Share row was cut off on a 5.5" screen → all five menu buttons in one row.
- Daily puzzle (9 tubes, two rows) overlapped the bottom buttons → tube size now fits height as well as width.
- Logo emoji was blank on the splash on Android 9 (emoji font loads late) → logo drawn in code.
- Vibration needed the `VIBRATE` permission (found by lint) → added.

## Not tested yet
Offline start (ads absent), interstitial appearing after every 3rd level, phone call / home button during a level,
low-memory process death mid-level (progress per level is saved; an unfinished level restarts),
tablets and Android 13+ phones, TalkBack, live AdMob IDs (none exist yet).
