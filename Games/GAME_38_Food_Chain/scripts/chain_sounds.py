#!/usr/bin/env python3
"""Food Chain extra sound (original, generated): a cartoon munch-munch."""
import math, os, random, struct, sys, wave
SR = 22050

def write(path, s):
    with wave.open(path, "w") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
        w.writeframes(b"".join(struct.pack("<h", int(max(-1, min(1, v)) * 30000)) for v in s))

def munch():
    r = random.Random(9); out = []
    for b in range(3):
        n = int(SR * .09); lp = 0
        for i in range(n):
            k = i / n; lp = lp * .55 + (r.random() * 2 - 1) * .45
            tone = math.sin(2 * math.pi * (220 - 80 * k) * i / SR)
            out.append((lp * .7 + tone * .4) * (1 - k) ** 2 * .9)
        out += [0.0] * int(SR * .04)
    return out

if __name__ == "__main__":
    write(os.path.join(sys.argv[1], "sfx_munch.wav"), munch()); print("munch written")
