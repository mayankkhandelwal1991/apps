#!/usr/bin/env python3
"""Little Car Racing artwork: a smiling red race car on a road (original)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"
SHAPES = [
    ("poly", [(24, 66), (32, 50), (76, 50), (86, 66), (86, 76), (24, 76)], "#FF4D4D", "A"),
    ("poly", [(38, 52), (70, 52), (76, 64), (34, 64)], "#BDE6FF", "B"),
    ("circle", 38, 78, 9, INK, None), ("circle", 72, 78, 9, INK, None),
    ("circle", 38, 78, 4, "#DDDDDD", None), ("circle", 72, 78, 4, "#DDDDDD", None),
]

def grad(w, h, top, bottom):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    t, b = [int(top[i:i + 2], 16) for i in (1, 3, 5)], [int(bottom[i:i + 2], 16) for i in (1, 3, 5)]
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=tuple(int(t[c] + (b[c] - t[c]) * k) for c in range(3)))
    return im

def car(d, x, y, s, body="#FF4D4D"):
    d.polygon([(x - s, y + s * .1), (x - s * .75, y - s * .45), (x + s * .55, y - s * .45), (x + s * 1.05, y + s * .1), (x + s * 1.05, y + s * .45), (x - s, y + s * .45)], fill=body)
    d.polygon([(x - s * .55, y - s * .4), (x + s * .45, y - s * .4), (x + s * .75, y + s * .05), (x - s * .7, y + s * .05)], fill="#BDE6FF")
    d.line([(x - s * .05, y - s * .4), (x - s * .05, y + s * .05)], fill=body, width=max(3, int(s * .08)))
    for dx in (-.55, .62):
        d.ellipse([x + dx * s - s * .32, y + s * .2, x + dx * s + s * .32, y + s * .84], fill=INK)
        d.ellipse([x + dx * s - s * .14, y + s * .38, x + dx * s + s * .14, y + s * .66], fill="#DDDDDD")
    # face on the windscreen
    for dx in (-.35, .2): d.ellipse([x + dx * s - s * .08, y - s * .25, x + dx * s + s * .08, y - s * .07], fill=INK)
    d.arc([x - s * .3, y - s * .2, x + s * .15, y + s * .02], 20, 160, fill=INK, width=max(2, int(s * .05)))
    d.ellipse([x + s * .9, y + s * .12, x + s * 1.05, y + s * .27], fill="#FFE45C")
    d.rectangle([x - s * 1.08, y - s * .05, x - s * .92, y + s * .2], fill="#FF8A80")

def road(d, w, h, y0):
    d.rectangle([0, y0, w, h], fill="#5B5F6B")
    for k in range(0, w, 90): d.rectangle([k, y0 + (h - y0) // 2 - 5, k + 50, y0 + (h - y0) // 2 + 5], fill="white")

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im = grad(512, 512, "#9FE3FF", "#CFF3FF"); d = ImageDraw.Draw(im, "RGBA")
    d.ellipse([-80, 260, 300, 470], fill="#6FCF6A"); d.ellipse([220, 280, 620, 480], fill="#5DBE58")
    road(d, 512, 512, 380); car(d, 250, 330, 150)
    for (x, y) in ((80, 110), (430, 80)): d.ellipse([x - 22, y - 22, x + 22, y + 22], fill="#FFC233"); d.ellipse([x - 12, y - 12, x + 12, y + 12], fill="#FFE07A")
    im.convert("RGB").save(os.path.join(g, "icon-512.png"), optimize=True)
    im = grad(1024, 500, "#A8E6FF", "#DDF6FF"); d = ImageDraw.Draw(im, "RGBA")
    d.ellipse([500, 220, 900, 440], fill="#6FCF6A"); d.ellipse([760, 240, 1180, 460], fill="#5DBE58")
    road(d, 1024, 500, 380); car(d, 770, 320, 120)
    for k in range(6): d.line([(560 - k * 25, 300 + k * 14), (610 - k * 25, 300 + k * 14)], fill=(255, 255, 255, 180), width=6)
    f1 = ImageFont.truetype(FONT, 72); f2 = ImageFont.truetype(FONT, 32)
    d.text((48, 70), "Little Car", font=f1, fill="#FF4D4D"); d.text((48, 155), "Racing", font=f1, fill="#2B2140")
    d.text((50, 270), "Zoom, dodge, collect!", font=f2, fill="#2B2140")
    im.convert("RGB").save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#3D8BFF", "#FF4D4D", INK, SHAPES, "Little Car Racing mark: a red race car.",
          "Little Car Racing", "Racing for kids", ["Zoom and collect."], ["Offline", "Kids"], window_bg="#3D8BFF")
    play_art()
    print("play art written")
