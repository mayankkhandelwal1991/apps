#!/usr/bin/env python3
"""Number Line Frog Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Number Line Frog: hop, hop, gulp! Help a hungry frog catch bugs on a number line of lily pads.

★ Hop to the bug
The frog is on 3. The bug is on 8. Tap the jump cards (+1, +2, +5) to hop along the lily pads and land exactly on the bug. Every hop leaves a dotted arc with its number, so you can see the sum you made.

★ Forward and back
Later ponds add backward jumps (−1, −2, −5), so you can jump past and come back.

★ Where will it land?
In guess rounds the frog is about to jump: 6 + 4 = ? Tap the lily pad where it will land.

★ Bigger and bigger
Number lines from 0 to 10, then 0 to 20, then 0 to 30. Use the fewest hops for the most stars.

★ 30 ponds + a daily pond

★ Safe and simple
• No timer
• No sign-up, no login, no in-app purchases
• Works offline
• Child-safe ads only, never during a pond
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Number Line Frog", folder="GAME_44_Number_Line_Frog", pkg="com.mayank.numberfrog", version="1.0.0",
        title="Number Line Frog: Kids Maths",
        short="Hop a frog along lily pads with +2, +5 and back jumps to catch the bugs!",
        full=FULL,
        notes=["30 ponds + daily pond", "Adding and taking away", "Number lines to 10, 20, 30", "Works offline, no sign-up"],
        category="Educational", ages="Ages 5 and under and 6-8", vibrate=True,
    ))
