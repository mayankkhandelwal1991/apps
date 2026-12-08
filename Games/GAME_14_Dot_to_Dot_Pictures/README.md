# Dot to Dot Pictures (GAME_14)

Join numbered (then lettered) dots to reveal 30 pictures that come alive. Kotlin + Jetpack Compose,
package `com.mayank.dottodotpictures`, minSdk 26, targetSdk 36. Free, AdMob only (child-directed), no account, offline.

| What | Where |
|---|---|
| 30 outlines, labels, joining rules, stars (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/dottodotpictures/Logic.kt` |
| Board, tap / slide, counting aloud, fill + per-picture details and animation | `Game.kt` |
| Text to speech (shared, on device) | `../SHARED/gamekit/src/com/mayank/gamekit/Speech.kt` |
| Sounds and music (generated) | `make_sounds.py … 141 440.0` |
| Icon (also the launcher icon), feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
