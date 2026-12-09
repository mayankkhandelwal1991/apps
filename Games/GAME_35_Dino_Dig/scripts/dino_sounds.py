#!/usr/bin/env python3
"""Dino Dig extra sounds (original, generated): a soft brush scratch, a found-bone chime and a friendly roar."""
import math, os, random, struct, sys, wave
SR = 22050

def write(path, s):
    with wave.open(path, "w") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
        w.writeframes(b"".join(struct.pack("<h", int(max(-1, min(1, v)) * 30000)) for v in s))

def brush():
    r = random.Random(3); n = int(SR * .09); out = []; lp = 0
    for i in range(n):
        lp = lp * .6 + (r.random() * 2 - 1) * .4
        e = math.sin(math.pi * i / n)
        out.append(lp * e * .5)
    return out

def chime():
    out = []
    for f, d in ((880, .09), (1174.7, .09), (1568, .22)):
        n = int(SR * d)
        for i in range(n):
            e = (1 - i / n) ** 1.5
            out.append((math.sin(2 * math.pi * f * i / SR) + .3 * math.sin(4 * math.pi * f * i / SR)) * e * .45)
    return out

def roar():
    r = random.Random(7); n = int(SR * 1.1); out = []; ph = 0; lp = 0
    for i in range(n):
        k = i / n
        f = 150 - 70 * k + 12 * math.sin(2 * math.pi * 7 * k)
        ph += 2 * math.pi * f / SR
        saw = (ph / math.pi % 2) - 1
        lp = lp * .85 + (r.random() * 2 - 1) * .15
        e = min(1, k * 8) * (1 - k) ** .8
        out.append((saw * .55 + lp * 1.4) * e * .8)
    return out

if __name__ == "__main__":
    d = sys.argv[1]
    write(os.path.join(d, "sfx_brush.wav"), brush()); write(os.path.join(d, "sfx_found.wav"), chime()); write(os.path.join(d, "sfx_roar.wav"), roar())
    print("dino sounds written")
