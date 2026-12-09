#!/usr/bin/env python3
"""Spot the Difference Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Spot the Difference: two happy pictures, a few little changes. Can you find them all?

★ 6 cheerful places
A meadow, the seaside, a starry night, a snow day, a little town and a flower garden, with clouds that drift, fish that swim, birds that flap and a sun that turns.

★ Five kinds of changes
A colour is different, something is missing, something is bigger, something is turned around, or something new appeared. Tap the change in either picture and it is circled in both.

★ 40 levels + a daily puzzle
Start with 3 differences and work up to 7 in busier pictures.

★ Gentle help
• The light bulb shows one difference (3 per level)
• Wrong taps never cost anything
• No timer

★ Safe and simple
• No sign-up, no login, no in-app purchases
• Works offline
• Child-safe ads only, never during a puzzle
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Spot the Difference", folder="GAME_16_Spot_the_Difference", pkg="com.mayank.spotthedifference", version="1.0.0",
        title="Spot the Difference for Kids",
        short="Find what changed between two happy pictures. 40 levels, no timer!",
        full=FULL,
        notes=["40 levels + daily puzzle", "6 animated places", "5 kinds of changes", "Works offline, no sign-up"],
        category="Puzzle", ages="Ages 5 and under and 6-8", vibrate=True,
    ))
