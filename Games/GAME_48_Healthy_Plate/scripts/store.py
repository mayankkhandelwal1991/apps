#!/usr/bin/env python3
"""Healthy Plate Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Healthy Plate: fill a lunch plate with every food group and watch the energy bar grow!

★ Build a balanced plate
The plate is split into coloured parts: vegetables, fruit, grains and protein, with a glass for dairy. Tap foods on the shelf to put them where they belong.

★ Learn the food groups
Broccoli, carrots and corn are vegetables. Rice, bread and pasta are grains. Eggs, fish and beans are protein. Each group says why it is good for you.

★ Treats are for sometimes
Donuts, sweets and fizzy drinks are on the shelf too. Leave them there!

★ Snack time
Which is the better everyday snack, an apple or a lollipop?

★ A happy, hungry friend
Every healthy meal goes munch, munch and fills up the energy bar.

★ 30 lunches + a daily lunch

★ Safe and simple
• No timer
• No sign-up, no login, no in-app purchases
• Works offline
• Child-safe ads only, never during a meal
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Healthy Plate", folder="GAME_48_Healthy_Plate", pkg="com.mayank.healthyplate", version="1.0.0",
        title="Healthy Plate: Kids Food Game",
        short="Fill a plate with vegetables, fruit, grains and protein to learn healthy eating!",
        full=FULL,
        notes=["30 lunches + daily lunch", "Five food groups", "Everyday food and treats", "Works offline, no sign-up"],
        category="Educational", ages="Ages 5 and under and 6-8", vibrate=True,
    ))
