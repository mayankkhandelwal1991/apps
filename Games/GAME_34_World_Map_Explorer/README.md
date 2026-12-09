# World Map Explorer (GAME_34)

Tap a drawn world map to fly a plane to continents, oceans, animal homelands and landmarks; fill a passport with stamps.
Kotlin + Jetpack Compose, package `com.mayank.worldmapexplorer`, minSdk 26, targetSdk 36. Free, AdMob only
(child-directed), no account, offline.

| What | Where |
|---|---|
| Continent outlines, ocean rules, questions, levels, trip rules, stars (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/worldmapexplorer/Logic.kt` |
| Animated map, plane, eight landmark drawings | `Draw.kt` |
| Tap-to-fly, feedback, passport stamps | `Game.kt` (+ shared `gamekit/Speech.kt`) |
| Sounds and music (generated) | `make_sounds.py … 341 261.63` |
| Icon (globe rendered from the same outlines), feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
