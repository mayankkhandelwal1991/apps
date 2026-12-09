#!/usr/bin/env python3
"""Shape Builder artwork: a rocket built from coloured shapes, one triangle flying in (original)."""
import os, sys, math
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"
COL = {"SQUARE": "#3D8BFF", "TRI": "#FF8A3D", "RECT": "#2ECC71", "CIRCLE": "#FFC233", "SEMI": "#A259FF", "ROOF": "#FF4D6D"}
SHAPES = [("poly", [(30, 70), (50, 30), (70, 70)], "#FFFFFF", "A"), ("circle", 76, 40, 12, "#FFD54F", "B")]

def pts(kind, rot):
    if kind == "SQUARE": p = [(-1, -1), (1, -1), (1, 1), (-1, 1)]
    elif kind == "TRI": p = [(-1, -1), (-1, 1), (1, 1)]
    elif kind == "RECT": p = [(-2, -1), (2, -1), (2, 1), (-2, 1)]
    elif kind == "ROOF": p = [(-2, 1), (0, -1), (2, 1)]
    elif kind == "CIRCLE": p = [(math.cos(a * math.pi / 14), math.sin(a * math.pi / 14)) for a in range(28)]
    else: p = [(2 * math.cos(math.pi + a * math.pi / 20), 1 + 2 * math.sin(math.pi + a * math.pi / 20)) for a in range(21)]
    for _ in range(rot % 4): p = [(-y, x) for x, y in p]
    return p

def shape(d, kind, rot, cx, cy, u):
    xy = [(cx + x * u, cy + y * u) for x, y in pts(kind, rot)]
    d.polygon(xy, fill=COL[kind]); d.line(xy + [xy[0]], fill=INK, width=max(2, int(u * .1)), joint="curve")

ROCKET = [("ROOF", 6, 2, 0), ("RECT", 6, 5, 1), ("TRI", 4, 6, 3), ("TRI", 8, 6, 0), ("SEMI", 6, 8, 2)]

def scene(w, h, u, ox, oy, fly=True):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=(255, int(226 - 72 * k), int(154 - 64 * k)))
    for i, (k, x, y, r) in enumerate(ROCKET):
        if fly and i == 3: continue
        shape(d, k, r, ox + x * u, oy + y * u, u)
    shape(d, "CIRCLE", 0, ox + 6 * u, oy + 4.3 * u, u * .55)
    if fly:
        shape(d, "TRI", 0, ox + 9.6 * u, oy + 4.2 * u, u)
        for i in range(3): d.line([(ox + (10.9 + i * .1) * u, oy + (3.2 + i * .45) * u), (ox + (11.7 + i * .1) * u, oy + (2.6 + i * .45) * u)], fill="white", width=max(3, int(u * .15)))
        xy = [(ox + (8 + x) * u, oy + (6 + y) * u) for x, y in pts("TRI", 0)]; xy.append(xy[0])
        for (x1, y1), (x2, y2) in zip(xy, xy[1:]):
            n = 7
            for j in range(n):
                if j % 2 == 0: d.line([(x1 + (x2 - x1) * j / n, y1 + (y2 - y1) * j / n), (x1 + (x2 - x1) * (j + 1) / n, y1 + (y2 - y1) * (j + 1) / n)], fill=(140, 110, 90), width=max(3, int(u * .1)))
    return im, d

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im, d = scene(512, 512, 44, -40, 30); im.save(os.path.join(g, "icon-512.png"), optimize=True)
    im, d = scene(1024, 500, 40, 560, 30)
    for k, x, y in [("SQUARE", 50, 420), ("CIRCLE", 150, 425), ("SEMI", 260, 440), ("RECT", 400, 425)]: shape(d, k, 0, x, y, 26)
    f1 = ImageFont.truetype(FONT, 78); f2 = ImageFont.truetype(FONT, 30)
    d.text((44, 70), "Shape", font=f1, fill="white"); d.text((44, 160), "Builder", font=f1, fill=INK)
    d.text((46, 280), "Fit the shapes,", font=f2, fill=INK); d.text((46, 322), "build the picture!", font=f2, fill=INK)
    im.save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#F06A3A", "#3D8BFF", INK, SHAPES, "Shape Builder mark: a triangle and a circle.",
          "Shape Builder", "Build pictures with shapes", ["Build pictures with shapes."], ["Offline", "Kids"], window_bg="#F06A3A")
    play_art()
    print("play art written")
