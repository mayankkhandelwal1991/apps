#!/usr/bin/env python3
"""Shape Builder Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Shape Builder: squares, triangles, circles and more. Fit them into the outline and build a picture!

★ 10 pictures to build
A house, a rocket, a tree, a boat, a fish, a car, a robot, a bird, a castle and a butterfly. When you finish, the picture comes alive: the rocket takes off, the boat rocks, the car drives and the fish swims.

★ Easy for little hands
• Drag a shape onto its outline and it snaps in
• Or tap a shape, then tap where it goes
• Tap a chosen shape again to turn it

★ 30 builds + a daily build
• Levels 1-10: shapes are already the right way round
• Levels 11-20: turn some shapes to make them fit
• Levels 21-30: only the shadow of the picture, no lines to help

★ Learn while playing
Shape names, turning shapes in your head and seeing how small shapes make big pictures.

★ Safe and simple
• No timer, no losing
• No sign-up, no login, no in-app purchases
• Works offline
• Child-safe ads only, never during a build
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Shape Builder", folder="GAME_27_Shape_Builder", pkg="com.mayank.shapebuilder", version="1.0.0",
        title="Shape Builder: Kids Tangram",
        short="Fit shapes into outlines to build a rocket, a castle and more. They come alive!",
        full=FULL,
        notes=["30 builds + daily build", "10 pictures that come alive", "Drag or tap, turn shapes", "Works offline, no sign-up"],
        category="Puzzle", ages="Ages 5 and under and 6-8", vibrate=True,
    ))
