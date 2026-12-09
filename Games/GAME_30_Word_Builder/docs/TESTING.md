# Word Builder: test report

Version 1.0.0 (versionCode 1) · 2026-12-09. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Every level can be spelled cleanly | `SpellTest` (unit) | **Pass** |
| Words and tiles fit the level | `SpellTest` | **Pass** |
| A wrong letter is a mistake; used tiles can't be reused | `SpellTest` | **Pass** |
| Double letters can use either tile | `SpellTest` | **Pass** |
| Spelling four words gives three stars | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| A wrong letter shakes; the hint shows the next one | `GameFlowTest` (emulator) | **Pass** |
| Four-letter words with decoy tiles | `GameFlowTest` (emulator) | **Pass** |
| Daily words, back, parental gate, exit dialog | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (6) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` |

## Not tested yet
A real phone, hearing the sounds (emulator ran without audio), frame rate on low-end phones, tablets, TalkBack, live ads.
