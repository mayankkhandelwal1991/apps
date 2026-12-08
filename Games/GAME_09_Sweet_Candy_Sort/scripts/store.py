#!/usr/bin/env python3
"""Sweet Candy Sort Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Welcome to the sweetest factory in town! Sweet Candy Sort is a colourful sorting game for young children.

★ How to play
Candies pop out of the candy machine and ride along the conveyor belt. Drag each candy into the jar with the same candy on its label, or tap the candy and then tap the jar. When a jar is full, its lid closes with a sparkle!

★ Shapes and colours
Every colour has its own candy shape: a strawberry swirl, a lemon star, an apple wrap, a blueberry heart and a grape lollipop. Children can match by colour or by shape. Rainbow candies fit in any jar.

★ No pressure
Missed a candy? It slides down the chute and comes round again. Put one in the wrong jar? It hops back onto the belt. Every level ends with full jars and confetti.

★ 30 levels
Start with 2 jars and a slow belt; later levels add more jars, more candies and a slightly faster belt. Sort with no slips for 3 stars. Plus a daily treat level.

★ Safe and simple
• No sign-up, no login, no in-app purchases
• Works offline
• Original drawings, sounds and music
• Child-safe ads only, never while playing a level
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Sweet Candy Sort", folder="GAME_09_Sweet_Candy_Sort", pkg="com.mayank.sweetcandysort", version="1.0.0",
        title="Sweet Candy Sort: Kids Game",
        short="Catch candies from the factory belt and fill the matching jars. For kids!",
        full=FULL,
        notes=["Candy factory conveyor belt", "Drag or tap candies into jars", "30 levels and a daily treat", "Works offline, no sign-up"],
        category="Educational", ages="Ages 5 and under and 6-8", vibrate=True,
    ))
