#!/usr/bin/env python3
"""KittyBook artwork (tools/brand_art.py). Mark: a stack of coins in a circle of members, with a tick badge. Original artwork."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from brand_art import build

SHAPES = [
    ("rrect", 38, 58, 70, 66, 4, "fg"),
    ("rrect", 40, 48, 72, 56, 4, "fg"),
    ("rrect", 36, 38, 68, 46, 4, "fg"),
    ("circle", 30, 28, 5, "fg"), ("circle", 54, 22, 5, "fg"), ("circle", 78, 28, 5, "fg"),
    ("circle", 80, 80, 12.5, "bg"),
    ("circle", 80, 80, 10, "accent"),
    ("poly", [(74.5, 80), (77.5, 77), (79.5, 79), (84.5, 74), (87.5, 77), (79.5, 85)], "ink"),
]

if __name__ == "__main__":
    build(ROOT, "#C2185B", "#FFCA28", "#4A2E00", SHAPES, "KittyBook mark: a stack of coins with members around it.",
          "KittyBook", "Kitty, BC & committee hisaab",
          ["Who paid this month, at a glance.", "Who takes the pot, with lucky draw."],
          ["No sign-up", "Works offline", "English + Hindi"])
