# Brainy Kids Academy (GAME_04)

Maths, memory and pattern games for children, hosted by Professor Hoot the owl. Kotlin + Jetpack Compose,
package `com.mayank.brainykidsacademy`, minSdk 26, targetSdk 36. Free, AdMob only (child-directed), no account, offline.

| What | Where |
|---|---|
| Questions, memory boards, stars (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/brainykidsacademy/Logic.kt` |
| Screens and animations | `Game.kt`; drawn pictures and the owl in `Art.kt` |
| Shared kit (menu, settings, sound, ads, parental gate, share / rate / more games) | `../SHARED/gamekit/` |
| Sounds and music (generated, original) | `app/src/main/res/raw/` (`make_sounds.py … 4 440`) |
| Icon, feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| Store screenshots (real gameplay on the USB phone) | `scripts/screenshots.sh` → `play/screenshots/` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |

```bash
. scripts/env.sh
./gradlew :app:testDebugUnitTest      # every question has one right answer, maths is correct
./gradlew :app:installDebug           # play on the phone (test ads)
./gradlew :app:bundleRelease          # Play bundle (needs the upload key)
```
