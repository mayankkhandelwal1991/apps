#!/usr/bin/env python3
"""Fishing Fun artwork: a striped fish nibbling a hook under the waves (original)."""
import os, sys, math
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"
SHAPES = [("circle", 54, 54, 22, "#FFFFFF", "A"), ("poly", [(30, 54), (16, 40), (16, 68)], "#FFD54F", "B")]

def grad(w, h, top, bottom):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    t, b = [int(top[i:i + 2], 16) for i in (1, 3, 5)], [int(bottom[i:i + 2], 16) for i in (1, 3, 5)]
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=tuple(int(t[c] + (b[c] - t[c]) * k) for c in range(3)))
    return im

def E(d, cx, cy, rx, ry, fill, **kw): d.ellipse([cx - rx, cy - ry, cx + rx, cy + ry], fill=fill, **kw)

def fish(im, x, y, r, col, dark, pattern, face=1):
    d = ImageDraw.Draw(im)
    d.polygon([(x - face * r * .7, y), (x - face * r * 1.3, y - r * .55), (x - face * r * 1.3, y + r * .55)], fill=dark)
    d.polygon([(x - face * r * .2, y - r * .5), (x + face * r * .1, y - r * .95), (x + face * r * .35, y - r * .5)], fill=dark)
    mask = Image.new("L", im.size, 0); ImageDraw.Draw(mask).ellipse([x - r, y - r * .62, x + r, y + r * .62], fill=255)
    layer = Image.new("RGB", im.size, col); ld = ImageDraw.Draw(layer)
    if pattern == "stripes":
        for k in range(3): ld.rectangle([x - r * (.55 - k * .42), y - r, x - r * (.55 - k * .42) + r * .17, y + r], fill="#FFFFFF")
    im.paste(layer, (0, 0), mask); d = ImageDraw.Draw(im)
    E(d, x + face * r * .5, y - r * .12, r * .2, r * .2, "white"); E(d, x + face * r * .56, y - r * .12, r * .1, r * .1, INK)
    d.arc([x + face * r * .55 - r * .14, y, x + face * r * .55 + r * .14, y + r * .2], 20, 160, fill=INK, width=max(2, int(r * .06)))

def scene(w, h, surface):
    im = grad(w, h, "#4FC3F7", "#1E6FB8"); d = ImageDraw.Draw(im)
    d.rectangle([0, 0, w, surface], fill="#BFE9FF")
    for k in range(0, w + 60, 60): d.pieslice([k - 30, surface - 14, k + 30, surface + 14], 0, 180, fill="#7FD6FF")
    for k in range(8): E(d, (k * 131) % w, surface + 40 + (k * 97) % (h - surface - 60), 7, 7, None, outline="#FFFFFF", width=3)
    return im, d

def hook(d, x, top, y, s):
    d.line([(x, top), (x, y)], fill="white", width=max(3, int(s * .06)))
    d.arc([x - s * .3, y - s * .1, x + s * .3, y + s * .5], 0, 180, fill="#9AA5B8", width=int(s * .12))
    d.line([(x - s * .3, y + s * .2), (x - s * .3, y + s * .05)], fill="#9AA5B8", width=int(s * .12))

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im, d = scene(512, 512, 110)
    fish(im, 220, 330, 150, "#FF8A3D", "#D96A1F", "stripes")
    hook(ImageDraw.Draw(im), 368, 0, 300, 70)
    im.save(os.path.join(g, "icon-512.png"), optimize=True)
    im, d = scene(1024, 500, 90)
    fish(im, 660, 300, 110, "#FF8A3D", "#D96A1F", "stripes"); hook(ImageDraw.Draw(im), 768, 0, 275, 50); fish(im, 900, 390, 70, "#A259FF", "#7C3FC4", "plain", -1); fish(im, 940, 200, 50, "#FFC233", "#D9A11F", "plain", -1)
    d = ImageDraw.Draw(im)
    f1 = ImageFont.truetype(FONT, 80); f2 = ImageFont.truetype(FONT, 30)
    d.text((44, 120), "Fishing", font=f1, fill="white"); d.text((44, 210), "Fun", font=f1, fill="#FFD54F")
    d.text((46, 320), "Catch the right fish!", font=f2, fill="white")
    im.save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#1E88E5", "#FF8A3D", INK, SHAPES, "Fishing Fun mark: a fish body and tail.",
          "Fishing Fun", "Catch the right fish", ["Catch the right fish."], ["Offline", "Kids"], window_bg="#1E88E5")
    play_art()
    print("play art written")
