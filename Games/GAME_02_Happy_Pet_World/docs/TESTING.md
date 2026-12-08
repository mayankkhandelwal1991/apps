# Happy Pet World: test report

Version 1.0.0 (versionCode 1) · 2026-12-08. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Needs drop per hour and never below the floor (30 days away) | `PetTest` (unit) | **Pass** |
| Reopening within 15 minutes loses nothing; half an hour loses 4 food | `PetTest` | **Pass** |
| Clock going backwards changes nothing | `PetTest` | **Pass** |
| Food / bath / play / sleep effects; no coins for a full pet | `PetTest` | **Pass** |
| Wish shows the lowest need | `PetTest` | **Pass** |
| Shop needs coins and level; no double buy; cannot wear unowned items | `PetTest` | **Pass** |
| Daily gift once a day; save / load round trip | `PetTest` | **Pass** |
| On-phone flows: adopt + restart, feed, scrub bath, play + sleep, shop, daily gift, parental gate | `GameFlowTest` (6 tests, compiled) | **Not run yet** (phone not reachable over USB) |
| Store screenshots | `ScreenshotTest` | **Not run yet** |

## Fixed during development
- Handlers kept an old copy of the pet (patting after a purchase would have undone it) → they read the latest pet.
- Each reopen lost a point to rounding → short visits are ignored and losses are rounded.

## Not tested yet
Everything on a phone (see above), tablets / Android 13+, TalkBack, live AdMob IDs.
