# Rocket Lander: design

**Goal**: timing and fine control, ages 4-9. No timer, no crashes, no failing.

## Flights
- Space 10×16 units, ground at 15. Gravity 2.2 u/s², engine 4.6 up, steering 2.6 sideways while the engine is on
  (finger in the left or right third), light air drag. Fixed 1/120 s physics steps (unit-tested).
- Landing: feet touch a pad (or the ground) at ≤ the safe speed (3.2 on levels 1-5, then 2.6) and slow sideways →
  lands. Faster → "Boing!": bounces back up, counts a bump. Pillars nudge the rocket aside (a bump).
- Deliver in order: the target pad's alien waves and a yellow arrow bobs over it. Levels 1-5 one pad (wide),
  6-20 two, 21-30 three with the last one sliding. Wind from level 13. Daily: date seed.
- Stars: 0 bumps = 3, ≤2 = 2, else 1. An autopilot (unit-tested to deliver every level with ≤1 bump) proves each
  level is fair; device tests fly by following it.

## Feel
Rocket with a face, flickering flame and engine rumble, tilts when steering, squashes on a bump; aliens cheer and
hold their parcel; stars twinkle, wind streaks, confetti at the end.

## Ads
Banner on the level list only. Interstitial only after a finished flight (kit pacing). No rewarded ads.
