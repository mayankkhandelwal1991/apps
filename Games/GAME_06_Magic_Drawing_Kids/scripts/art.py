#!/usr/bin/env python3
"""Magic Drawing Kids artwork: a crayon, a rainbow stroke and stars (original)."""
import os, sys, random, math
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
RAIN = ["#FF4D6D", "#FF8A3D", "#FFC233", "#2ECC71", "#3D8BFF", "#A259FF"]
SHAPES = [
    ("poly", [(30, 78), (64, 34), (74, 42), (40, 86)], "#FF4D6D", "A"),
    ("poly", [(64, 34), (72, 24), (82, 32), (74, 42)], "#FFC233", "B"),
    ("poly", [(30, 78), (40, 86), (26, 90)], "#F5E1C8", "B"),
    ("poly", [(24, 30), (27, 38), (35, 38), (29, 43), (31, 51), (24, 46), (17, 51), (19, 43), (13, 38), (21, 38)], "#FFC233", None),
]

def grad(w, h, top, bottom):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    t, b = [int(top[i:i + 2], 16) for i in (1, 3, 5)], [int(bottom[i:i + 2], 16) for i in (1, 3, 5)]
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=tuple(int(t[c] + (b[c] - t[c]) * k) for c in range(3)))
    return im

def star(d, x, y, r, col):
    pts = []
    for i in range(10):
        rr = r if i % 2 == 0 else r * .45; a = -math.pi / 2 + i * math.pi / 5
        pts.append((x + rr * math.cos(a), y + rr * math.sin(a)))
    d.polygon(pts, fill=col)

def rainbow(d, cx, cy, r, w):
    for k, c in enumerate(RAIN):
        rr = r - k * w; d.arc([cx - rr, cy - rr, cx + rr, cy + rr], 180, 360, fill=c, width=int(w))

def crayon(d, x, y, s, col, ang):
    ca, sa = math.cos(ang), math.sin(ang)
    def p(u, v): return (x + u * ca - v * sa, y + u * sa + v * ca)
    d.polygon([p(-s, -s * .18), p(s * .6, -s * .18), p(s * .6, s * .18), p(-s, s * .18)], fill=col)
    d.polygon([p(s * .6, -s * .18), p(s, 0), p(s * .6, s * .18)], fill="#F5E1C8")
    d.polygon([p(s * .85, -s * .05), p(s, 0), p(s * .85, s * .05)], fill=col)
    d.rectangle([0, 0, 0, 0])
    d.line([p(-s * .6, -s * .18), p(-s * .6, s * .18)], fill="white", width=max(2, int(s * .05)))

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im = grad(512, 512, "#FFE08A", "#FF8FB1"); d = ImageDraw.Draw(im, "RGBA")
    rainbow(d, 256, 330, 200, 22)
    crayon(d, 250, 300, 150, "#3D8BFF", -0.8)
    for (x, y, r) in ((110, 110, 34), (420, 140, 26), (400, 420, 22), (120, 420, 18)): star(d, x, y, r, "#FFFFFF")
    im.convert("RGB").save(os.path.join(g, "icon-512.png"), optimize=True)
    im = grad(1024, 500, "#FFE9A8", "#FF8FB1"); d = ImageDraw.Draw(im, "RGBA")
    rainbow(d, 790, 380, 210, 22)
    for k, (c, a) in enumerate((("#FF4D6D", -0.9), ("#2ECC71", -1.2), ("#3D8BFF", -0.6))): crayon(d, 700 + k * 90, 330 - k * 20, 110, c, a)
    rnd = random.Random(2)
    for _ in range(12): star(d, rnd.randint(640, 1000), rnd.randint(30, 200), rnd.randint(8, 20), "#FFFFFF")
    f1 = ImageFont.truetype(FONT, 64); f2 = ImageFont.truetype(FONT, 32)
    d.text((50, 120), "Magic Drawing", font=f1, fill="white"); d.text((50, 205), "Kids", font=f1, fill="#5E2CA5")
    d.text((52, 320), "Colour, doodle and sparkle!", font=f2, fill="white")
    im.convert("RGB").save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#A259FF", "#FFC233", "#2B2140", SHAPES, "Magic Drawing Kids mark: a crayon and a star.",
          "Magic Drawing Kids", "Colour and doodle", ["Colouring and magic brushes."], ["Offline", "Kids"], window_bg="#A259FF")
    play_art()
    print("play art written")
