# Tiny Chef World (GAME_10)

Cooking game: build the dish an animal customer orders. Kotlin + Jetpack Compose, package `com.mayank.tinychefworld`,
minSdk 26, targetSdk 36. Free, AdMob only (child-directed), no account, offline.

| What | Where |
|---|---|
| Dishes, ingredients, 30 levels + daily special, shift rules, stars (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/tinychefworld/Logic.kt` |
| Kitchen, customers, plate, grill, oven, checklist, tray (all drawn in code) | `Game.kt` |
| Shared kit (menu, levels, settings, sound, ads, parental gate, share / rate / more games) | `../SHARED/gamekit/` |
| Sounds and music (generated, original) | `app/src/main/res/raw/` (`make_sounds.py … 73 523.25`) |
| Icon, feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
