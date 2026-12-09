#!/usr/bin/env python3
"""GK Quiz Adventure Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
GK Quiz Adventure: a board game full of questions! Roll the dice, hop the owl along the path and answer your way to the trophy.

★ Roll and hop
Tap to roll the dice. The owl hops square by square. Rocket squares boost you forward!

★ Five kinds of questions
Every coloured square asks a question:
🔬 Science: what do plants need to grow? What is H₂O?
🌿 Nature: how many legs does a spider have? How do bats find their way?
🚀 Space: which is the Red Planet? Who first walked on the Moon?
🌍 Geography: which is the biggest ocean? What is the capital of France?
🏛️ History: who built the pyramids? Who painted the Mona Lisa?

★ Learn from every answer
Pick from three answers. Wrong? The right one lights up, so you learn it for next time.

★ Grows with your child
Easy questions first, then harder ones in later adventures.

★ 30 adventures + a daily adventure

★ Safe and simple
• No timer
• No sign-up, no login, no in-app purchases
• Works offline
• Child-safe ads only, never during a game
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="GK Quiz Adventure", folder="GAME_50_GK_Quiz_Adventure", pkg="com.mayank.gkquiz", version="1.0.0",
        title="GK Quiz Adventure for Kids",
        short="Roll the dice and answer science, nature, space, geography and history quizzes",
        full=FULL,
        notes=["30 adventures + daily adventure", "60 questions in five topics", "Easy to harder", "Works offline, no sign-up"],
        category="Educational", ages="Ages 6-8", vibrate=True,
    ))
