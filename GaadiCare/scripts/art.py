#!/usr/bin/env python3
"""GaadiCare artwork: launcher icon vectors, Play icon and feature graphic (tools/brand_art.py).
Mark: a white car with a reminder bell badge. Original artwork."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from brand_art import build

CAR = [(24, 64), (24, 55), (29, 52), (36, 42), (62, 42), (70, 52), (80, 54), (84, 58), (84, 64)]
SHAPES = [
    ("poly", CAR, "fg"),
    ("poly", [(39, 50), (42, 45), (48, 45), (48, 50)], "bg"),          # windows
    ("poly", [(52, 50), (52, 45), (60, 45), (64, 50)], "bg"),
    ("circle", 37, 65, 8, "bg"), ("circle", 71, 65, 8, "bg"),         # wheel arches
    ("circle", 37, 65, 5.5, "ink"), ("circle", 71, 65, 5.5, "ink"),   # wheels
    ("circle", 37, 65, 2, "fg", "B"), ("circle", 71, 65, 2, "fg", "B"),
    ("circle", 74, 33, 12.5, "bg"),                                   # badge ring
    ("circle", 74, 33, 10, "accent"),
    ("circle", 74, 30.5, 4.3, "ink"),                                 # bell
    ("rect", 69.7, 30.5, 78.3, 35, "ink"),
    ("poly", [(69.7, 35), (78.3, 35), (80, 37.2), (68, 37.2)], "ink"),
    ("circle", 74, 38.6, 1.8, "ink"),
]

if __name__ == "__main__":
    build(ROOT, "#1F4E9C", "#FF8F1F", "#10264D", SHAPES, "GaadiCare mark: a car with a reminder bell.",
          "GaadiCare", "Vehicle reminders & costs",
          ["Insurance, PUC & service dates in one list.", "A reminder before each one expires."],
          ["No sign-up", "Works offline", "English + Hindi"])
