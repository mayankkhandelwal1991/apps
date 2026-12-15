#!/usr/bin/env python3
"""SocietyBook artwork (tools/brand_art.py). Mark: an apartment block with windows and a tick badge (no badge: Play metadata policy). Original artwork."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from brand_art import build

SHAPES = [
    ("rrect", 30, 22, 78, 84, 4, "fg"),
    ("rrect", 37, 30, 47, 38, 1.5, "bg"), ("rrect", 61, 30, 71, 38, 1.5, "bg"),
    ("rrect", 37, 44, 47, 52, 1.5, "bg"), ("rrect", 61, 44, 71, 52, 1.5, "bg"),
    ("rrect", 37, 58, 47, 66, 1.5, "bg"), ("rrect", 61, 58, 71, 66, 1.5, "bg"),
    ("rrect", 49, 70, 59, 84, 1.5, "bg"),
]

if __name__ == "__main__":
    build(ROOT, "#2E7D32", "#FFD54F", "#1B3A1C", SHAPES, "SocietyBook mark: an apartment block with a tick badge.",
          "SocietyBook", "Society maintenance & expenses",
          ["Which flats paid this month, at a glance.", "Every rupee in and out of the fund."],
          ["No sign-up", "Works offline", "English + Hindi"])
