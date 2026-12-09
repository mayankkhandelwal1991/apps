#!/usr/bin/env python3
"""Maze Explorer Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Maze Explorer: help little animal friends find their way to a tasty treat!

★ 5 friends, 5 worlds
A mouse looking for cheese, a bunny for a carrot, a bee for a flower, a puppy for a bone and a penguin for a fish, each with their own colourful maze garden.

★ 40 mazes + a daily maze
Start with tiny 4×5 mazes and grow to big 10×13 ones. Every maze has exactly one way home.

★ Easy to steer
Drag the animal along the paths with a finger, or use the big arrow buttons. A trail of footprints shows where you have been, and walking back wipes it away.

★ Stars to collect
Three stars hide in each maze. Pick them all up for 3 stars, or just head home: every finished maze counts.

★ Lost?
The light bulb lights up the next few steps.

★ Safe and simple
• No sign-up, no login, no in-app purchases
• Works offline
• Child-safe ads only, never inside a maze
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Maze Explorer", folder="GAME_17_Maze_Explorer", pkg="com.mayank.mazeexplorer", version="1.0.0",
        title="Maze Explorer for Kids",
        short="Guide 5 animal friends through 40 mazes to their treat. Drag or use arrows!",
        full=FULL,
        notes=["40 mazes + daily maze", "5 animal friends", "Drag or arrow buttons, footprints trail", "Works offline, no sign-up"],
        category="Puzzle", ages="Ages 5 and under and 6-8", vibrate=True,
    ))
