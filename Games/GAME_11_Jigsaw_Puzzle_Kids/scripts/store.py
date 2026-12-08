#!/usr/bin/env python3
"""Jigsaw Puzzle Kids Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Jigsaw Puzzle Kids has real jigsaw puzzles with knobs and holes, made for small fingers.

★ 12 happy pictures
A sunny farm, an underwater world, a rocket in space, jungle friends, a fairy castle, a rainbow park, a snowman, a beach day, a dino valley, a choo-choo train, hot-air balloons and a cosy night camp. Every picture is drawn just for this game.

★ Easy to start, fun to grow
30 puzzles go from 4 big pieces up to 20. Drag a piece onto the board and it clicks into place with a sparkle when it is close to the right spot.

★ Helpers for little ones
• A faint picture on the board shows where pieces go (tap the eye to hide it)
• Waiting? A piece wiggles and its place lights up
• No timer, no losing

★ Pictures that come alive
Finish a puzzle and the picture starts moving: the rocket's flame flickers, the snow falls, the fish swim and the campfire glows.

★ Daily puzzle
A new picture every day.

★ Safe and simple
• No sign-up, no login, no in-app purchases
• Works offline
• Child-safe ads only, never during a puzzle
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Jigsaw Puzzle Kids", folder="GAME_11_Jigsaw_Puzzle_Kids", pkg="com.mayank.jigsawpuzzlekids", version="1.0.0",
        title="Jigsaw Puzzle Kids: Pictures",
        short="Real jigsaw puzzles for kids: 12 happy pictures that come alive. No timer!",
        full=FULL,
        notes=["30 jigsaw puzzles, 4 to 20 pieces", "12 original pictures that come alive", "Helpful hints, no timer", "Works offline, no sign-up"],
        category="Puzzle", ages="Ages 5 and under and 6-8", vibrate=True,
    ))
