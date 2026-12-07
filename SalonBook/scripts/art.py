#!/usr/bin/env python3
"""SalonBook artwork (tools/brand_art.py). Mark: open scissors with a calendar-tick badge. Original artwork."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from brand_art import build

SHAPES = [
    ("poly", [(36, 26), (41, 24), (60, 58), (55, 61)], "fg"),    # blade 1
    ("poly", [(72, 26), (67, 24), (48, 58), (53, 61)], "fg"),    # blade 2
    ("circle", 44, 70, 9, "fg"), ("circle", 44, 70, 5, "bg"),    # ring 1
    ("circle", 64, 70, 9, "fg"), ("circle", 64, 70, 5, "bg"),    # ring 2
    ("circle", 54, 52, 2.5, "bg"),                               # pivot
    ("circle", 80, 80, 12.5, "bg"),
    ("circle", 80, 80, 10, "accent"),
    ("poly", [(74.5, 80), (77.5, 77), (79.5, 79), (84.5, 74), (87.5, 77), (79.5, 85)], "ink"),
]

if __name__ == "__main__":
    build(ROOT, "#8E24AA", "#80CBC4", "#00332E", SHAPES, "SalonBook mark: scissors with a tick badge.",
          "SalonBook", "Salon & parlour bookings",
          ["Appointments and walk-ins.", "Earnings by day, service and staff."],
          ["No sign-up", "Works offline", "English + Hindi"])
