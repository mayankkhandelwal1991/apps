# GK Quiz Adventure (GAME_50)

A dice board game: roll, hop an owl along a snake path, and answer science, nature, space, geography and history
questions. Kotlin + Jetpack Compose, package `com.mayank.gkquiz`, minSdk 26, targetSdk 36. Free, AdMob only
(child-directed), no account, offline.

| What | Where |
|---|---|
| Question bank (62, three tiers), board, seeded dice, boost squares, scoring (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/gkquiz/Logic.kt` |
| Drawn board, die faces and roll animation, hopping owl, question card | `Game.kt` (+ shared `gamekit/Speech.kt`) |
| Sounds: generated set (`make_sounds.py … 501 440.0`) + roll, hop, boost, pop and ding (`scripts/quiz_sounds.py`) | `app/src/main/res/raw` |
| Icon (also the launcher icon), feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
