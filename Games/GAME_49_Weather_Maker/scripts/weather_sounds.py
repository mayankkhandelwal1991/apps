#!/usr/bin/env python3
"""Weather Maker extra sounds (original, generated): a magic chime, a gust of wind, a patter of rain and a thunder roll."""
import math, os, random, struct, sys, wave
SR = 22050

def write(path, s):
    with wave.open(path, "w") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
        w.writeframes(b"".join(struct.pack("<h", int(max(-1, min(1, v)) * 30000)) for v in s))

def chime():
    out = [0.0] * int(SR * 1.0)
    for j, f in enumerate((1046.5, 1318.5, 1568, 2093)):
        st = int(SR * .07 * j)
        for i in range(int(SR * .6)):
            if st + i < len(out): out[st + i] += math.sin(2 * math.pi * f * i / SR) * math.exp(-i / SR * 5) * .25
    return out

def wind():
    r = random.Random(4); n = int(SR * .9); out = []; lp = 0
    for i in range(n):
        k = i / n; a = .03 + .05 * math.sin(math.pi * k); lp = lp * (1 - a) + (r.random() * 2 - 1) * a
        out.append(lp * 4 * math.sin(math.pi * k))
    return out

def rain():
    r = random.Random(6); n = int(SR * .8); out = [0.0] * n
    for _ in range(70):
        st = r.randrange(n - 400); f = r.uniform(2000, 5000)
        for i in range(300): out[st + i] += math.sin(2 * math.pi * f * i / SR) * math.exp(-i / 40) * .25
    return [v * math.sin(math.pi * i / n) for i, v in enumerate(out)]

def thunder():
    r = random.Random(8); n = int(SR * 1.4); out = []; lp = 0; lp2 = 0
    for i in range(n):
        k = i / n; lp = lp * .97 + (r.random() * 2 - 1) * .03; lp2 = lp2 * .9 + lp * .1
        crack = (r.random() * 2 - 1) * .6 * math.exp(-i / (SR * .05))
        out.append((lp2 * 12 * (1 - k) ** 1.5 + crack) * .8)
    return out

if __name__ == "__main__":
    d = sys.argv[1]
    for name, s in (("chime", chime()), ("wind", wind()), ("rain", rain()), ("thunder", thunder())): write(os.path.join(d, "sfx_%s.wav" % name), s)
    print("weather sounds written")
