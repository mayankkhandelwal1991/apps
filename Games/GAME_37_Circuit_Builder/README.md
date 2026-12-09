# Circuit Builder (GAME_37)

Turn wire tiles to complete a loop from a battery through bulbs, fans and bells (and a switch).
Kotlin + Jetpack Compose, package `com.mayank.circuitbuilder`, minSdk 26, targetSdk 36. Free, AdMob only
(child-directed), no account, offline.

| What | Where |
|---|---|
| Tiles, rotation, random loop generation, power flow, switch, stars (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/circuitbuilder/Logic.kt` |
| Board, battery, wires, bulb / fan / bell / switch drawings, electrons, facts | `Game.kt` (+ shared `gamekit/Speech.kt`) |
| Sounds: generated set (`make_sounds.py … 371 293.66`) + switch, zap and bell (`scripts/circuit_sounds.py`) | `app/src/main/res/raw` |
| Icon (also the launcher icon), feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
