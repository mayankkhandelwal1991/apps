#!/usr/bin/env python3
"""KiraayaBook artwork (tools/brand_art.py). Mark: a house with a "paid" tick badge. Original artwork."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from brand_art import build

SHAPES = [
    ("poly", [(26, 56), (52, 32), (78, 56), (72, 56), (72, 82), (32, 82), (32, 56)], "fg"),
    ("rect", 46, 64, 58, 82, "bg"),                      # door
    ("rect", 36, 61, 43, 68, "bg"),                      # window
    ("circle", 55.5, 73, 1.2, "fg", "A"),               # door knob
    ("circle", 74, 36, 12.5, "bg"),
    ("circle", 74, 36, 10, "accent"),
    ("poly", [(68.2, 36.4), (70.6, 34), (72.8, 36.2), (77.6, 31.4), (80, 33.8), (72.8, 41)], "ink"),
]

if __name__ == "__main__":
    build(ROOT, "#5B3FA0", "#FFB300", "#2A1B4F", SHAPES, "KiraayaBook mark: a house with a paid tick.",
          "KiraayaBook", "Rent tracker for landlords",
          ["Monthly rent added on its own; see who is late.", "Receipts and reminders on WhatsApp."],
          ["No sign-up", "Works offline", "English + Hindi"])
