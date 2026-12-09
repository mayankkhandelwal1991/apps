# Human Body Lab (GAME_32)

Slide an X-ray lens over a cartoon child to find organs and bones, and hear what each one does.
Kotlin + Jetpack Compose, package `com.mayank.humanbodylab`, minSdk 26, targetSdk 36. Free, AdMob only
(child-directed), no account, offline.

| What | Where |
|---|---|
| Body parts (spots, clues, facts), levels, scan rules, stars (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/humanbodylab/Logic.kt` |
| Dressed child, X-ray organs (beating heart, breathing lungs) and bones | `Draw.kt` |
| Lens with handle, dwell-to-find, naming, reveal, hints | `Game.kt` (+ shared `gamekit/Speech.kt`) |
| Sounds and music (generated) | `make_sounds.py … 321 293.66` |
| Icon (also the launcher icon), feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
