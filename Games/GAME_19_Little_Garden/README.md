# Little Garden (GAME_19)

Plant, care for and harvest crops. Kotlin + Jetpack Compose, package `com.mayank.littlegarden`, minSdk 26,
targetSdk 36. Free, AdMob only (child-directed), no account, offline.

| What | Where |
|---|---|
| Crops, needs, tools, plots, basket orders, levels, stars (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/littlegarden/Logic.kt` |
| Garden screen, plants at every stage, ladybirds, effects | `Game.kt` (+ shared `gamekit/Speech.kt`) |
| Sounds and music (generated) | `make_sounds.py … 191 440.0` |
| Icon (also the launcher icon), feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
