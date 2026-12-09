#!/usr/bin/env python3
"""Tower Stack Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Tower Stack: a friendly crane swings a smiling block over your tower. Tap to drop it!

★ One tap to play
Line the block up with the one below. Bits that stick out wobble off and tumble away, so the next block is a little smaller. Land it right in the middle for a "Perfect!" and the next block grows back a bit.

★ Up to the clouds
The tower rises, the camera follows, clouds drift past and the sky turns starry the higher you build. Finish the tower and a flag pops up on top.

★ 30 levels + a daily tower
From 5 blocks with a slow swing to 24 blocks with a quick one.

★ No game over
A miss just tumbles off: try again! Fewer misses means more stars.

★ Safe and simple
• No sign-up, no login, no in-app purchases
• Works offline
• Child-safe ads only, never while building
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Tower Stack", folder="GAME_22_Tower_Stack", pkg="com.mayank.towerstack", version="1.0.0",
        title="Tower Stack: Block Builder",
        short="Tap to drop smiling blocks and build a tower up to the clouds. No game over!",
        full=FULL,
        notes=["30 levels + daily tower", "One-tap stacking with perfect drops", "No game over", "Works offline, no sign-up"],
        category="Casual", ages="Ages 5 and under and 6-8", vibrate=True,
    ))
