#!/usr/bin/env python3
"""Little Car Racing Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Little Car Racing is a gentle racing game made for young children. Your smiling little car zooms down a sunny country road: change lanes, grab the spinning coins and steer around the cones.

★ So easy to play
Tap the left or right side of the road, swipe, or use the big arrow buttons to change lanes. That's it!

★ Nobody crashes
Bumping a cone just slows the car for a moment and a puddle makes it spin with a splash. Every race reaches the finish line with confetti.

★ 30 races
Races get a little faster and busier as you go. Collect most of the coins for 3 stars. Blue arrow pads give a speed boost.

★ Garage
Earn stars to unlock five cute cars: Zippy, Bluey, Sunny, Minty and Grape.

★ Daily race
A new road every day.

★ Safe and simple
• No sign-up, no login, no in-app purchases
• Works offline
• Original drawings, sounds and music
• Child-safe ads only, never during a race
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Little Car Racing", folder="GAME_05_Little_Car_Racing", pkg="com.mayank.littlecarracing", version="1.0.0",
        title="Little Car Racing for Kids",
        short="Gentle lane racing for kids: grab coins, dodge cones, unlock cute cars.",
        full=FULL,
        notes=["30 races and a daily race", "Tap or swipe to change lanes", "Five cars to unlock", "Works offline, no sign-up"],
        category="Racing", ages="Ages 5 and under and 6-8", vibrate=True,
    ))
