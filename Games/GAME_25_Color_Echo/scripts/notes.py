#!/usr/bin/env python3
"""notes.py <res/raw dir>: one bell-and-chirp note per bird (C D E G A C, pentatonic so every tune sounds nice).
Generated from code with the shared synth helpers; no samples."""
import os, sys
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "SHARED", "tools"))
from make_sounds import tone, mix, write

FREQS = [523.25, 587.33, 659.25, 783.99, 880.0, 1046.5]
for i, f in enumerate(FREQS):
    bell = tone(f, 0.45, "sine", 0.55, 0.0, 0.004, 0.5)
    over = tone(f * 2, 0.3, "sine", 0.15, 0.0, 0.004, 0.4)
    chirp = tone(f * 1.5, 0.06, "tri", 0.2, 0.4)
    write(os.path.join(sys.argv[1], f"sfx_note{i}.wav"), mix(bell, over, chirp))
print("notes written")
