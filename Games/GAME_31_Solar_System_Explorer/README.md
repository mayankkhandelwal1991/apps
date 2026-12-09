# Solar System Explorer (GAME_31)

Put the eight planets on their paths around the Sun, hear a fact about each, then answer space questions.
Kotlin + Jetpack Compose, package `com.mayank.solarsystemexplorer`, minSdk 26, targetSdk 36. Free, AdMob only
(child-directed), no account, offline.

| What | Where |
|---|---|
| Planets, facts, questions, levels, mission rules, stars (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/solarsystemexplorer/Logic.kt` |
| Drawn Sun, planets (bands, rings, ice caps, storms), twinkling stars | `Space.kt` |
| Orbits, drag / tap placing, fact card, quiz, celebrations | `Game.kt` (+ shared `gamekit/Speech.kt`) |
| Sounds and music (generated) | `make_sounds.py … 311 349.23` |
| Icon (also the launcher icon), feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
