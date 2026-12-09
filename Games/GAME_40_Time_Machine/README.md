# Time Machine (GAME_40)

Put moments in history in order on a timeline; each right placement "time travels" to a fact.
Kotlin + Jetpack Compose, package `com.mayank.timemachine`, minSdk 26, targetSdk 36. Free, AdMob only
(child-directed), no account, offline.

| What | Where |
|---|---|
| Moments (years, facts), level picks, insertion rules, stars (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/timemachine/Logic.kt` |
| Time machine drawing, vertical timeline with gaps, warp overlay | `Game.kt` (+ shared `gamekit/Speech.kt`) |
| Sounds: generated set (`make_sounds.py … 401 233.08`) + time warp (`scripts/time_sounds.py`) | `app/src/main/res/raw` |
| Icon (also the launcher icon), feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
