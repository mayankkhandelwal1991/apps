# Color Echo: design

**Goal**: sequence memory and listening, ages 3-8. No timer, no failing.

## Songs
- Each level has a fixed song (seeded); the daily song uses the date. No bird three times in a row.
- Round k: the birds sing the first k notes, then the child echoes them. Round done → one more note.
- Levels 1-6: 3 birds; 7-15: 4; 16-23: 5; 24-30: 6. Song length 3 → 10 notes. Note speed 708 ms → 380 ms.
- Wrong bird: "Oops!", the birds shake, and the same round is sung again. Stars: 0 oops = 3, ≤2 = 2, else 1.
- Taps while the birds sing are ignored. Replay button sings the round again.

## Feel
Every bird has a colour and a pentatonic bell note (C D E G A C, generated). Birds hop and open their beaks with a
music note when singing; all flap when the song is done, with confetti.

## Ads
Banner on the level list only. Interstitial only after a finished song (kit pacing). No rewarded ads.
