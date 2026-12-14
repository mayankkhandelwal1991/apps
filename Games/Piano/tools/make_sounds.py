"""Generates every instrument sample from scratch (no recordings used). Run from the Piano folder."""
import numpy as np, subprocess, os
SR = 44100; OUT = 'app/src/main/assets/sounds'; rng = np.random.RandomState(7)
ROOTS = range(48, 89, 3)                    # one sample every three semitones
f0 = lambda m: 440 * 2 ** ((m - 69) / 12)

def piano(m):
    f = f0(m); n = int(SR * 2.6); t = np.arange(n) / SR; y = np.zeros(n); B = 0.00035 * 2 ** ((m - 60) / 14)
    for k in range(1, 16):
        fk = f * k * np.sqrt(1 + B * k * k)
        if fk > 15000: break
        amp = k ** -1.45 * (1 if k % 8 else 0.3)
        dec = (1.5 - (m - 48) * 0.016) / (1 + 0.28 * (k - 1))
        for det in (-0.35, 0.35):           # two slightly detuned strings
            y += amp / 2 * np.sin(2 * np.pi * (fk + det * k / 3) * t + k) * (0.7 * np.exp(-t / (dec * .45)) + 0.3 * np.exp(-t / (dec * 1.6)))
    y += 0.10 * rng.randn(n) * np.exp(-t / 0.008)                          # hammer knock
    return y * np.minimum(1, t / 0.003)

def musicbox(m):
    f = f0(m + 12); n = int(SR * 2.0); t = np.arange(n) / SR
    y = sum(a * np.sin(2 * np.pi * f * r * t) * np.exp(-t / d) for r, a, d in ((1, 1, .7), (2, .18, .5), (3.93, .35, .16), (6.8, .12, .06)) if f * r < 18000)
    return y * np.minimum(1, t / 0.001)

def guitar(m):                              # plucked string (Karplus-Strong)
    f = f0(m); n = int(SR * 2.4); p = SR / f - 0.5; L = int(p); a = (1 - (p - L)) / (1 + (p - L))
    buf = rng.uniform(-1, 1, L); buf = (buf + np.roll(buf, 1)) / 2; buf -= buf.mean(); y = np.zeros(n)
    idx = 0; prev = 0.; ap = 0.; apx = 0.
    for i in range(n):
        x = buf[idx]; y[i] = x; lp = 0.9965 * (x + prev) / 2; prev = x
        out = a * lp + apx - a * ap; apx = lp; ap = out; buf[idx] = out; idx = (idx + 1) % L
    return y

def organ(m):
    f = f0(m); n = int(SR * 3.0); t = np.arange(n) / SR; vib = 0.0025 * np.sin(2 * np.pi * 5.5 * t) * np.minimum(1, t / .6)
    ph = 2 * np.pi * f * (t + np.cumsum(vib) / SR)
    y = sum(a * np.sin(ph * r) for r, a in ((.5, .35), (1, 1), (2, .6), (3, .35), (4, .3), (6, .12), (8, .1)) if f * r < 15000)
    return y * np.minimum(1, t / 0.015)

for name, fn in (('piano', piano), ('musicbox', musicbox), ('guitar', guitar), ('organ', organ)):
    for m in ROOTS:
        y = fn(m); n = len(y); fade = int(SR * .25); y[-fade:] *= np.linspace(1, 0, fade)
        y = y / np.abs(y).max() * (.62 if name == 'organ' else .85)
        w = (y * 32767).astype('<i2').tobytes()
        subprocess.run(['ffmpeg', '-y', '-loglevel', 'error', '-f', 's16le', '-ar', str(SR), '-ac', '1', '-i', '-', '-c:a', 'libvorbis', '-q:a', '3', f'{OUT}/{name}_{m}.ogg'], input=w, check=True)
        Y = np.abs(np.fft.rfft(y[2000:2000 + 32768] * np.hanning(32768))); fr = np.fft.rfftfreq(32768, 1 / SR)
        t = f0(m + 12 if name == 'musicbox' else m); b = (fr > t * .94) & (fr < t * 1.06); pk = fr[b][Y[b].argmax()]
        if abs(1200 * np.log2(pk / t)) > 25: print('off pitch', name, m, pk, t)
