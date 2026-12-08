#!/usr/bin/env python3
"""Brainy Kids Academy artwork: Professor Hoot the owl (original character). Launcher icon via
tools/brand_art.py; Play icon and feature graphic drawn here. Original artwork."""
import os, sys, random
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

BROWN, BELLY, ORANGE, INK, CAP, GOLD = "#8D6E63", "#F5E1C8", "#FFA000", "#2B2140", "#37474F", "#FFC233"
FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"

# Launcher mark on the 108 grid (safe zone 18-90).
SHAPES = [
    ("circle", 54, 60, 24, BROWN, "A"),
    ("circle", 54, 70, 14, BELLY, "B"),
    ("circle", 45, 54, 9, "#FFFFFF", "B"), ("circle", 63, 54, 9, "#FFFFFF", "B"),
    ("circle", 45, 55, 4.5, INK, None), ("circle", 63, 55, 4.5, INK, None),
    ("poly", [(50, 61), (58, 61), (54, 68)], ORANGE, None),
    ("poly", [(32, 36), (54, 28), (76, 36), (54, 44)], CAP, "A"),
    ("rect", 46, 38, 62, 44, CAP, "A"),
    ("circle", 72, 44, 2.5, GOLD, None),
]

def grad(w, h, top, bottom):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    t, b = [int(top[i:i + 2], 16) for i in (1, 3, 5)], [int(bottom[i:i + 2], 16) for i in (1, 3, 5)]
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=tuple(int(t[c] + (b[c] - t[c]) * k) for c in range(3)))
    return im

def owl(d, cx, cy, s):
    """Owl centred at (cx, cy), body height about s."""
    e = lambda x, y, r, c: d.ellipse([cx + x * s - r * s, cy + y * s - r * s, cx + x * s + r * s, cy + y * s + r * s], fill=c)
    d.ellipse([cx - .62 * s, cy - .05 * s, cx - .25 * s, cy + .45 * s], fill="#6D4C41")
    d.ellipse([cx + .25 * s, cy - .05 * s, cx + .62 * s, cy + .45 * s], fill="#6D4C41")
    d.ellipse([cx - .42 * s, cy - .45 * s, cx + .42 * s, cy + .5 * s], fill=BROWN)
    d.ellipse([cx - .26 * s, cy - .02 * s, cx + .26 * s, cy + .44 * s], fill=BELLY)
    d.polygon([(cx - .36 * s, cy - .3 * s), (cx - .42 * s, cy - .58 * s), (cx - .15 * s, cy - .4 * s)], fill="#7B5B50")
    d.polygon([(cx + .36 * s, cy - .3 * s), (cx + .42 * s, cy - .58 * s), (cx + .15 * s, cy - .4 * s)], fill="#7B5B50")
    for x in (-.16, .16):
        e(x, -.2, .15, "#FFB300"); e(x, -.2, .13, "#FFF8E1"); e(x, -.19, .075, INK); e(x - .025, -.23, .025, "white")
    d.polygon([(cx - .06 * s, cy - .1 * s), (cx + .06 * s, cy - .1 * s), (cx, cy + .02 * s)], fill=ORANGE)
    for x in (-.12, .12): d.ellipse([cx + x * s - .07 * s, cy + .46 * s, cx + x * s + .07 * s, cy + .54 * s], fill=ORANGE)
    d.rectangle([cx - .15 * s, cy - .52 * s, cx + .15 * s, cy - .42 * s], fill="#263238")
    d.polygon([(cx - .36 * s, cy - .52 * s), (cx, cy - .64 * s), (cx + .36 * s, cy - .52 * s), (cx, cy - .4 * s)], fill=CAP)
    d.line([(cx, cy - .52 * s), (cx + .27 * s, cy - .46 * s), (cx + .27 * s, cy - .36 * s)], fill=GOLD, width=max(2, int(s * .02)))
    e(.27, -.35, .035, GOLD)

def bubble(d, x, y, r, col, text, f):
    d.ellipse([x - r, y - r, x + r, y + r], fill=col); d.ellipse([x - r * .6, y - r * .75, x - r * .1, y - r * .4], fill=(255, 255, 255, 90))
    w, h = d.textsize(text, font=f); d.text((x - w / 2, y - h / 2 - r * .08), text, font=f, fill="white")

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im = grad(512, 512, "#4FC3F7", "#1E6FD9"); d = ImageDraw.Draw(im, "RGBA")
    f = ImageFont.truetype(FONT, 58)
    bubble(d, 95, 110, 58, "#FF8A3D", "1", f); bubble(d, 420, 110, 58, "#A259FF", "+", f)
    owl(d, 256, 300, 330)
    im.convert("RGB").save(os.path.join(g, "icon-512.png"), optimize=True)

    im = grad(1024, 500, "#4FC3F7", "#1E6FD9"); d = ImageDraw.Draw(im, "RGBA")
    rnd = random.Random(9)
    for _ in range(18):
        x, y, r = rnd.randint(0, 1024), rnd.randint(0, 500), rnd.randint(8, 30)
        d.ellipse([x - r, y - r, x + r, y + r], fill=(255, 255, 255, 34))
    owl(d, 800, 290, 330)
    fb = ImageFont.truetype(FONT, 44)
    for (x, y, r, c, t) in ((620, 110, 44, "#FF8A3D", "2"), (985, 120, 40, "#A259FF", "×"), (985, 400, 40, "#2ECC71", "5"), (615, 420, 40, "#FF4D6D", "+")):
        bubble(d, x, y, r, c, t, fb)
    f1 = ImageFont.truetype(FONT, 70); f2 = ImageFont.truetype(FONT, 32)
    d.text((56, 120), "Brainy Kids", font=f1, fill="white"); d.text((56, 200), "Academy", font=f1, fill="#FFD84D")
    d.text((58, 310), "Counting · Maths · Memory", font=f2, fill="white"); d.text((58, 352), "Patterns · Daily quiz", font=f2, fill="white")
    im.convert("RGB").save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#1E88E5", "#FFB300", "#2B2140", SHAPES, "Brainy Kids Academy mark: Professor Hoot the owl in a graduation cap.",
          "Brainy Kids Academy", "Learn and play", ["Maths, memory and patterns."], ["Offline", "Kids"], window_bg="#1E88E5")
    play_art()
    print("play art written")
