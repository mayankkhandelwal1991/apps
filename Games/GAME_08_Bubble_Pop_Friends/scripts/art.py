#!/usr/bin/env python3
"""Bubble Pop Friends artwork: glossy bubbles, a chick friend inside one, Ribbit the frog launcher (original)."""
import os, sys, random
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
COLS = ["#FF4D6D", "#3D8BFF", "#FFC233", "#2ECC71", "#A259FF"]
SHAPES = [
    ("circle", 40, 42, 13, "#FF4D6D", "A"), ("circle", 68, 42, 13, "#3D8BFF", "A"), ("circle", 54, 66, 16, "#FFC233", "A"),
    ("circle", 54, 68, 8, "#FFE45C", "B"), ("circle", 51, 66, 1.6, "#2B2140", None), ("circle", 57, 66, 1.6, "#2B2140", None),
    ("poly", [(52, 70), (56, 70), (54, 73)], "#FF8A00", None),
    ("circle", 36, 38, 3, "#FFFFFF", None), ("circle", 64, 38, 3, "#FFFFFF", None), ("circle", 48, 60, 3.5, "#FFFFFF", None),
]

def grad(w, h, top, bottom):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    t, b = [int(top[i:i + 2], 16) for i in (1, 3, 5)], [int(bottom[i:i + 2], 16) for i in (1, 3, 5)]
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=tuple(int(t[c] + (b[c] - t[c]) * k) for c in range(3)))
    return im

def bubble(d, x, y, r, col, friend=False):
    d.ellipse([x - r, y - r, x + r, y + r], fill=col)
    d.ellipse([x - r * .86, y - r * .86, x + r * .86, y + r * .86], outline=(255, 255, 255, 90), width=max(2, int(r * .06)))
    if friend: chick(d, x, y + r * .08, r * .62)
    d.ellipse([x - r * .62, y - r * .66, x - r * .2, y - r * .34], fill=(255, 255, 255, 190))

def chick(d, x, y, r):
    d.ellipse([x - r, y - r, x + r, y + r], fill="#FFE45C")
    for dx in (-.35, .35): d.ellipse([x + dx * r - r * .12, y - r * .25, x + dx * r + r * .12, y], fill="#2B2140")
    d.polygon([(x - r * .18, y + r * .1), (x + r * .18, y + r * .1), (x, y + r * .38)], fill="#FF8A00")
    d.polygon([(x - r * .1, y - r * .95), (x, y - r * 1.3), (x + r * .12, y - r * .92)], fill="#FFE45C")

def frog(d, x, y, s):
    d.ellipse([x - s, y - s * .75, x + s, y + s * .75], fill="#4CD964")
    for dx in (-.5, .5):
        d.ellipse([x + dx * s - s * .32, y - s * 1.05, x + dx * s + s * .32, y - s * .42], fill="#4CD964")
        d.ellipse([x + dx * s - s * .22, y - s * .95, x + dx * s + s * .22, y - s * .52], fill="white")
        d.ellipse([x + dx * s - s * .1, y - s * .82, x + dx * s + s * .1, y - s * .6], fill="#2B2140")
    d.arc([x - s * .5, y - s * .3, x + s * .5, y + s * .35], 20, 160, fill="#1E7A3A", width=max(3, int(s * .08)))
    for dx in (-.62, .62): d.ellipse([x + dx * s - s * .14, y - s * .02, x + dx * s + s * .14, y + s * .2], fill=(255, 140, 160, 140))

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im = grad(512, 512, "#7FD8FF", "#3A7BFF"); d = ImageDraw.Draw(im, "RGBA")
    k = 0
    for row in range(3):
        for col in range(4 - row % 2):
            x = 86 + col * 112 + (row % 2) * 56; y = 92 + row * 97
            bubble(d, x, y, 54, COLS[(k * 3 + row) % 5], friend=(row == 1 and col == 1)); k += 1
    frog(d, 256, 430, 82)
    im.convert("RGB").save(os.path.join(g, "icon-512.png"), optimize=True)
    im = grad(1024, 500, "#8FE0FF", "#3A7BFF"); d = ImageDraw.Draw(im, "RGBA")
    rnd = random.Random(5)
    for _ in range(18):
        x, y, r = rnd.randint(560, 1024), rnd.randint(0, 500), rnd.randint(6, 26)
        d.ellipse([x - r, y - r, x + r, y + r], outline=(255, 255, 255, 120), width=3)
    k = 0
    for row in range(3):
        for col in range(5 - row % 2):
            x = 600 + col * 84 + (row % 2) * 42; y = 70 + row * 73
            bubble(d, x, y, 40, COLS[(k * 2 + row) % 5], friend=(k in (3, 7))); k += 1
    frog(d, 770, 410, 70)
    f1 = ImageFont.truetype(FONT, 74); f2 = ImageFont.truetype(FONT, 32)
    d.text((56, 120), "Bubble Pop", font=f1, fill="white"); d.text((56, 205), "Friends", font=f1, fill="#FFE45C")
    d.text((58, 320), "Aim, pop and free the chicks!", font=f2, fill="white")
    im.convert("RGB").save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#3A7BFF", "#FFC233", "#2B2140", SHAPES, "Bubble Pop Friends mark: three bubbles, a chick inside one.",
          "Bubble Pop Friends", "Pop the bubbles", ["Aim, pop, free friends."], ["Offline", "Kids"], window_bg="#3A7BFF")
    play_art()
    print("play art written")
