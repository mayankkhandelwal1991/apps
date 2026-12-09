#!/usr/bin/env python3
"""Mini Golf Kids artwork: a smiling golf ball rolling toward the hole and flag on a striped green (original)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"
SHAPES = [("circle", 40, 64, 14, "#FFFFFF", "A"), ("poly", [(62, 22), (62, 60), (66, 60), (66, 36), (84, 30)], "#FF4D6D", "B")]

def E(d, cx, cy, rx, ry, fill, **k): d.ellipse([cx - rx, cy - ry, cx + rx, cy + ry], fill=fill, **k)

def scene(w, h, s, ox, oy):
    im = Image.new("RGB", (w, h), "#55C46A"); d = ImageDraw.Draw(im)
    for k in range(0, h, int(60 * s)):
        if (k // int(60 * s)) % 2 == 0: d.rectangle([0, k, w, k + int(60 * s)], fill="#4DB862")
    hx, hy = ox + 330 * s, oy + 330 * s
    E(d, hx, hy, 70 * s, 40 * s, "#3B8C4A"); E(d, hx, hy, 52 * s, 28 * s, INK)
    d.line([(hx, hy), (hx, hy - 250 * s)], fill="white", width=int(12 * s))
    d.polygon([(hx, hy - 250 * s), (hx + 130 * s, hy - 205 * s), (hx, hy - 160 * s)], fill="#FF4D6D")
    # motion dashes then the ball
    bx, by, r = ox + 160 * s, oy + 360 * s, 70 * s
    for i in range(3): d.line([(bx - r - (40 + i * 30) * s, by - (20 - i * 20) * s), (bx - r - (10 + i * 30) * s, by - (20 - i * 20) * s)], fill="white", width=int(10 * s))
    E(d, bx + 12 * s, by + 18 * s, r, r * .9, (40, 120, 60)); E(d, bx, by, r, r, "white"); d.ellipse([bx - r, by - r, bx + r, by + r], outline="#DDDDE8", width=int(8 * s))
    for (dx, dy) in [(-30, -40), (25, -45), (40, 20), (-45, 25), (0, 45)]: E(d, bx + dx * s, by + dy * s, 6 * s, 6 * s, "#E4E4EE")
    for sx in (-1, 1): E(d, bx + sx * 22 * s + 14 * s, by - 10 * s, 9 * s, 9 * s, INK)
    d.arc([bx - 6 * s, by + 2 * s, bx + 34 * s, by + 32 * s], 20, 160, fill=INK, width=int(7 * s))
    return im, d

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im, d = scene(512, 512, .86, 50, 10); im.save(os.path.join(g, "icon-512.png"), optimize=True)
    im, d = scene(1024, 500, .95, 530, 30)
    f1 = ImageFont.truetype(FONT, 78); f2 = ImageFont.truetype(FONT, 30)
    d.text((44, 70), "Mini Golf", font=f1, fill="white"); d.text((44, 160), "Kids", font=f1, fill=INK)
    d.text((46, 280), "Pull back, let go,", font=f2, fill="white"); d.text((46, 322), "plop in the hole!", font=f2, fill="white")
    im.save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#2F8FD8", "#2ECC71", INK, SHAPES, "Mini Golf Kids mark: a ball and a flag.",
          "Mini Golf Kids", "Pull back, let go, plop", ["Pull back, let go, plop."], ["Offline", "Kids"], window_bg="#2F8FD8")
    play_art()
    print("play art written")
