#!/usr/bin/env python3
"""Human Body Lab Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Human Body Lab: slide a magic X-ray lens over a friendly child and find what is inside!

★ An X-ray you can move
Hold the handle and slide the lens. Under it you see the insides: a beating heart, lungs that breathe, a busy brain, the stomach, liver and curly intestines. Other check-ups show the bones: skull, ribs, spine, hip bones, arm bones and the thigh bone.

★ Learn what each part does
Rest the lens on the right part and it is found: a short, simple fact is shown and read out, like "Your heart is a strong muscle. It pumps blood all around your body." Rest it on another part and the lens tells you its name.

★ 30 check-ups + a daily check-up
• Check-ups 1-10: find a part by its name, with a picture clue
• Check-ups 11-30: find a part by what it does ("Find what helps you breathe")
• The lens gets smaller as you get better

★ Gentle and simple
• The light bulb makes the right place glow
• No timer, no losing
• No sign-up, no login, no in-app purchases
• Works offline
• Child-safe ads only, never during a check-up
• Links that leave the app are behind a parental check

The body pictures are friendly cartoons, simplified for young children.
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Human Body Lab", folder="GAME_32_Human_Body_Lab", pkg="com.mayank.humanbodylab", version="1.0.0",
        title="Human Body Lab: X-ray Kids",
        short="Slide an X-ray lens to find the heart, lungs, brain and bones. Learn each job.",
        full=FULL,
        notes=["30 check-ups + daily check-up", "Organs and bones X-ray views", "Spoken facts for 12 body parts", "Works offline, no sign-up"],
        category="Educational", ages="Ages 6-8", vibrate=True,
    ))
