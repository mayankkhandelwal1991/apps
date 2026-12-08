# Sweet Candy Sort: design

**Goal**: colour / shape matching with gentle timing, ages 3-7. Changed on 2026-12-08 from tube sorting (which
duplicated 01 Color Sort Kids) to a conveyor belt.

## Play
- A candy machine drops candies on the left; the belt carries them right. Drag a candy to a jar, or tap candy then jar.
  A held candy stops moving.
- Each colour has its own shape (swirl, star, wrapped, heart, lollipop); jar labels show that candy.
- Right jar: candy flies in with a spin, jar counter goes up; full jar: lid drops on with sparkles.
- Wrong jar: candy shakes and goes back to the belt, the jar wobbles (counted as a slip).
- Candy reaching the end slides down the chute and is made again later (counted as a slip, once a tip
  "It will come round again"). Candies are only made for colours still needed.
- Candies near the end pulse gently. Level 1 shows a dotted path and a hand from the first candy to its jar.

## Levels
| Levels | Jars | Candies per jar |
|---|---|---|
| 1-5 | 2 | 3 |
| 6-15 | 3 | 3-5 |
| 16-30 | 4 | 5-7 |
Belt speed 0.089 → 0.205 belt lengths/s, new candy every 2.3 → 1.4 s, rainbow candies (any jar) from level 10.
Stars: 0 slips = 3, ≤ 3 = 2, else 1. Daily treat: level-14 settings with the date as seed.

## Ads
Banner on the menu and level list only. Interstitial only after a level (kit pacing: every 3rd, ≥ 2 min apart). No rewarded ads.
