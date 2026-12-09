#!/usr/bin/env python3
"""Time Machine Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Time Machine: climb aboard and put history in order!

★ Build a timeline
A card appears: the first aeroplane flight, the Great Pyramid, the first farms, people walking on the Moon. Tap the gap on the timeline where it belongs: oldest at the top, newest at the bottom.

★ Travel in time
Put it in the right place and the time machine whooshes you there, through a swirling time portal, to hear a fun fact.

★ 16 moments in history
Dinosaurs, cave paintings, the first farms, the invention of writing, the Great Pyramid, the first Olympic Games, paper, the printing press, the Taj Mahal, the first steam train, the light bulb, the first aeroplane flight, the first person in space, the Moon landing, the World Wide Web and smartphones.

★ Grow your thinking
Early trips show the years and use moments far apart. Later trips hide the years and use moments closer together. A wrong gap is explained: "Too early! The light bulb came after the steam train."

★ 30 trips + a daily trip

★ Safe and simple
• No timer
• No sign-up, no login, no in-app purchases
• Works offline
• Child-safe ads only, never during a trip
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Time Machine", folder="GAME_40_Time_Machine", pkg="com.mayank.timemachine", version="1.0.0",
        title="Time Machine: History Kids",
        short="Put dinosaurs, pyramids, planes and the Moon landing in order on a timeline!",
        full=FULL,
        notes=["30 trips + daily trip", "16 moments in history", "Time travel facts", "Works offline, no sign-up"],
        category="Educational", ages="Ages 6-8", vibrate=True,
    ))
