#!/usr/bin/env python3
"""Monument Builder extra sound (original, generated): a solid stone thud with a little rattle."""
import math, os, random, struct, sys, wave
SR = 22050

def write(path, s):
    with wave.open(path, "w") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
        w.writeframes(b"".join(struct.pack("<h", int(max(-1, min(1, v)) * 30000)) for v in s))

def thud():
    r = random.Random(8); n = int(SR * .35); out = []; lp = 0
    for i in range(n):
        k = i / n; tt = i / SR
        body = math.sin(2 * math.pi * (95 - 40 * k) * tt) * (1 - k) ** 3
        lp = lp * .8 + (r.random() * 2 - 1) * .2
        out.append((body * .9 + lp * (1 - k) ** 6 * 1.5) * .85)
    return out

if __name__ == "__main__":
    write(os.path.join(sys.argv[1], "sfx_thud.wav"), thud()); print("thud written")
