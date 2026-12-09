#!/usr/bin/env python3
"""Sky Hop Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Sky Hop: a little chick is flying home. Tap to flap and guide it through the gaps between soft, puffy clouds!

★ One tap, gentle flying
Tap to flap up, let go to glide down. The chick tilts as it flies and its wings flutter with every tap.

★ No crashing, no game over
Clouds are soft: bump one and the chick goes "boing", sees a few stars and carries on through the gap. Every flight reaches the rainbow and the nest.

★ Berries and stars
A clean flight through a gap picks up a berry. Fewer bumps means more stars.

★ 30 levels + a daily flight
Blue mornings, orange sunsets, pink evenings and starry nights. Gaps get a little narrower and the flight a little longer as you go.

★ Safe and simple
• No sign-up, no login, no in-app purchases
• Works offline
• Child-safe ads only, never during a flight
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Sky Hop", folder="GAME_23_Sky_Hop", pkg="com.mayank.skyhop", version="1.0.0",
        title="Sky Hop: Tap to Fly",
        short="Tap to flap a little chick through soft clouds to its nest. No game over!",
        full=FULL,
        notes=["30 levels + daily flight", "One-tap gentle flying", "Soft clouds, no game over", "Works offline, no sign-up"],
        category="Casual", ages="Ages 5 and under and 6-8", vibrate=True,
    ))
