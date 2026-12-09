#!/usr/bin/env python3
"""Dino Dig Play Store kit (Games/SHARED/tools/store_kit.py)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "SHARED", "tools"))
from store_kit import write

FULL = """
Dino Dig: be a fossil hunter! Brush away the dirt, dig up the bones and build a dinosaur that comes alive.

★ Dig with your finger
Rub the ground to brush the dirt away. Bones appear bit by bit: a skull, a neck, ribs, a tail and legs. Later digs have hard grey rock that needs a second brush.

★ Build the skeleton
Tap a bone, then tap its place on the skeleton. Early digs show faint outlines to help.

★ It comes alive!
When the last bone clicks in, the fossil turns into a living, breathing, blinking dinosaur that gives a friendly roar, and you hear a true fact about it.

★ Six dinosaurs
Tyrannosaurus rex, Triceratops, Stegosaurus, Brachiosaurus, Ankylosaurus and Parasaurolophus, each with its own skull, plates, horns, crest or tail club.

★ 30 digs + a daily dig

★ Gentle and simple
• No timer, no losing
• No sign-up, no login, no in-app purchases
• Works offline
• Child-safe ads only, never during a dig
• Links that leave the app are behind a parental check
"""

if __name__ == "__main__":
    write(ROOT, dict(
        name="Dino Dig", folder="GAME_35_Dino_Dig", pkg="com.mayank.dinodig", version="1.0.0",
        title="Dino Dig: Fossil Kids",
        short="Brush away dirt, dig up fossil bones and build a dinosaur that comes alive!",
        full=FULL,
        notes=["30 digs + daily dig", "6 dinosaurs with facts", "Brush, dig and build", "Works offline, no sign-up"],
        category="Educational", ages="Ages 5 and under and 6-8", vibrate=True,
    ))
