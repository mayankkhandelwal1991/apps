#!/usr/bin/env python3
"""Sweet Candy Sort artwork: candies on a conveyor belt dropping into jars (original)."""
import os, sys, math
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#3B1F4A"
SHAPES = [
    ("circle", 54, 52, 18, "#FF5C8A", "A"),
    ("poly", [(36, 52), (24, 42), (24, 62)], "#FF8FB1", "A"), ("poly", [(72, 52), (84, 42), (84, 62)], "#FF8FB1", "A"),
    ("circle", 54, 52, 9, "#FFFFFF", "B"), ("circle", 54, 52, 4, "#FF5C8A", None),
    ("poly", [(22, 76), (86, 76), (86, 84), (22, 84)], "#7A5AF8", "B"),
]

def grad(w, h, top, bottom):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    t, b = [int(top[i:i + 2], 16) for i in (1, 3, 5)], [int(bottom[i:i + 2], 16) for i in (1, 3, 5)]
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=tuple(int(t[c] + (b[c] - t[c]) * k) for c in range(3)))
    return im

def swirl(d, x, y, r, col):
    d.ellipse([x - r, y - r, x + r, y + r], fill=col)
    for k in range(3): rr = r * (.75 - k * .22); d.arc([x - rr, y - rr, x + rr, y + rr], 30 + k * 60, 250 + k * 60, fill="white", width=max(2, int(r * .12)))

def wrap(d, x, y, r, col):
    d.polygon([(x - r * .8, y), (x - r * 1.6, y - r * .6), (x - r * 1.6, y + r * .6)], fill=col)
    d.polygon([(x + r * .8, y), (x + r * 1.6, y - r * .6), (x + r * 1.6, y + r * .6)], fill=col)
    d.ellipse([x - r, y - r * .75, x + r, y + r * .75], fill=col); d.ellipse([x - r * .6, y - r * .45, x - r * .1, y - r * .1], fill=(255, 255, 255, 120))

def star(d, x, y, r, col):
    pts = []
    for i in range(10):
        rr = r if i % 2 == 0 else r * .5; a = -math.pi / 2 + i * math.pi / 5
        pts.append((x + rr * math.cos(a), y + rr * math.sin(a)))
    d.polygon(pts, fill=col)

def jar(d, x, y, w, h, col):
    d.rectangle([x - w / 2, y - h, x + w / 2, y], fill=(255, 255, 255, 150))
    d.rectangle([x - w / 2 - 6, y - h - 18, x + w / 2 + 6, y - h], fill=col)
    for k in range(3): swirl(d, x - w * .22 + k * w * .22, y - h * .22, w * .13, col)

def belt(d, x0, x1, y):
    d.rectangle([x0, y, x1, y + 34], fill="#5B4A7A"); d.rectangle([x0, y, x1, y + 8], fill="#8F7FB8")
    for k in range(int(x0), int(x1), 60): d.ellipse([k + 10, y + 12, k + 30, y + 32], fill="#B9AEDB")

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im = grad(512, 512, "#FFD6E8", "#FFA3C8"); d = ImageDraw.Draw(im, "RGBA")
    belt(d, 0, 512, 250)
    swirl(d, 110, 205, 46, "#FF5C8A"); star(d, 256, 200, 56, "#FFC233"); wrap(d, 405, 205, 40, "#2ECC71")
    jar(d, 150, 480, 140, 160, "#FF5C8A"); jar(d, 362, 480, 140, 160, "#3D8BFF")
    im.convert("RGB").save(os.path.join(g, "icon-512.png"), optimize=True)
    im = grad(1024, 500, "#FFE1EE", "#FFB3D1"); d = ImageDraw.Draw(im, "RGBA")
    belt(d, 560, 1024, 210)
    swirl(d, 640, 170, 36, "#FF5C8A"); star(d, 760, 165, 42, "#FFC233"); wrap(d, 875, 170, 30, "#2ECC71"); swirl(d, 975, 170, 32, "#3D8BFF")
    for k, col in enumerate(("#FF5C8A", "#FFC233", "#2ECC71", "#3D8BFF")): jar(d, 570 + k * 130, 480, 100, 150, col)
    f1 = ImageFont.truetype(FONT, 62); f2 = ImageFont.truetype(FONT, 30)
    d.text((44, 80), "Sweet Candy", font=f1, fill="#E0447F"); d.text((44, 165), "Sort", font=f1, fill=INK)
    d.text((46, 280), "Catch candies,", font=f2, fill=INK); d.text((46, 322), "fill the jars!", font=f2, fill=INK)
    im.convert("RGB").save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#E0447F", "#7A5AF8", INK, SHAPES, "Sweet Candy Sort mark: a wrapped swirl candy on a belt.",
          "Sweet Candy Sort", "Candy factory", ["Catch and sort."], ["Offline", "Kids"], window_bg="#E0447F")
    play_art()
    print("play art written")
