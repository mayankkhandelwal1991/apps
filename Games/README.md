# Games

Ten original, free Android games for children and families, each an **independent Gradle project**
(build, sign and publish each one on its own). Kotlin + Jetpack Compose (2D drawn in Compose Canvas);
the same Play tooling as the other apps in this repository.

| # | Game | Package | Status |
|---|---|---|---|
| 01 | Color Sort Kids | `com.mayank.colorsortkids` | Build ready, store kit done |
| 02 | Happy Pet World | `com.mayank.happypetworld` | Build ready, store kit done |
| 03 | Fruit Match Mania | `com.mayank.fruitmatchmania` | Build ready, store kit done |
| 04 | Brainy Kids Academy | `com.mayank.brainykidsacademy` | Build ready, store kit done |
| 05 | Little Car Racing | `com.mayank.littlecarracing` | Build ready, store kit done |
| 06 | Magic Drawing Kids | `com.mayank.magicdrawingkids` | Build ready, store kit done |
| 07 | Animal Rescue Puzzle | `com.mayank.animalrescuepuzzle` | Build ready, store kit done |
| 08 | Bubble Pop Friends | `com.mayank.bubblepopfriends` | Build ready, store kit done |
| 09 | Sweet Candy Sort | `com.mayank.sweetcandysort` | Build ready, store kit done |
| 10 | Tiny Chef World | `com.mayank.tinychefworld` | Build ready, store kit done |
| 11 | Jigsaw Puzzle Kids | `com.mayank.jigsawpuzzlekids` | Build ready, store kit done |
| 12 | Baby Piano Music | `com.mayank.babypianomusic` | Build ready, store kit done |
| 13 | ABC Tracing | `com.mayank.abctracing` | Build ready, store kit done |
| 14 | Dot to Dot Pictures | `com.mayank.dottodotpictures` | Build ready, store kit done |
| 15 | Hidden Objects Fun | `com.mayank.hiddenobjectsfun` | Planned |
| 16 | Spot the Difference | `com.mayank.spotthedifference` | Planned |
| 17 | Maze Explorer | `com.mayank.mazeexplorer` | Planned |
| 18 | Dress Up Friends | `com.mayank.dressupfriends` | Planned |
| 19 | Little Garden | `com.mayank.littlegarden` | Planned |
| 20 | Fishing Fun | `com.mayank.fishingfun` | Planned |
| 21 | Mole Pop | `com.mayank.molepop` | Planned |
| 22 | Tower Stack | `com.mayank.towerstack` | Planned |
| 23 | Sky Hop | `com.mayank.skyhop` | Planned |
| 24 | Slide Puzzle | `com.mayank.slidepuzzle` | Planned |
| 25 | Simon Colors | `com.mayank.simoncolors` | Planned |
| 26 | Animal Doctor | `com.mayank.animaldoctor` | Planned |
| 27 | Shape Builder | `com.mayank.shapebuilder` | Planned |
| 28 | Mini Golf Kids | `com.mayank.minigolfkids` | Planned |
| 29 | Rocket Lander | `com.mayank.rocketlander` | Planned |
| 30 | Word Builder | `com.mayank.wordbuilder` | Planned |

Live status: `RELEASE_TRACKER/*.csv`. Plan and rules: `MASTER_PROJECT_PLAN.md`.

## Shared parts
- `SHARED/gamekit/` — Kotlin compiled into every game (`sourceSets.main.java.srcDir`):
  menu shell (splash, menu, settings, help, exit dialog), saved progress, sound + music, AdMob (child-directed),
  parental gate, **Share, Rate us, More games**.
- `SHARED/tools/make_sounds.py` — original synthesized sound effects + a music loop per game.
- `SHARED/tools/store_kit.py` — listing, Play Console answers (Families, AdMob data safety), privacy policy, first-release guide.

## Every game has
`app/` (code), `scripts/` (art, store kit, screenshots, upload key), `play/` (listing, graphics, screenshots,
data-safety), `admob/README.md`, `docs/` (design, testing, release), `web/privacy.html` (GitHub Pages).
No sign-up, no in-app purchases, progress stays on the phone. Signing keys and AdMob IDs live in
`~/keystores/<game>/`, never in git.
