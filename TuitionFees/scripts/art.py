#!/usr/bin/env python3
"""TuitionFees artwork (tools/brand_art.py). Mark: an open book with a rupee-coin badge. Original artwork."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from brand_art import build

SHAPES = [
    ("poly", [(24, 38), (52, 42), (52, 74), (24, 70)], "fg"),   # left page
    ("poly", [(56, 42), (84, 38), (84, 70), (56, 74)], "fg"),   # right page
    ("rect", 52, 42, 56, 74, "bg"),                             # spine gap
    ("rect", 29, 47, 47, 49, "bg"), ("rect", 29, 53, 47, 55, "bg"), ("rect", 29, 59, 43, 61, "bg"),
    ("circle", 76, 76, 13.5, "bg"),
    ("circle", 76, 76, 11, "accent"),
    ("poly", [(70, 70), (82, 70), (82, 72.5), (70, 72.5)], "ink"),
    ("poly", [(70, 74), (82, 74), (82, 76.5), (70, 76.5)], "ink"),
    ("poly", [(71, 78), (74.5, 78), (81, 84), (77.5, 84)], "ink"),
]

if __name__ == "__main__":
    build(ROOT, "#00695C", "#FFAB91", "#4A1500", SHAPES, "TuitionFees mark: an open book with a coin badge.",
          "TuitionFees", "Tuition & coaching fees",
          ["Who paid this month, at a glance.", "Attendance in a few taps."],
          ["No sign-up", "Works offline", "English + Hindi"])
