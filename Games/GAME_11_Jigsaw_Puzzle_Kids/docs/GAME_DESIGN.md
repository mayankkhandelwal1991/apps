# Jigsaw Puzzle Kids: design

**Goal**: spatial reasoning and fine motor skills, ages 3-8. No timer, no failing.

## Puzzle
- The picture (one of 12 scenes drawn in code) is rendered once and each piece is clipped from it with a real
  jigsaw outline: every inner edge is a knob on one side and a hole on the other.
- Pieces wait shrunk in a tray under the board (2 rows, 3 rows above 12 pieces), grow when picked up, snap in when
  dropped within 0.35 piece of their place (pop sound rising in pitch + star burst).
- Faint "ghost" picture on the board (eye button, remembered) and dashed piece outlines.
- After 8 s without progress one piece wiggles and its outline turns gold.
- Done: the live, animated version of the picture scales in, confetti, then the result panel.

## Levels
4 pieces (1-3), 6 (4-7), 9 (8-12), 12 (13-18), 16 (19-24), 20 (25-30); pictures cycle through all 12.
Stars: no wrong drops on the board = 3, up to half the piece count = 2, else 1 (drops in the tray never count).
Daily puzzle: level-14 size, picture and cut from the date.

## Ads
Banner on the menu and level list only. Interstitial only after a finished puzzle (kit pacing). No rewarded ads.
