# Baby Piano Music (GAME_12)

Piano / xylophone / bells with singing animals and 10 follow-the-lights songs. Kotlin + Jetpack Compose,
package `com.mayank.babypianomusic`, minSdk 26, targetSdk 36. Free, AdMob only (child-directed), no account, offline.

| What | Where |
|---|---|
| Keys, instruments, 10 public-domain songs, follow logic, stars (pure Kotlin, unit-tested) | `app/src/main/java/com/mayank/babypianomusic/Logic.kt` |
| Home, free play, song book, song play, animals / keys / bars / bells drawn in code | `Game.kt` |
| Instrument notes (24, synthesised) | `scripts/notes.py` → `res/raw/note_*.wav` |
| Sound effects (generated) | `make_sounds.py … 121 523.25` (no background music: it would clash with playing) |
| Icon (also the launcher icon), feature graphic | `scripts/art.py` → `play/graphics/` |
| Listing, Play Console answers, privacy policy | `scripts/store.py` → `play/`, `web/privacy.html` |
| AdMob, release | `admob/README.md`, `docs/RELEASE.md`, `docs/PLAY_FIRST_RELEASE.md` |
| Design, tests | `docs/GAME_DESIGN.md`, `docs/TESTING.md` |
