#!/usr/bin/env python3
"""PadhaiPlan artwork (tools/brand_art.py). Mark: an open book with a target-tick badge. Original artwork."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from brand_art import build

SHAPES = [
    ("poly", [(24, 44), (36, 41), (46, 42), (52, 46), (52, 80), (46, 76), (36, 75), (24, 78)], "fg"),   # left page
    ("poly", [(56, 46), (62, 42), (72, 41), (84, 44), (84, 78), (72, 75), (62, 76), (56, 80)], "fg"),   # right page
    ("rect", 29, 51, 46, 54, "bg"), ("rect", 29, 58, 46, 61, "bg"), ("rect", 29, 65, 42, 68, "bg"),
    ("rect", 62, 51, 79, 54, "bg"), ("rect", 62, 58, 79, 61, "bg"),
    ("circle", 76, 34, 12.5, "bg"),
    ("circle", 76, 34, 10, "accent"),
    ("poly", [(70.2, 34.4), (72.6, 32), (74.8, 34.2), (79.6, 29.4), (82, 31.8), (74.8, 39)], "ink"),
]

if __name__ == "__main__":
    build(ROOT, "#0B7A5A", "#FF7A45", "#0A2E23", SHAPES, "PadhaiPlan mark: an open book with a tick.",
          "PadhaiPlan", "Study planner & timer",
          ["Subjects, chapters and exam countdown.", "Study timer, streaks and daily reminders."],
          ["No sign-up", "Works offline", "English + Hindi"])
