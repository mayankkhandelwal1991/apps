# Balance Scale (GAME_46)

Add number blocks to level a balance scale, find mystery weights from the tilt, and guess which real things are heavier.
Kotlin + Jetpack Compose, package `com.mayank.balancescale`, minSdk 26, targetSdk 36. Free, AdMob only
(child-directed), no account, offline.

| What | Where |
|---|---|
| Rounds (balance / mystery / heavier), real weights, fewest blocks, scoring (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/balancescale/Logic.kt` |
| Drawn scale with springy tilt and needle, block stacks, pans | `Game.kt` (+ shared `gamekit/Speech.kt`) |
| Sounds: generated set (`make_sounds.py … 461 261.63`) + clunk and ding (`scripts/scale_sounds.py`) | `app/src/main/res/raw` |
| Icon (also the launcher icon), feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
