# Animal Homes (GAME_33)

Fly a hot-air balloon over six habitats and drop each animal in its real home.
Kotlin + Jetpack Compose, package `com.mayank.animalhomes`, minSdk 26, targetSdk 36. Free, AdMob only
(child-directed), no account, offline.

| What | Where |
|---|---|
| Homes, animals (facts), levels, trip rules, stars (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/animalhomes/Logic.kt` |
| Six animated habitat scenes, drawn polar bear | `Scenes.kt` |
| Swipe world, map, balloon, parachute drop, hops, cards | `Game.kt` (+ shared `gamekit/Speech.kt`) |
| Sounds and music (generated) | `make_sounds.py … 331 329.63` |
| Icon (also the launcher icon), feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
