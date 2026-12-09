#!/usr/bin/env python3
"""Rocket Lander Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Rocket Lander: fly a little rocket and land it gently to bring parcels to friendly aliens!

★ One-finger flying
Hold your finger down to fire the engine, let go to drift down. Hold on the left or right side of the screen to fly that way.

★ Land softly
Slow down above the landing pad with the waving alien and touch down gently. Too fast? Boing! The rocket just bounces up and you try again. No crashes, no explosions.

★ 30 flights + a daily flight
• First flights: one big pad
• Then two parcels to deliver
• Later: wind that pushes you sideways and a landing pad that slides

★ Learn while playing
Gentle practice in timing, control and cause and effect: more engine, more lift.

★ Safe and simple
• No timer, no losing
• No sign-up, no login, no in-app purchases
• Works offline
• Child-safe ads only, never during a flight
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Rocket Lander", folder="GAME_29_Rocket_Lander", pkg="com.mayank.rocketlander", version="1.0.0",
        title="Rocket Lander: Space Kids",
        short="Hold to fly a little rocket and land gently to bring parcels to friendly aliens.",
        full=FULL,
        notes=["30 flights + daily flight", "One-finger flying", "Soft bounces, no crashes", "Works offline, no sign-up"],
        category="Casual", ages="Ages 5 and under and 6-8", vibrate=True,
    ))
