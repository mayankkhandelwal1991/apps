#!/usr/bin/env python3
"""MedRemind artwork (tools/brand_art.py). Mark: a two-tone capsule with a bell badge. Original artwork."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from brand_art import build

SHAPES = [
    ("poly", [(30, 62), (52, 40), (60, 48), (38, 70)], "fg"),      # capsule body, left half
    ("circle", 34, 66, 5.7, "fg"),
    ("poly", [(52, 40), (60, 48), (74, 34), (66, 26)], "accent"),  # right half
    ("circle", 70, 30, 5.7, "accent"),
    ("circle", 76, 76, 13.5, "bg"),
    ("circle", 76, 76, 11, "accent"),
    ("poly", [(71, 80), (71, 74), (73, 70.5), (76, 69), (79, 70.5), (81, 74), (81, 80), (82.5, 81.5), (69.5, 81.5)], "ink"),
    ("circle", 76, 83.5, 1.8, "ink"),
]

if __name__ == "__main__":
    build(ROOT, "#1565C0", "#FF8A80", "#5A0000", SHAPES, "MedRemind mark: a capsule with a bell badge.",
          "MedRemind", "Family medicine reminders",
          ["An alert at every dose time.", "Refill reminders before it runs out."],
          ["No sign-up", "Works offline", "English + Hindi"])
