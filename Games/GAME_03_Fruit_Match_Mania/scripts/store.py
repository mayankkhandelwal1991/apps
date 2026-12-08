#!/usr/bin/env python3
"""Fruit Match Mania Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Fruit Match Mania is a bright, happy match-three game full of smiling fruit.

Swipe a fruit, or tap two fruits side by side, to swap them. Line up three or more of the same fruit and they pop with a splash of juice! Collect the fruits shown at the top of the screen before the moves run out.

★ 60 levels
Start with four kinds of fruit and simple goals, then grow to five kinds and three goals at once. Every level has been checked by a computer player, so each one can be won.

★ Special fruits
• Line up 4 to make a striped fruit that clears a whole row or column
• Line up 5 to make a rainbow fruit: swap it to clear every fruit of one kind
• Chain reactions for big, juicy combos

★ Friendly for young players
• Cute fruit faces that smile when they pop
• Stuck? Wait a moment and two fruits wiggle to show a good move
• Wrong swaps cost nothing; no timers, no rush
• Out of moves? Just try again
• A new daily fruit puzzle every day
• Sound, music and vibration, each with its own switch

★ Safe and simple
• No sign-up, no login, no in-app purchases
• Works offline; progress stays on the phone
• Child-safe ads only, never in the middle of a level
• Links that leave the game are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Fruit Match Mania", folder="GAME_03_Fruit_Match_Mania", pkg="com.mayank.fruitmatchmania", version="1.0.0",
        title="Fruit Match Mania: Match 3",
        short="Swap and match smiling fruit! 60 juicy match-3 levels for kids and families.",
        full=FULL,
        notes=["60 match-3 levels", "Striped and rainbow fruits", "Daily fruit puzzle", "Works offline, no sign-up"],
        category="Puzzle", ages="Ages 6-8, 9-12 and 13-15 (and adults)", vibrate=True,
    ))
