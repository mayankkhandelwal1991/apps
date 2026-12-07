#!/usr/bin/env python3
"""TiffinBook artwork (tools/brand_art.py). Mark: a stacked tiffin carrier with a count badge. Original artwork."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from brand_art import build

SHAPES = [
    ("rrect", 49, 24, 59, 30, 2, "fg"),          # handle top
    ("rect", 51, 28, 57, 36, "fg"),              # handle post
    ("rrect", 34, 36, 74, 50, 4, "fg"),          # tier 1
    ("rrect", 34, 52, 74, 66, 4, "fg"),          # tier 2
    ("rrect", 34, 68, 74, 82, 4, "fg"),          # tier 3
    ("circle", 76, 76, 13.5, "bg"),
    ("circle", 76, 76, 11, "accent"),
    ("rect", 70, 74.8, 82, 77.2, "ink"),         # plus
    ("rect", 74.8, 70, 77.2, 82, "ink"),
]

if __name__ == "__main__":
    build(ROOT, "#E65100", "#8BD48F", "#0B3A12", SHAPES, "TiffinBook mark: a tiffin carrier with a plus badge.",
          "TiffinBook", "Tiffin & mess manager",
          ["Today's tiffin count, skips in one tap.", "Monthly bills and dues per customer."],
          ["No sign-up", "Works offline", "English + Hindi"])
