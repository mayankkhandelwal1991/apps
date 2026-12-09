# Monument Builder (GAME_41)

Build eight world monuments piece by piece from the ground up, then name their country.
Kotlin + Jetpack Compose, package `com.mayank.monumentbuilder`, minSdk 26, targetSdk 36. Free, AdMob only
(child-directed), no account, offline.

| What | Where |
|---|---|
| Monuments as polygon parts with supports, levels (numbers, quiz, decoy), build rules, stars (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/monumentbuilder/Logic.kt` |
| Building site, textured parts, drop animation, flag, tray, country quiz | `Game.kt` (+ shared `gamekit/Speech.kt`) |
| Sounds: generated set (`make_sounds.py … 411 311.13`) + stone thud (`scripts/build_sounds.py`) | `app/src/main/res/raw` |
| Icon (also the launcher icon), feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
