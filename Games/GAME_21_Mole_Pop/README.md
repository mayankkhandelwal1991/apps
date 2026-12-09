# Mole Pop (GAME_21)

Tap the moles as they pop up. Kotlin + Jetpack Compose, package `com.mayank.molepop`, minSdk 26, targetSdk 36.
Free, AdMob only (child-directed), no account, offline.

| What | Where |
|---|---|
| Seeded pop schedules, holes, taps, scoring, stars (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/molepop/Logic.kt` |
| Round screen (frame clock), mole / golden mole / hedgehog, toy hammer | `Game.kt` (+ shared `gamekit/Speech.kt`) |
| Sounds and music (generated) | `make_sounds.py … 211 349.23` |
| Icon (also the launcher icon), feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
