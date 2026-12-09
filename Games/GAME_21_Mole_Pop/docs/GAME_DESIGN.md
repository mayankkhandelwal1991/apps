# Mole Pop: design

**Goal**: reaction and inhibition (tap moles, hold back on hedgehogs), ages 3-8. No lives, no game over.

## Rounds
- Each level is a seeded schedule of pops: hole, start time, how long it stays, kind. Never two things in one hole
  at once (unit-tested). The round ends when the schedule is over (yellow bar).
- 6 holes (levels 1-7), 9 (8-17), 12 (18-30). 14 → 29 pops; staying time 1.86 s → 0.85 s; gaps shrink; from level
  10 sometimes two pop together. Golden moles from level 3 (3 points), hedgehogs from level 5 (-1 point, "Ouch!").
- Stars = points / possible points: ≥ 80 % = 3, ≥ 50 % = 2, else 1. Daily round = level-15 rules with a date seed.

## Feel
Rise and sink take 200 ms; a boop shows a squeaky hammer, crossed eyes, a star burst and a floating "+1"; the pop
sound climbs in pitch with each boop.

## Ads
Banner on the level list only. Interstitial only after a finished round (kit pacing). No rewarded ads.
