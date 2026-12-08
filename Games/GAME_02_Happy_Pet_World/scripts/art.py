#!/usr/bin/env python3
"""Happy Pet World artwork: a happy puppy with a party hat in a cosy room (original)."""
import os, sys, random
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
BROWN, DARK, CREAM, INK, PINK = "#D9A066", "#A86F3C", "#FFF1DC", "#2B2140", "#FF7A9A"
SHAPES = [
    ("circle", 54, 60, 20, BROWN, "A"),
    ("poly", [(34, 50), (40, 72), (28, 70)], DARK, "A"), ("poly", [(74, 50), (68, 72), (80, 70)], DARK, "A"),
    ("circle", 54, 67, 9, CREAM, "B"),
    ("circle", 46, 56, 3, INK, None), ("circle", 62, 56, 3, INK, None), ("circle", 54, 63, 3.2, INK, None),
    ("poly", [(46, 42), (54, 24), (62, 42)], "#FF4D6D", "B"), ("circle", 54, 24, 3, "#FFC233", None),
]

def grad(w, h, top, bottom):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    t, b = [int(top[i:i + 2], 16) for i in (1, 3, 5)], [int(bottom[i:i + 2], 16) for i in (1, 3, 5)]
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=tuple(int(t[c] + (b[c] - t[c]) * k) for c in range(3)))
    return im

def heart(d, x, y, r, col):
    d.ellipse([x - r, y - r, x, y], fill=col); d.ellipse([x, y - r, x + r, y], fill=col)
    d.polygon([(x - r, y - r * .45), (x + r, y - r * .45), (x, y + r)], fill=col)

def puppy(d, x, y, s):
    d.ellipse([x - s * .85, y + s * .1, x + s * .85, y + s * 1.5], fill=BROWN)                       # body
    d.ellipse([x - s * .5, y + s * .4, x + s * .5, y + s * 1.4], fill=CREAM)                          # tummy
    for dx in (-.45, .45): d.ellipse([x + dx * s - s * .25, y + s * 1.25, x + dx * s + s * .25, y + s * 1.55], fill=DARK)
    d.ellipse([x - s, y - s, x + s, y + s * .85], fill=BROWN)                                         # head
    d.polygon([(x - s * .85, y - s * .5), (x - s * .6, y + s * .6), (x - s * 1.3, y + s * .45)], fill=DARK)
    d.polygon([(x + s * .85, y - s * .5), (x + s * .6, y + s * .6), (x + s * 1.3, y + s * .45)], fill=DARK)
    d.ellipse([x - s * .45, y + s * .05, x + s * .45, y + s * .7], fill=CREAM)
    for dx in (-.38, .38):
        d.ellipse([x + dx * s - s * .14, y - s * .35, x + dx * s + s * .14, y - s * .05], fill=INK)
        d.ellipse([x + dx * s - s * .07, y - s * .3, x + dx * s, y - s * .22], fill="white")
    d.ellipse([x - s * .16, y + s * .12, x + s * .16, y + s * .34], fill=INK)
    d.ellipse([x - s * .12, y + s * .42, x + s * .12, y + s * .66], fill=PINK)
    for dx in (-.65, .65): d.ellipse([x + dx * s - s * .12, y + s * .15, x + dx * s + s * .12, y + s * .32], fill=(255, 140, 160, 150))
    d.polygon([(x - s * .35, y - s * .85), (x, y - s * 1.6), (x + s * .35, y - s * .85)], fill="#FF4D6D")
    d.ellipse([x - s * .1, y - s * 1.7, x + s * .1, y - s * 1.5], fill="#FFC233")

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im = grad(512, 512, "#9FDBFF", "#6FB8F2"); d = ImageDraw.Draw(im, "RGBA")
    d.rectangle([0, 400, 512, 512], fill="#F2C98F")
    puppy(d, 256, 250, 120)
    heart(d, 420, 120, 34, "#FF4D6D"); heart(d, 95, 150, 22, "#FF8FB1")
    im.convert("RGB").save(os.path.join(g, "icon-512.png"), optimize=True)
    im = grad(1024, 500, "#BDE6FF", "#7FC4F5"); d = ImageDraw.Draw(im, "RGBA")
    d.rectangle([0, 400, 1024, 500], fill="#F2C98F")
    puppy(d, 800, 205, 100)
    for (x, y, r, c) in ((620, 110, 26, "#FF4D6D"), (970, 90, 20, "#FF8FB1"), (650, 330, 16, "#FF8FB1")): heart(d, x, y, r, c)
    f1 = ImageFont.truetype(FONT, 74); f2 = ImageFont.truetype(FONT, 32)
    d.text((50, 110), "Happy Pet", font=f1, fill="white"); d.text((50, 195), "World", font=f1, fill="#FF5C8A")
    d.text((52, 310), "Feed, wash, play and cuddle!", font=f2, fill="#2B2140")
    im.convert("RGB").save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#4DA8F0", "#FF5C8A", "#2B2140", SHAPES, "Happy Pet World mark: a puppy in a party hat.",
          "Happy Pet World", "Care for your pet", ["Feed, wash, play."], ["Offline", "Kids"], window_bg="#4DA8F0")
    play_art()
    print("play art written")
