#!/usr/bin/env python3
"""Food Chain artwork: sun -> carrot -> rabbit -> fox joined by green arrows on a meadow (original, all drawn)."""
import math, os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"; GREEN = (67, 160, 71)
SHAPES = [("poly", [(20, 30), (44, 30), (44, 54), (20, 54)], "#FFB300", "S"), ("poly", [(56, 50), (80, 50), (80, 74), (56, 74)], "#E65100", "F")]

def E(d, cx, cy, rx, ry, **k): d.ellipse([cx - rx, cy - ry, cx + rx, cy + ry], **k)

def badge(d, x, y, r): E(d, x, y + r * .08, r, r, fill=(0, 0, 0, 60)); E(d, x, y, r, r, fill="white", outline=GREEN, width=max(3, int(r * .08)))

def sun(d, x, y, s):
    for k in range(12):
        a = k * math.pi / 6; d.line([(x + math.cos(a) * s * .55, y + math.sin(a) * s * .55), (x + math.cos(a) * s * .85, y + math.sin(a) * s * .85)], fill=(255, 179, 0), width=max(3, int(s * .1)))
    E(d, x, y, s * .45, s * .45, fill=(255, 213, 79))
    E(d, x - s * .15, y - s * .05, s * .05, s * .06, fill=INK); E(d, x + s * .15, y - s * .05, s * .05, s * .06, fill=INK)
    d.arc([x - s * .18, y - s * .05, x + s * .18, y + s * .25], 20, 160, fill=INK, width=max(2, int(s * .05)))

def carrot(d, x, y, s):
    d.polygon([(x - s * .25, y - s * .25), (x + s * .25, y - s * .25), (x, y + s * .6)], fill=(255, 112, 67))
    for k in range(3): d.line([(x - s * .12, y - s * .05 + k * s * .18), (x + s * .05, y - s * .05 + k * s * .18)], fill=(216, 67, 21), width=3)
    for a in (-30, 0, 30):
        r = math.radians(a - 90); d.line([(x, y - s * .25), (x + math.cos(r) * s * .5, y - s * .25 + math.sin(r) * s * .5)], fill=(67, 160, 71), width=max(4, int(s * .12)))

def rabbit(d, x, y, s):
    W = (236, 239, 241)
    for o in (-1, 1): E(d, x + o * s * .15, y - s * .5, s * .1, s * .3, fill=W); E(d, x + o * s * .15, y - s * .5, s * .05, s * .22, fill=(248, 187, 208))
    E(d, x, y + s * .3, s * .38, s * .3, fill=W); E(d, x, y - s * .1, s * .3, s * .27, fill=W)
    E(d, x - s * .11, y - s * .14, s * .05, s * .06, fill=INK); E(d, x + s * .11, y - s * .14, s * .05, s * .06, fill=INK)
    E(d, x, y - s * .02, s * .05, s * .04, fill=(240, 98, 146))

def fox(d, x, y, s):
    O = (239, 108, 0)
    d.polygon([(x - s * .4, y - s * .1), (x - s * .3, y - s * .6), (x - s * .05, y - s * .25)], fill=O)
    d.polygon([(x + s * .4, y - s * .1), (x + s * .3, y - s * .6), (x + s * .05, y - s * .25)], fill=O)
    d.polygon([(x - s * .45, y - s * .2), (x + s * .45, y - s * .2), (x, y + s * .45)], fill=O)
    d.polygon([(x - s * .45, y - s * .2), (x - s * .05, y + s * .1), (x, y + s * .45), (x - s * .25, y + s * .1)], fill="white")
    d.polygon([(x + s * .45, y - s * .2), (x + s * .05, y + s * .1), (x, y + s * .45), (x + s * .25, y + s * .1)], fill="white")
    E(d, x - s * .15, y - s * .05, s * .05, s * .06, fill=INK); E(d, x + s * .15, y - s * .05, s * .05, s * .06, fill=INK)
    E(d, x, y + s * .4, s * .07, s * .05, fill=INK)

def arrow(d, a, b, r, w):
    dx, dy = b[0] - a[0], b[1] - a[1]; L = math.hypot(dx, dy); ux, uy = dx / L, dy / L
    s = (a[0] + ux * r, a[1] + uy * r); e = (b[0] - ux * r, b[1] - uy * r)
    d.line([s, e], fill="white", width=int(w * 1.8)); d.line([s, e], fill=GREEN, width=w)
    ang = math.atan2(uy, ux); h = w * 3
    d.polygon([e, (e[0] - math.cos(ang - .5) * h, e[1] - math.sin(ang - .5) * h), (e[0] - math.cos(ang + .5) * h, e[1] - math.sin(ang + .5) * h)], fill=GREEN)

def meadow(w, h, hill):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    for y in range(h):
        if y < hill: k = y / hill; c = (int(179 + 46 * k), int(229 + 16 * k), int(252 - 2 * k))
        else: k = (y - hill) / (h - hill); c = (int(139 - 40 * k), int(195 - 40 * k), int(74 - 20 * k))
        d.line([(0, y), (w, y)], fill=c)
    return im, d

def chain(d, pts, r):
    for i in range(3): arrow(d, pts[i], pts[i + 1], r * 1.08, max(9, int(r * .2)))
    for (x, y) in pts: badge(d, x, y, r)
    sun(d, *pts[0], r * 1.3); carrot(d, *pts[1], r * 1.1); rabbit(d, *pts[2], r * 1.2); fox(d, *pts[3], r * 1.2)

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im, d = meadow(512, 512, 200)
    chain(d, [(140, 140), (372, 140), (372, 372), (140, 372)], 58)
    im.save(os.path.join(g, "icon-512.png"), optimize=True)
    im, d = meadow(1024, 500, 230)
    chain(d, [(560, 130), (900, 130), (900, 370), (560, 370)], 70)
    f1 = ImageFont.truetype(FONT, 84); f2 = ImageFont.truetype(FONT, 30)
    d.text((40, 70), "Food", font=f1, fill=INK); d.text((40, 160), "Chain", font=f1, fill=(46, 125, 50))
    d.text((44, 290), "Who eats what?", font=f2, fill=INK); d.text((44, 330), "Draw the chain!", font=f2, fill=INK)
    im.save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#558B2F", "#FFB300", INK, SHAPES, "Food Chain mark: a sun square and a fox square.",
          "Food Chain", "Who eats what? Draw the chain", ["Who eats what? Draw the chain."], ["Offline", "Kids"], window_bg="#558B2F")
    play_art()
    print("play art written")
