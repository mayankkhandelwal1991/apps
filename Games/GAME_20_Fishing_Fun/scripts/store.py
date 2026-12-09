#!/usr/bin/env python3
"""Fishing Fun Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Fishing Fun: a little bear in a red boat needs your help to catch the right fish!

★ Read the order card
"2 red fish and 1 yellow fish". Later: "1 striped fish and 2 spotty fish". Then: "1 big blue fish and 2 little green fish". A playful way to practise colours, patterns, sizes and counting.

★ Tap to fish
Tap a fish and the hook drops down to it. The right fish comes up to the bucket; a fish that is not on the card is put back with a splash. And watch out: sometimes you hook an old boot!

★ A living pond
Fish swim in both directions, wag their tails and blow bubbles while seaweed sways and the boat bobs on the waves.

★ 30 levels + a daily catch
More fish, faster fish and trickier orders as you go.

★ Safe and simple
• No timer, no losing
• No sign-up, no login, no in-app purchases
• Works offline
• Child-safe ads only, never while fishing
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Fishing Fun", folder="GAME_20_Fishing_Fun", pkg="com.mayank.fishingfun", version="1.0.0",
        title="Fishing Fun for Kids",
        short="Catch the fish on the card: colours, stripes, spots and sizes. 30 ponds!",
        full=FULL,
        notes=["30 levels + daily catch", "Colours, patterns, sizes, counting", "Animated pond and boat", "Works offline, no sign-up"],
        category="Educational", ages="Ages 5 and under and 6-8", vibrate=True,
    ))
