# World Map Explorer: game design

**Goal:** a child learns where the continents and oceans are, which animals live where, and where famous places are.

## Play
1. The card asks a question with a picture (a globe, an animal, or a drawn landmark). It is also read out.
2. The child taps the map. The little plane flies there with a dotted trail.
3. Right place: it glows, a stamp drops into the passport, and a fact is shown and read out. Then the next question.
4. Wrong place: "That's Asia. Try again!" (the place it landed on glows). A mistake is counted.

## The map
Simplified continent outlines (longitude / latitude polygons in `Logic.kt`), stretched to fit a phone. Water is
divided into the five oceans by simple rules (Arctic above 66°N, Southern below 58°S, Indian / Atlantic / Pacific by
longitude bands). Unit tests check every pin and ten known spots. The listing says the map is simplified.

## Levels (30 + daily), 5 questions each
| Journeys | Questions |
|---|---|
| 1-3 | the seven continents, names shown on the map |
| 4-5 | the seven continents |
| 6-10 | continents, three oceans, animals |
| 11-20 | everything, including eight landmarks |
| 21-30 | oceans, animals and landmarks (no continent names) |
Daily journey = journey 16 rules, new questions each day. Stars: no mistakes 3, up to 2 = 2, more = 1.

## Facts
One per continent and ocean (Asia biggest with the most people; Antarctica coldest; Pacific biggest and deepest;
Indian warmest; Arctic smallest and often frozen; Southern goes around Antarctica; Sahara in Africa; Amazon in South America).

## Look and sound
Gradient sea with moving wave marks and clouds, shaded continents with outlines, red flags where you have been,
compass, a red plane. Landmark drawings: pyramids, Eiffel Tower, Great Wall, Statue of Liberty, Sydney Opera House,
Machu Picchu, Taj Mahal, the South Pole marker. Sounds: whoosh (fly), stamp, error, star, win.
