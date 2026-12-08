# Little Car Racing (GAME_05)

Gentle three-lane racer for young kids. Kotlin + Jetpack Compose, package `com.mayank.littlecarracing`, minSdk 26, targetSdk 36.
Free, AdMob only (child-directed), no account, offline.

| What | Where |
|---|---|
| Tracks (30 + daily), race rules, best-coins solver, stars, garage (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/littlecarracing/Logic.kt` |
| Road, scenery, car, coins, cones, puddles, boosts, countdown, finish (drawn in code) | `Game.kt` |
| Shared kit (menu, levels, settings, sound, ads, parental gate, share / rate / more games) | `../SHARED/gamekit/` |
| Sounds and music (generated, original) | `app/src/main/res/raw/` (`make_sounds.py … 84 392.0`) |
| Icon, feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
