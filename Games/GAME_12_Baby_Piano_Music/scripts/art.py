#!/usr/bin/env python3
"""Baby Piano Music artwork: a singing cat over rainbow piano keys with floating notes (original)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"
COLS = ["#FF4D6D", "#FF8A3D", "#FFC233", "#2ECC71", "#1EC8C8", "#3D8BFF", "#A259FF", "#FF6FB5"]
SHAPES = [("poly", [(18, 56), (90, 56), (90, 90), (18, 90)], "#FFFFFF", "A"), ("circle", 54, 38, 16, "#FFA24C", "B"),
          ("poly", [(40, 30), (42, 14), (52, 24)], "#FFA24C", "B"), ("poly", [(68, 30), (66, 14), (56, 24)], "#FFA24C", "B"), ("circle", 54, 44, 4, "#B23A55", None)]

def grad(w, h, top, bottom):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    t, b = [int(top[i:i + 2], 16) for i in (1, 3, 5)], [int(bottom[i:i + 2], 16) for i in (1, 3, 5)]
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=tuple(int(t[c] + (b[c] - t[c]) * k) for c in range(3)))
    return im

def note(d, x, y, r, col):
    d.ellipse([x - r * .55, y + r * .2, x + r * .15, y + r * .7], fill=col); d.line([(x + r * .1, y + r * .45), (x + r * .1, y - r * .8)], fill=col, width=max(3, int(r * .15)))
    d.polygon([(x + r * .1, y - r * .8), (x + r * .6, y - r * .45), (x + r * .5, y - r * .1), (x + r * .1, y - r * .45)], fill=col)

def keys(d, x0, y0, w, h, n):
    kw = w / n
    for k in range(n):
        d.rectangle([x0 + k * kw + 3, y0, x0 + (k + 1) * kw - 3, y0 + h], fill="white")
        d.rectangle([x0 + k * kw + 3, y0, x0 + (k + 1) * kw - 3, y0 + h * .12], fill=COLS[k % 8])
        d.ellipse([x0 + k * kw + kw * .3, y0 + h * .72, x0 + k * kw + kw * .7, y0 + h * .72 + kw * .4], fill=COLS[k % 8])

def cat(d, x, y, r):
    for s in (-1, 1): d.polygon([(x + s * r * .9, y - r * .1), (x + s * r * .75, y - r * 1.1), (x + s * r * .2, y - r * .8)], fill="#FFA24C")
    for s in (-1, 1): d.polygon([(x + s * r * .75, y - r * .35), (x + s * r * .7, y - r * .9), (x + s * r * .35, y - r * .7)], fill="#FFB3C7")
    d.ellipse([x - r, y - r, x + r, y + r], fill="#FFA24C")
    for s in (-.35, .35):
        d.arc([x + s * r - r * .15, y - r * .3, x + s * r + r * .15, y - r * .05], 200, 340, fill=INK, width=max(3, int(r * .09)))
    d.ellipse([x - r * .18, y + r * .15, x + r * .18, y + r * .6], fill="#B23A55")
    for s in (-.62, .62): d.ellipse([x + s * r - r * .13, y + r * .05, x + s * r + r * .13, y + r * .25], fill="#FF8FB1")
    for s in (-1, 1):
        for dy in (0, .12): d.line([(x + s * r * .45, y + r * (.08 + dy)), (x + s * r * 1.0, y + r * (dy * 1.6))], fill=INK, width=2)

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im = grad(512, 512, "#C9B5FF", "#6B4BE0"); d = ImageDraw.Draw(im, "RGBA")
    keys(d, 40, 300, 432, 190, 6); cat(d, 256, 190, 105)
    note(d, 430, 110, 50, "#FFC233"); note(d, 85, 120, 38, "#FF6FB5"); note(d, 400, 250, 26, "#2ECC71")
    im.save(os.path.join(g, "icon-512.png"), optimize=True)
    im = grad(1024, 500, "#D6C7FF", "#7A5AF8"); d = ImageDraw.Draw(im, "RGBA")
    keys(d, 560, 300, 430, 170, 8); cat(d, 775, 185, 90)
    note(d, 960, 90, 40, "#FFC233"); note(d, 600, 110, 30, "#FF6FB5")
    f1 = ImageFont.truetype(FONT, 72); f2 = ImageFont.truetype(FONT, 30)
    d.text((44, 80), "Baby Piano", font=f1, fill="white"); d.text((44, 165), "Music", font=f1, fill=INK)
    d.text((46, 285), "Piano, xylophone, bells", font=f2, fill=INK); d.text((46, 327), "and 10 songs to play!", font=f2, fill=INK)
    im.save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#7A5AF8", "#FF6FB5", INK, SHAPES, "Baby Piano Music mark: a singing cat over piano keys.",
          "Baby Piano Music", "Music for kids", ["Play and sing."], ["Offline", "Kids"], window_bg="#7A5AF8")
    play_art()
    print("play art written")
