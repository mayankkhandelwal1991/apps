# Fruit Match Mania (GAME_03)

Match-three with smiling fruit. Kotlin + Jetpack Compose, package `com.mayank.fruitmatchmania`, minSdk 26,
targetSdk 36. Free, AdMob only (child-directed), no account, offline.

| What | Where |
|---|---|
| Board, matches, specials, cascades, levels (pure Kotlin, unit-tested with a bot player) | `app/src/main/java/com/mayank/fruitmatchmania/Logic.kt` |
| Screen, swipe / tap input, falling and popping animations | `Game.kt`; fruit drawings in `Art.kt` |
| Shared kit (menu, level map, settings, sound, ads, parental gate, share / rate / more games) | `../SHARED/gamekit/` |
| Sounds and music (generated, original) | `app/src/main/res/raw/` (`make_sounds.py … 11 523.25`) |
| Icon, feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| Store screenshots (real gameplay) | `scripts/screenshots.sh` → `play/screenshots/` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |

Move limits are calibrated: `CALIBRATE=1 ./gradlew :app:testDebugUnitTest --tests '*calibrate*' --rerun-tasks`
prints a new `MOVES` table after goal changes.
