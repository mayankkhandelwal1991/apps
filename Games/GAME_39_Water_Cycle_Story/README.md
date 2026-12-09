# Water Cycle Story (GAME_39)

Warm the sea, blow a cloud up a mountain, make it rain (or snow) and fill a lake, one water cycle at a time.
Kotlin + Jetpack Compose, package `com.mayank.watercycle`, minSdk 26, targetSdk 36. Free, AdMob only
(child-directed), no account, offline.

| What | Where |
|---|---|
| Stages, actions, goals, cycles, snow, quiz, stars (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/watercycle/Logic.kt` |
| Animated scene (sun, sea, vapour, cloud, rain / snow, mountain, river, basin), tap targets, stage strip | `Game.kt` (+ shared `gamekit/Speech.kt`) |
| Sounds: generated set (`make_sounds.py … 391 261.63`) + warm, wind, rain and stream (`scripts/cycle_sounds.py`) | `app/src/main/res/raw` |
| Icon (also the launcher icon), feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
