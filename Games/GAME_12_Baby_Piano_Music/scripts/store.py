#!/usr/bin/env python3
"""Baby Piano Music Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Baby Piano Music is a bright, happy music studio for little ones.

★ Three instruments
• Piano: eight rainbow keys, each with an animal friend (kitty, puppy, duck, froggy, cow, piggy, chick and bear) who sings its note
• Xylophone: colourful wooden bars that wobble when you hit them
• Bells: shiny bells that swing and ring
Play with many fingers at once. Every note floats up as a colourful music note.

★ Song book with 10 songs
Follow the lights: the next key glows, tap it and the song goes on. Tap the ear to hear the song first. Songs include Twinkle Little Star, Mary's Little Lamb, Hot Cross Buns, Old MacDonald, Lightly Row, London Bridge, Row Your Boat, Ode to Joy and Jingle Bells (all traditional tunes).

★ Learn while playing
Children learn the Do-Re-Mi names, rhythm and listening, and earn up to 3 stars per song.

★ Song of the day
A different song every day.

★ Safe and simple
• No sign-up, no login, no in-app purchases
• Works offline
• All sounds are made for this app
• Child-safe ads only, never while a song is playing
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Baby Piano Music", folder="GAME_12_Baby_Piano_Music", pkg="com.mayank.babypianomusic", version="1.0.0",
        title="Baby Piano Music for Kids",
        short="Animal piano, xylophone and bells, plus 10 songs to play by following lights.",
        full=FULL,
        notes=["Piano with singing animals", "Xylophone and bells", "10 songs: follow the lights", "Works offline, no sign-up"],
        category="Music", ages="Ages 5 and under and 6-8", vibrate=True,
    ))
