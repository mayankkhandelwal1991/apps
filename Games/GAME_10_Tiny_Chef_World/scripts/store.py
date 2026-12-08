#!/usr/bin/env python3
"""Tiny Chef World Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Tiny Chef World is a cheerful cooking game for little chefs. Hungry animal friends come to your counter and show you what they would like. Can you make it just right?

★ Three yummy kitchens
• Burgers: bun, a sizzling patty from the grill, cheese, lettuce, tomato and onion
• Pizza: dough, sauce, cheese and toppings, then into the hot oven
• Ice cream: a crunchy cone, strawberry, vanilla, chocolate or mint scoops, syrup, sprinkles and a cherry on top

★ Easy for small hands
The recipe is shown as a row of pictures, and the next step glows. Tap the ingredients in order and watch each one drop onto the plate. A wrong tap just bounces off. If a child waits, the right ingredient gives a little wiggle.

★ 30 days of cooking
Each day brings more customers and bigger orders. Burgers first, then pizza, then ice cream, then all three mixed. Perfect days earn 3 stars, and every day ends with happy customers. There is no way to lose.

★ Daily special
A new set of orders every day.

★ Safe and simple
• No sign-up, no login, no in-app purchases
• Works offline
• Original drawings, sounds and music
• Child-safe ads only, never during cooking
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Tiny Chef World", folder="GAME_10_Tiny_Chef_World", pkg="com.mayank.tinychefworld", version="1.0.0",
        title="Tiny Chef World: Kids Cooking",
        short="Cook burgers, pizza and ice cream for cute animal friends. No way to lose!",
        full=FULL,
        notes=["30 days of cooking", "Burgers, pizza and ice cream", "Daily special", "Works offline, no sign-up"],
        category="Educational", ages="Ages 5 and under and 6-8", vibrate=True,
    ))
