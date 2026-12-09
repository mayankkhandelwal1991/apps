#!/usr/bin/env python3
"""Circuit Builder extra sounds (original, generated): a switch click, a power-on zap hum and a little bell."""
import math, os, random, struct, sys, wave
SR = 22050

def write(path, s):
    with wave.open(path, "w") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
        w.writeframes(b"".join(struct.pack("<h", int(max(-1, min(1, v)) * 30000)) for v in s))

def switch():
    r = random.Random(2); out = []
    for st in (0, int(SR * .03)):
        while len(out) < st: out.append(0)
        n = int(SR * .02)
        for i in range(n): out.append((r.random() * 2 - 1) * (1 - i / n) ** 3 * .8)
    return out

def zap():
    n = int(SR * .8); out = []
    for i in range(n):
        k = i / n; f = 120 + 600 * k
        v = .5 * (1 if math.sin(2 * math.pi * 120 * i / SR) > 0 else -1) * .3 + .5 * math.sin(2 * math.pi * f * i / SR)
        out.append(v * min(1, k * 10) * (1 - k) ** .7 * .6)
    return out

def bell():
    n = int(SR * 1.2); out = []
    for i in range(n):
        k = i / n; tt = i / SR; trem = .6 + .4 * math.sin(2 * math.pi * 18 * tt)
        v = sum(a * math.sin(2 * math.pi * f * tt) for f, a in ((1320, .5), (2640, .25), (3960, .12)))
        out.append(v * trem * (1 - k) ** 1.5 * .55)
    return out

if __name__ == "__main__":
    d = sys.argv[1]
    write(os.path.join(d, "sfx_switch.wav"), switch()); write(os.path.join(d, "sfx_zap.wav"), zap()); write(os.path.join(d, "sfx_bell.wav"), bell())
    print("circuit sounds written")
