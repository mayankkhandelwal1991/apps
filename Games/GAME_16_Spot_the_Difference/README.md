# Spot the Difference (GAME_16)

Find the differences between two generated pictures. Kotlin + Jetpack Compose, package `com.mayank.spotthedifference`,
minSdk 26, targetSdk 36. Free, AdMob only (child-directed), no account, offline.

| What | Where |
|---|---|
| Picture generation, the 5 kinds of change, tapping, hints, stars (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/spotthedifference/Logic.kt` |
| 12 element kinds in 6 colours, 6 backdrops, all animated | `Art.kt` |
| Two-picture screen, rings, misses, spoken count | `Game.kt` (+ shared `gamekit/Speech.kt`) |
| Sounds and music (generated) | `make_sounds.py … 161 466.16` |
| Icon (also the launcher icon), feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
