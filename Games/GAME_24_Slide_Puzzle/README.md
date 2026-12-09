# Slide Puzzle (GAME_24)

Sliding picture tiles, 3×3 → 4×4. Kotlin + Jetpack Compose, package `com.mayank.slidepuzzle`, minSdk 26,
targetSdk 36. Free, AdMob only (child-directed), no account, offline.

| What | Where |
|---|---|
| Board, solvable shuffles, row/column slides, stars (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/slidepuzzle/Logic.kt` |
| 10 animated pictures drawn in code | `Pictures.kt` |
| Board screen, sliding tiles, numbers, peek, finish | `Game.kt` (+ shared `gamekit/Speech.kt`) |
| Sounds and music (generated) | `make_sounds.py … 241 311.13` |
| Icon (also the launcher icon), feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
