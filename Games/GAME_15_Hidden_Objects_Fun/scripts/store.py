#!/usr/bin/env python3
"""Hidden Objects Fun Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Hidden Objects Fun is a look-and-find game for young detectives.

★ 8 busy, happy scenes
A bedroom, a kitchen, a garden, the beach, a toy shop, a forest, outer space and under the sea, each with little things moving: clouds drift, stars twinkle, seaweed sways.

★ What can you find?
The shapes at the bottom show what is hiding: a duck, a key, a teddy, a clock, a kite and more (20 things in all). Tap each one when you spot it. It pops, sparkles and its name is said out loud with your phone's own voice.

★ 40 levels + a daily hunt
Start with 4 big things to find; later levels hide up to 10 smaller things among more toys.

★ Gentle help
• The magnifier shows you one thing (3 per level)
• Tapping the wrong spot never costs anything
• No timer

★ Safe and simple
• No sign-up, no login, no in-app purchases
• Works offline
• Child-safe ads only, never during a hunt
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Hidden Objects Fun", folder="GAME_15_Hidden_Objects_Fun", pkg="com.mayank.hiddenobjectsfun", version="1.0.0",
        title="Hidden Objects Fun for Kids",
        short="Find hidden toys in 8 busy scenes, from a bedroom to outer space. No timer!",
        full=FULL,
        notes=["8 scenes, 40 levels + daily hunt", "20 things to find", "Magnifier hints, no timer", "Works offline, no sign-up"],
        category="Puzzle", ages="Ages 5 and under and 6-8", vibrate=True,
    ))
