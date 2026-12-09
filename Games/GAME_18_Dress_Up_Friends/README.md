# Dress Up Friends (GAME_18)

Dress an animal friend for the day's weather or event. Kotlin + Jetpack Compose, package `com.mayank.dressupfriends`,
minSdk 26, targetSdk 36. Free, AdMob only (child-directed), no account, offline.

| What | Where |
|---|---|
| Wardrobe (36 items), themes, outfits, challenges, stars (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/dressupfriends/Logic.kt` |
| Friends, every item and the 6 animated backdrops, drawn in code | `Draw.kt` |
| Stage, checklist, tabs, wardrobe, Ready / hint | `Game.kt` (+ shared `gamekit/Speech.kt`) |
| Sounds and music (generated) | `make_sounds.py … 181 392.0` |
| Icon (also the launcher icon), feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
