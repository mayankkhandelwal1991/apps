# Fruit Match Mania: game design

**Goal**: collect the fruits shown at the top (1-3 kinds) before the moves run out. Portrait, 7 × 8 board, ages 6+.

## Rules
- Swap two neighbouring fruits by swiping, or by tapping one and then its neighbour.
- A swap must make a line of 3+; otherwise the fruits swap back and **no move is used**.
- Lines clear, fruits above fall, new fruits drop in from the top; new lines clear automatically (cascades).
- Line of 4 → striped fruit (clears its column if the line was horizontal, its row if vertical). Line of 5 → rainbow
  fruit; swapping a rainbow with any fruit clears every fruit of that kind (two rainbows: the whole board).
- No possible move left → automatic shuffle.
- Out of moves → "Try again" (restart) or, only if a rewarded ad is ready, an optional "+5 moves" video.

## Levels
- 60 levels: 4 fruit kinds (1-12), 5 kinds after; 1 goal (1-6), 2 goals (7-30), 3 goals after.
- Move limits are calibrated by a greedy bot (5 different refills per level, limit = worst × 1.5 + 3, at least 15)
  and a unit test checks the bot wins every level and 31 daily puzzles.
- Stars: 3 with ≥ 30 % of moves left, 2 with ≥ 10 %, else 1. A level opens when the previous has a star.
- Daily fruit: 3 goals, 5 kinds, 26 moves, same for everybody that day.

## Juice (feedback)
Fruits fall with a springy bounce, selected fruit grows and smiles, cleared fruits spin away with a juice splash,
combo text ("Sweet!", "Juicy!", "Fruity!", "Fruitastic!") with rising pop pitch, goal counters bounce and tick,
moves badge pulses red at 3 or fewer. Idle 5 s → two fruits of a good swap wiggle.

## Ads
Banner on the menu and level map only. Interstitial after a level (Next / Levels), every 3rd, ≥ 2 min apart.
Rewarded: only the optional "+5 moves" after running out; never required.

## Art and sound
Six original cartoon fruits drawn in code (strawberry, orange, lemon, grapes, green apple, blueberry) with faces;
sounds and music generated (`make_sounds.py`, seed 11).
