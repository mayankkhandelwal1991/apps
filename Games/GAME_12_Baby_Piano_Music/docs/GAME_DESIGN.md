# Baby Piano Music: design

**Goal**: musical play, note names, rhythm and listening for ages 1-7.

## Free play
- 8 keys C4..C5 (Do Re Mi Fa So La Ti Do), each its own rainbow colour and animal (kitty, puppy, duck, froggy, cow,
  piggy, chick, bear). A note sounds on touch-down; each key handles its own finger, so chords work.
- Piano: key presses down, the animal opens its mouth and bounces. Xylophone: bars from long to short, wobble.
  Bells: hang from ropes and swing. A colourful note floats up from every press.
- Notes are synthesised (`scripts/notes.py`): piano (5 decaying partials), xylophone (1 / 3.9 / 9.2), bells (1 / 2.76 / 5.4).

## Songs
10 traditional tunes. The glowing key is next; the next 5 notes are shown as Do-Re-Mi chips; a dot per note shows
progress. Any key still plays (it's an instrument) but only the right one moves on; wrong keys shake and count.
The ear button plays the song with the keys lighting up (also once automatically the first time).
Stars: 0 wrong = 3, ≤ 1 per 8 notes = 2, else 1. Song of the day: one song per date.

## Ads
Banner on the home screen and song book only. Interstitial only after a finished song (kit pacing). No rewarded ads.
