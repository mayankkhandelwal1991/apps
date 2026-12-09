# Hidden Objects Fun (GAME_15)

Look-and-find game: 8 animated scenes, 20 things, 40 levels + daily hunt. Kotlin + Jetpack Compose,
package `com.mayank.hiddenobjectsfun`, minSdk 26, targetSdk 36. Free, AdMob only (child-directed), no account, offline.

| What | Where |
|---|---|
| Levels, placement without overlaps, tapping, hints, stars (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/hiddenobjectsfun/Logic.kt` |
| The 20 things (also as silhouettes) | `Items.kt` |
| 8 animated scenes | `Scenes.kt` |
| Hunt screen, to-find strip, magnifier, spoken names | `Game.kt` (+ shared `gamekit/Speech.kt`) |
| Sounds and music (generated) | `make_sounds.py … 151 349.23` |
| Icon (also the launcher icon), feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
