#!/usr/bin/env python3
"""Monument Builder Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Monument Builder: build the wonders of the world, piece by piece!

★ Build from the ground up
Tap a piece, then tap its outline on the building site. Every piece needs something underneath it, so you have to think like a real builder: base first, then the walls, then the dome or the spire. Pieces land with a satisfying thud.

★ Eight famous monuments
The Great Pyramid (Egypt), the Eiffel Tower (France), the Taj Mahal (India), the Leaning Tower of Pisa (Italy), Big Ben (United Kingdom), the Great Wall (China), the Sydney Opera House (Australia) and the Gateway of India.

★ Raise the flag
Finish a monument and the sky turns golden, the country's flag goes up and you hear a fact about it.

★ Geography too
Later monuments ask: which country is it in? And watch out for a piece from a different monument!

★ 30 monuments + a daily monument

★ Safe and simple
• No timer
• No sign-up, no login, no in-app purchases
• Works offline
• Child-safe ads only, never while building
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Monument Builder", folder="GAME_41_Monument_Builder", pkg="com.mayank.monumentbuilder", version="1.0.0",
        title="Monument Builder: World Kids",
        short="Build the Pyramid, Eiffel Tower, Taj Mahal and more, piece by piece!",
        full=FULL,
        notes=["30 builds + daily monument", "8 world monuments", "Flags and countries", "Works offline, no sign-up"],
        category="Educational", ages="Ages 6-8", vibrate=True,
    ))
