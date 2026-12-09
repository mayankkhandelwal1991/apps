#!/usr/bin/env python3
"""Fraction Pizza artwork: a pizza cut in quarters, three topped with pepperoni, one slice pulled out, with a 3/4 sign (original)."""
import math, os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"
SHAPES = [("poly", [(50, 50), (50, 14), (86, 50)], "#FFB74D", "Q"), ("poly", [(50, 50), (86, 50), (50, 86), (14, 50), (50, 14)], "#E53935", "P")]

def E(d, cx, cy, rx, ry, **k): d.ellipse([cx - rx, cy - ry, cx + rx, cy + ry], **k)

def wedge(d, cx, cy, r, a0, a1, topped, dx=0, dy=0):
    cx += dx; cy += dy
    d.pieslice([cx - r, cy - r, cx + r, cy + r], a0, a1, fill=(230, 161, 92))
    ri = r * .86
    d.pieslice([cx - ri, cy - ri, cx + ri, cy + ri], a0, a1, fill=(229, 57, 53))
    d.pieslice([cx - ri * .95, cy - ri * .95, cx + ri * .95, cy + ri * .95], a0, a1, fill=(255, 224, 130))
    if topped:
        mid = math.radians((a0 + a1) / 2)
        for along, off in ((.35, 0), (.62, -16), (.62, 16), (.82, 0)):
            a = mid + math.radians(off); x, y = cx + math.cos(a) * ri * along, cy + math.sin(a) * ri * along
            E(d, x, y, r * .11, r * .11, fill=(198, 40, 40)); E(d, x - r * .03, y - r * .03, r * .03, r * .03, fill=(229, 115, 115))
    for a in (a0, a1):
        ra = math.radians(a); d.line([(cx, cy), (cx + math.cos(ra) * r, cy + math.sin(ra) * r)], fill=(141, 85, 36), width=max(3, int(r * .025)))

def pizza(d, cx, cy, r):
    E(d, cx, cy + r * .05, r * 1.08, r * 1.08, fill=(141, 110, 99)); E(d, cx, cy, r * 1.05, r * 1.05, fill=(161, 136, 127))
    wedge(d, cx, cy, r, -90, 0, True); wedge(d, cx, cy, r, 0, 90, True); wedge(d, cx, cy, r, 90, 180, True)
    wedge(d, cx, cy, r, 180, 270, False, -r * .12, -r * .12)

def frac(d, x, y, s, n, den, col):
    f = ImageFont.truetype(FONT, int(s))
    d.text((x, y - s * 1.1), str(n), font=f, fill=col); d.rectangle([x - s * .1, y + s * .05, x + s * .75, y + s * .15], fill=col); d.text((x, y + s * .2), str(den), font=f, fill=col)

def bg(w, h):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=(255, int(243 - 72 * k), int(224 - 79 * k)))
    for x in range(0, w, 64):
        for y in range(0, h, 64):
            if (x // 64 + y // 64) % 2 == 0: d.rectangle([x, y, x + 64, y + 64], fill=(255, 235, 230))
    return im, d

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im, d = bg(512, 512); pizza(d, 245, 290, 140); frac(d, 362, 150, 48, 3, 4, (191, 54, 12))
    im.save(os.path.join(g, "icon-512.png"), optimize=True)
    im, d = bg(1024, 500); pizza(d, 780, 260, 170); frac(d, 900, 40, 54, 3, 4, (191, 54, 12))
    f1 = ImageFont.truetype(FONT, 80); f2 = ImageFont.truetype(FONT, 32)
    d.text((40, 80), "Fraction", font=f1, fill=(216, 67, 21)); d.text((40, 170), "Pizza", font=f1, fill=INK)
    d.text((44, 300), "Cut, top and serve", font=f2, fill=INK); d.text((44, 342), "fractions!", font=f2, fill=INK)
    im.save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#D84315", "#FFB74D", INK, SHAPES, "Fraction Pizza mark: a red pizza with one slice out.",
          "Fraction Pizza", "Cut, top and serve fractions", ["Cut, top and serve fractions."], ["Offline", "Kids"], window_bg="#D84315")
    play_art()
    print("play art written")
