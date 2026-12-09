# Little Garden: test report

Version 1.0.0 (versionCode 1) · 2026-12-08. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Every level (and daily) can be finished without mistakes | `GardenTest` (unit) | **Pass** |
| Levels grow (plots, crops, needs) | `GardenTest` | **Pass** |
| A seed grows in four steps; wrong tools are mistakes | `GardenTest` | **Pass** |
| Needs never repeat in a row; bugs only where allowed | `GardenTest` | **Pass** |
| Grow and pick the whole basket → 3 stars | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** (first run: every test failed because tapping a plot hid its state tags; plots now use a tap gesture; fixed) |
| Wrong tools shake and cost stars | `GameFlowTest` (emulator) | **Pass** |
| "Read the plant" levels still grow | `GameFlowTest` (emulator) | **Pass** |
| Daily garden, back, parental gate, exit dialog | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (6) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` (plants then drawn 1.4× bigger after looking at them; screenshots predate that change) |

## Not tested yet
A real phone, hearing the sounds and voice (emulator ran without audio), tablets, TalkBack, live ads.
