# Magic Drawing Kids: test report

Version 1.0.0 (versionCode 1) · 2026-12-08 · device: OPPO CPH1859, Android 9, 1080×2160 (USB).
Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| 16 pages, each with at least 6 parts to colour | `PagesTest` (unit) | **Pass** |
| Every colourable part of every page can be reached by a tap | `PagesTest` | **Pass** |
| Taps on ink details (eyes) colour the part underneath | `PagesTest` | **Pass** |
| Shape hit tests (ellipse, rounded box, polygon); fill save / load; picture of the day | `PagesTest` | **Pass** |
| Tapping on the phone fills exactly the tapped parts (sky, sun, ground with rainbow) and saves | `GameFlowTest` | **Pass** |
| Undo restores the previous colour, twice | `GameFlowTest` | **Pass** |
| A coloured page is kept after leaving and restarting the app | `GameFlowTest` | **Pass** |
| Doodle: every brush draws, undo, clear, done, new page | `GameFlowTest` | **Pass** |
| Picture of the day opens; Back; parental gate; "Leave the game?" | `GameFlowTest` | **Pass** |
| Store screenshots: menu, studio, book, colouring, done, doodle | `ScreenshotTest` | **Pass** |
| Release lint (`lintRelease`) | 0 errors | **Pass** |
| Signed release bundle (R8 + resource shrinking) | `app-release.aab`, 7.1 MB | **Pass** |
| Release APK launch on the phone | the phone disconnected from USB during this step | **Not run yet** |

## Fixed during development
- A spreading fill would have painted over parts lying on top of it (e.g. the sky over the sun) → parts above are redrawn inside the spread.

## Not tested yet
Multi-finger drawing, very long doodles (performance), tablets / Android 13+, TalkBack, live AdMob IDs.
