#!/usr/bin/env python3
"""Solar System Explorer Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Solar System Explorer: put every planet on its path around the Sun and learn something new about each one!

★ Build the Solar System
Drag Mercury, Venus, Earth, Mars, Jupiter, Saturn, Uranus and Neptune onto their paths. When a planet is in the right place it starts circling the smiling Sun, and the inner planets race while the outer ones stroll.

★ A fact for every planet
Each planet shows and reads out one simple fact: Jupiter is the biggest planet, Venus is the hottest, Saturn's rings are made of ice and rock, Uranus spins on its side.

★ Space questions
After the planets are in place, answer picture questions such as "Which is the red planet?" or "Which planet do we live on?".

★ 30 missions + a daily mission
• Missions 1-5: three planets, with faint outlines showing where they go
• Missions 6-20: more planets and two or three questions
• Missions 21-30: all eight planets on empty paths

★ Gentle for young explorers
• A wrong path just bounces the planet back and tells you its number from the Sun
• No timer, no losing
• No sign-up, no login, no in-app purchases
• Works offline
• Child-safe ads only, never during a mission
• Links that leave the app are behind a parental check

Planet sizes and distances are not drawn to scale, so that everything fits on a phone screen.
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Solar System Explorer", folder="GAME_31_Solar_System_Explorer", pkg="com.mayank.solarsystemexplorer", version="1.0.0",
        title="Solar System Explorer: Kids",
        short="Put the 8 planets on their paths around the Sun and learn a fact about each.",
        full=FULL,
        notes=["30 missions + daily mission", "All 8 planets with spoken facts", "Space picture questions", "Works offline, no sign-up"],
        category="Educational", ages="Ages 6-8", vibrate=True,
    ))
