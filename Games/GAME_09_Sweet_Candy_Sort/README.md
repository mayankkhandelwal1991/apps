# Sweet Candy Sort (GAME_09)

Candy factory: catch candies from a conveyor belt and put each into the matching jar. Kotlin + Jetpack Compose,
package `com.mayank.sweetcandysort`, minSdk 26, targetSdk 36. Free, AdMob only (child-directed), no account, offline.

Not the same game as 01 Color Sort Kids (tube pouring): this one is real-time catching and matching on a belt.

| What | Where |
|---|---|
| Levels (30 + daily), belt engine, drops, misses, stars (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/sweetcandysort/Logic.kt` |
| Candy machine, belt, chute, jars with lids, candies, drag / tap, fly-in, tutorial hand | `Game.kt` |
| Shared kit (menu, levels, settings, sound, ads, parental gate, share / rate / more games) | `../SHARED/gamekit/` |
| Sounds and music (generated, original) | `app/src/main/res/raw/` (`make_sounds.py … 95 554.37`) |
| Icon, feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
