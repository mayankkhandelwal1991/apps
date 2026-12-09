#!/usr/bin/env python3
"""GK Quiz Adventure artwork: a board-game path of coloured squares, a big tumbling die and a question mark bubble (original)."""
import math, os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"
SHAPES = [("poly", [(22, 22), (78, 22), (78, 78), (22, 78)], "#FFFFFF", "D"), ("poly", [(44, 44), (56, 44), (56, 56), (44, 56)], "#2B2140", "P")]
COLS = [(38, 166, 154), (102, 187, 106), (92, 107, 192), (41, 182, 246), (255, 167, 38)]

def E(d, cx, cy, rx, ry, **k): d.ellipse([cx - rx, cy - ry, cx + rx, cy + ry], **k)

def rot(cx, cy, pts, a):
    c, s = math.cos(a), math.sin(a); return [(cx + x * c - y * s, cy + x * s + y * c) for x, y in pts]

def die(d, cx, cy, s, a, n=5):
    h = s / 2
    d.polygon(rot(cx + s * .06, cy + s * .08, [(-h, -h), (h, -h), (h, h), (-h, h)], a), fill=(126, 87, 154))
    d.polygon(rot(cx, cy, [(-h, -h), (h, -h), (h, h), (-h, h)], a), fill="white", outline=(176, 190, 197))
    q = s * .25; pips = {5: [(-q, -q), (q, -q), (0, 0), (-q, q), (q, q)], 3: [(-q, -q), (0, 0), (q, q)]}[n]
    for (x, y) in rot(cx, cy, pips, a): E(d, x, y, s * .09, s * .09, fill=INK)

def path(d, pts, s):
    for (x1, y1), (x2, y2) in zip(pts, pts[1:]): d.line([(x1, y1), (x2, y2)], fill=(141, 110, 99), width=int(s * .25))
    for i, (x, y) in enumerate(pts):
        col = COLS[i % 5]
        d.rectangle([x - s / 2 + 3, y - s / 2 + 6, x + s / 2 + 3, y + s / 2 + 6], fill=(126, 87, 154))
        d.rectangle([x - s / 2, y - s / 2, x + s / 2, y + s / 2], fill=col, outline="white", width=3)

def bg(w, h):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=(int(255 - 30 * k), int(243 - 53 * k), int(224 + 7 * k)))
    return im, d

def bubble(d, x, y, r, f):
    E(d, x, y, r, r, fill=(255, 193, 7), outline="white", width=4)
    d.polygon([(x - r * .3, y + r * .8), (x - r * .7, y + r * 1.3), (x + r * .1, y + r * .9)], fill=(255, 193, 7))
    w, h = d.textsize("?", font=f); d.text((x - w / 2, y - h / 2 - r * .08), "?", font=f, fill=INK)

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im, d = bg(512, 512)
    path(d, [(150, 365), (222, 365), (294, 365), (366, 365), (366, 293)], 58)
    die(d, 215, 225, 130, .3)
    bubble(d, 350, 165, 55, ImageFont.truetype(FONT, 80))
    im.save(os.path.join(g, "icon-512.png"), optimize=True)
    im, d = bg(1024, 500)
    path(d, [(560, 420), (640, 420), (720, 420), (800, 420), (880, 420), (940, 350), (900, 280)], 62)
    die(d, 690, 230, 150, -.25); bubble(d, 880, 120, 60, ImageFont.truetype(FONT, 76))
    f1 = ImageFont.truetype(FONT, 74); f2 = ImageFont.truetype(FONT, 32)
    d.text((40, 80), "GK Quiz", font=f1, fill=(106, 27, 154)); d.text((40, 170), "Adventure", font=f1, fill=INK)
    d.text((44, 300), "Roll, hop and", font=f2, fill=INK); d.text((44, 342), "answer!", font=f2, fill=INK)
    im.save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#6A1B9A", "#FFFFFF", INK, SHAPES, "GK Quiz Adventure mark: a white die with one pip.",
          "GK Quiz Adventure", "Roll, hop and answer", ["Roll, hop and answer."], ["Offline", "Kids"], window_bg="#6A1B9A")
    play_art()
    print("play art written")
