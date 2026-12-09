# Tower Stack (GAME_22)

Drop swinging blocks to build a tower. Kotlin + Jetpack Compose, package `com.mayank.towerstack`, minSdk 26,
targetSdk 36. Free, AdMob only (child-directed), no account, offline.

| What | Where |
|---|---|
| Swing, drop, trimming, perfect drops, misses, levels, stars (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/towerstack/Logic.kt` |
| Crane, blocks with faces, camera, falling pieces, sky | `Game.kt` (+ shared `gamekit/Speech.kt`) |
| Sounds and music (generated) | `make_sounds.py … 221 392.0` |
| Icon (also the launcher icon), feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
