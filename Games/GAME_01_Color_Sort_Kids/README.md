# Color Sort Kids (GAME_01)

Calm colour-sorting puzzle for children. Kotlin + Jetpack Compose, package `com.mayank.colorsortkids`,
minSdk 26, targetSdk 36. Free, AdMob only (child-directed), no account, works offline.

| What | Where |
|---|---|
| Game code (levels, solver, screens) | `app/src/main/java/com/mayank/colorsortkids/` |
| Shared kit (menu, settings, sound, ads, parental gate, share / rate / more games) | `../SHARED/gamekit/` (compiled in) |
| Sounds and music (generated, original) | `app/src/main/res/raw/` from `../SHARED/tools/make_sounds.py` |
| Icon, feature graphic | `scripts/art.py` → `play/graphics/` |
| Store listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| Store screenshots (real gameplay on the USB phone) | `scripts/screenshots.sh` → `play/screenshots/` |
| AdMob setup | `admob/README.md` |
| Build, sign, release | `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |

```bash
. scripts/env.sh
./gradlew :app:testDebugUnitTest      # 150 levels solvable, rules, stars
./gradlew :app:installDebug           # play on the phone (test ads)
./gradlew :app:bundleRelease          # Play bundle (needs the upload key)
```
