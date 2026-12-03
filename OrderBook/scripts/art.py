#!/usr/bin/env python3
"""OrderBook artwork (tools/brand_art.py). Mark: a parcel box with a clock badge. Original artwork."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from brand_art import build

SHAPES = [
    ("poly", [(28, 42), (54, 30), (80, 42), (54, 54)], "fg"),          # lid (top face)
    ("poly", [(28, 46), (52, 58), (52, 84), (28, 72)], "fg"),          # left face
    ("poly", [(56, 58), (80, 46), (80, 72), (56, 84)], "fg"),          # right face
    ("poly", [(41, 36), (67, 48), (67, 54), (41, 42)], "bg"),          # tape
    ("circle", 76, 76, 13.5, "bg"),
    ("circle", 76, 76, 11, "accent"),
    ("rect", 74.8, 68, 77.2, 77.2, "ink"),
    ("rect", 74.8, 74.8, 83, 77.2, "ink"),
]

if __name__ == "__main__":
    build(ROOT, "#AD1457", "#4DD0B6", "#04302A", SHAPES, "OrderBook mark: a parcel with a clock.",
          "OrderBook", "Orders, deliveries & dues",
          ["What to deliver today and tomorrow.", "Advance, balance and WhatsApp updates."],
          ["No sign-up", "Works offline", "English + Hindi"])
