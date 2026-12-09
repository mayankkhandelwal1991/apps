# Fishing Fun: design

**Goal**: attributes (colour, pattern, size), reading an order, counting down, ages 3-7. No timer.

## Orders
- Levels 1-10: colours. 11-20: patterns (striped, spotty) mixed with colours. 21-30: size + colour ("big blue").
- 1 kind at first, up to 3 kinds (every 6 levels); 1-3 of each. Daily catch = level-16 rules with a date seed.

## Pond
- 5 + level/5 fish (max 10) in 5 lanes, both directions, speed grows with the level. After each right catch a new
  fish swims in, and the pond is topped up so there is always at least one fish of every kind still wanted
  (unit-tested over every level). From level 4 there is one old boot.
- Tap a fish: the hook drops (450 ms). Right fish: reeled up into the bucket, count spoken. Not on the card: it is
  put back with a splash (+1 mistake). Boot: comes up, "silly!" (+1 mistake). Stars: 0 mistakes = 3, ≤2 = 2, else 1.

## Ads
Banner on the level list only. Interstitial only after a finished pond (kit pacing). No rewarded ads.
