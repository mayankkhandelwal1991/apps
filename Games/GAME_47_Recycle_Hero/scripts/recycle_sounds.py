#!/usr/bin/env python3
"""Recycle Hero extra sounds (original, generated): a flick whoosh, a bin-lid clang and a pop."""
import math, os, random, struct, sys, wave
SR = 22050

def write(path, s):
    with wave.open(path, "w") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
        w.writeframes(b"".join(struct.pack("<h", int(max(-1, min(1, v)) * 30000)) for v in s))

def whoosh():
    r = random.Random(5); n = int(SR * .3); out = []; lp = 0
    for i in range(n):
        k = i / n; a = .2 + .8 * k; lp = lp * (1 - a * .5) + (r.random() * 2 - 1) * a * .5
        out.append(lp * math.sin(math.pi * k) * .9)
    return out

def clang():
    n = int(SR * .5)
    return [sum(a * math.sin(2 * math.pi * f * i / SR) for f, a in ((523, .4), (1187, .3), (1903, .2), (2711, .1))) * math.exp(-i / n * 6) * .7 for i in range(n)]

def pop():
    n = int(SR * .09); out = []; ph = 0
    for i in range(n): k = i / n; ph += 2 * math.pi * (400 + 900 * k) / SR; out.append(math.sin(ph) * (1 - k) ** 2 * .6)
    return out

if __name__ == "__main__":
    d = sys.argv[1]
    write(os.path.join(d, "sfx_whoosh.wav"), whoosh()); write(os.path.join(d, "sfx_clang.wav"), clang()); write(os.path.join(d, "sfx_pop.wav"), pop())
    print("recycle sounds written")
