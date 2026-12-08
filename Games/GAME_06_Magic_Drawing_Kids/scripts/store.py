#!/usr/bin/env python3
"""Magic Drawing Kids Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Magic Drawing Kids is a happy art studio for little artists, with a colouring book and a magic doodle pad.

★ Colouring book: 16 original pictures
A smiling sun, a little house, a butterfly, a kitty, a rocket, a cupcake, an owl and more. Pick a colour and tap any part of the picture: the colour spreads out from your finger with a sprinkle of sparkles. No going over the lines, so even the youngest children get a beautiful result.

★ Magic fills
Besides 18 crayon colours there are three magic fills: a moving rainbow, polka dots and twinkling stars.

★ Magic doodle
Draw anything with five brushes: crayon, rainbow, glow (on a night-sky page), sparkle and star stamps. Big or small brush, 18 colours, undo and clear.

★ Made for small hands
• Big buttons and simple tools
• Undo any time
• Every coloured picture is saved in the book automatically
• A new picture of the day
• Cheerful sounds and music, each with its own switch

★ Safe and simple
• No sign-up, no login, no in-app purchases
• Works offline; pictures stay on the phone
• No camera, no photos, no microphone access
• Child-safe ads only, never while drawing
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Magic Drawing Kids", folder="GAME_06_Magic_Drawing_Kids", pkg="com.mayank.magicdrawingkids", version="1.0.0",
        title="Magic Drawing Kids: Colouring",
        short="Tap-to-fill colouring book and magic rainbow brushes for little artists.",
        full=FULL,
        notes=["16 colouring pictures", "Rainbow, dots and star fills", "Magic doodle with 5 brushes", "Works offline, no sign-up"],
        category="Educational", ages="Ages 5 and under, 6-8 and 9-12", vibrate=True,
    ))
