#!/usr/bin/env python3
"""Circuit Builder Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Circuit Builder: a first electricity puzzle! Turn the wires to make a complete loop and light the bulb.

★ Make a circuit
Electricity flows from the battery's + end, through the wires, and back to its - end. Tap a wire piece to turn it. When the loop is complete, the power flows!

★ Watch it work
Bulbs glow, fans spin and bells ring, and you can see little sparks of electricity racing round the loop.

★ Switches
Later circuits have a switch. The loop only works when the switch is closed, just like a light switch at home.

★ Learn as you play
Every circuit ends with a simple fact: what a battery does, why a circuit must be a complete loop, what a switch is for. Plus a safety tip: plugs and sockets are for grown-ups.

★ 30 circuits + a daily circuit
From a small 3 x 3 board with one bulb to a 5 x 5 board with a bulb, a fan, a bell and a switch. Fewer turns earn more stars.

★ Safe and simple
• No timer
• No sign-up, no login, no in-app purchases
• Works offline
• Child-safe ads only, never during a puzzle
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Circuit Builder", folder="GAME_37_Circuit_Builder", pkg="com.mayank.circuitbuilder", version="1.0.0",
        title="Circuit Builder: Kids Science",
        short="Turn the wires to complete the circuit: light bulbs, spin fans and ring bells!",
        full=FULL,
        notes=["30 circuits + daily circuit", "Bulbs, fans, bells and switches", "Simple electricity facts", "Works offline, no sign-up"],
        category="Educational", ages="Ages 6-8", vibrate=True,
    ))
