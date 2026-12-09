# Sky Hop: design

**Goal**: timing and rhythm with a single tap, ages 4-9. No crash, no game over.

## Flight
- Gravity 1.15 sky-heights/s², flap sets the speed to -0.52, falling is capped at 0.75. The ceiling stops the chick;
  the grass bounces it back up.
- Gaps every 0.7 screen widths. Gap height 0.46 → 0.30, gap centre moves at most 0.12-0.25 between gaps (unit-tested
  reachable), speed 0.225 → 0.36 screens/s, 8 → 30 gaps.
- Touching a cloud is a soft bump: the chick is nudged back into the gap and keeps flying, the column squishes,
  +1 bump. A gap passed without a bump gives a berry. Stars: 0 bumps = 3, ≤ 2 = 2, else 1.
- Nothing moves until the first tap. Unit tests fly every level with a simple pilot and no bumps, and show that never
  tapping still reaches the nest.

## Ads
Banner on the level list only. Interstitial only after a finished flight (kit pacing). No rewarded ads.
