#!/usr/bin/env python3
"""Number Line Frog extra sounds (original, generated): a springy boing, a water plop and a gulp."""
import math, os, struct, sys, wave
SR = 22050

def write(path, s):
    with wave.open(path, "w") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
        w.writeframes(b"".join(struct.pack("<h", int(max(-1, min(1, v)) * 30000)) for v in s))

def sweep(seconds, f0, f1, wob, gain, shape=1.5):
    n = int(SR * seconds); out = []; ph = 0
    for i in range(n):
        k = i / n; f = f0 + (f1 - f0) * k + wob * math.sin(2 * math.pi * 18 * k)
        ph += 2 * math.pi * f / SR; out.append(math.sin(ph) * (1 - k) ** shape * gain)
    return out

if __name__ == "__main__":
    d = sys.argv[1]
    write(os.path.join(d, "sfx_boing.wav"), sweep(.35, 220, 520, 60, .6))
    write(os.path.join(d, "sfx_plop.wav"), sweep(.12, 900, 300, 0, .6, 2.5))
    write(os.path.join(d, "sfx_gulp.wav"), sweep(.2, 400, 140, 20, .7, 1.2))
    print("frog sounds written")
