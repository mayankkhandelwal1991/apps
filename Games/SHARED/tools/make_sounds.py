#!/usr/bin/env python3
"""make_sounds.py <res/raw dir> [tune seed] [root note]: writes original synthesized sound effects and a
looping background tune as 22 kHz mono WAV files. Every sound is generated from code (no samples, no
third-party audio). The seed and root note give each game its own melody."""
import math, os, random, struct, sys, wave

SR = 22050

def write(path, samples):
    with wave.open(path, "w") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
        w.writeframes(b"".join(struct.pack("<h", int(max(-1, min(1, s)) * 30000)) for s in samples))

def env(i, n, a=0.01, r=0.6):
    t = i / SR; dur = n / SR
    if t < a: return t / a
    return max(0.0, 1 - (t - a) / max(1e-6, (dur - a))) ** (1 / r) if r else 1

def tone(freq, dur, wave_="sine", vol=0.6, slide=0.0, a=0.005, r=1.0):
    n = int(SR * dur); out = []; ph = 0.0
    for i in range(n):
        f = freq * (1 + slide * i / n); ph += 2 * math.pi * f / SR
        if wave_ == "sine": v = math.sin(ph)
        elif wave_ == "tri": v = 2 / math.pi * math.asin(math.sin(ph))
        elif wave_ == "square": v = 0.6 if math.sin(ph) > 0 else -0.6
        else: v = random.uniform(-1, 1)
        out.append(v * vol * env(i, n, a, r))
    return out

def mix(*parts):
    n = max(len(p) for p in parts); return [sum(p[i] for p in parts if i < len(p)) for i in range(n)]

def seq(notes):  # list of (freq, dur, wave)
    out = []
    for f, d, w in notes: out += tone(f, d, w, 0.5) if f else [0.0] * int(SR * d)
    return out

def note(semi, root=523.25): return root * 2 ** (semi / 12)

def effects(d):
    write(f"{d}/sfx_click.wav", tone(880, 0.06, "tri", 0.5, 0.3))
    write(f"{d}/sfx_tap.wav", tone(660, 0.08, "sine", 0.6, 0.5))
    write(f"{d}/sfx_pop.wav", tone(420, 0.12, "sine", 0.7, 1.4))
    write(f"{d}/sfx_drop.wav", tone(520, 0.14, "tri", 0.6, -0.5))
    write(f"{d}/sfx_error.wav", tone(180, 0.22, "square", 0.25, -0.2))
    write(f"{d}/sfx_hint.wav", seq([(note(7, 1046.5), 0.07, "sine"), (note(12, 1046.5), 0.09, "sine")]))
    write(f"{d}/sfx_complete.wav", seq([(note(0), 0.08, "tri"), (note(4), 0.08, "tri"), (note(7), 0.08, "tri"), (note(12), 0.2, "tri")]))
    write(f"{d}/sfx_star.wav", tone(1318.5, 0.25, "sine", 0.5, 0.1))
    write(f"{d}/sfx_win.wav", mix(seq([(note(0), 0.12, "square"), (note(4), 0.12, "square"), (note(7), 0.12, "square"), (note(12), 0.12, "square"),
                                       (note(7), 0.12, "square"), (note(12), 0.45, "square")]),
                                  seq([(note(-12), 0.48, "tri"), (note(-5), 0.6, "tri")])))

def music(d, seed=1, root=392.0):
    rnd = random.Random(seed)
    scale = [0, 2, 4, 7, 9, 12, 14, 16]          # major pentatonic, always cheerful
    chords = [0, 5, 7, 0] if seed % 2 else [0, 7, 9 - 12, 5]
    beat = 0.22
    mel, bass = [], []
    for bar in range(8):
        root_semi = chords[bar % 4]
        for b in range(8):
            if rnd.random() < 0.18: mel.append((0, beat, "tri"))
            else: mel.append((note(rnd.choice(scale) + (root_semi if rnd.random() < 0.3 else 0), root), beat, "tri"))
        for b in range(4): bass.append((note(root_semi - 24, root), beat * 2, "sine"))
    m = mix([s * 0.55 for s in seq(mel)], [s * 0.7 for s in seq(bass)])
    write(f"{d}/music_loop.wav", m)

if __name__ == "__main__":
    d = sys.argv[1]; os.makedirs(d, exist_ok=True)
    random.seed(7)
    effects(d)
    music(d, int(sys.argv[2]) if len(sys.argv) > 2 else 1, float(sys.argv[3]) if len(sys.argv) > 3 else 392.0)
    print("sounds written to", d)
