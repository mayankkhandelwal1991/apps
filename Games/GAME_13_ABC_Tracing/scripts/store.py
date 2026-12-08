#!/usr/bin/env python3
"""ABC Tracing Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
ABC Tracing helps little hands learn to write letters and numbers, one happy line at a time.

★ 62 things to trace
Capital letters A-Z, small letters a-z and numbers 0-9, each with the right stroke order.

★ Easy to follow
• Start at the green dot and follow the arrow
• A dashed path shows the way; a star runs along it if you wait
• Lift your finger? Carry on where you stopped, or start the line again

★ A magic crayon
Pick red, orange, green, blue, purple or rainbow. Sparkles follow your finger and every finished line pops.

★ A is for apple
Finish a letter and it glows in rainbow colours, then its picture pops in: apple, ball, cake, duck… all the way to zebra. The phone says it out loud too (using your phone's own voice, no internet needed). Numbers show the right count of stars.

★ Letter of the day
A new letter or number to practise every day.

★ Safe and simple
• No sign-up, no login, no in-app purchases
• Works offline
• Child-safe ads only, never while tracing
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="ABC Tracing", folder="GAME_13_ABC_Tracing", pkg="com.mayank.abctracing", version="1.0.0",
        title="ABC Tracing: Letters & 123",
        short="Trace A-Z, a-z and 0-9 with a rainbow crayon. A is for apple!",
        full=FULL,
        notes=["Trace A-Z, a-z and 0-9", "Green dot + arrow show stroke order", "A picture and spoken word for each letter", "Works offline, no sign-up"],
        category="Educational", ages="Ages 5 and under and 6-8", vibrate=True,
    ))
