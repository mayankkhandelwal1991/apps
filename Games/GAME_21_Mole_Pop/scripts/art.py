#!/usr/bin/env python3
"""Mole Pop artwork: a smiling mole popping from a hole on a flowery meadow (original)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"
SHAPES = [("circle", 54, 50, 22, "#FFFFFF", "A"), ("poly", [(20, 86), (88, 86), (78, 74), (30, 74)], "#FFD54F", "B")]

def grad(w, h, top, bottom):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    t, b = [int(top[i:i + 2], 16) for i in (1, 3, 5)], [int(bottom[i:i + 2], 16) for i in (1, 3, 5)]
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=tuple(int(t[c] + (b[c] - t[c]) * k) for c in range(3)))
    return im

def E(d, cx, cy, rx, ry, fill): d.ellipse([cx - rx, cy - ry, cx + rx, cy + ry], fill=fill)

def mole_in_hole(im, x, y, r):
    """(x, y) = centre of the hole; the mole stands up out of it."""
    d = ImageDraw.Draw(im)
    E(d, x, y, r * 1.65, r * .55, "#8A5530"); E(d, x, y, r * 1.35, r * .38, "#3B2418")
    body = Image.new("RGBA", im.size, (0, 0, 0, 0)); bd = ImageDraw.Draw(body)
    cx, cy = x, y - r * 1.05
    bd.rounded_rectangle([cx - r * .85, cy - r * .9, cx + r * .85, cy + r * 1.5], radius=int(r * .85), fill="#8D6E63") if hasattr(bd, "rounded_rectangle") else bd.ellipse([cx - r * .85, cy - r * .9, cx + r * .85, cy + r * 1.5], fill="#8D6E63")
    for s in (-1, 1): E(bd, cx + s * r * .7, cy - r * .75, r * .22, r * .22, "#8D6E63")
    E(bd, cx, cy + r * .7, r * .5, r * .6, "#D7B79E")
    for s in (-1, 1): E(bd, cx + s * r * .32, cy - r * .3, r * .08, r * .1, INK); E(bd, cx + s * r * .34, cy - r * .34, r * .03, r * .03, "white")
    E(bd, cx, cy - r * .02, r * .16, r * .11, "#FF8FB1")
    bd.arc([cx - r * .14, cy + r * .02, cx + r * .14, cy + r * .22], 20, 160, fill=INK, width=max(2, int(r * .05)))
    bd.rectangle([cx - r * .07, cy + r * .14, cx + r * .07, cy + r * .24], fill="white")
    for s in (-1, 1): E(bd, cx + s * r * .55, cy + r * .66, r * .18, r * .11, "#FFB3C7")
    mask = Image.new("L", im.size, 0); ImageDraw.Draw(mask).rectangle([0, 0, im.size[0], y + r * .05], fill=255)
    im.paste(body, (0, 0), Image.composite(body.split()[3], Image.new("L", im.size, 0), mask))
    d = ImageDraw.Draw(im)
    d.pieslice([x - r * 1.65, y - r * .55, x + r * 1.65, y + r * .55], 0, 180, fill="#A0683F")

def meadow(w, h):
    im = grad(w, h, "#BDF0A8", "#5DB65A"); d = ImageDraw.Draw(im)
    for k in range(18):
        x, y = (k * 137) % w, (k * 89) % h
        for dx, dy in ((-8, 0), (8, 0), (0, -8), (0, 8)): E(d, x + dx, y + dy, 7, 7, ["#FFFFFF", "#FFE07A", "#FFB3C7"][k % 3])
        E(d, x, y, 5, 5, "#FFC233")
    return im

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im = meadow(512, 512); mole_in_hole(im, 256, 390, 150); im.save(os.path.join(g, "icon-512.png"), optimize=True)
    im = meadow(1024, 500); mole_in_hole(im, 640, 400, 110); mole_in_hole(im, 880, 440, 70)
    d = ImageDraw.Draw(im); f1 = ImageFont.truetype(FONT, 84); f2 = ImageFont.truetype(FONT, 30)
    d.text((44, 90), "Mole", font=f1, fill="white"); d.text((44, 185), "Pop", font=f1, fill=INK)
    d.text((46, 300), "Boop the moles!", font=f2, fill=INK)
    im.save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#8D6E63", "#FF7043", INK, SHAPES, "Mole Pop mark: a head over a hole.",
          "Mole Pop", "Boop the moles", ["Boop the moles."], ["Offline", "Kids"], window_bg="#8D6E63")
    play_art()
    print("play art written")
