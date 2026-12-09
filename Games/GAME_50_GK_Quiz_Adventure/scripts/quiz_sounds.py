#!/usr/bin/env python3
"""GK Quiz Adventure extra sounds (original, generated): dice rattle, a hop, a rocket boost, a card pop and a ding."""
import math, os, random, struct, sys, wave
SR = 22050

def write(path, s):
    with wave.open(path, "w") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
        w.writeframes(b"".join(struct.pack("<h", int(max(-1, min(1, v)) * 30000)) for v in s))

def roll():
    r = random.Random(1); n = int(SR * .7); out = [0.0] * n
    for k in range(9):
        st = int(n * (k / 9) ** 1.3); f = r.uniform(900, 1600)
        for i in range(int(SR * .03)):
            if st + i < n: out[st + i] += (math.sin(2 * math.pi * f * i / SR) * .5 + (r.random() - .5) * .6) * math.exp(-i / 120) * (1 - k / 12)
    return out

def hop():
    n = int(SR * .12); out = []; ph = 0
    for i in range(n): k = i / n; ph += 2 * math.pi * (500 + 500 * k) / SR; out.append(math.sin(ph) * math.sin(math.pi * k) * .5)
    return out

def boost():
    r = random.Random(2); n = int(SR * .8); out = []; ph = 0; lp = 0
    for i in range(n):
        k = i / n; ph += 2 * math.pi * (200 + 900 * k) / SR; lp = lp * .8 + (r.random() * 2 - 1) * .2
        out.append((math.sin(ph) * .4 + lp * 1.2) * math.sin(math.pi * k) * .7)
    return out

def pop():
    n = int(SR * .1); out = []; ph = 0
    for i in range(n): k = i / n; ph += 2 * math.pi * (300 + 1200 * k) / SR; out.append(math.sin(ph) * (1 - k) ** 2 * .6)
    return out

def ding():
    n = int(SR * .9)
    return [sum(a * math.sin(2 * math.pi * f * i / SR) for f, a in ((1568, .5), (3136, .2))) * (1 - i / n) ** 2 * .6 for i in range(n)]

if __name__ == "__main__":
    d = sys.argv[1]
    for name, s in (("roll", roll()), ("hop", hop()), ("boost", boost()), ("pop", pop()), ("ding", ding())): write(os.path.join(d, "sfx_%s.wav" % name), s)
    print("quiz sounds written")
