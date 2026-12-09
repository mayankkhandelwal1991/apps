#!/usr/bin/env python3
"""Word Builder Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Word Builder: look at the picture, then spell it with big colourful letter tiles!

★ Picture clues
A cat, a dog, a bus, a fish, a frog, a cake, a moon and more: 44 short words, each with a picture.

★ Easy for beginners
• Tap the letters in order; each letter is said out loud as you tap it
• First levels show faint letters to trace over
• Early levels say the word for you; the speaker button says it again
• The light bulb shows the next letter
• A wrong letter just wiggles back

★ 30 levels + daily words
• Levels 1-10: three-letter words
• Levels 11-20: three- and four-letter words with one extra letter
• Levels 21-30: four-letter words with two extra letters

★ Safe and simple
• No timer, no losing
• No sign-up, no login, no in-app purchases
• Works offline
• Child-safe ads only, never while spelling
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Word Builder", folder="GAME_30_Word_Builder", pkg="com.mayank.wordbuilder", version="1.0.0",
        title="Word Builder: Spelling Kids",
        short="Spell CAT, DOG, FISH and more from picture clues with big letter tiles.",
        full=FULL,
        notes=["30 levels + daily words", "44 picture words, 3-4 letters", "Letters said aloud, hints", "Works offline, no sign-up"],
        category="Educational", ages="Ages 5 and under and 6-8", vibrate=True,
    ))
