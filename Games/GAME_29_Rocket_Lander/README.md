# Rocket Lander (GAME_29)

Tap or hold thrust to land gently on pads. Kotlin + Jetpack Compose, package `com.mayank.rocketlander`, minSdk 26,
targetSdk 36. Free, AdMob only (child-directed), no account, offline.

| What | Where |
|---|---|
| Pads, wind, fixed-step flight physics, landings, autopilot, stars (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/rocketlander/Logic.kt` |
| Space scene, rocket, aliens, one-finger controls, frame loop | `Game.kt` (+ shared `gamekit/Speech.kt`) |
| Sounds and music (generated) | `make_sounds.py … 291 246.94` |
| Icon (also the launcher icon), feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
