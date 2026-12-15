#!/usr/bin/env python3
"""ShaadiPlanner artwork (tools/brand_art.py). Mark: two rings (no badge: Play metadata policy). Original artwork."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from brand_art import build

SHAPES = [
    ("circle", 44, 56, 20, "fg"), ("circle", 44, 56, 13, "bg"),
    ("circle", 66, 56, 20, "fg"), ("circle", 66, 56, 13, "bg"),
    ("poly", [(38, 32), (44, 24), (50, 32), (44, 37)], "accent"),
]

if __name__ == "__main__":
    build(ROOT, "#AD1457", "#FFD54F", "#4A1028", SHAPES, "ShaadiPlanner mark: two rings with a tick badge.",
          "ShaadiPlanner", "Wedding guests, budget & to-dos",
          ["Guest list with RSVPs and counts.", "Every vendor payment, and what's left."],
          ["No sign-up", "Works offline", "English + Hindi"])
