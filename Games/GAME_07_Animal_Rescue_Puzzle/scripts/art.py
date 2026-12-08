#!/usr/bin/env python3
"""Animal Rescue Puzzle artwork: a puppy on a winding meadow road to a cosy home (original)."""
import os, sys, random
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
GRASS, ROAD, BROWN, INK = "#5CC85C", "#F3D9A4", "#B07A4F", "#2B2140"
SHAPES = [
    ("circle", 52, 58, 18, BROWN, "A"),
    ("poly", [(34, 44), (40, 66), (30, 64)], "#7A4E2D", "A"), ("poly", [(70, 44), (64, 66), (74, 64)], "#7A4E2D", "A"),
    ("circle", 52, 64, 9, "#F5E1C8", "B"),
    ("circle", 45, 54, 3, INK, None), ("circle", 59, 54, 3, INK, None), ("circle", 52, 61, 3.4, INK, None),
    ("circle", 76, 36, 7, "#FF4D6D", None),
]

def grad(w, h, top, bottom):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    t, b = [int(top[i:i + 2], 16) for i in (1, 3, 5)], [int(bottom[i:i + 2], 16) for i in (1, 3, 5)]
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=tuple(int(t[c] + (b[c] - t[c]) * k) for c in range(3)))
    return im

def puppy(d, x, y, s):
    d.ellipse([x - s, y - s, x + s, y + s], fill=BROWN)
    d.polygon([(x - s * .95, y - s * .6), (x - s * .55, y + s * .55), (x - s * 1.25, y + s * .4)], fill="#7A4E2D")
    d.polygon([(x + s * .95, y - s * .6), (x + s * .55, y + s * .55), (x + s * 1.25, y + s * .4)], fill="#7A4E2D")
    d.ellipse([x - s * .5, y + s * .05, x + s * .5, y + s * .8], fill="#F5E1C8")
    for dx in (-.38, .38): d.ellipse([x + dx * s - s * .14, y - s * .32, x + dx * s + s * .14, y - s * .04], fill=INK)
    d.ellipse([x - s * .17, y + s * .18, x + s * .17, y + s * .42], fill=INK)
    d.ellipse([x - s * .1, y + s * .5, x + s * .1, y + s * .78], fill="#FF7A9A")

def house(d, x, y, s):
    d.rectangle([x - s, y - s * .3, x + s, y + s], fill="#FFB86B")
    d.polygon([(x - s * 1.25, y - s * .25), (x, y - s * 1.25), (x + s * 1.25, y - s * .25)], fill="#E8505B")
    d.rounded_rectangle([x - s * .35, y + s * .2, x + s * .35, y + s], radius=int(s * .3), fill="#8B5A3C") if hasattr(d, "rounded_rectangle") else d.rectangle([x - s * .35, y + s * .2, x + s * .35, y + s], fill="#8B5A3C")
    d.ellipse([x - s * .18, y - s * .55, x + s * .18, y - s * .2], fill="#FFF3B0")

def tile(d, x, y, s, mask):
    d.rectangle([x, y, x + s, y + s], fill=GRASS); d.rectangle([x, y, x + s, y + s], outline="#4AB04A", width=3)
    c = (x + s / 2, y + s / 2); hw = s * .17
    if mask == 0:   # flowers instead of a road
        for k, (fx, fy) in enumerate(((.3, .35), (.68, .6), (.4, .72))):
            px, py, pr = x + fx * s, y + fy * s, s * .07
            for ox, oy in ((-1, 0), (1, 0), (0, -1), (0, 1)): d.ellipse([px + ox * pr - pr, py + oy * pr - pr, px + ox * pr + pr, py + oy * pr + pr], fill=("#FFFFFF", "#FF8FB1", "#FFD84D")[k])
            d.ellipse([px - pr * .7, py - pr * .7, px + pr * .7, py + pr * .7], fill="#FFB300")
        return
    d.ellipse([c[0] - hw, c[1] - hw, c[0] + hw, c[1] + hw], fill=ROAD)
    if mask & 1: d.rectangle([c[0] - hw, y, c[0] + hw, c[1]], fill=ROAD)
    if mask & 2: d.rectangle([c[0], c[1] - hw, x + s, c[1] + hw], fill=ROAD)
    if mask & 4: d.rectangle([c[0] - hw, c[1], c[0] + hw, y + s], fill=ROAD)
    if mask & 8: d.rectangle([x, c[1] - hw, c[0], c[1] + hw], fill=ROAD)

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im = grad(512, 512, "#9BE38A", "#3FAE5A"); d = ImageDraw.Draw(im, "RGBA")
    masks = [[10, 12, 0], [0, 5, 0], [0, 3, 10]]
    for r in range(3):
        for c in range(3): tile(d, 76 + c * 120, 76 + r * 120, 120, masks[r][c])
    puppy(d, 136, 136, 46); house(d, 400, 380, 46)
    im.convert("RGB").save(os.path.join(g, "icon-512.png"), optimize=True)
    im = grad(1024, 500, "#A8E890", "#3FAE5A"); d = ImageDraw.Draw(im, "RGBA")
    masks = [[10, 12, 0, 0], [0, 3, 10, 12], [0, 0, 0, 5]]
    for r in range(3):
        for c in range(4): tile(d, 610 + c * 95, 105 + r * 95, 95, masks[r][c])
    puppy(d, 657, 152, 36); house(d, 942, 425, 38)
    for (x, y) in ((520, 60), (980, 70), (540, 430)): d.ellipse([x - 12, y - 12, x + 12, y + 12], fill="#FFD84D")
    f1 = ImageFont.truetype(FONT, 62); f2 = ImageFont.truetype(FONT, 32)
    d.text((50, 120), "Animal Rescue", font=f1, fill="white"); d.text((50, 200), "Puzzle", font=f1, fill="#FFF07A")
    d.text((52, 315), "Turn the paths, bring", font=f2, fill="white"); d.text((52, 355), "the babies home!", font=f2, fill="white")
    im.convert("RGB").save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#3FAE5A", "#FFC233", "#2B2140", SHAPES, "Animal Rescue Puzzle mark: a puppy face with a heart.",
          "Animal Rescue Puzzle", "Bring them home", ["Turn the paths."], ["Offline", "Kids"], window_bg="#3FAE5A")
    play_art()
    print("play art written")
