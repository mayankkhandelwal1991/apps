# Weather Maker (GAME_49)

Turn sun, cloud and wind dials to make eight kinds of weather; choose what to take for the weather.
Kotlin + Jetpack Compose, package `com.mayank.weathermaker`, minSdk 26, targetSdk 36. Free, AdMob only
(child-directed), no account, offline.

| What | Where |
|---|---|
| Weather rules from three dials, recipes, gear, tasks, stars (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/weathermaker/Logic.kt` |
| Animated scene (sky, sun, drifting clouds, rain, snow, wind, fog, lightning, rainbow, house, bending tree), dials | `Game.kt` (+ shared `gamekit/Speech.kt`) |
| Sounds: generated set (`make_sounds.py … 491 329.63`) + chime, wind, rain and thunder (`scripts/weather_sounds.py`) | `app/src/main/res/raw` |
| Icon (also the launcher icon), feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
