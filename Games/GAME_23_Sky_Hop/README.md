# Sky Hop (GAME_23)

One-tap flyer through gentle gaps. Kotlin + Jetpack Compose, package `com.mayank.skyhop`, minSdk 26, targetSdk 36.
Free, AdMob only (child-directed), no account, offline.

| What | Where |
|---|---|
| Gaps, flight physics, soft bumps, berries, stars (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/skyhop/Logic.kt` |
| Frame loop, cloud columns, parallax, chick, rainbow nest | `Game.kt` (+ shared `gamekit/Speech.kt`) |
| Sounds and music (generated) | `make_sounds.py … 231 523.25` |
| Icon (also the launcher icon), feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
