# Animal Doctor: test report

Version 1.0.0 (versionCode 1) · 2026-12-09. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Every level can be treated | `VisitTest` (unit) | **Pass** |
| The first levels teach each problem once | `VisitTest` | **Pass** |
| Each step needs the right tool, then the right spot | `VisitTest` | **Pass** |
| Scrubbing takes several taps | `VisitTest` | **Pass** |
| A problem is finished before the next one starts | `VisitTest` | **Pass** |
| Scrubbing the mud away gives three stars | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| Wrong tool, wrong spot and no tool | `GameFlowTest` (emulator) | **Pass** |
| Three-problem patient with a hint | `GameFlowTest` (emulator) | **Pass** |
| Daily patient, back, parental gate, exit dialog | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (6) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` (an "all better" shot was dropped: it only ever caught the result card) |

## Not tested yet
A real phone, hearing the sounds (emulator ran without audio), frame rate on low-end phones, tablets, TalkBack, live ads.
