#!/usr/bin/env python3
"""Sink or Float Lab Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Sink or Float Lab: a first science experiment! Guess, drop it in the water, and find out why.

★ Guess first
Will the key sink or float? What about an apple, a sponge, a spoon or a coconut? Tap Float or Sink.

★ Then watch
The thing drops into a glass tank with a real splash. Floaters bob on the waves; sinkers glide down to the sand, and they all stay in the tank so you can compare them.

★ Learn why
Every result comes with a simple reason: "Metal is heavy for its size, so it sinks." "The orange peel is full of tiny air pockets, like a life jacket." A wrong guess is never a failure, just a discovery.

★ 20 everyday things
Apple, orange, banana, ball, balloon, sponge, pencil, boat, leaf, coconut, key, spoon, scissors, anchor, nut and bolt, bell, ring, egg, potato and magnet.

★ 30 experiments + a daily experiment
Later experiments ask "Which one sinks?" with two things side by side.

★ Safe and simple
• No timer
• No sign-up, no login, no in-app purchases
• Works offline
• Child-safe ads only, never during an experiment
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Sink or Float Lab", folder="GAME_36_Sink_or_Float_Lab", pkg="com.mayank.sinkorfloat", version="1.0.0",
        title="Sink or Float Lab: Science",
        short="Guess if it sinks or floats, drop it in the water tank, and learn why!",
        full=FULL,
        notes=["30 experiments + daily experiment", "20 everyday things", "A reason for every result", "Works offline, no sign-up"],
        category="Educational", ages="Ages 5 and under and 6-8", vibrate=True,
    ))
