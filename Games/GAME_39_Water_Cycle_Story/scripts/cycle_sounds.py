#!/usr/bin/env python3
"""Water Cycle Story extra sounds (original, generated): warm shimmer, wind whoosh, rain patter, flowing stream."""
import math, os, random, struct, sys, wave
SR = 22050

def write(path, s):
    with wave.open(path, "w") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
        w.writeframes(b"".join(struct.pack("<h", int(max(-1, min(1, v)) * 30000)) for v in s))

def warm():
    n = int(SR * .5); out = []
    for i in range(n):
        k = i / n; tt = i / SR
        v = sum(math.sin(2 * math.pi * f * tt * (1 + .02 * math.sin(2 * math.pi * 6 * tt))) for f in (523.25, 659.25, 783.99)) / 3
        out.append(v * math.sin(math.pi * k) * .5)
    return out

def noise_shaped(seconds, seed, env, lp_k, gain):
    r = random.Random(seed); n = int(SR * seconds); out = []; lp = 0
    for i in range(n):
        k = i / n; a = lp_k(k); lp = lp * a + (r.random() * 2 - 1) * (1 - a)
        out.append(lp * env(k) * gain)
    return out

def rain():
    r = random.Random(4); n = int(SR * .6); out = [0.0] * n
    for _ in range(40):
        st = r.randrange(n - 400); f = 1500 + r.random() * 2500
        for i in range(300): out[st + i] += math.sin(2 * math.pi * f * i / SR) * (1 - i / 300) ** 3 * .25
    return [v * (1 - i / n) for i, v in enumerate(out)]

if __name__ == "__main__":
    d = sys.argv[1]
    write(os.path.join(d, "sfx_warm.wav"), warm())
    write(os.path.join(d, "sfx_wind.wav"), noise_shaped(.7, 2, lambda k: math.sin(math.pi * k), lambda k: .96 - .06 * math.sin(math.pi * k), 3.2))
    write(os.path.join(d, "sfx_rain.wav"), rain())
    write(os.path.join(d, "sfx_stream.wav"), noise_shaped(2.4, 6, lambda k: min(1, k * 6) * min(1, (1 - k) * 4), lambda k: .8 + .1 * math.sin(k * 60), 1.6))
    print("cycle sounds written")
