# Maze Explorer (GAME_17)

Guide an animal through generated mazes to its treat. Kotlin + Jetpack Compose, package `com.mayank.mazeexplorer`,
minSdk 26, targetSdk 36. Free, AdMob only (child-directed), no account, offline.

| What | Where |
|---|---|
| Perfect-maze generator, paths, stars, walking, trail, hint (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/mazeexplorer/Logic.kt` |
| Maze screen, drag + arrow pad, 5 heroes and treats drawn in code | `Game.kt` (+ shared `gamekit/Speech.kt`) |
| Sounds and music (generated) | `make_sounds.py … 171 329.63` |
| Icon (also the launcher icon), feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
