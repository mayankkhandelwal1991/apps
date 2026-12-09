#!/usr/bin/env python3
"""Healthy Plate extra sounds (original, generated): a soft food plop and a crunchy munch."""
import math, os, random, struct, sys, wave
SR = 22050

def write(path, s):
    with wave.open(path, "w") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
        w.writeframes(b"".join(struct.pack("<h", int(max(-1, min(1, v)) * 30000)) for v in s))

def plop():
    n = int(SR * .13); out = []; ph = 0
    for i in range(n): k = i / n; ph += 2 * math.pi * (620 - 380 * k) / SR; out.append(math.sin(ph) * (1 - k) ** 2 * .6)
    return out

def munch():
    r = random.Random(9); out = []
    for b in range(2):
        n = int(SR * .08); lp = 0
        for i in range(n): lp = lp * .4 + (r.random() * 2 - 1) * .6; out.append(lp * math.sin(math.pi * i / n) * .7)
        out += [0.0] * int(SR * .03)
    return out

if __name__ == "__main__":
    d = sys.argv[1]; write(os.path.join(d, "sfx_plop.wav"), plop()); write(os.path.join(d, "sfx_munch.wav"), munch()); print("plate sounds written")
