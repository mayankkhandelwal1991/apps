#!/usr/bin/env python3
"""Synthesises the 8 notes (C4..C5, C major) for each instrument into res/raw: note_<instrument>_<0-7>.wav.
piano  : additive partials with a soft hammer and long decay
xylo   : wooden bar partials (1, 3.9, 9.2) with fast decay
bells  : glassy partials (1, 2.76, 5.4) with long shimmer
All generated from code; no samples."""
import math, os, struct, wave

SR = 22050
FREQ = [261.63, 293.66, 329.63, 349.23, 392.00, 440.00, 493.88, 523.25]
OUT = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "app/src/main/res/raw")

INSTR = {
    "piano": dict(dur=1.4, parts=[(1, 1.0, 2.2), (2, .45, 3.0), (3, .22, 4.0), (4, .12, 5.5), (5, .06, 7.0)], attack=.004),
    "xylo": dict(dur=.75, parts=[(1, 1.0, 6.0), (3.9, .35, 14.0), (9.2, .12, 24.0)], attack=.002),
    "bells": dict(dur=1.8, parts=[(1, 1.0, 1.6), (2.76, .5, 2.4), (5.4, .25, 3.6), (8.9, .1, 5.0)], attack=.003),
}

def note(f, spec):
    n = int(SR * spec["dur"]); out = []
    for i in range(n):
        t = i / SR
        v = sum(a * math.sin(2 * math.pi * f * m * t) * math.exp(-d * t) for m, a, d in spec["parts"])
        att = min(1.0, t / spec["attack"]); tail = min(1.0, (n - i) / (SR * .05))
        out.append(v * att * tail)
    peak = max(abs(s) for s in out) or 1
    return [s / peak * .85 for s in out]

def write(path, s):
    with wave.open(path, "w") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
        w.writeframes(b"".join(struct.pack("<h", int(x * 30000)) for x in s))

if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True)
    for name, spec in INSTR.items():
        for k, f in enumerate(FREQ):
            write(os.path.join(OUT, "note_%s_%d.wav" % (name, k)), note(f, spec))
    print("notes written")
