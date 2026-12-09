#!/usr/bin/env python3
"""Slide Puzzle artwork: a lion picture cut into 3x3 tiles with one gap and one tile sliding (original)."""
import os, sys, math
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"
SHAPES = [("poly", [(22, 22), (52, 22), (52, 52), (22, 52)], "#FFFFFF", "A"), ("poly", [(58, 58), (88, 58), (88, 88), (58, 88)], "#FFD54F", "B")]

def E(d, cx, cy, rx, ry, fill): d.ellipse([cx - rx, cy - ry, cx + rx, cy + ry], fill=fill)

def lion(s):
    im = Image.new("RGB", (s, s), "#FFF1C9"); d = ImageDraw.Draw(im)
    for y in range(int(s * .6)):
        k = y / (s * .6); d.line([(0, y), (s, y)], fill=(255, int(210 + 31 * k), int(122 + 79 * k)))
    d.rectangle([0, s * .65, s, s], fill="#E0B055"); E(d, s * .82, s * .15, s * .1, s * .1, "#FF8A3D")
    cx, cy = s * .5, s * .55
    for k in range(16):
        a = k * math.pi / 8; E(d, cx + math.cos(a) * s * .22, cy + math.sin(a) * s * .22, s * .1, s * .1, "#B8642A")
    E(d, cx, cy, s * .24, s * .24, "#F2B630")
    for sx in (-1, 1): E(d, cx + sx * s * .18, cy - s * .18, s * .07, s * .07, "#F2B630"); E(d, cx + sx * s * .07, cy - s * .03, s * .025, s * .025, INK)
    E(d, cx, cy + s * .035, s * .04, s * .025, "#8A5530")
    d.arc([cx - s * .06, cy + s * .02, cx + s * .06, cy + s * .1], 20, 160, fill=INK, width=max(2, int(s * .012)))
    for sx in (-1, 1): E(d, cx + sx * s * .12, cy + s * .04, s * .025, s * .025, "#FFB3A0")
    return im

def tiles(size, gap_cell, slide=None, pad=0.0):
    pic = lion(size); out = Image.new("RGB", (size, size), "#2B2140"); n = 3; c = size // n; g = max(3, size // 80)
    for r in range(n):
        for col in range(n):
            idx = r * n + col
            if idx == gap_cell: continue
            piece = pic.crop((col * c, r * c, col * c + c, r * c + c)).crop((g, g, c - g, c - g))
            x, y = col * c + g, r * c + g
            if slide and idx == slide[0]: x += slide[1]
            out.paste(piece, (int(x), int(y)))
    return out

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    tiles(512, 8, slide=(7, 70)).save(os.path.join(g, "icon-512.png"), optimize=True)
    im = Image.new("RGB", (1024, 500), "#6B5BD6"); d = ImageDraw.Draw(im)
    for y in range(500):
        k = y / 499; d.line([(0, y), (1024, y)], fill=(int(201 - 94 * k), int(184 - 93 * k), int(255 - 41 * k)))
    im.paste(tiles(420, 5, slide=(4, 50)), (560, 40))
    f1 = ImageFont.truetype(FONT, 80); f2 = ImageFont.truetype(FONT, 30)
    d.text((44, 90), "Slide", font=f1, fill="white"); d.text((44, 180), "Puzzle", font=f1, fill=INK)
    d.text((46, 300), "Slide the pieces", font=f2, fill="white"); d.text((46, 342), "to fix the picture!", font=f2, fill="white")
    im.save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#6B5BD6", "#FF8A3D", INK, SHAPES, "Slide Puzzle mark: two tiles on a diagonal.",
          "Slide Puzzle", "Slide the picture back", ["Slide the picture back."], ["Offline", "Kids"], window_bg="#6B5BD6")
    play_art()
    print("play art written")
