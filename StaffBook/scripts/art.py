#!/usr/bin/env python3
"""StaffBook artwork (tools/brand_art.py). Mark: an ID badge with a person and a tick. Original artwork."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from brand_art import build

SHAPES = [
    ("rect", 30, 34, 78, 82, "fg"),                       # badge card
    ("rect", 47, 28, 61, 38, "fg"),                       # clip
    ("rect", 50, 31, 58, 34, "bg"),                       # clip slot
    ("circle", 54, 50, 7.5, "bg"),                        # head
    ("poly", [(40, 72), (43, 63), (49, 59), (59, 59), (65, 63), (68, 72)], "bg"),   # shoulders
    ("circle", 76, 76, 12.5, "bg"),
    ("circle", 76, 76, 10, "accent"),
    ("poly", [(70.2, 76.4), (72.6, 74), (74.8, 76.2), (79.6, 71.4), (82, 73.8), (74.8, 81)], "ink"),
]

if __name__ == "__main__":
    build(ROOT, "#B4461E", "#7BD389", "#3A1405", SHAPES, "StaffBook mark: a staff ID badge with a tick.",
          "StaffBook", "Staff attendance & salary",
          ["Mark attendance in a few taps.", "Salary, advances and slips worked out for you."],
          ["No sign-up", "Works offline", "English + Hindi"])
