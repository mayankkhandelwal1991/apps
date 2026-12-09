#!/usr/bin/env python3
"""Tower Stack artwork: a stack of smiling coloured blocks with a crane dropping one more (original)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"
COLS = ["#FF6B6B", "#FFC233", "#2ECC71", "#3D8BFF", "#A259FF", "#FF8A3D"]
SHAPES = [("poly", [(30, 80), (78, 80), (78, 64), (30, 64)], "#FFFFFF", "A"), ("poly", [(38, 60), (70, 60), (70, 44), (38, 44)], "#FFD54F", "B")]

def grad(w, h, top, bottom):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    t, b = [int(top[i:i + 2], 16) for i in (1, 3, 5)], [int(bottom[i:i + 2], 16) for i in (1, 3, 5)]
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=tuple(int(t[c] + (b[c] - t[c]) * k) for c in range(3)))
    return im

def E(d, cx, cy, rx, ry, fill): d.ellipse([cx - rx, cy - ry, cx + rx, cy + ry], fill=fill)

def RR(d, box, r, fill):
    if hasattr(d, "rounded_rectangle"): d.rounded_rectangle(box, radius=r, fill=fill)
    else: d.rectangle(box, fill=fill)

def block(d, cx, top, w, h, col):
    RR(d, [cx - w / 2 + 6, top + 8, cx + w / 2 + 6, top + h + 8], int(h * .2), "#00000033")
    RR(d, [cx - w / 2, top, cx + w / 2, top + h], int(h * .2), col)
    RR(d, [cx - w / 2 + h * .1, top + h * .1, cx + w / 2 - h * .1, top + h * .3], int(h * .1), "#FFFFFF55")
    r = h * .3; fy = top + h * .58
    for s in (-1, 1): E(d, cx + s * r * .7, fy - r * .25, r * .3, r * .3, "white"); E(d, cx + s * r * .72, fy - r * .22, r * .16, r * .16, INK)
    d.arc([cx - r * .4, fy - r * .1, cx + r * .4, fy + r * .45], 20, 160, fill=INK, width=max(2, int(r * .14)))

def tower(im, cx, ground, widths, h, swing=None):
    d = ImageDraw.Draw(im, "RGBA")
    for i, (dx, w) in enumerate(widths): block(d, cx + dx, ground - (i + 1) * h, w, h, COLS[i % 6])
    if swing:
        sx, sy, w, rail = swing
        d.line([(0, rail), (im.size[0], rail)], fill="#FFB300", width=12)
        RR(d, [sx - 26, rail - 16, sx + 26, rail + 16], 6, "#5B6B80")
        d.line([(sx, rail), (sx, sy)], fill="#5B6B80", width=4)
        block(d, sx, sy, w, h, COLS[len(widths) % 6])

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im = grad(512, 512, "#8FD8FF", "#E3F6FF"); d = ImageDraw.Draw(im); d.rectangle([0, 470, 512, 512], fill="#7ED36B")
    tower(im, 256, 470, [(0, 300), (10, 280), (-8, 260)], 82, swing=(300, 110, 250, 40))
    im.save(os.path.join(g, "icon-512.png"), optimize=True)
    im = grad(1024, 500, "#8FD8FF", "#E3F6FF"); d = ImageDraw.Draw(im); d.rectangle([0, 460, 1024, 500], fill="#7ED36B")
    tower(im, 760, 460, [(0, 260), (10, 240), (-8, 220), (6, 205), (0, 190)], 62, swing=(820, 70, 190, 30))
    d = ImageDraw.Draw(im); f1 = ImageFont.truetype(FONT, 84); f2 = ImageFont.truetype(FONT, 30)
    d.text((44, 90), "Tower", font=f1, fill="white"); d.text((44, 185), "Stack", font=f1, fill=INK)
    d.text((46, 300), "Build it up to the clouds!", font=f2, fill=INK)
    im.save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#5B6BEF", "#FFB300", INK, SHAPES, "Tower Stack mark: two stacked blocks.",
          "Tower Stack", "Build it tall", ["Build it tall."], ["Offline", "Kids"], window_bg="#5B6BEF")
    play_art()
    print("play art written")
