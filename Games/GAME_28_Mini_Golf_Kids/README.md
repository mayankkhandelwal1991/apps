# Mini Golf Kids (GAME_28)

Drag to aim and putt, bouncy walls. Kotlin + Jetpack Compose, package `com.mayank.minigolf`, minSdk 26,
targetSdk 36. Free, AdMob only (child-directed), no account, offline.

| What | Where |
|---|---|
| Courses, fixed-step ball physics, shot finder, stars (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/minigolf/Logic.kt` |
| Course drawing, pull-back aiming, frame loop while rolling, finish | `Game.kt` (+ shared `gamekit/Speech.kt`) |
| Sounds and music (generated) | `make_sounds.py … 281 329.63` |
| Icon (also the launcher icon), feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
