# Mini Golf Kids: design

**Goal**: aiming and estimating force, ages 4-9. No timer, no failing, no stroke limit.

## Holes
- Course 10×16 units. 10 base courses (straight, bumper, dogleg, sand trap, zigzag, pinball, gate, island,
  corridor, bumper ring). Levels 1-10 base, 11-20 mirrored, 21-30 mirrored + a sand strip (par +1). Daily: date.
- Physics in fixed 1/120 s steps (same putt, same roll on any phone; unit-tested with uneven frames): rolling
  slow-down 4.5 u/s² (sand 14), walls bounce at 0.8, bumpers reflect and boost ×1.1 + 1, slow balls near the hole are
  pulled in, the ball drops if it reaches the hole under 7 u/s. Max putt 16 u/s.
- Pull back anywhere: putt = pull × 4 u/s per unit, opposite the pull. Under 1 u/s does nothing.
- Stars: putts ≤ par = 3, ≤ par + 2 = 2, else 1. Every hole is unit-tested to be sinkable by the shot finder within
  par + 2.
- The light bulb (after 2 putts) shows the shot finder's putt as a dotted gold line.

## Feel
Smiling ball that looks where it rolls, dotted aim arrow turning green → red with power, waving flag, bumper flash,
thud on walls, the ball shrinks into the hole, "Hole in one!".

## Ads
Banner on the level list only. Interstitial only after a finished hole (kit pacing). No rewarded ads.
