#!/usr/bin/env python3
"""Recycle Hero Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Recycle Hero: rubbish is rolling down the conveyor belt! Flick each thing into the right bin.

★ Flick to sort
Swipe a banana peel down into the compost bin, a newspaper into paper, a can into metal. Or just tap the bin. The lid pops open with a clang!

★ Five kinds of bins
Paper, plastic, glass, metal and compost. Start with two bins and work up to all five.

★ Learn as you play
Sort three in a row and the recycling hero shares a real fact: glass can be recycled forever, plastic bottles can become fleece jumpers, worms love banana peels!

★ Friendly mistakes
Wrong bin? The game tells you where it really goes. Too slow? It rolls off the belt, and you learn where it belongs.

★ 30 recycle yards + a daily sort

★ Safe and simple
• No sign-up, no login, no in-app purchases
• Works offline
• Child-safe ads only, never during sorting
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Recycle Hero", folder="GAME_47_Recycle_Hero", pkg="com.mayank.recyclehero", version="1.0.0",
        title="Recycle Hero: Kids Sorting",
        short="Flick rubbish into paper, plastic, glass, metal and compost bins!",
        full=FULL,
        notes=["30 yards + daily sort", "Five kinds of bins", "Real recycling facts", "Works offline, no sign-up"],
        category="Educational", ages="Ages 5 and under and 6-8", vibrate=True,
    ))
