#!/usr/bin/env python3
"""Recycle Hero artwork: a green wheelie bin with its lid open, a bottle flying in on an arc, recycling arrows (original)."""
import math, os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"
SHAPES = [("poly", [(24, 36), (76, 36), (70, 88), (30, 88)], "#43A047", "B"), ("poly", [(20, 26), (80, 26), (80, 34), (20, 34)], "#2E7D32", "L")]

def E(d, cx, cy, rx, ry, **k): d.ellipse([cx - rx, cy - ry, cx + rx, cy + ry], **k)

def arrows(d, cx, cy, r, w, col):
    for k in range(3):
        a0 = k * 120 + 10; d.arc([cx - r, cy - r, cx + r, cy + r], a0, a0 + 90, fill=col, width=w)
        a = math.radians(a0 + 90); x, y = cx + math.cos(a) * r, cy + math.sin(a) * r
        t = a + math.pi / 2; s = w * 1.3
        d.polygon([(x + math.cos(t) * s, y + math.sin(t) * s), (x + math.cos(a) * s, y + math.sin(a) * s), (x - math.cos(a) * s, y - math.sin(a) * s)], fill=col)

def binart(d, x, y, w, h, col, dark):
    d.polygon([(x + w * .1, y + h * .25), (x + w * .9, y + h * .25), (x + w * .82, y + h * .92), (x + w * .18, y + h * .92)], fill=col)
    for k in (1, 2, 3): d.line([(x + w * (.1 + .2 * k), y + h * .3), (x + w * (.12 + .19 * k), y + h * .86)], fill=dark, width=max(3, int(w * .03)))
    E(d, x + w * .25, y + h * .93, w * .08, w * .08, fill=(38, 50, 56)); E(d, x + w * .75, y + h * .93, w * .08, w * .08, fill=(38, 50, 56))
    arrows(d, x + w * .5, y + h * .58, w * .17, max(4, int(w * .05)), "white")
    # open lid tilted back
    d.polygon([(x + w * .04, y + h * .22), (x + w * .96, y + h * .22), (x + w * .9, y + h * .02), (x + w * .1, y - h * .02)], fill=dark)

def bottle(d, x, y, s, ang):
    pts = [(-.25, -.5), (.25, -.5), (.25, .55), (-.25, .55)]
    ca, sa = math.cos(ang), math.sin(ang)
    R = lambda px, py: (x + (px * ca - py * sa) * s, y + (px * sa + py * ca) * s)
    d.polygon([R(*p) for p in pts], fill=(129, 212, 250))
    d.polygon([R(-.12, -.5), R(.12, -.5), R(.1, -.8), R(-.1, -.8)], fill=(129, 212, 250)); d.polygon([R(-.12, -.8), R(.12, -.8), R(.12, -.92), R(-.12, -.92)], fill=(30, 136, 229))
    d.polygon([R(-.25, -.1), R(.25, -.1), R(.25, .2), R(-.25, .2)], fill=(30, 136, 229))

def bg(w, h):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=(int(179 + 41 * k), int(229 + 8 * k), int(252 - 52 * k)))
    d.rectangle([0, int(h * .8), w, h], fill=(124, 179, 66))
    return im, d

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im, d = bg(512, 512)
    binart(d, 160, 200, 230, 250, (67, 160, 71), (46, 125, 50))
    for k in range(0, 10, 2):
        t1, t2 = k / 12, (k + 1) / 12
        p = lambda t: (110 + 160 * t, 200 - 260 * t * (1 - t) * 1.6 + 40 * t)
        d.line([p(t1), p(t2)], fill="white", width=6)
    bottle(d, 285, 170, 75, .7)
    im.save(os.path.join(g, "icon-512.png"), optimize=True)
    im, d = bg(1024, 500)
    for i, (c, dk) in enumerate((((30, 136, 229), (21, 101, 192)), ((253, 216, 53), (249, 168, 37)), ((67, 160, 71), (46, 125, 50)))):
        binart(d, 560 + i * 150, 210, 130, 170, c, dk)
    bottle(d, 800, 120, 70, .8)
    f1 = ImageFont.truetype(FONT, 80); f2 = ImageFont.truetype(FONT, 32)
    d.text((40, 80), "Recycle", font=f1, fill=(46, 125, 50)); d.text((40, 170), "Hero", font=f1, fill=INK)
    d.text((44, 300), "Flick it in the", font=f2, fill=INK); d.text((44, 342), "right bin!", font=f2, fill=INK)
    im.save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#2E7D32", "#43A047", INK, SHAPES, "Recycle Hero mark: a green bin with a dark lid.",
          "Recycle Hero", "Flick it in the right bin", ["Flick it in the right bin."], ["Offline", "Kids"], window_bg="#2E7D32")
    play_art()
    print("play art written")
