#!/usr/bin/env python3
"""Brainy Kids Academy Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Brainy Kids Academy turns early maths and thinking skills into short, happy games. Professor Hoot the owl cheers every right answer and gently says "try again" when a child gets one wrong, so learning never feels like a test.

★ Five lessons
• Counting: count the apples, stars and balloons
• Plus & Minus: add and take away, with pictures on Easy
• Times & Share: times tables and simple division
• Memory: turn over the cards and find the pairs
• Patterns: what comes next? Pictures, colours and number patterns

★ Three levels in every lesson
Easy, Medium and Hard. Win a level to open the next one, so children always play at the right step.

★ A new daily quiz
Ten mixed questions every day.

★ Made for young learners
• Big answer bubbles and clear, bright pictures
• Wrong answers are never punished: just try another one
• Up to three stars for getting answers right the first time
• Every lesson is new: questions change each time you play
• Sounds, music and vibration, each with its own switch

★ Safe and simple
• No sign-up, no login, no in-app purchases
• Works offline; progress stays on the phone
• Child-safe ads only, never in the middle of a lesson
• Links that leave the game are behind a parental check

Good for ages 4 to 10: number sense, mental maths, memory and logical thinking.
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Brainy Kids Academy", folder="GAME_04_Brainy_Kids_Academy", pkg="com.mayank.brainykidsacademy", version="1.0.0",
        title="Brainy Kids: Maths & Memory",
        short="Fun maths, memory and pattern games for kids with Professor Hoot the owl.",
        full=FULL,
        notes=["Counting, plus & minus, times tables", "Memory cards and patterns", "Easy, Medium and Hard levels", "Daily quiz, works offline"],
        category="Educational", ages="Ages 5 and under, 6-8 and 9-12", vibrate=True,
    ))
