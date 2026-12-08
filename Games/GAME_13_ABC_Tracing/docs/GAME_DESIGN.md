# ABC Tracing: design

**Goal**: letter / number formation, stroke order and phonics words for ages 3-7. No timer, no failing.

## Tracing
- Each glyph is a list of strokes in teaching order, sampled into checkpoints every 0.04 of the letter box.
- The finger must start at the green dot (with an arrow for direction). Each checkpoint reached moves the
  crayon on; up to 4 checkpoints may be skipped so fast fingers work, but jumping further does nothing.
- Wandering more than ~2× the tolerance from the path is a slip: soft error sound, the board wobbles, the line
  waits at the same spot. Lifting the finger keeps progress; starting again at the green dot restarts the line.
- After 4 s idle a star runs along the rest of the current line.
- Done: the letter glows rainbow, the picture pops in (A apple … Z zebra; numbers show that many stars),
  the phone's own text-to-speech says "A is for apple" (only if Sound is on; nothing is sent anywhere).
- Stars: no slips = 3, up to one slip per stroke = 2, else 1. Letter of the day from the date.

## Ads
Banner on the picker only. Interstitial only after a finished letter (kit pacing). No rewarded ads.
