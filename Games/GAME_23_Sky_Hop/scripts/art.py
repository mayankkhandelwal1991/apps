#!/usr/bin/env python3
"""Sky Hop artwork: a round yellow chick flapping between puffy cloud columns (original)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"
SHAPES = [("circle", 54, 56, 22, "#FFD54F", "A"), ("poly", [(74, 50), (92, 56), (74, 62)], "#FFFFFF", "B")]

def grad(w, h, top, bottom):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    t, b = [int(top[i:i + 2], 16) for i in (1, 3, 5)], [int(bottom[i:i + 2], 16) for i in (1, 3, 5)]
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=tuple(int(t[c] + (b[c] - t[c]) * k) for c in range(3)))
    return im

def E(d, cx, cy, rx, ry, fill): d.ellipse([cx - rx, cy - ry, cx + rx, cy + ry], fill=fill)

def column(d, cx, y0, y1, cw, hangs):
    r = cw * .38
    d.rectangle([cx - cw / 2 + r * .4, y0, cx + cw / 2 - r * .4, y1], fill="white")
    y = y0; k = 0
    while y <= y1:
        for s in (-1, 1): E(d, cx + s * (cw / 2 - r * .6), y + (0 if k % 2 == 0 else r * .3), r, r, "white")
        y += r * 1.2; k += 1
    end = y1 if hangs else y0
    for s in (-1, 0, 1): E(d, cx + s * cw * .3, end, r * (1.25 if s == 0 else 1), r * (1.25 if s == 0 else 1), "white")

def chick(d, x, y, r):
    d.polygon([(x - r * .3, y), (x - r * 1.3, y - r * .9), (x - r * .9, y + r * .1)], fill="#F2B630")
    E(d, x, y, r, r, "#FFD54F"); E(d, x - r * .05, y + r * .35, r * .45, r * .37, "#FFF0A8")
    for k in (-1, 0, 1): d.line([(x + k * r * .15, y - r * .95), (x + k * r * .3, y - r * 1.35)], fill="#F2B630", width=max(2, int(r * .12)))
    E(d, x + r * .35, y - r * .3, r * .14, r * .14, INK); E(d, x + r * .39, y - r * .35, r * .05, r * .05, "white")
    d.polygon([(x + r * .8, y - r * .15), (x + r * 1.3, y), (x + r * .8, y + r * .15)], fill="#FF8A3D")
    E(d, x + r * .45, y + r * .1, r * .15, r * .15, "#FFB3C0")

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im = grad(512, 512, "#8FD8FF", "#E3F6FF"); d = ImageDraw.Draw(im)
    column(d, 70, 0, 150, 120, True); column(d, 70, 390, 512, 120, False)
    column(d, 450, 0, 210, 120, True); column(d, 450, 450, 512, 120, False)
    chick(d, 256, 270, 115)
    im.save(os.path.join(g, "icon-512.png"), optimize=True)
    im = grad(1024, 500, "#8FD8FF", "#E3F6FF"); d = ImageDraw.Draw(im)
    for cx, a, b in ((620, 130, 330), (900, 200, 400)): column(d, cx, 0, a, 110, True); column(d, cx, b, 500, 110, False)
    chick(d, 760, 250, 70)
    f1 = ImageFont.truetype(FONT, 84); f2 = ImageFont.truetype(FONT, 30)
    d.text((44, 90), "Sky", font=f1, fill="white"); d.text((44, 185), "Hop", font=f1, fill=INK)
    d.text((46, 300), "Tap to flap!", font=f2, fill=INK)
    im.save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#3D8BFF", "#FFB300", INK, SHAPES, "Sky Hop mark: a round bird and its beak.",
          "Sky Hop", "Flap through the clouds", ["Flap through the clouds."], ["Offline", "Kids"], window_bg="#3D8BFF")
    play_art()
    print("play art written")
