# Hidden Objects Fun: design

**Goal**: visual discrimination, attention, vocabulary, ages 3-8. No timer, no penalty for wrong taps.

## Levels
- Scene = level mod 8. Targets: 4 (level 1) up to 10; decoys: 5 up to 16; size: 15 % of the scene width down to 8.5 %.
- Placement is seeded per level (daily: by date) and never overlaps; targets are 4-10 different kinds and decoys
  never share a target's kind, so every find is unambiguous. Things are tilted up to ±25°.
- The strip at the bottom shows each target as a dark silhouette; found ones turn coloured with a tick.

## Finding
- Hit area = 0.75 × the thing's size (in scene widths), closest target wins. Found: pop sound rising in pitch,
  star burst, glow and green ring, name spoken (on-device TTS, only with Sound on).
- Missed taps: a white ripple and a soft tap, nothing else.
- Magnifier: 3 per level, rings the next unfound thing for 3.5 s. Stars: 0 hints = 3, 1 = 2, more = 1.

## Ads
Banner on the level list only. Interstitial only after a finished hunt (kit pacing). No rewarded ads.
