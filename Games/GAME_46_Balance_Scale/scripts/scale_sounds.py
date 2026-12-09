#!/usr/bin/env python3
"""Balance Scale extra sounds (original, generated): a wooden block clunk and a bright balance ding."""
import math, os, random, struct, sys, wave
SR = 22050

def write(path, s):
    with wave.open(path, "w") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
        w.writeframes(b"".join(struct.pack("<h", int(max(-1, min(1, v)) * 30000)) for v in s))

def clunk():
    r = random.Random(2); n = int(SR * .18); out = []; lp = 0
    for i in range(n):
        k = i / n; lp = lp * .6 + (r.random() * 2 - 1) * .4
        out.append((math.sin(2 * math.pi * 320 * i / SR) * .6 + math.sin(2 * math.pi * 760 * i / SR) * .25 + lp * .4) * (1 - k) ** 4 * .8)
    return out

def ding():
    n = int(SR * 1.1)
    return [sum(a * math.sin(2 * math.pi * f * i / SR) for f, a in ((1318.5, .5), (2637, .22), (3951, .1))) * (1 - i / n) ** 2 * .6 for i in range(n)]

if __name__ == "__main__":
    d = sys.argv[1]; write(os.path.join(d, "sfx_clunk.wav"), clunk()); write(os.path.join(d, "sfx_ding.wav"), ding()); print("scale sounds written")
