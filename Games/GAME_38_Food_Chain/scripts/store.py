#!/usr/bin/env python3
"""Food Chain Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Food Chain: who eats what? Draw arrows from the Sun to plants to animals and build real food chains.

★ Draw the chain
Every chain starts with the Sun. Drag an arrow from the Sun to the plant that uses its light, then from the plant to the animal that eats it, and on up to the top predator. Little sparks of energy flow along your arrows.

★ Seven habitats
Wheat field (wheat, mouse, owl), meadow (carrot, rabbit, fox), garden (leaves, snail, hedgehog), flower bed (sunflower, bee, bird), savanna (acacia tree, giraffe, lion), ocean (seaweed, shrimp, fish, shark) and pond (pond plant, cricket, frog, snake, eagle).

★ Learn real science
Each animal tells you what it eats. Later chains add the words producer, consumer and top predator, and every habitat ends with a nature fact.

★ Think it through
Later chains add animals from other habitats. A wrong arrow is gently explained ("The shark does not eat the carrot plant").

★ 30 chains + a daily chain

★ Safe and simple
• No timer
• No sign-up, no login, no in-app purchases
• Works offline
• Child-safe ads only, never during a chain
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Food Chain", folder="GAME_38_Food_Chain", pkg="com.mayank.foodchain", version="1.0.0",
        title="Food Chain: Who Eats What?",
        short="Draw arrows from the Sun to plants to animals and learn who eats what!",
        full=FULL,
        notes=["30 chains + daily chain", "7 habitats, 25 living things", "Producers, consumers, predators", "Works offline, no sign-up"],
        category="Educational", ages="Ages 6-8", vibrate=True,
    ))
