#!/usr/bin/env python3
"""World Map Explorer Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
World Map Explorer: fly a little red plane around the world and fill your passport with stamps!

★ Tap the map, the plane flies there
A colourful world map with seven continents and five oceans, drifting clouds and gentle waves. Tap where you think the answer is and watch the plane fly.

★ Questions that grow with your child
• "Where is Africa?" - find the seven continents (first journeys show their names)
• "Where is the Pacific Ocean?" - find the five oceans
• "Where do wild kangaroos live?" - animals and their homelands
• "Where is the Eiffel Tower?" - eight famous places, each with its own drawing

★ A fact for every stamp
Every right answer stamps your passport and tells a simple, true fact, like "Antarctica is the coldest place on Earth" or "The Pacific is the biggest and deepest ocean." A wrong tap tells you where the plane landed, so every tap teaches something.

★ 30 journeys + a daily journey

★ Safe and simple
• No timer, no losing
• No sign-up, no login, no in-app purchases
• Works offline
• Child-safe ads only, never during a journey
• Links that leave the app are behind a parental check

The map is simplified and drawn for children; shapes and borders are not exact.
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="World Map Explorer", folder="GAME_34_World_Map_Explorer", pkg="com.mayank.worldmapexplorer", version="1.0.0",
        title="World Map Explorer for Kids",
        short="Fly a plane around the world map: continents, oceans, animals and landmarks.",
        full=FULL,
        notes=["30 journeys + daily journey", "7 continents, 5 oceans", "Animals and 8 famous landmarks", "Works offline, no sign-up"],
        category="Educational", ages="Ages 6-8", vibrate=True,
    ))
