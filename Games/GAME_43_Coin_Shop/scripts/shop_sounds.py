#!/usr/bin/env python3
"""Coin Shop extra sounds (original, generated): a coin clink and a cash-till ka-ching."""
import math, os, struct, sys, wave
SR = 22050

def write(path, s):
    with wave.open(path, "w") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
        w.writeframes(b"".join(struct.pack("<h", int(max(-1, min(1, v)) * 30000)) for v in s))

def clink():
    n = int(SR * .25)
    return [sum(a * math.sin(2 * math.pi * f * i / SR) for f, a in ((2637, .5), (3520, .3), (5274, .2))) * (1 - i / n) ** 3 * .6 for i in range(n)]

def till():
    out = []
    n = int(SR * .08)
    for i in range(n): out.append(math.sin(2 * math.pi * 180 * i / SR) * (1 - i / n) ** 2 * .7)
    n = int(SR * .7)
    for i in range(n):
        k = i / n; tt = i / SR
        out.append(sum(a * math.sin(2 * math.pi * f * tt) for f, a in ((1568, .45), (2093, .35), (3136, .2))) * (1 - k) ** 1.6 * .55)
    return out

if __name__ == "__main__":
    d = sys.argv[1]; write(os.path.join(d, "sfx_coin.wav"), clink()); write(os.path.join(d, "sfx_till.wav"), till()); print("shop sounds written")
