#!/usr/bin/env python3
"""Animal Rescue Puzzle Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
A baby animal is lost in the meadow! Animal Rescue Puzzle is a calm path puzzle where children turn the meadow tiles to build a road home.

Tap a tile to turn it. Roads that join up with the baby light up gold with little paw prints, so it is easy to see how far the path already goes. Join the gold road all the way to the house, and the baby happily walks home to its family.

★ 60 puzzles plus a daily rescue
From small 3 × 4 meadows to big 6 × 7 ones with tricky crossroads. Every puzzle is built from a real road, so every one can be solved.

★ Six baby animals to rescue
Puppy, kitten, bunny, duckling, piglet and lamb, each waiting for you.

★ Made for young thinkers
• One simple action: tap to turn
• Gold paw-print roads show progress at a glance
• A hint button lights up a tile that needs turning
• Restart any time; no timers and no losing
• Earn up to three stars by using few turns
• Sound, music and vibration, each with its own switch

★ Safe and simple
• No sign-up, no login, no in-app purchases
• Works offline; progress stays on the phone
• Child-safe ads only, never in the middle of a puzzle
• Links that leave the game are behind a parental check

Good for: spatial thinking, planning and patience.
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Animal Rescue Puzzle", folder="GAME_07_Animal_Rescue_Puzzle", pkg="com.mayank.animalrescuepuzzle", version="1.0.0",
        title="Animal Rescue: Path Puzzle",
        short="Turn the meadow paths and bring the lost baby animals home! 60 calm puzzles.",
        full=FULL,
        notes=["60 path puzzles + daily rescue", "Six baby animals", "Gold paw-print roads and hints", "Works offline, no sign-up"],
        category="Puzzle", ages="Ages 5 and under, 6-8 and 9-12", vibrate=True,
    ))
