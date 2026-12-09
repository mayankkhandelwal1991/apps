#!/usr/bin/env python3
"""Sink or Float Lab extra sound (original, generated): a splash with little bubble blips."""
import math, os, random, struct, sys, wave
SR = 22050

def write(path, s):
    with wave.open(path, "w") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
        w.writeframes(b"".join(struct.pack("<h", int(max(-1, min(1, v)) * 30000)) for v in s))

def splash():
    r = random.Random(5); n = int(SR * .55); out = [0.0] * n; lp = 0; hp = 0
    for i in range(n):
        k = i / n; x = r.random() * 2 - 1
        lp = lp * .7 + x * .3; hp = x - lp
        out[i] = (lp * .9 + hp * .3) * (min(1, k * 40)) * (1 - k) ** 2.2 * .9
    for b in range(5):
        st = int(SR * (.12 + b * .07)); f0 = 500 + r.random() * 600; m = int(SR * .05)
        for i in range(m):
            if st + i < n: out[st + i] += math.sin(2 * math.pi * (f0 + 2500 * i / m) * i / SR) * (1 - i / m) * .25
    return out

if __name__ == "__main__":
    write(os.path.join(sys.argv[1], "sfx_splash.wav"), splash()); print("splash written")
