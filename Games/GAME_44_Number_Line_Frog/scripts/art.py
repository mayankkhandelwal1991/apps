#!/usr/bin/env python3
"""Number Line Frog artwork: a green frog leaping between numbered lily pads, with a dashed +3 jump arc (original)."""
import math, os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"
SHAPES = [("poly", [(10, 64), (90, 64), (90, 72), (10, 72)], "#558B2F", "L"), ("poly", [(36, 30), (64, 30), (64, 56), (36, 56)], "#7CB342", "F")]

def E(d, cx, cy, rx, ry, **k): d.ellipse([cx - rx, cy - ry, cx + rx, cy + ry], **k)

def pad(d, x, y, s, num, f):
    E(d, x, y + s * .06, s, s * .45, fill=(46, 125, 50)); E(d, x, y, s * .95, s * .4, fill=(124, 179, 66))
    d.polygon([(x, y), (x + s * .9, y - s * .25), (x + s * .9, y + s * .05)], fill=(77, 182, 172))
    t = str(num); w, h = d.textsize(t, font=f) if hasattr(d, "textsize") else (s * .4, s * .5)
    d.text((x - w / 2, y + s * .5), t, font=f, fill=INK)

def frog(d, x, y, s):
    for o in (-1, 1): E(d, x + o * s * .55, y + s * .4, s * .38, s * .2, fill=(46, 125, 50))
    E(d, x, y, s * .85, s * .6, fill=(124, 179, 66)); E(d, x, y + s * .15, s * .5, s * .25, fill=(197, 225, 165))
    for o in (-1, 1):
        ex, ey = x + o * s * .42, y - s * .5
        E(d, ex, ey, s * .3, s * .3, fill=(85, 139, 47)); E(d, ex, ey, s * .22, s * .22, fill="white"); E(d, ex + s * .03, ey + s * .02, s * .11, s * .11, fill=INK)
        E(d, x + o * s * .55, y - s * .08, s * .1, s * .08, fill=(255, 138, 128))
    d.arc([x - s * .45, y - s * .45, x + s * .45, y + s * .1], 20, 160, fill=(27, 94, 32), width=max(3, int(s * .06)))

def water(w, h):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=(int(178 - 101 * k), int(235 - 53 * k), int(242 - 70 * k)))
    for k in range(14): x = (k * 97 % 100) / 100 * w; y = h * (.15 + (k * 31 % 80) / 100); E(d, x, y, 30, 6, outline=(255, 255, 255), width=2)
    return im, d

def arc(d, x1, x2, y, hgt, label, f):
    pts = [(x1 + (x2 - x1) * t, y - 4 * hgt * t * (1 - t)) for t in [i / 30 for i in range(31)]]
    for i in range(0, 30, 2): d.line([pts[i], pts[i + 1]], fill=(255, 245, 157), width=6)
    w, h = d.textsize(label, font=f) if hasattr(d, "textsize") else (40, 30)
    d.text(((x1 + x2) / 2 - w / 2, y - hgt - h - 6), label, font=f, fill="white")

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im, d = water(512, 512); f = ImageFont.truetype(FONT, 30); fl = ImageFont.truetype(FONT, 40)
    for i, x in enumerate((140, 256, 372)): pad(d, x, 330, 52, (3, 4, 5)[i], f)
    pts = [(140 + 232 * t, 300 - 4 * 150 * t * (1 - t)) for t in [i / 30 for i in range(31)]]
    for i in range(0, 30, 2): d.line([pts[i], pts[i + 1]], fill=(255, 245, 157), width=6)
    d.text((330, 150), "+2", font=fl, fill="white")
    frog(d, 220, 175, 56)
    E(d, 372, 290, 13, 9, fill=(229, 57, 53)); E(d, 372, 290, 4, 4, fill=INK)
    im.save(os.path.join(g, "icon-512.png"), optimize=True)
    im, d = water(1024, 500)
    for i in range(6): pad(d, 560 + i * 85, 380, 40, i + 3, ImageFont.truetype(FONT, 26))
    arc(d, 560, 815, 350, 140, "+3", fl); frog(d, 690, 230, 62)
    f1 = ImageFont.truetype(FONT, 76); f2 = ImageFont.truetype(FONT, 32)
    d.text((40, 80), "Number Line", font=f1, fill=(0, 105, 92)); d.text((40, 170), "Frog", font=f1, fill=INK)
    d.text((44, 300), "Hop along the", font=f2, fill=INK); d.text((44, 342), "number line!", font=f2, fill=INK)
    im.save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#00897B", "#7CB342", INK, SHAPES, "Number Line Frog mark: a frog square above a line.",
          "Number Line Frog", "Hop along the number line", ["Hop along the number line."], ["Offline", "Kids"], window_bg="#00897B")
    play_art()
    print("play art written")
