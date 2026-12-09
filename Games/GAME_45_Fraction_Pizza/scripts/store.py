#!/usr/bin/env python3
"""Fraction Pizza Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Fraction Pizza: run a pizza shop and learn fractions, one slice at a time!

★ Cut the pizza
A customer wants 3/4 of a pizza with mushrooms. The bottom number says how many equal slices: cut it into 4!

★ Add the toppings
The top number says how many slices get toppings. Tap 3 slices for pepperoni, mushrooms, olives, peppers or tomatoes, then ring the bell to serve.

★ Halves to eighths
Start with halves and quarters, then thirds and sixths, then eighths.

★ Think like a chef
Later orders come on pizzas already cut into more slices: half of a pizza cut into 8 is 4 slices! And customers ask which of two pizzas has more topping.

★ Friendly help
Too many slices or not enough? The customer explains what the fraction means so you can fix it.

★ 30 shops + daily pizzas

★ Safe and simple
• No timer
• No sign-up, no login, no in-app purchases
• Works offline
• Child-safe ads only, never during an order
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Fraction Pizza", folder="GAME_45_Fraction_Pizza", pkg="com.mayank.fractionpizza", version="1.0.0",
        title="Fraction Pizza: Kids Maths",
        short="Cut pizzas into halves, thirds and quarters and add toppings to learn fractions!",
        full=FULL,
        notes=["30 shops + daily pizzas", "Halves to eighths", "Equal parts and comparing", "Works offline, no sign-up"],
        category="Educational", ages="Ages 6-8", vibrate=True,
    ))
