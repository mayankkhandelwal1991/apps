#!/usr/bin/env python3
"""Weather Maker Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Weather Maker: you are in charge of the sky! Turn the sun, cloud and wind dials and watch the weather change.

★ Make the weather
The card says "Make it snowy!" Turn the sun down for cold air and pile on the clouds, and snow starts falling on the house and the tree.

★ Eight kinds of weather
Sunny, cloudy, rainy, snowy, windy, foggy, stormy, and even a rainbow. Clouds drift with the wind, rain slants, trees bend, lightning flashes and fog rolls in.

★ Learn how weather works
Every success shares a real fact: clouds are tiny drops of water, snow is frozen ice crystals, thunder is the sound of lightning, rainbows are sunlight in raindrops.

★ What should you take?
It is raining outside: an umbrella, sunglasses or a scarf?

★ 30 weather studios + daily weather

★ Safe and simple
• No timer
• No sign-up, no login, no in-app purchases
• Works offline
• Child-safe ads only, never during play
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Weather Maker", folder="GAME_49_Weather_Maker", pkg="com.mayank.weathermaker", version="1.0.0",
        title="Weather Maker: Kids Science",
        short="Turn sun, cloud and wind dials to make rain, snow, storms and rainbows!",
        full=FULL,
        notes=["30 studios + daily weather", "Eight kinds of weather", "Real weather facts", "Works offline, no sign-up"],
        category="Educational", ages="Ages 5 and under and 6-8", vibrate=True,
    ))
