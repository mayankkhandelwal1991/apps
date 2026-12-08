#!/usr/bin/env python3
"""Happy Pet World Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Happy Pet World is a gentle pet care game for young children. Adopt a puppy, kitten or bunny, give it a name and look after it every day.

★ Your own pet
Your pet breathes, blinks, wags its tail, giggles when you tap it and tells you what it would like: "I'm hungry!", "Bath time?", "Let's play!"

★ Lots to do
• Food: pick an apple, carrot, treat or cookie and watch your pet munch
• Bath: rub your finger over your pet to make soap bubbles, then rinse
• Play: throw the ball and your pet jumps to catch it
• Sleep: turn off the lights and watch the Zzz float up

★ Coins, hats and rooms
Caring for your pet earns coins and love levels. Spend coins on a party hat, a pink bow, a sun cap, a flower or a crown, and paint the room peach, mint, lilac or starry night.

★ Kind by design
Your pet never gets sick and never runs away. When you are away it only gets a little hungry or sleepy, and it is always happy to see you again. A daily gift brings 10 coins.

★ Safe and simple
• No sign-up, no login, no in-app purchases
• Works offline
• No camera, no microphone, no chat
• Child-safe ads only, never during care
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Happy Pet World", folder="GAME_02_Happy_Pet_World", pkg="com.mayank.happypetworld", version="1.0.0",
        title="Happy Pet World: Pet Care",
        short="Adopt a puppy, kitten or bunny. Feed, wash, play and dress up your pet!",
        full=FULL,
        notes=["Adopt a puppy, kitten or bunny", "Feed, bath, play and sleep", "Hats and room colours in the shop", "Daily gift"],
        category="Casual", ages="Ages 5 and under and 6-8", vibrate=True,
    ))
