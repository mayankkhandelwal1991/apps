#!/usr/bin/env python3
"""Animal Doctor Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Animal Doctor: the little animals need your help! Clean them, bandage them and give them medicine, step by step.

★ Six cuddly patients
A puppy, a kitten, a bunny, a bear, a piglet and a lamb come to see Dr. You.

★ Real little doctor steps
• Muddy? Scrub with the sponge
• Bug bite? Rub on some cream
• A cut? Clean it, then put on a plaster
• Feeling hot? Thermometer, medicine and an ice pack
• A cough? Listen with the stethoscope, then medicine
• Bumped head? Ice pack and a plaster

★ How to play
Pick a tool from the tray, then tap the right place on your patient. The cards at the top show the plan. Watch the mud wash away, the cheeks cool down and the patient smile and wave when they feel better.

★ 30 patients + a daily patient
The first patients show which tool comes next. Later patients have two or three problems and you work out the tools yourself (the light bulb helps).

★ Safe and simple
• No timer, no losing, no scary pictures
• No sign-up, no login, no in-app purchases
• Works offline
• Child-safe ads only, never during a visit
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Animal Doctor", folder="GAME_26_Animal_Doctor", pkg="com.mayank.animaldoctor", version="1.0.0",
        title="Animal Doctor: Pet Care Kids",
        short="Clean, bandage and give medicine to cute animals, step by step. Pretend play.",
        full=FULL,
        notes=["30 patients + daily patient", "6 animals, 6 problems, 7 tools", "Guided early levels, light-bulb hints", "Works offline, no sign-up"],
        category="Educational", ages="Ages 5 and under and 6-8", vibrate=True,
    ))
