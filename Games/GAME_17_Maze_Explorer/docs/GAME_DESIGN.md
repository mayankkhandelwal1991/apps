# Maze Explorer: design

**Goal**: planning, spatial reasoning and fine motor control, ages 3-8. No timer, no failing.

## Mazes
- Seeded depth-first-search mazes: every cell reachable, exactly one route between any two cells (unit-tested:
  openings = cells − 1, walls agree from both sides, outer edge closed).
- Size grows every 6 levels: 4×5 → 10×13. Start top-left, treat bottom-right. Hero / treat / colours change every 8
  levels (mouse-cheese, bunny-carrot, bee-flower, puppy-bone, penguin-fish). Daily maze by date.
- 3 stars on cells off the way home when possible, so collecting them means exploring.

## Moving
- Drag: the hero steps toward the cell under the finger when it is next door and open (up to 3 steps per event,
  trying the other axis if the first is a wall). Arrow pad for children who prefer buttons. Bumping a wall: a
  soft sound, nothing else.
- Footprints show the way taken; stepping back removes the last one.
- Light bulb: the next 4 cells of the way home glow. Rating = stars collected, at least 1.

## Ads
Banner on the level list only. Interstitial only after a finished maze (kit pacing). No rewarded ads.
