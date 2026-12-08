# Tiny Chef World: test report

Version 1.0.0 (versionCode 1) · 2026-12-08. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Levels and daily special are the same every time; daily changes by date | `KitchenTest` (unit) | **Pass** |
| Every order of every level is built correctly (buns, pizza base, cone + cherry), 4-8 steps | `KitchenTest` | **Pass** |
| Shifts get longer; dishes are introduced one at a time, then mixed | `KitchenTest` | **Pass** |
| Neighbouring customers differ | `KitchenTest` | **Pass** |
| Wrong taps count but a shift always ends; coins | `KitchenTest` | **Pass** |
| Star rules | `KitchenTest` | **Pass** |
| On-phone flows: perfect day, wrong taps, pizza oven, daily special + parental gate | `GameFlowTest` (4 tests, compiled) | **Not run yet** (phone not reachable over USB) |
| Store screenshots | `ScreenshotTest` | **Not run yet** |

## Not tested yet
Everything on a phone (see above), tablets / Android 13+, TalkBack, live AdMob IDs.
