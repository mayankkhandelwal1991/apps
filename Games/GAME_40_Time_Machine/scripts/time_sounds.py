#!/usr/bin/env python3
"""Time Machine extra sound (original, generated): a rising, wobbling time-warp sweep with a soft chime."""
import math, os, struct, sys, wave
SR = 22050

def write(path, s):
    with wave.open(path, "w") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
        w.writeframes(b"".join(struct.pack("<h", int(max(-1, min(1, v)) * 30000)) for v in s))

def warp():
    n = int(SR * 1.1); out = []; ph = 0; ph2 = 0
    for i in range(n):
        k = i / n
        f = 200 * (2 ** (k * 3)) * (1 + .05 * math.sin(2 * math.pi * 9 * k))
        ph += 2 * math.pi * f / SR; ph2 += 2 * math.pi * f * 1.5 / SR
        v = math.sin(ph) * .5 + math.sin(ph2) * .25
        if k > .75: v += math.sin(2 * math.pi * 1568 * i / SR) * (1 - (k - .75) / .25) * .4
        out.append(v * min(1, k * 6) * (1 - k) ** .5 * .7)
    return out

if __name__ == "__main__":
    write(os.path.join(sys.argv[1], "sfx_warp.wav"), warp()); print("warp written")
