#!/usr/bin/env python3
"""FollowUp artwork (tools/brand_art.py). Mark: a chat bubble with a clock badge. Original artwork."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from brand_art import build

SHAPES = [
    ("rect", 26, 34, 74, 68, "fg"),                                   # bubble
    ("poly", [(34, 66), (46, 66), (32, 80)], "fg"),                  # tail
    ("circle", 39, 51, 4, "bg"), ("circle", 50, 51, 4, "bg"), ("circle", 61, 51, 4, "bg"),
    ("circle", 76, 72, 13.5, "bg"),
    ("circle", 76, 72, 11, "accent"),
    ("rect", 74.8, 64, 77.2, 73.2, "ink"),                            # clock hands
    ("rect", 74.8, 70.8, 83, 73.2, "ink"),
]

if __name__ == "__main__":
    build(ROOT, "#4E3BB8", "#3DDC97", "#160C4A", SHAPES, "FollowUp mark: a chat bubble with a clock.",
          "FollowUp", "Lead & customer follow-ups",
          ["See who to follow up today.", "WhatsApp templates, notes and reminders."],
          ["No sign-up", "Works offline", "English + Hindi"])
