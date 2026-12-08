# Brainy Kids Academy: game design

**Goal**: short, cheerful practice of early maths and thinking skills. Ages 4-10, portrait, one finger.

## Lessons (5) × levels (3)
| Lesson | Easy | Medium | Hard |
|---|---|---|---|
| Counting | 1-5 pictures, 3 answers | 3-10 | 8-20 |
| Plus & Minus | up to 10, with pictures | up to 20 | 20-100 |
| Times & Share | ×2, ×5, ×10 | tables 2-10 | tables + exact division |
| Memory | 3 pairs | 6 pairs | 8 pairs |
| Patterns | AB pictures | ABC / AAB / ABB, by picture or colour | ABCB / AABC / ABCD, skip counting (2s, 3s, 5s, 10s, back in 2s) |

- 10 questions per lesson, new random questions every time, never the same question twice in a lesson.
  Wrong options are believable (neighbouring numbers, neighbouring table products) but there is always exactly one right one (unit-tested).
- Medium opens after Easy has a star, Hard after Medium.
- Stars: 3 = at most 1 wrong tap in 10, 2 = at most 3, else 1. Memory: 3 = at most one miss per pair, 2 = two per pair.
- Daily quiz: 10 mixed questions (counting, plus & minus, times, patterns), the same for everyone that day.

## Feedback (never punishing)
- Right: bubble turns green and bounces, sparkles burst, rising chime, owl hops and flaps ("Great job!"), next question after ~1 s.
- Wrong: row shakes, that bubble greys out, soft buzz, owl tilts ("Almost! Look again."); the child simply picks again.
- Lesson end: owl cheers, stars drop in one by one with chimes, confetti.
- Progress dots on top: green = right first time, orange = needed another try.

## Screens
Splash → Menu (Play, Daily quiz, Settings, Help, More games, Rate us, Share) → Pick a lesson (5 cards with stars)
→ Level picker (Easy / Medium / Hard, locks) → Lesson or Memory board → Result. Back in a lesson = Pause.

## Ads
Banner only on the menu and the lesson list. Interstitial only after a lesson (Next level / Lessons), every 3rd, ≥ 2 min apart.

## Art and sound
Everything is drawn in code (owl, apples, stars, balloons, fish, flowers, cars, hearts, balls) or generated
(`make_sounds.py`, own tune seed 4). No third-party art or audio. Professor Hoot is an original character.
