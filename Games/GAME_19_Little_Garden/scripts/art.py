#!/usr/bin/env python3
"""Little Garden artwork: a smiling sunflower, a carrot and a watering can over soil (original)."""
import os, sys, math
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"; LEAF = "#3CB45A"
SHAPES = [("circle", 54, 44, 18, "#FFD54F", "A"), ("poly", [(30, 92), (78, 92), (70, 74), (38, 74)], "#FFFFFF", "B")]

def grad(w, h, top, bottom):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    t, b = [int(top[i:i + 2], 16) for i in (1, 3, 5)], [int(bottom[i:i + 2], 16) for i in (1, 3, 5)]
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=tuple(int(t[c] + (b[c] - t[c]) * k) for c in range(3)))
    return im

def E(d, cx, cy, rx, ry, fill): d.ellipse([cx - rx, cy - ry, cx + rx, cy + ry], fill=fill)

def sunflower(d, x, y, u):
    d.line([(x, y), (x, y - u * 1.3)], fill=LEAF, width=int(u * .1))
    for s in (-1, 1): d.polygon([(x, y - u * .5), (x + s * u * .45, y - u * .7), (x + s * u * .5, y - u * .55)], fill=LEAF); E(d, x + s * u * .3, y - u * .58, u * .22, u * .1, LEAF)
    fx, fy = x, y - u * 1.4
    for k in range(12):
        a = k * math.pi / 6; E(d, fx + math.cos(a) * u * .36, fy + math.sin(a) * u * .36, u * .2, u * .2, "#FFC233")
    E(d, fx, fy, u * .3, u * .3, "#8A5530")
    for s in (-1, 1): E(d, fx + s * u * .1, fy - u * .05, u * .04, u * .05, INK)
    d.arc([fx - u * .12, fy - u * .05, fx + u * .12, fy + u * .13], 20, 160, fill=INK, width=max(2, int(u * .035)))

def carrot(d, x, y, u):
    for k in (-2, -1, 0, 1, 2): d.line([(x, y - u * .3), (x + k * u * .12, y - u * (.75 - abs(k) * .08))], fill=LEAF, width=int(u * .07))
    d.polygon([(x - u * .2, y - u * .3), (x + u * .2, y - u * .3), (x, y + u * .45)], fill="#FF8A3D")

def can(d, x, y, u):
    d.rounded_rectangle([x - u * .4, y - u * .35, x + u * .4, y + u * .3], radius=int(u * .1), fill="#3D8BFF") if hasattr(d, "rounded_rectangle") else d.rectangle([x - u * .4, y - u * .35, x + u * .4, y + u * .3], fill="#3D8BFF")
    d.polygon([(x + u * .35, y), (x + u * .95, y - u * .45), (x + u * 1.0, y - u * .35), (x + u * .4, y + u * .15)], fill="#3D8BFF")
    d.arc([x - u * .3, y - u * .7, x + u * .3, y - u * .1], 180, 360, fill="#2F6FD8", width=int(u * .08))
    for k in range(4): E(d, x + u * (1.05 + k * .05), y - u * (.25 - k * .22), u * .05, u * .07, "#8FD3FF")

def scene(w, h, sx, sy, u):
    im = grad(w, h, "#A8E6FF", "#E8F8FF"); d = ImageDraw.Draw(im)
    d.rectangle([0, int(h * .62), w, h], fill="#8BD66F")
    E(d, sx, sy + u * .12, u * 1.3, u * .25, "#8A5530")
    return im, d

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im, d = scene(512, 512, 256, 400, 200)
    E(d, 430, 80, 45, 45, "#FFD54F")
    sunflower(d, 290, 420, 200); carrot(d, 150, 400, 130)
    im.save(os.path.join(g, "icon-512.png"), optimize=True)
    im, d = scene(1024, 500, 760, 420, 180)
    E(d, 960, 70, 40, 40, "#FFD54F")
    sunflower(d, 800, 430, 170); carrot(d, 660, 410, 110); can(d, 930, 330, 70)
    f1 = ImageFont.truetype(FONT, 80); f2 = ImageFont.truetype(FONT, 30)
    d.text((44, 70), "Little", font=f1, fill="white"); d.text((44, 160), "Garden", font=f1, fill=INK)
    d.text((46, 280), "Plant, water, grow", font=f2, fill=INK); d.text((46, 322), "and pick!", font=f2, fill=INK)
    im.save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#3FA85A", "#FF8A3D", INK, SHAPES, "Little Garden mark: a sun over a planter.",
          "Little Garden", "Plant, water, grow", ["Plant, water, grow."], ["Offline", "Kids"], window_bg="#3FA85A")
    play_art()
    print("play art written")
