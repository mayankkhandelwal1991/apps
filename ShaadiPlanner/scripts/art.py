#!/usr/bin/env python3
"""ShaadiPlanner artwork (tools/brand_art.py). Mark: two rings with a checklist tick badge. Original artwork."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from brand_art import build

SHAPES = [
    ("circle", 44, 56, 20, "fg"), ("circle", 44, 56, 13, "bg"),
    ("circle", 66, 56, 20, "fg"), ("circle", 66, 56, 13, "bg"),
    ("poly", [(38, 32), (44, 24), (50, 32), (44, 37)], "accent"),
    ("circle", 80, 80, 12.5, "bg"),
    ("circle", 80, 80, 10, "accent"),
    ("poly", [(74.5, 80), (77.5, 77), (79.5, 79), (84.5, 74), (87.5, 77), (79.5, 85)], "ink"),
]

if __name__ == "__main__":
    build(ROOT, "#AD1457", "#FFD54F", "#4A1028", SHAPES, "ShaadiPlanner mark: two rings with a tick badge.",
          "ShaadiPlanner", "Wedding guests, budget & to-dos",
          ["Guest list with RSVPs and counts.", "Every vendor payment, and what's left."],
          ["No sign-up", "Works offline", "English + Hindi"])
