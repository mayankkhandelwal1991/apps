# Animal Rescue Puzzle (GAME_07)

Rotate-the-path puzzle: build a road so a lost baby animal can walk home. Kotlin + Jetpack Compose, package
`com.mayank.animalrescuepuzzle`, minSdk 26, targetSdk 36. Free, AdMob only (child-directed), no account, offline.

| What | Where |
|---|---|
| Tiles, rotation, road search, level maker (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/animalrescuepuzzle/Logic.kt` |
| Meadow screen, turning tiles, gold roads, walk home, animals and house | `Game.kt` |
| Shared kit (menu, level map, settings, sound, ads, parental gate, share / rate / more games) | `../SHARED/gamekit/` |
| Sounds and music (generated, original) | `app/src/main/res/raw/` (`make_sounds.py … 37 349.23`) |
| Icon, feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| Store screenshots (real gameplay) | `scripts/screenshots.sh` → `play/screenshots/` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
