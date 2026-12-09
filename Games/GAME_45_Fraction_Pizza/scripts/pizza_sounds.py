#!/usr/bin/env python3
"""Fraction Pizza extra sounds (original, generated): a knife chop, a topping plop and a service bell."""
import math, os, random, struct, sys, wave
SR = 22050

def write(path, s):
    with wave.open(path, "w") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
        w.writeframes(b"".join(struct.pack("<h", int(max(-1, min(1, v)) * 30000)) for v in s))

def chop():
    r = random.Random(3); out = []
    for b in range(3):
        n = int(SR * .06); lp = 0
        for i in range(n): lp = lp * .3 + (r.random() * 2 - 1) * .7; out.append(lp * (1 - i / n) ** 3 * .8)
        out += [0.0] * int(SR * .07)
    return out

def plop():
    n = int(SR * .12); out = []; ph = 0
    for i in range(n): k = i / n; ph += 2 * math.pi * (700 - 450 * k) / SR; out.append(math.sin(ph) * (1 - k) ** 2 * .6)
    return out

def bell():
    n = int(SR * 1.0)
    return [sum(a * math.sin(2 * math.pi * f * i / SR) for f, a in ((2093, .5), (4186, .2), (5274, .12))) * (1 - i / n) ** 2 * .55 for i in range(n)]

if __name__ == "__main__":
    d = sys.argv[1]
    write(os.path.join(d, "sfx_chop.wav"), chop()); write(os.path.join(d, "sfx_plop.wav"), plop()); write(os.path.join(d, "sfx_bell.wav"), bell())
    print("pizza sounds written")
