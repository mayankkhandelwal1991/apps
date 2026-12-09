#!/usr/bin/env python3
"""Mole Pop Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Mole Pop: the cheeky moles are popping out of their holes. Boop them with your squeaky toy hammer!

★ Quick fingers, gentle fun
Moles pop up, look around, blink and pop back down. Tap one to boop it: it sees stars and dives home with a "+1". Nobody gets hurt, it is a squeaky toy!

★ Golden moles and prickly hedgehogs
A shiny golden mole with a crown is worth 3 points. A hedgehog? Leave it alone: it is prickly!

★ 30 levels + a daily round
Start with 6 slow holes and grow to 12 holes, quicker moles and two at once.

★ Always a happy ending
Every round ends with stars: no lives, no game over.

★ Safe and simple
• No sign-up, no login, no in-app purchases
• Works offline
• Child-safe ads only, never during a round
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Mole Pop", folder="GAME_21_Mole_Pop", pkg="com.mayank.molepop", version="1.0.0",
        title="Mole Pop: Tap Game for Kids",
        short="Boop the moles, catch golden ones and skip the hedgehogs! 30 levels.",
        full=FULL,
        notes=["30 levels + daily round", "Golden moles and prickly hedgehogs", "Squeaky toy hammer, no game over", "Works offline, no sign-up"],
        category="Casual", ages="Ages 5 and under and 6-8", vibrate=True,
    ))
