#!/usr/bin/env python3
"""GymDesk artwork (tools/brand_art.py). Mark: a plain dumbbell (no badge: Play metadata policy). Original artwork."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from brand_art import build

SHAPES = [
    ("rect", 38, 50, 70, 56, "fg"),              # bar
    ("rrect", 28, 38, 36, 68, 3, "fg"),          # left plate
    ("rrect", 22, 44, 28, 62, 2, "fg"),          # left outer plate
    ("rrect", 72, 38, 80, 68, 3, "fg"),          # right plate
    ("rrect", 80, 44, 86, 62, 2, "fg"),          # right outer plate
]

if __name__ == "__main__":
    build(ROOT, "#283593", "#FFB74D", "#3A1F00", SHAPES, "GymDesk mark: a dumbbell.",
          "GymDesk", "Gym & studio members",
          ["Renewals due this week, at a glance.", "Fees, dues and check-ins."],
          ["No sign-up", "Works offline", "English + Hindi"])
