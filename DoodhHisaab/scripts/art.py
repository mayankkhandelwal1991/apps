#!/usr/bin/env python3
"""DoodhHisaab artwork (tools/brand_art.py). Mark: a milk bottle with a tick badge. Original artwork."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from brand_art import build

SHAPES = [
    ("rrect", 44, 26, 62, 34, 2, "fg"),                                   # cap
    ("poly", [(46, 34), (60, 34), (60, 40), (68, 50), (68, 82), (38, 82), (38, 50), (46, 40)], "fg"),  # bottle
    ("rect", 38, 56, 68, 70, "bg"),                                       # label band
    ("circle", 74, 74, 13.5, "bg"),
    ("circle", 74, 74, 11, "accent"),
    ("poly", [(68, 74), (71, 71), (73.5, 73.5), (78.5, 68.5), (81.5, 71.5), (73.5, 79.5)], "ink"),  # tick
]

if __name__ == "__main__":
    build(ROOT, "#1565C0", "#FFC94A", "#3A2A00", SHAPES, "DoodhHisaab mark: a milk bottle with a tick.",
          "DoodhHisaab", "Milk, paper & maid hisaab",
          ["Mark extra, less or no delivery.", "Monthly bill and WhatsApp share."],
          ["No sign-up", "Works offline", "English + Hindi"])
