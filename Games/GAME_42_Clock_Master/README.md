# Clock Master (GAME_42)

Set and read an analogue cuckoo clock through a day of activities.
Kotlin + Jetpack Compose, package `com.mayank.clockmaster`, minSdk 26, targetSdk 36. Free, AdMob only
(child-directed), no account, offline.

| What | Where |
|---|---|
| Time words, geared clock, activities, set / read tasks, levels, stars (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/clockmaster/Logic.kt` |
| Cuckoo clock drawing, hand dragging, step buttons, choices, day strip | `Game.kt` (+ shared `gamekit/Speech.kt`) |
| Sounds: generated set (`make_sounds.py … 421 392.0`) + tick and cuckoo (`scripts/clock_sounds.py`) | `app/src/main/res/raw` |
| Icon (also the launcher icon), feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
