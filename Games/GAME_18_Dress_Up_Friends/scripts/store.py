#!/usr/bin/env python3
"""Dress Up Friends Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Dress Up Friends: what should we wear today?

★ 4 animal friends
Benny Bear, Bella Bunny, Kiki Kitty and Pip Panda wave, blink and jump for joy when they are dressed.

★ 6 kinds of day
Snow day, beach day, rainy day, party, bedtime and sports day, each with its own moving scene: falling snow, rain drops, confetti, twinkling stars.

★ 36 things to wear
Hats, tops, trousers and skirts, shoes and fun extras like an umbrella, a balloon, a teddy and a magic wand. Each piece is said out loud when you put it on.

★ Learn by playing
Circles at the top show what the day needs. Press Ready: if something is not quite right, the friend tells you what to change. The light bulb points to a good choice.

★ 30 levels + a daily outfit
Start with 2 things to choose and grow to a full outfit.

★ Safe and simple
• No sign-up, no login, no in-app purchases
• Works offline
• Child-safe ads only, never while dressing
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Dress Up Friends", folder="GAME_18_Dress_Up_Friends", pkg="com.mayank.dressupfriends", version="1.0.0",
        title="Dress Up Friends for Kids",
        short="Dress 4 animal friends for snow, rain, beach, parties and bedtime!",
        full=FULL,
        notes=["30 levels + daily outfit", "4 friends, 6 kinds of day", "36 things to wear, spoken names", "Works offline, no sign-up"],
        category="Educational", ages="Ages 5 and under and 6-8", vibrate=True,
    ))
