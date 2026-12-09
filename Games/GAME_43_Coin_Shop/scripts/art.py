#!/usr/bin/env python3
"""Coin Shop artwork: a little shop with a red-and-white awning, a price tag and a stack of shiny coins (original)."""
import math, os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"
SHAPES = [("poly", [(14, 30), (86, 30), (80, 44), (20, 44)], "#E53935", "A"), ("poly", [(36, 52), (64, 52), (64, 80), (36, 80)], "#FFC107", "C")]

def E(d, cx, cy, rx, ry, **k): d.ellipse([cx - rx, cy - ry, cx + rx, cy + ry], **k)

def coin(d, x, y, r, v):
    gold = v >= 5
    light, mid, dark = ((255, 245, 157), (255, 193, 7), (184, 134, 11)) if gold else ((245, 245, 245), (189, 189, 189), (117, 117, 117))
    E(d, x, y + r * .08, r, r, fill=dark); E(d, x, y, r * .96, r * .96, fill=mid); E(d, x - r * .2, y - r * .2, r * .5, r * .5, fill=light)
    E(d, x, y, r * .78, r * .78, outline=dark, width=max(2, int(r * .06)))
    f = ImageFont.truetype(FONT, int(r * (.8 if v >= 10 else .95)))
    t = str(v); w, h = d.textsize(t, font=f) if hasattr(d, "textsize") else (r * .6, r * .9)
    d.text((x - w / 2, y - h / 2 - r * .08), t, font=f, fill=dark)

def stall(w, h, x1, x2, top):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=(255, int(248 - 40 * k), int(225 - 100 * k)))
    d.rectangle([x1, top + 60, x2, h], fill=(255, 224, 178))
    n = 7; sw = (x2 - x1) / n
    for k in range(n):
        col = (229, 57, 53) if k % 2 == 0 else (255, 255, 255)
        d.rectangle([x1 + k * sw, top, x1 + (k + 1) * sw, top + 60], fill=col)
        d.pieslice([x1 + k * sw, top + 30, x1 + (k + 1) * sw, top + 90], 0, 180, fill=col)
    d.rectangle([x1, h - 110, x2, h - 85], fill=(141, 110, 99))
    return im, d

def tag(d, x, y, s, text):
    d.polygon([(x, y), (x + s * 1.4, y - s * .2), (x + s * 1.6, y + s * .55), (x + s * .2, y + s * .75)], fill=(255, 235, 59))
    E(d, x + s * .25, y + s * .2, s * .08, s * .08, fill=(255, 255, 255))
    f = ImageFont.truetype(FONT, int(s * .6)); d.text((x + s * .5, y - s * .02), text, font=f, fill=INK)

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im, d = stall(512, 512, 40, 472, 70)
    coin(d, 175, 330, 70, 10); coin(d, 300, 360, 58, 5); coin(d, 380, 290, 46, 2); coin(d, 250, 260, 40, 1)
    tag(d, 262, 180, 74, "7")
    im.save(os.path.join(g, "icon-512.png"), optimize=True)
    im, d = stall(1024, 500, 560, 1000, 40)
    coin(d, 690, 300, 66, 10); coin(d, 810, 340, 54, 5); coin(d, 900, 270, 44, 2); coin(d, 770, 230, 36, 1)
    tag(d, 820, 140, 70, "7")
    f1 = ImageFont.truetype(FONT, 88); f2 = ImageFont.truetype(FONT, 32)
    d.text((40, 80), "Coin", font=f1, fill=(216, 67, 21)); d.text((40, 180), "Shop", font=f1, fill=INK)
    d.text((44, 310), "Run the shop,", font=f2, fill=INK); d.text((44, 352), "count the coins!", font=f2, fill=INK)
    im.save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#D84315", "#FFC107", INK, SHAPES, "Coin Shop mark: a red awning over a gold coin.",
          "Coin Shop", "Run the shop, count the coins", ["Run the shop, count the coins."], ["Offline", "Kids"], window_bg="#D84315")
    play_art()
    print("play art written")
