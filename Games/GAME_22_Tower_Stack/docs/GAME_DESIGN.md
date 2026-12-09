# Tower Stack: design

**Goal**: timing and hand-eye coordination, ages 4-9. No game over.

## Stacking
- The block swings on a sine path; its amplitude is limited so it never leaves the screen (unit-tested), and it
  alternates the side it starts from.
- Tap anywhere: the block drops onto the tower. Within 4 % of the top block's width = Perfect (the next block gets
  0.02 wider, up to the starting width). Otherwise the overhang is cut off and tumbles away. Less than 6 % overlap =
  miss: the block falls, the height stays, +1 miss.
- Level n: 5 → 24 blocks, start width 0.56 → 0.38, swing period 3 s → 1.35 s. Stars: 0 misses = 3, ≤ 2 = 2, else 1.

## Feel
Landing squash (220 ms), cut pieces spin as they fall, the camera eases up, the sky darkens to stars after about 20
blocks, a flag and a happy wobble at the end.

## Ads
Banner on the level list only. Interstitial only after a finished tower (kit pacing). No rewarded ads.
