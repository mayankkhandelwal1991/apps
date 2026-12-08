# Bubble Pop Friends: game design

**Goal**: free every chick (bubbles with a chick inside) before the bubbles run out. Portrait, ages 6+.

## Rules
- Grid: 12 rows, 9 / 8 bubbles per row (hex). The grid does not move down: no pressure, no "game over line".
- Touch to aim (dotted guide shows the exact path, including bounces off the side walls), lift to shoot.
- The bubble sticks where it touches; 3+ connected of its colour pop; anything no longer hanging from the top falls.
- A chick is freed when its bubble pops or falls.
- The next bubble is always a colour still on the board; tap it to swap with the loaded one.
- Out of bubbles → "Try again" or, only if a rewarded ad is ready, an optional "+5 bubbles" video.

## Levels
- 60 levels: 3 colours (1-8), 4 (9-30), 5 after; 4-8 filled rows; 2-10 chicks placed in the lower part of the pack.
- Bubbles come in clumps (half the time a bubble copies a neighbour's colour) so pops feel big.
- Shot limits from a bot (best of 120 angles, may swap): worst of 5 games × 2 + 4, between 15 and 45.
  A unit test checks the bot frees every chick on all 60 levels and 21 daily puzzles.
- Stars: 3 with ≥ 30 % of bubbles left, 2 with ≥ 10 %, else 1.

## Feedback
Shot bubble flies along the computed path; pops burst in rings and droplets with rising pitch; falling bubbles drop
with gravity; freed chicks flap upward; "Whoosh!" for 3+ drops, "Yay! Free!" for chicks; Ribbit's eyes follow the aim;
chicks in bubbles bob gently; shots badge turns red at 3 or fewer.

## Ads
Banner on menu and level map only. Interstitial after a level (Next / Levels), every 3rd, ≥ 2 min apart. Rewarded only
for the optional "+5 bubbles".
