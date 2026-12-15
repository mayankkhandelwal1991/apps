#!/usr/bin/env python3
"""PetCare artwork (tools/brand_art.py). Mark: a paw print (no badge: Play metadata policy). Original artwork."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "tools"))
from brand_art import build

SHAPES = [
    ("circle", 54, 64, 17, "fg"),
    ("circle", 33, 44, 8, "fg"), ("circle", 46, 32, 8, "fg"), ("circle", 62, 32, 8, "fg"), ("circle", 75, 44, 8, "fg"),
]

if __name__ == "__main__":
    build(ROOT, "#00796B", "#FFB74D", "#003D33", SHAPES, "PetCare mark: a paw print (no badge: Play metadata policy).",
          "PetCare", "Vaccines, vet visits & reminders",
          ["Every vaccine and deworming, with due dates.", "A reminder before anything is missed."],
          ["No sign-up", "Works offline", "English + Hindi"])
