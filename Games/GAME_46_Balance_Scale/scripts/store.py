#!/usr/bin/env python3
"""Balance Scale Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Balance Scale: add number blocks until the scale is perfectly level!

★ Make it level
A pumpkin weighing 13 sits on one side. Drop 1, 2, 5 and 10 blocks on the other side. The scale tips and wobbles as you go, and the needle turns green when both sides match.

★ Too heavy? Take one off
Tap a block on the scale to take it off. Use the fewest blocks for the most stars.

★ Mystery boxes
Later, the weight is hidden. Watch which way the scale tips to work out how heavy the box is.

★ Which is heavier?
A mouse or a cat? A car or an elephant? Guess which real thing is heavier, then see roughly how much each one weighs.

★ 30 balances + a daily balance

★ Safe and simple
• No timer
• No sign-up, no login, no in-app purchases
• Works offline
• Child-safe ads only, never during a round
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Balance Scale", folder="GAME_46_Balance_Scale", pkg="com.mayank.balancescale", version="1.0.0",
        title="Balance Scale: Kids Maths",
        short="Add number blocks to balance the scale and guess which things are heavier!",
        full=FULL,
        notes=["30 balances + daily balance", "Adding and making totals", "Mystery boxes and real weights", "Works offline, no sign-up"],
        category="Educational", ages="Ages 5 and under and 6-8", vibrate=True,
    ))
