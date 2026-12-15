#!/usr/bin/env python3
"""DocSafe artwork (tools/brand_art.py). Mark: a document (no badge: Play metadata policy). Original artwork."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from brand_art import build

SHAPES = [
    ("poly", [(32, 28), (62, 28), (76, 42), (76, 84), (32, 84)], "fg"),      # page with folded corner
    ("poly", [(62, 28), (62, 42), (76, 42)], "bg"),                          # fold
    ("rect", 40, 50, 66, 54, "bg"), ("rect", 40, 59, 66, 63, "bg"), ("rect", 40, 68, 56, 72, "bg"),
]

if __name__ == "__main__":
    build(ROOT, "#0F6E8C", "#F2A541", "#3A2405", SHAPES, "DocSafe mark: a document with a tick.",
          "DocSafe", "Document expiry reminders",
          ["Passport, licence, insurance, PUC.", "Reminders, photos and an app lock."],
          ["No sign-up", "Works offline", "English + Hindi"])
