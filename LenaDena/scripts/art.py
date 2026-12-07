#!/usr/bin/env python3
"""LenaDena artwork (tools/brand_art.py). Mark: two arrows passing a coin both ways. Original artwork."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from brand_art import build

SHAPES = [
    ("rrect", 26, 34, 70, 42, 4, "fg"), ("poly", [(66, 26), (82, 38), (66, 50)], "fg"),
    ("rrect", 38, 60, 82, 68, 4, "fg"), ("poly", [(42, 52), (26, 64), (42, 76)], "fg"),
    ("circle", 54, 38, 9, "accent"),
]

if __name__ == "__main__":
    build(ROOT, "#3949AB", "#FFD54F", "#1A237E", SHAPES, "LenaDena mark: arrows passing money both ways.",
          "LenaDena", "Personal udhaar, remembered",
          ["Who owes you, and whom you owe.", "Return dates and polite reminders."],
          ["No sign-up", "Works offline", "English + Hindi"])
