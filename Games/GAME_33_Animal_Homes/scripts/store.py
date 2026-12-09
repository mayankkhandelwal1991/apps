#!/usr/bin/env python3
"""Animal Homes Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Animal Homes: fly a hot-air balloon around the world and drop every animal in its real home!

★ Six living homes
Ocean waves and seaweed, a misty rainforest, hot desert dunes, polar ice with falling snow, the golden savanna and a pond with reeds and lily pads. Swipe the world or tap the little map to fly over them.

★ 23 animals
Octopus, dolphin, shark, whale, crab, monkey, gorilla, parrot, tiger, camel, scorpion, lizard, snake, penguin, polar bear, reindeer, lion, giraffe, zebra, elephant, frog, duck and swan.

★ Learn as you play
Drop an animal in the right home and it hops happily and tells you a true fact: "Camels store fat in their humps for long trips." Drop it in the wrong home and it floats back up and tells you what it needs: "The penguin needs ice and snow."

★ 30 trips + a daily trip
• Trips 1-10: three to four homes, with names
• Trips 11-15: five homes
• Trips 16-30: all six homes, no names

★ Gentle for young children
• No timer, no losing
• No sign-up, no login, no in-app purchases
• Works offline
• Child-safe ads only, never during a trip
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Animal Homes", folder="GAME_33_Animal_Homes", pkg="com.mayank.animalhomes", version="1.0.0",
        title="Animal Homes: Habitats Kids",
        short="Fly a balloon over 6 habitats and drop 23 animals in their real homes.",
        full=FULL,
        notes=["30 trips + daily trip", "6 habitats, 23 animals", "Spoken animal facts", "Works offline, no sign-up"],
        category="Educational", ages="Ages 5 and under and 6-8", vibrate=True,
    ))
