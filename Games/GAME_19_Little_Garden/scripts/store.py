#!/usr/bin/env python3
"""Little Garden Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Little Garden: plant a seed, look after it, and watch it grow!

★ Six things to grow
Carrots, tomatoes, sunflowers, strawberries, pumpkins and corn. Each one grows from a seed to a sprout, to a leafy plant, to a bud, and then it is ready to pick.

★ Take care of your plants
Plants ask for what they need: water from the watering can, sunshine, or a hand to shoo a ladybird away. Water drops fall, sun rays sparkle and the plant bounces up a little taller.

★ Learn to read the plant
In later levels there are no thought bubbles: dry soil means water, a pale plant under a cloud means sunshine, and a ladybird means... shoo!

★ Fill the basket
Every garden has a basket order, like "3 carrots and 2 sunflowers". Pick them all to finish.

★ 30 levels + a daily garden
From 3 patches and 2 crops up to 6 patches and all 6 crops.

★ Safe and simple
• No timer, plants never die
• No sign-up, no login, no in-app purchases
• Works offline
• Child-safe ads only, never while gardening
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Little Garden", folder="GAME_19_Little_Garden", pkg="com.mayank.littlegarden", version="1.0.0",
        title="Little Garden: Grow & Pick",
        short="Plant seeds, water them, give sunshine and pick your crops. 30 gardens!",
        full=FULL,
        notes=["30 levels + daily garden", "6 crops, 5 growth stages", "Water, sun and ladybird care", "Works offline, no sign-up"],
        category="Educational", ages="Ages 5 and under and 6-8", vibrate=True,
    ))
