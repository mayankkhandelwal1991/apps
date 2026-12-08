# Tiny Chef World: design

**Goal**: sequencing and following a picture recipe, ages 3-8. No timer, no failing.

## A day (level)
- 3 to 6 customers (Bear, Kitty, Bunny, Panda, Fox, Froggy; never the same twice in a row) walk in with an order bubble.
- The recipe row shows each step; the next step glows. Tap ingredients in order: each drops onto the plate with a bounce.
- Patty: 1 s on the grill (raw → brown, steam). Pizza: 1.2 s in the oven after the last topping, comes out with a golden crust.
- Wrong ingredient: the button shakes, a soft sound, counted as a mistake; nothing else happens.
- After 5 s without a tap the right ingredient wiggles.
- Served: plate slides to the customer, happy face and hearts, coins; next customer walks in.

## Levels
| Days | Dishes | Customers |
|---|---|---|
| 1-5 | burgers | 3 |
| 6-10 | pizza | 3-4 |
| 11-15 | ice cream | 4 |
| 16-30 | all mixed | 4-6 |
Extras per order grow within each block (1-4). Burgers can get a second patty. Daily special: 5 mixed orders from the date.
Stars: 0 mistakes = 3, at most one per order = 2, else 1. Day N+1 unlocks after day N.

## Ads
Banner on the menu and day list only. Interstitial only between days (kit pacing: every 3rd, ≥ 2 min apart). No rewarded ads.
