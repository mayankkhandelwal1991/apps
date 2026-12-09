# Sink or Float Lab (GAME_36)

Guess whether everyday things sink or float, drop them into a water tank, and learn why.
Kotlin + Jetpack Compose, package `com.mayank.sinkorfloat`, minSdk 26, targetSdk 36. Free, AdMob only
(child-directed), no account, offline.

| What | Where |
|---|---|
| Things (sink / float, reason), rounds (predict / pick), levels, scoring (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/sinkorfloat/Logic.kt` |
| Tank with waves, bubbles, splash; drop curves; answer buttons | `Game.kt` (+ shared `gamekit/Speech.kt`) |
| Sounds: generated set (`make_sounds.py … 361 392.0`) + splash (`scripts/lab_sounds.py`) | `app/src/main/res/raw` |
| Icon (also the launcher icon), feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
