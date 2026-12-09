# Color Echo (GAME_25)

Repeat the growing colour and sound sequence (Simon-style memory game, original birds and notes). Kotlin + Jetpack
Compose, package `com.mayank.colorecho`, minSdk 26, targetSdk 36. Free, AdMob only (child-directed), no account, offline.

| What | Where |
|---|---|
| Songs, rounds, presses, stars (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/colorecho/Logic.kt` |
| Branch scene, singing birds, progress dots, finish | `Game.kt` (+ shared `gamekit/Speech.kt`) |
| Bird notes (pentatonic bells) | `scripts/notes.py` → `res/raw/sfx_note0..5.wav` |
| Other sounds and music (generated) | `make_sounds.py … 251 261.63` |
| Icon (also the launcher icon), feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
