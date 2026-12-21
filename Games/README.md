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
| 15 | Hidden Objects Fun | `com.mayank.hiddenobjectsfun` | Build ready, store kit done |
| 16 | Spot the Difference | `com.mayank.spotthedifference` | Build ready, store kit done |
| 17 | Maze Explorer | `com.mayank.mazeexplorer` | Build ready, store kit done |
| 18 | Dress Up Friends | `com.mayank.dressupfriends` | Build ready, store kit done |
| 19 | Little Garden | `com.mayank.littlegarden` | Build ready, store kit done |
| 20 | Fishing Fun | `com.mayank.fishingfun` | Build ready, store kit done |
| 21 | Mole Pop | `com.mayank.molepop` | Build ready, store kit done |
| 22 | Tower Stack | `com.mayank.towerstack` | Build ready, store kit done |
| 23 | Sky Hop | `com.mayank.skyhop` | Build ready, store kit done |
| 24 | Slide Puzzle | `com.mayank.slidepuzzle` | Build ready, store kit done |
| 25 | Simon Colors | `com.mayank.simoncolors` | Build ready, store kit done |
| 26 | Animal Doctor | `com.mayank.animaldoctor` | Build ready, store kit done |
| 27 | Shape Builder | `com.mayank.shapebuilder` | Build ready, store kit done |
| 28 | Mini Golf Kids | `com.mayank.minigolfkids` | Build ready, store kit done |
| 29 | Rocket Lander | `com.mayank.rocketlander` | Build ready, store kit done |
| 30 | Word Builder | `com.mayank.wordbuilder` | Build ready, store kit done |
| 31 | Solar System Explorer | `com.mayank.solarsystemexplorer` | Build ready, store kit done |
| 32 | Human Body Lab | `com.mayank.humanbodylab` | Build ready, store kit done |
| 33 | Animal Homes | `com.mayank.animalhomes` | Build ready, store kit done |
| 34 | World Map Explorer | `com.mayank.worldmapexplorer` | Build ready, store kit done |
| 35 | Dino Dig | `com.mayank.dinodig` | Build ready, store kit done |
| 36 | Sink or Float Lab | `com.mayank.sinkorfloat` | Build ready, store kit done |
| 37 | Circuit Builder | `com.mayank.circuitbuilder` | Build ready, store kit done |
| 38 | Food Chain | `com.mayank.foodchain` | Build ready, store kit done |
| 39 | Water Cycle Story | `com.mayank.watercycle` | Build ready, store kit done |
| 40 | Time Machine | `com.mayank.timemachine` | Build ready, store kit done |
| 41 | Monument Builder | `com.mayank.monumentbuilder` | Build ready, store kit done |
| 42 | Clock Master | `com.mayank.clockmaster` | Build ready, store kit done |
| 43 | Coin Shop | `com.mayank.coinshop` | Build ready, store kit done |
| 44 | Number Line Frog | `com.mayank.numberfrog` | Build ready, store kit done |
| 45 | Fraction Pizza | `com.mayank.fractionpizza` | Build ready, store kit done |
| 46 | Balance Scale | `com.mayank.balancescale` | Build ready, store kit done |
| 47 | Recycle Hero | `com.mayank.recyclehero` | Build ready, store kit done |
| 48 | Healthy Plate | `com.mayank.healthyplate` | Build ready, store kit done |
| 49 | Weather Maker | `com.mayank.weathermaker` | Build ready, store kit done |
| 50 | GK Quiz Adventure | `com.mayank.gkquiz` | Build ready, store kit done |
| 51 | Wiggle Out | `com.mayank.wiggleout` | Build ready, store kit done |
| 52 | Quilt Pop | `com.mayank.quiltpop` | Build ready, store kit done |
| 53 | Picnic Tiles | `com.mayank.picnictiles` | Build ready, store kit done |
| 54 | Harbor Hop | `com.mayank.harborhop` | Build ready, store kit done |
| 55 | Cosy Cats | `com.mayank.cosycats` | Build ready, store kit done |
| 56 | Macaron Stacks | `com.mayank.macaronstacks` | Build ready, store kit done |
| 57 | Word Blossom | `com.mayank.wordblossom` | Build ready, store kit done |
| 58 | Honey Hive Tycoon | `com.mayank.honeyhive` | Build ready, store kit done |
| 59 | Bubble Brigade | `com.mayank.bubblebrigade` | Build ready, store kit done |
| 60 | Comet Keeper | `com.mayank.cometkeeper` | Build ready, store kit done |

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
No sign-up, no in-app purchases, progress stays on the phone. Signing keys live in
`~/keystores/<game>/`, never in git. The AdMob IDs of all games are in `ads.json`, which the games also read online.
