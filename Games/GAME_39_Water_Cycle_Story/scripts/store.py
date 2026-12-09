#!/usr/bin/env python3
"""Water Cycle Story Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Water Cycle Story: be the weather! Warm the sea, build a cloud, make it rain and fill the lake.

★ Make the water cycle happen
• Tap the Sun to warm the sea, and watch vapour rise (evaporation).
• Blow the wind to push the cloud up the cold mountain, where it grows big and grey (condensation).
• Tap the heavy cloud to make it rain (precipitation).
• Watch the water run down the river into the lake (collection).

★ Snow days
On cold days the cloud snows on the mountain top. Tap the Sun to melt the snow so it can flow.

★ A story every time
Fill the ducks' lake, water the thirsty farm, fill the village well, give the dry forest a drink. Every story needs one, two or three full cycles.

★ Learn the words
Each step is explained in simple words and read aloud. Later stories ask a quick question after each cycle: what is it called when water falls from the clouds?

★ 30 stories + a daily story

★ Safe and simple
• No timer
• No sign-up, no login, no in-app purchases
• Works offline
• Child-safe ads only, never during a story
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Water Cycle Story", folder="GAME_39_Water_Cycle_Story", pkg="com.mayank.watercycle", version="1.0.0",
        title="Water Cycle Story: Kids",
        short="Warm the sea, build a cloud, make it rain and learn how the water cycle works!",
        full=FULL,
        notes=["30 stories + daily story", "Evaporation to collection", "Rain and snow days", "Works offline, no sign-up"],
        category="Educational", ages="Ages 6-8", vibrate=True,
    ))
