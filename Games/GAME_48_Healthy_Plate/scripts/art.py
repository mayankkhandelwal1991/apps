#!/usr/bin/env python3
"""Healthy Plate artwork: a plate in four food-group colours with broccoli, an apple, bread and an egg, a glass of milk (original)."""
import math, os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"
SHAPES = [("poly", [(50, 50), (50, 14), (86, 50)], "#66BB6A", "V"), ("poly", [(50, 50), (86, 50), (50, 86)], "#EF5350", "F"), ("poly", [(50, 50), (50, 86), (14, 50)], "#FFB74D", "G"), ("poly", [(50, 50), (14, 50), (50, 14)], "#8D6E63", "P")]
GROUPS = [((102, 187, 106), 180), ((239, 83, 80), 90), ((255, 183, 77), 45), ((141, 110, 99), 45)]

def E(d, cx, cy, rx, ry, **k): d.ellipse([cx - rx, cy - ry, cx + rx, cy + ry], **k)

def plate(d, cx, cy, r):
    E(d, cx, cy + r * .05, r, r, fill=(0, 0, 0, 40)); E(d, cx, cy, r, r, fill="white", outline=(207, 216, 220), width=max(3, int(r * .04)))
    ri = r * .82; a = -90
    d.pieslice([cx - ri, cy - ri, cx + ri, cy + ri], 0, 360, fill=(255, 255, 255))
    for col, sw in GROUPS:
        light = tuple(int(c + (255 - c) * .3) for c in col)
        d.pieslice([cx - ri, cy - ri, cx + ri, cy + ri], a % 360, a % 360 + sw, fill=light); a += sw
    a = -90
    for col, sw in GROUPS:
        t = math.radians(a); d.line([(cx, cy), (cx + math.cos(t) * ri, cy + math.sin(t) * ri)], fill="white", width=max(3, int(r * .03))); a += sw

def broccoli(d, x, y, s):
    d.rectangle([x - s * .15, y, x + s * .15, y + s * .6], fill=(139, 195, 74))
    for dx, dy, rr in ((-.35, -.05, .32), (.35, -.05, .32), (0, -.3, .36), (-.15, .1, .28), (.18, .1, .28)): E(d, x + dx * s, y + dy * s, rr * s, rr * s, fill=(46, 125, 50))
    for dx, dy in ((-.3, -.15), (.3, -.12), (0, -.42)): E(d, x + dx * s, y + dy * s, s * .08, s * .08, fill=(76, 175, 80))

def apple(d, x, y, s):
    E(d, x - s * .2, y, s * .42, s * .45, fill=(229, 57, 53)); E(d, x + s * .2, y, s * .42, s * .45, fill=(229, 57, 53))
    d.line([(x, y - s * .4), (x + s * .05, y - s * .65)], fill=(109, 76, 65), width=max(3, int(s * .08)))
    E(d, x + s * .22, y - s * .58, s * .18, s * .08, fill=(102, 187, 106)); E(d, x - s * .25, y - s * .15, s * .1, s * .14, fill=(239, 154, 154))

def bread(d, x, y, s):
    E(d, x - s * .25, y - s * .25, s * .3, s * .28, fill=(215, 155, 80)); E(d, x + s * .25, y - s * .25, s * .3, s * .28, fill=(215, 155, 80))
    d.rectangle([x - s * .5, y - s * .25, x + s * .5, y + s * .4], fill=(215, 155, 80))
    E(d, x - s * .18, y - s * .18, s * .22, s * .2, fill=(255, 224, 178)); E(d, x + s * .18, y - s * .18, s * .22, s * .2, fill=(255, 224, 178)); d.rectangle([x - s * .38, y - s * .18, x + s * .38, y + s * .3], fill=(255, 224, 178))

def egg(d, x, y, s):
    E(d, x, y, s * .5, s * .38, fill="white", outline=(230, 230, 230)); E(d, x + s * .05, y, s * .2, s * .2, fill=(255, 193, 7))

def milk(d, x, y, w, h):
    d.polygon([(x, y), (x + w, y), (x + w * .9, y + h), (x + w * .1, y + h)], fill=(227, 242, 253), outline=(144, 202, 249))
    d.polygon([(x + w * .04, y + h * .25), (x + w * .96, y + h * .25), (x + w * .9, y + h), (x + w * .1, y + h)], fill="white")

def bg(w, h):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=(255, int(248 - 24 * k), int(225 - 47 * k)))
    for x in range(0, w, 48): d.line([(x, 0), (x, h)], fill=(255, 236, 205), width=10)
    return im, d

def dish(d, cx, cy, r):
    plate(d, cx, cy, r)
    ri = r * .5
    broccoli(d, cx + ri * .85, cy + ri * .05, r * .42)
    apple(d, cx - ri * .75, cy + ri * .7, r * .34)
    bread(d, cx - ri * .95, cy - ri * .38, r * .26)
    egg(d, cx - ri * .35, cy - ri * 1.0, r * .34)

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im, d = bg(512, 512); dish(d, 236, 262, 150); milk(d, 360, 300, 56, 92)
    im.save(os.path.join(g, "icon-512.png"), optimize=True)
    im, d = bg(1024, 500); dish(d, 750, 250, 190); milk(d, 930, 300, 64, 110)
    f1 = ImageFont.truetype(FONT, 80); f2 = ImageFont.truetype(FONT, 32)
    d.text((40, 80), "Healthy", font=f1, fill=(85, 139, 47)); d.text((40, 170), "Plate", font=f1, fill=INK)
    d.text((44, 300), "Fill it with every", font=f2, fill=INK); d.text((44, 342), "food group!", font=f2, fill=INK)
    im.save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#558B2F", "#66BB6A", INK, SHAPES, "Healthy Plate mark: a square plate in four food-group colours.",
          "Healthy Plate", "Every food group on the plate", ["Every food group on the plate."], ["Offline", "Kids"], window_bg="#558B2F")
    play_art()
    print("play art written")
