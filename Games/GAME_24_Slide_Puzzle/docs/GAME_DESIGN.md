# Slide Puzzle: design

**Goal**: spatial planning, ages 4-9. No timer, no failing.

## Puzzles
- Shuffled by random legal moves from the solved picture (never undoing the last move), so every puzzle is
  solvable; the shuffle backwards is a solution (unit-tested on every level, and used by the device tests).
- Levels 1-10: 3×3, 8 → 26 shuffle moves. 11-20: 3×3, 22 → 40. 21-30: 4×4, 33 → 60. Picture = level mod 10. Daily
  puzzle: 3×3, 24 moves, date seed.
- Tap a tile in the gap's row or column: it and the tiles between slide one step. Each moved tile is a move.
  Stars: moves ≤ 2× shuffle = 3, ≤ 4× = 2, else 1.

## Helpers and feel
Numbers on (levels 1-3 start with them on), peek (1.5 s), spring slides, the gaps close and the last piece fades in
when solved, then the picture keeps moving under the confetti.

## Ads
Banner on the level list only. Interstitial only after a finished puzzle (kit pacing). No rewarded ads.
