#!/usr/bin/env python3
"""Fruit Match Mania artwork: six cartoon fruits (original). Launcher icon via tools/brand_art.py;
Play icon and feature graphic drawn here."""
import os, sys, random, math
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
RED, ORANGE, YELLOW, PURPLE, GREEN, BLUE, LEAF = "#FF3B5C", "#FF8F1F", "#FFD23F", "#9B4DFF", "#6BD43B", "#3D7BFF", "#2FAE4E"

SHAPES = [  # strawberry + orange on the 108 grid
    ("poly", [(30, 44), (58, 44), (54, 66), (44, 78), (34, 66)], RED, "A"),
    ("poly", [(34, 44), (44, 36), (54, 44), (44, 48)], LEAF, "B"),
    ("circle", 40, 54, 1.8, "#FFF3B0", None), ("circle", 48, 54, 1.8, "#FFF3B0", None), ("circle", 44, 62, 1.8, "#FFF3B0", None),
    ("circle", 66, 64, 15, ORANGE, "A"),
    ("poly", [(66, 49), (74, 42), (76, 48)], LEAF, "B"),
    ("circle", 61, 59, 3, "#FFC27A", None),
]

def grad(w, h, top, bottom):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    t, b = [int(top[i:i + 2], 16) for i in (1, 3, 5)], [int(bottom[i:i + 2], 16) for i in (1, 3, 5)]
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=tuple(int(t[c] + (b[c] - t[c]) * k) for c in range(3)))
    return im

def shine(d, x, y, r): d.ellipse([x - r * .55, y - r * .7, x - r * .15, y - r * .35], fill=(255, 255, 255, 150))

def fruit(d, kind, x, y, r):
    if kind == 0:  # strawberry
        d.polygon([(x - r * .85, y - r * .45), (x + r * .85, y - r * .45), (x + r * .6, y + r * .4), (x, y + r * .95), (x - r * .6, y + r * .4)], fill=RED)
        d.ellipse([x - r * .85, y - r * .8, x + r * .85, y + r * .1], fill=RED)
        for sx, sy in ((-.4, -.2), (0, -.3), (.4, -.2), (-.25, .2), (.25, .2), (0, .55)): d.ellipse([x + sx * r - r * .07, y + sy * r - r * .1, x + sx * r + r * .07, y + sy * r + r * .1], fill="#FFF3B0")
        d.polygon([(x - r * .5, y - r * .7), (x, y - r * 1.0), (x + r * .5, y - r * .7), (x, y - r * .5)], fill=LEAF)
        shine(d, x, y - r * .2, r * .8)
    elif kind == 1:  # orange
        d.ellipse([x - r * .9, y - r * .85, x + r * .9, y + r * .95], fill=ORANGE)
        d.ellipse([x - r * .1, y - r * .9, x + r * .1, y - r * .72], fill="#C46A10")
        d.polygon([(x, y - r * .85), (x + r * .45, y - r * 1.15), (x + r * .55, y - r * .85)], fill=LEAF)
        shine(d, x, y, r)
    elif kind == 2:  # lemon
        d.ellipse([x - r * .95, y - r * .7, x + r * .95, y + r * .75], fill=YELLOW)
        d.ellipse([x + r * .78, y - r * .12, x + r * 1.05, y + r * .12], fill=YELLOW); d.ellipse([x - r * 1.05, y - r * .12, x - r * .78, y + r * .12], fill=YELLOW)
        shine(d, x, y, r)
    elif kind == 3:  # grapes
        for gx, gy in ((-.45, -.4), (0, -.45), (.45, -.4), (-.25, .05), (.25, .05), (0, .5)):
            cx, cy = x + gx * r, y + gy * r; d.ellipse([cx - r * .32, cy - r * .32, cx + r * .32, cy + r * .32], fill=PURPLE)
            d.ellipse([cx - r * .18, cy - r * .2, cx - r * .05, cy - r * .07], fill=(255, 255, 255, 140))
        d.polygon([(x, y - r * .7), (x + r * .5, y - r * 1.05), (x + r * .6, y - r * .75)], fill=LEAF)
    elif kind == 4:  # green apple
        d.ellipse([x - r * .9, y - r * .75, x + r * .05, y + r * .9], fill=GREEN); d.ellipse([x - r * .05, y - r * .75, x + r * .9, y + r * .9], fill=GREEN)
        d.ellipse([x - r * .7, y - r * .6, x + r * .7, y + r * .95], fill=GREEN)
        d.line([(x, y - r * .6), (x + r * .1, y - r * 1.0)], fill="#6D4C41", width=max(2, int(r * .12)))
        d.polygon([(x + r * .1, y - r * .85), (x + r * .55, y - r * 1.05), (x + r * .45, y - r * .7)], fill=LEAF)
        shine(d, x, y, r)
    else:  # blueberry
        d.ellipse([x - r * .85, y - r * .85, x + r * .85, y + r * .85], fill=BLUE)
        d.polygon([(x - r * .25, y - r * .6), (x, y - r * .35), (x + r * .25, y - r * .6), (x, y - r * .75)], fill="#1F3F99")
        shine(d, x, y, r)

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im = grad(512, 512, "#FF9A5C", "#FF4E7A"); d = ImageDraw.Draw(im, "RGBA")
    d.rounded_rectangle = getattr(d, "rounded_rectangle", None)
    for i, kind in enumerate((0, 1, 2, 3, 4, 5, 2, 0, 3)):
        cx, cy = 116 + (i % 3) * 140, 116 + (i // 3) * 140
        d.ellipse([cx - 62, cy - 62, cx + 62, cy + 62], fill=(255, 255, 255, 70))
        fruit(d, kind, cx, cy + 4, 48)
    im.convert("RGB").save(os.path.join(g, "icon-512.png"), optimize=True)
    im = grad(1024, 500, "#FFB25C", "#FF4E7A"); d = ImageDraw.Draw(im, "RGBA")
    rnd = random.Random(3)
    for _ in range(16):
        x, y, r = rnd.randint(0, 1024), rnd.randint(0, 500), rnd.randint(8, 30)
        d.ellipse([x - r, y - r, x + r, y + r], fill=(255, 255, 255, 34))
    for i in range(12):
        cx, cy = 600 + (i % 4) * 100, 100 + (i // 4) * 110 + (i % 2) * 18
        d.ellipse([cx - 44, cy - 44, cx + 44, cy + 44], fill=(255, 255, 255, 60)); fruit(d, (i * 5 + i // 4) % 6, cx, cy + 3, 34)
    f1 = ImageFont.truetype(FONT, 76); f2 = ImageFont.truetype(FONT, 32)
    d.text((56, 120), "Fruit Match", font=f1, fill="white"); d.text((56, 205), "Mania", font=f1, fill="#FFF07A")
    d.text((58, 320), "Swap, match and collect!", font=f2, fill="white")
    im.convert("RGB").save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#FF5A6E", "#FFD23F", "#2B2140", SHAPES, "Fruit Match Mania mark: a strawberry and an orange.",
          "Fruit Match Mania", "Match the fruit", ["Swap, match, collect."], ["Offline", "Kids"], window_bg="#FF5A6E")
    play_art()
    print("play art written")
