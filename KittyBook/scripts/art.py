#!/usr/bin/env python3
"""KittyBook artwork (tools/brand_art.py). Mark: a stack of coins in a circle of members, (no badge: Play metadata policy). Original artwork."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from brand_art import build

SHAPES = [
    ("rrect", 38, 58, 70, 66, 4, "fg"),
    ("rrect", 40, 48, 72, 56, 4, "fg"),
    ("rrect", 36, 38, 68, 46, 4, "fg"),
    ("circle", 30, 28, 5, "fg"), ("circle", 54, 22, 5, "fg"), ("circle", 78, 28, 5, "fg"),
]

if __name__ == "__main__":
    build(ROOT, "#C2185B", "#FFCA28", "#4A2E00", SHAPES, "KittyBook mark: a stack of coins with members around it.",
          "KittyBook", "Kitty, BC & committee hisaab",
          ["Who paid this month, at a glance.", "Who takes the pot, with lucky draw."],
          ["No sign-up", "Works offline", "English + Hindi"])
