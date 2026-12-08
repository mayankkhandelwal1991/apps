# Little Car Racing: design

**Goal**: a calm, no-fail racing game for ages 3-8 (left / right decisions, timing).

## Race
- 3 lanes, top-down road scrolling down; the car stays near the bottom. Tap left / right half, swipe, or arrow buttons.
- Coins (runs of 3-6 in one lane), cones (slow to half speed for 1 s, wobble), puddles (0.8 s spin + splash),
  boost pads (×1.6 for 1.5 s, speed lines). Nothing stops the race.
- Obstacle rows are at least 4 rows apart and never block all lanes; coins never sit next to an obstacle in their lane.
- 3-2-1-GO countdown, finish line with flags, confetti.

## Levels
Length 114 → 230 rows, speed 4.3 → 6.3 rows/s (about 25-35 s a race). Puddles from race 4, double obstacles from race 8.
Stars: ≥ 80 % of coins = 3, ≥ 50 % = 2, finishing = 1. A unit test proves 3 stars are reachable on every race
(dynamic programming over lanes, one lane change per row). Daily race uses race-15 difficulty with the date as seed.

## Garage
Zippy (free), Bluey 12 ★, Sunny 30 ★, Minty 50 ★, Grape 70 ★.

## Ads
Banner on the menu and race list only. Interstitial only after a race (kit pacing: every 3rd, ≥ 2 min apart). No rewarded ads.
