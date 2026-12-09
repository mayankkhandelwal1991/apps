# Fishing Fun (GAME_20)

Catch the fish asked for on an order card. Kotlin + Jetpack Compose, package `com.mayank.fishingfun`, minSdk 26,
targetSdk 36. Free, AdMob only (child-directed), no account, offline.

| What | Where |
|---|---|
| Fish, orders (colour / pattern / size), pond refills, catching, stars (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/fishingfun/Logic.kt` |
| Pond, boat, hook line, fish and boots drawn in code | `Game.kt` (+ shared `gamekit/Speech.kt`) |
| Sounds and music (generated) | `make_sounds.py … 201 293.66` |
| Icon (also the launcher icon), feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
