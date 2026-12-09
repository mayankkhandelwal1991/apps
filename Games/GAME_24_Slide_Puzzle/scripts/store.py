#!/usr/bin/env python3
"""Slide Puzzle Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Slide Puzzle: the picture got mixed up! Slide the pieces back into place.

★ 10 happy pictures that move
A lion in the sun, a rocket in space, a fish tank, a castle, a hot-air balloon, a turtle on the beach, an ice cream, a train, a flower garden and an owl at night. The pictures keep moving while you solve: fish swim, flames flicker, wheels turn.

★ Easy to start
Tap a piece next to the gap and it slides in. Tap further along the row or column to slide a few at once.

★ Helpers
• Numbers on the pieces show where each one belongs
• Peek shows the whole picture for a moment

★ 30 puzzles + a daily puzzle
3×3 puzzles that get more mixed up, then 4×4 puzzles. Every puzzle can always be solved.

★ Safe and simple
• No timer, no losing
• No sign-up, no login, no in-app purchases
• Works offline
• Child-safe ads only, never during a puzzle
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Slide Puzzle", folder="GAME_24_Slide_Puzzle", pkg="com.mayank.slidepuzzle", version="1.0.0",
        title="Slide Puzzle: Picture Tiles",
        short="Slide the pieces to fix 10 moving pictures. 3x3 and 4x4 puzzles for kids.",
        full=FULL,
        notes=["30 puzzles + daily puzzle", "10 animated pictures", "Numbers and peek helpers", "Works offline, no sign-up"],
        category="Puzzle", ages="Ages 5 and under and 6-8", vibrate=True,
    ))
