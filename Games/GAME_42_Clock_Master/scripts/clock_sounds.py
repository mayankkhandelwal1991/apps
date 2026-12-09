#!/usr/bin/env python3
"""Clock Master extra sounds (original, generated): a clock tick and a two-note cuckoo call."""
import math, os, random, struct, sys, wave
SR = 22050

def write(path, s):
    with wave.open(path, "w") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
        w.writeframes(b"".join(struct.pack("<h", int(max(-1, min(1, v)) * 30000)) for v in s))

def tick():
    r = random.Random(1); n = int(SR * .04)
    return [((r.random() * 2 - 1) * .4 + math.sin(2 * math.pi * 2200 * i / SR) * .6) * (1 - i / n) ** 4 * .7 for i in range(n)]

def cuckoo():
    out = []
    for f, d in ((784, .22), (622.25, .32)):
        n = int(SR * d)
        for i in range(n):
            k = i / n; tt = i / SR
            v = math.sin(2 * math.pi * f * tt) + .35 * math.sin(4 * math.pi * f * tt) + .15 * math.sin(6 * math.pi * f * tt)
            out.append(v * min(1, k * 12) * (1 - k) ** 1.2 * .45)
        out += [0.0] * int(SR * .05)
    return out

if __name__ == "__main__":
    d = sys.argv[1]; write(os.path.join(d, "sfx_tick.wav"), tick()); write(os.path.join(d, "sfx_cuckoo.wav"), cuckoo()); print("clock sounds written")
