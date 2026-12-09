# Number Line Frog (GAME_44)

Hop a frog along numbered lily pads with jump cards to catch bugs; guess where jumps land.
Kotlin + Jetpack Compose, package `com.mayank.numberfrog`, minSdk 26, targetSdk 36. Free, AdMob only
(child-directed), no account, offline.

| What | Where |
|---|---|
| Rounds (hop / guess), jump cards, fewest-hops search, scoring (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/numberfrog/Logic.kt` |
| Scrolling pond with lily pads, jump arcs, frog drawing and leap / tongue animations | `Game.kt` (+ shared `gamekit/Speech.kt`) |
| Sounds: generated set (`make_sounds.py … 441 329.63`) + boing, plop and gulp (`scripts/frog_sounds.py`) | `app/src/main/res/raw` |
| Icon (also the launcher icon), feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
