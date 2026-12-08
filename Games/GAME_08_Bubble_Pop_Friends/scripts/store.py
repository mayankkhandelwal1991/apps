#!/usr/bin/env python3
"""Bubble Pop Friends Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Bubble Pop Friends is a gentle bubble shooter for children. Little chicks are stuck inside the bubbles, and only you can set them free!

Touch the screen to aim. A dotted line shows exactly where the bubble will go, even when it bounces off a wall. Lift your finger to shoot. Hit three or more bubbles of the same colour to pop them, and every bubble hanging underneath falls away. Free all the chicks to win the level.

★ 60 levels
More colours, more rows and more friends to rescue as you go. Every level has been checked by a computer player, so each one can be won.

★ Made for young players
• A clear aiming guide with wall bounces: no guessing
• Swap the next bubble whenever you like
• Freed chicks flap away happily with a cheerful "Yay!"
• Out of bubbles? Just try again, there are no timers
• A new daily bubble puzzle every day
• Sound, music and vibration, each with its own switch

★ Safe and simple
• No sign-up, no login, no in-app purchases
• Works offline; progress stays on the phone
• Child-safe ads only, never in the middle of a level
• Links that leave the game are behind a parental check

Ribbit the frog and the chicks are original characters made for this game.
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Bubble Pop Friends", folder="GAME_08_Bubble_Pop_Friends", pkg="com.mayank.bubblepopfriends", version="1.0.0",
        title="Bubble Pop Friends: Shooter",
        short="Aim, pop the bubbles and free the little chicks! 60 easy-to-aim levels for kids.",
        full=FULL,
        notes=["60 bubble levels", "Aiming guide with wall bounces", "Swap the next bubble", "Daily bubbles, works offline"],
        category="Puzzle", ages="Ages 6-8, 9-12 and 13-15 (and adults)", vibrate=True,
    ))
