# Animal Doctor (GAME_26)

Treat a patient step by step (clean, bandage, medicine). Kotlin + Jetpack Compose, package `com.mayank.animaldoctor`,
minSdk 26, targetSdk 36. Free, AdMob only (child-directed), no account, offline.

| What | Where |
|---|---|
| Problems, steps, tools, visits, stars (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/animaldoctor/Logic.kt` |
| Clinic, patient drawn in code, tool tray, finish | `Game.kt` (+ shared `gamekit/Speech.kt`) |
| Sounds and music (generated) | `make_sounds.py … 261 349.23` |
| Icon (also the launcher icon), feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
