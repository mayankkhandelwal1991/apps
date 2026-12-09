# Word Builder (GAME_30)

Spell 3-4 letter words from picture clues. Kotlin + Jetpack Compose, package `com.mayank.wordbuilder`, minSdk 26,
targetSdk 36. Free, AdMob only (child-directed), no account, offline.

| What | Where |
|---|---|
| Words, levels, tiles with decoys, spelling, stars (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/wordbuilder/Logic.kt` |
| Picture card, slots, letter tiles, hints, celebrations | `Game.kt` (+ shared `gamekit/Speech.kt`) |
| Sounds and music (generated) | `make_sounds.py … 301 392.0` |
| Icon (also the launcher icon), feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
