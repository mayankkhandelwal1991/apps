# Spot the Difference: design

**Goal**: visual comparison and attention, ages 4-9. No timer, no penalty for wrong taps.

## Pictures
- Scene = level mod 6. 8 elements at level 1 up to 15; sky things (clouds, sun, birds, balloons, butterflies) stay in
  the top part. Elements never overlap. Seeded per level; the daily puzzle by date.
- 3 differences at level 1, one more every 6 levels, up to 7. Each is one of: COLOR (one of six strong colours),
  GONE, BIGGER (×1.35), FLIP (only for things that look different mirrored: car, bird, fish, boat), EXTRA (a new
  thing in an empty spot of the bottom picture). Unit tests check that each difference really changes its spot and
  that nothing else differs.

## Playing
Tap either picture; hit area = max(difference radius, 7 % of the width) × 1.15. Found: rings on both pictures, a
dot in the counter turns green, the count is spoken. Misses: a small red cross that fades. Light bulb: 3 per level;
stars 0 hints = 3, 1 = 2, more = 1.

## Ads
Banner on the level list only. Interstitial only after a finished puzzle (kit pacing). No rewarded ads.
