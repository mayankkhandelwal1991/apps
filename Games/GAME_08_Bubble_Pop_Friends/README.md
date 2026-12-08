# Bubble Pop Friends (GAME_08)

Bubble shooter: aim, pop three of a colour, free the chicks. Kotlin + Jetpack Compose, package
`com.mayank.bubblepopfriends`, minSdk 26, targetSdk 36. Free, AdMob only (child-directed), no account, offline.

| What | Where |
|---|---|
| Hex grid, flight path with wall bounces, snapping, pops, drops, levels (pure Kotlin, bot-tested) | `app/src/main/java/com/mayank/bubblepopfriends/Logic.kt` |
| Screen, aiming, shot flight, pop / fall / chick effects, Ribbit the frog | `Game.kt` |
| Shared kit (menu, level map, settings, sound, ads, parental gate, share / rate / more games) | `../SHARED/gamekit/` |
| Sounds and music (generated, original) | `app/src/main/res/raw/` (`make_sounds.py … 23 392`) |
| Icon, feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| Store screenshots (real gameplay) | `scripts/screenshots.sh` → `play/screenshots/` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |

Shot limits: `CALIBRATE=1 ./gradlew :app:testDebugUnitTest --tests '*calibrate*' --rerun-tasks` prints a new `SHOTS` table.
