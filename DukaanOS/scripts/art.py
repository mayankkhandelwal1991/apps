#!/usr/bin/env python3
"""DukaanOS artwork (tools/brand_art.py). Mark: a shop front with an awning and a rising-graph badge. Original artwork."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from brand_art import build

SHAPES = [
    ("poly", [(26, 44), (30, 30), (78, 30), (82, 44)], "fg"),           # awning
    ("rect", 38, 31, 42, 44, "bg"), ("rect", 52, 31, 56, 44, "bg"), ("rect", 66, 31, 70, 44, "bg"),   # stripes
    ("rect", 30, 44, 78, 80, "fg"),                                     # shop body
    ("rect", 36, 52, 52, 80, "bg"),                                     # door
    ("rect", 58, 52, 72, 64, "bg"),                                     # window
    ("circle", 76, 76, 13.5, "bg"),
    ("circle", 76, 76, 11, "accent"),
    ("poly", [(69, 80), (74, 75), (77, 78), (82, 72), (83.5, 73.5), (77, 81), (74, 78), (70.5, 81.5)], "ink"),   # rising line
]

if __name__ == "__main__":
    build(ROOT, "#C2410C", "#7BD389", "#08311A", SHAPES, "DukaanOS mark: a shop front with a rising line.",
          "DukaanOS", "Billing, stock & profit",
          ["Quick bills on WhatsApp.", "Stock alerts and monthly profit."],
          ["No sign-up", "Works offline", "English + Hindi"])
