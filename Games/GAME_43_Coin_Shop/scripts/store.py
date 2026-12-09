#!/usr/bin/env python3
"""Coin Shop Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Coin Shop: run your own little shop and learn to count money!

★ Serve the customers
Bunny wants an apple. It costs 7. Tap coins from your purse onto the counter until it adds up to 7, then tap Pay. The till goes ka-ching and Bunny hops for joy.

★ Count with coins
Start with 1 and 2 coins, then add 5s, then 10s. The counter shows the total as you go, and you can tap a coin to take it back.

★ Give change
On later days customers pay with a big coin. Work out the change and give it back.

★ Gentle help
Too much or not enough? The customer tells you the total and what is needed, so you can fix it.

★ 30 shop days + a daily shop
Fruit, bread, cheese, toys, books and more, with six animal customers.

★ Safe and simple
• Pretend coins only: no real money, no purchases
• No timer
• No sign-up, no login, no in-app purchases
• Works offline
• Child-safe ads only, never while serving
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Coin Shop", folder="GAME_43_Coin_Shop", pkg="com.mayank.coinshop", version="1.0.0",
        title="Coin Shop: Kids Money Maths",
        short="Run a little shop: count coins to the price and give change to customers!",
        full=FULL,
        notes=["30 shop days + daily shop", "Coins 1, 2, 5 and 10", "Paying and giving change", "Works offline, no sign-up"],
        category="Educational", ages="Ages 5 and under and 6-8", vibrate=True,
    ))
