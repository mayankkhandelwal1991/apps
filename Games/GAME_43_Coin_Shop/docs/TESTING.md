# Coin Shop: test report

Version 1.0.0 (versionCode 1) · 2026-12-09. Only tests that were actually run are marked as passed.

## Automated
| Test | How | Result |
|---|---|---|
| Change orders only late | `ShopTest` (unit) | **Pass** |
| Too much and too little are mistakes | `ShopTest` | **Pass** |
| Every level can be paid exactly | `ShopTest` | **Pass** |
| Giving change on late days | `GameFlowTest` on emulator (Pixel 4, Android 10) | **Pass** |
| Too much then take a coin back | `GameFlowTest` (emulator) | **Pass** (the red note now stays until the next coin (it faded after 0.4 s)) |
| Five customers paid exactly | `GameFlowTest` (emulator) | **Pass** |
| Daily shop back and parental gate | `GameFlowTest` (emulator) | **Pass** |
| Store screenshots (6) | `ScreenshotTest` (emulator) | **Pass** → `play/screenshots/phone/` (a "counting" shot matched the shop shot and was dropped) |

## Not tested yet
A real phone, hearing the sounds (emulator ran without audio), frame rate on low-end phones, tablets, TalkBack, live ads.
