#!/usr/bin/env python3
"""Dot to Dot Pictures Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Dot to Dot Pictures: join the dots, guess the picture, and watch it come alive!

★ 30 pictures to discover
A kite, a house, a fish, a rocket, an owl, a whale, a butterfly, a castle, a dinosaur, an elephant and many more. Every picture is drawn just for this game.

★ Count 1-2-3, then A-B-C
The first 20 pictures use numbers, the last 10 use letters. The phone counts along with you ("one, two, three…") using its own voice, no internet needed.

★ Tap or slide
Touch the green dot, or slide your finger from dot to dot. Each dot pops with colour and the line paints itself in rainbow colours.

★ Pictures come alive
Finish the outline and the picture fills with colour: the fish blows bubbles, the car's wheels spin, the butterfly flaps its wings and the rocket's flame flickers.

★ Gentle help
• The next dot glows green and its number is shown at the top
• Waiting? The next dot lights up
• Picking the wrong dot only costs a star

★ Picture of the day
A new picture every day.

★ Safe and simple
• No sign-up, no login, no in-app purchases
• Works offline
• Child-safe ads only, never while joining dots
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Dot to Dot Pictures", folder="GAME_14_Dot_to_Dot_Pictures", pkg="com.mayank.dottodotpictures", version="1.0.0",
        title="Dot to Dot Pictures for Kids",
        short="Join 1-2-3 and A-B-C dots to find 30 pictures that come alive!",
        full=FULL,
        notes=["30 dot-to-dot pictures", "Numbers, then letters", "Counts aloud, pictures come alive", "Works offline, no sign-up"],
        category="Educational", ages="Ages 5 and under and 6-8", vibrate=True,
    ))
