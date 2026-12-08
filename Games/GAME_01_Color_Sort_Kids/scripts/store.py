#!/usr/bin/env python3
"""Color Sort Kids Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Color Sort Kids is a calm, colourful puzzle game for children and the whole family.

Tap a tube to pick up the top ball, then tap another tube to drop it in. A ball can only go on top of the same colour or into an empty tube. Fill every tube with one colour and the level is solved!

★ 150 hand-checked levels
Every level is tested by a built-in solver, so each one can always be finished. Levels start with three colours and slowly grow to twelve.

★ A new daily puzzle
One fresh puzzle every day, the same for everybody.

★ Made for young players
• Big, friendly buttons and bright, clear colours
• A guided first level that shows how to play
• Undo, Restart and Hint whenever your child gets stuck
• Earn up to three stars on every level
• Shapes on balls (optional) for colour-blind players
• Sound effects, cheerful music and gentle vibration, each with its own switch

★ Safe and simple
• No sign-up, no login, no in-app purchases
• Progress is saved on the phone and works offline
• Ads are child-safe: only family-friendly ads, never in the middle of a level
• Links that leave the game are behind a parental check

Good for: colour recognition, planning ahead, patience and problem solving.
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Color Sort Kids", folder="GAME_01_Color_Sort_Kids", pkg="com.mayank.colorsortkids", version="1.0.0",
        title="Color Sort Kids: Ball Puzzle",
        short="Calm colour sorting puzzles for kids: 150 levels, hints and a daily puzzle.",
        full=FULL,
        notes=["150 colour sorting levels", "Daily puzzle", "Undo, restart and hints", "Works offline, no sign-up"],
        category="Puzzle", ages="Ages 6-8, 9-12 and 13-15 (and adults)", vibrate=True,
    ))
