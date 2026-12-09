#!/usr/bin/env python3
"""Mini Golf Kids Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Mini Golf Kids: pull back, let go and plop the smiling ball into the hole!

★ Easy aiming
Put your finger anywhere on the course and pull back. A big arrow shows where the ball will go; pull further to hit harder. Let go to putt.

★ Fun courses
• Bouncy wooden walls
• Red bumpers that give the ball a boost
• Sand traps that slow it down
• Doglegs, zigzags, gates, islands and a bumper ring around the hole

★ 30 holes + a daily hole
10 courses, then mirrored versions, then mirrored with an extra sand trap. Every hole is checked to be playable near par.

★ Kind to beginners
• The hole gently pulls in slow balls
• After two putts the light bulb can show a good shot
• Any number of putts: everyone finishes every hole

★ Safe and simple
• No timer, no losing
• No sign-up, no login, no in-app purchases
• Works offline
• Child-safe ads only, never during a hole
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Mini Golf Kids", folder="GAME_28_Mini_Golf_Kids", pkg="com.mayank.minigolf", version="1.0.0",
        title="Mini Golf Kids: Putt Fun",
        short="Pull back to aim, let go to putt. Bumpers, sand and bouncy walls for kids.",
        full=FULL,
        notes=["30 holes + daily hole", "Bumpers, sand, bouncy walls", "Light-bulb shot helper", "Works offline, no sign-up"],
        category="Sports", ages="Ages 5 and under and 6-8", vibrate=True,
    ))
