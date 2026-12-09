#!/usr/bin/env python3
"""Color Echo artwork: four round singing birds on a branch with music notes (original)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"
COLS = [("#FF4D6D", "#C73A55"), ("#FFC233", "#C99623"), ("#2ECC71", "#22A058"), ("#3D8BFF", "#2F6CC6")]
SHAPES = [("circle", 40, 56, 18, "#FFFFFF", "A"), ("circle", 72, 48, 14, "#FFD54F", "B")]

def grad(w, h, top, bottom):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    t, b = [int(top[i:i + 2], 16) for i in (1, 3, 5)], [int(bottom[i:i + 2], 16) for i in (1, 3, 5)]
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=tuple(int(t[c] + (b[c] - t[c]) * k) for c in range(3)))
    return im

def E(d, cx, cy, rx, ry, fill): d.ellipse([cx - rx, cy - ry, cx + rx, cy + ry], fill=fill)

def bird(d, x, y, r, col, dark, singing=False):
    d.polygon([(x - r * .8, y + r * .1), (x - r * 1.35, y - r * .2), (x - r * 1.3, y + r * .3)], fill=dark)
    for s in (-1, 1): d.line([(x + s * r * .25, y + r * .85), (x + s * r * .25, y + r * 1.15)], fill="#FF8A3D", width=max(2, int(r * .08)))
    E(d, x, y, r, r, col); E(d, x, y + r * .42, r * .45, r * .37, "#FFFFFF80")
    E(d, x - r * .55, y + r * .1, r * .4, r * .25, dark)
    for s in (-1, 1): E(d, x + s * r * .32, y - r * .3, r * .22, r * .22, "white"); E(d, x + s * r * .32 + r * .03, y - r * .28, r * .12, r * .12, INK)
    if singing:
        d.polygon([(x - r * .2, y), (x + r * .2, y), (x, y - r * .2)], fill="#FF8A3D"); d.polygon([(x - r * .18, y + r * .06), (x + r * .18, y + r * .06), (x, y + r * .3)], fill="#FF8A3D")
    else: d.polygon([(x - r * .18, y), (x + r * .18, y), (x, y + r * .22)], fill="#FF8A3D")
    d.line([(x, y - r * .95), (x + r * .15, y - r * 1.25)], fill=dark, width=max(2, int(r * .1)))

def note(d, x, y, r, col):
    E(d, x, y, r, r * .7, col); d.line([(x + r * .9, y), (x + r * .9, y - r * 3)], fill=col, width=max(3, int(r * .35)))
    d.line([(x + r * .9, y - r * 3), (x + r * 2, y - r * 2.3)], fill=col, width=max(3, int(r * .45)))

def scene(w, h, branch_y, birds, r, singing=1):
    im = grad(w, h, "#BDEBFF", "#FFF3E0"); d = ImageDraw.Draw(im, "RGBA")
    d.line([(0, branch_y), (w, branch_y - 20)], fill="#8A5530", width=int(r * .3))
    for i, x in enumerate(birds):
        col, dark = COLS[i % 4]; bird(d, x, branch_y - r * 1.05 - (r * .3 if i == singing else 0), r, col, dark, i == singing)
    return im, d

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im, d = scene(512, 512, 380, [140, 372], 95, singing=1)
    note(d, 430, 140, 22, "#3D8BFF"); note(d, 250, 120, 18, "#FF4D6D")
    im.save(os.path.join(g, "icon-512.png"), optimize=True)
    im, d = scene(1024, 500, 400, [560, 700, 840, 970], 60, singing=2)
    note(d, 900, 150, 16, "#2ECC71"); note(d, 780, 110, 13, "#FFC233")
    f1 = ImageFont.truetype(FONT, 84); f2 = ImageFont.truetype(FONT, 30)
    d.text((44, 80), "Color", font=f1, fill="#E85A8A"); d.text((44, 175), "Echo", font=f1, fill=INK)
    d.text((46, 290), "Listen, then sing it back!", font=f2, fill=INK)
    im.save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#E85A8A", "#3D8BFF", INK, SHAPES, "Color Echo mark: two round birds.",
          "Color Echo", "Sing it back", ["Sing it back."], ["Offline", "Kids"], window_bg="#E85A8A")
    play_art()
    print("play art written")
