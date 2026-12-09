#!/usr/bin/env python3
"""Time Machine artwork: a brass time capsule with a glass dome and a smiling pilot, in a rainbow time swirl (original)."""
import colorsys, math, os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"
SHAPES = [("poly", [(22, 22), (78, 22), (50, 50)], "#D4A537", "T"), ("poly", [(22, 78), (78, 78), (50, 50)], "#7E57C2", "B")]

def E(d, cx, cy, rx, ry, **k): d.ellipse([cx - rx, cy - ry, cx + rx, cy + ry], **k)

def bg(w, h):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=(int(49 + 77 * k), int(27 + 60 * k), int(146 + 48 * k)))
    for k in range(60): x = (k * 73 % 100) / 100 * w; y = (k * 37 % 100) / 100 * h; E(d, x, y, 1 + k % 3, 1 + k % 3, fill=(255, 255, 255))
    return im, d

def machine(d, cx, cy, s):
    for k in range(6):
        r = s * (1.25 - k * .15); hue = (k * .13) % 1; c = tuple(int(v * 255) for v in colorsys.hsv_to_rgb(hue, .55, 1))
        d.arc([cx - r, cy - r, cx + r, cy + r], k * 50, k * 50 + 250, fill=c, width=max(4, int(s * .06)))
    d.rounded_rectangle([cx - s * .7, cy - s * .15, cx + s * .7, cy + s * .5], radius=int(s * .3), fill=(230, 180, 60)) if hasattr(d, "rounded_rectangle") else d.rectangle([cx - s * .7, cy - s * .15, cx + s * .7, cy + s * .5], fill=(230, 180, 60))
    d.pieslice([cx - s * .5, cy - s * .65, cx + s * .5, cy + s * .35], 180, 360, fill=(179, 229, 252))
    E(d, cx, cy - s * .3, s * .2, s * .2, fill=(255, 204, 128))
    E(d, cx - s * .07, cy - s * .33, s * .03, s * .035, fill=INK); E(d, cx + s * .07, cy - s * .33, s * .03, s * .035, fill=INK)
    d.arc([cx - s * .08, cy - s * .32, cx + s * .08, cy - s * .2], 20, 160, fill=INK, width=max(2, int(s * .025)))
    d.arc([cx - s * .4, cy - s * .55, cx + s * .4, cy + s * .25], 200, 250, fill="white", width=max(3, int(s * .04)))
    for k in (-1, 0, 1):
        dx = cx + k * s * .4; dy = cy + s * .17
        E(d, dx, dy, s * .12, s * .12, fill="white", outline=(109, 76, 65), width=max(2, int(s * .025)))
        a = math.radians(k * 60 - 90); d.line([(dx, dy), (dx + math.cos(a) * s * .09, dy + math.sin(a) * s * .09)], fill=(229, 57, 53), width=max(2, int(s * .03)))
    for k in range(5):
        c = tuple(int(v * 255) for v in colorsys.hsv_to_rgb(k * .2, .8, 1)); E(d, cx - s * .5 + k * s * .25, cy + s * .4, s * .04, s * .04, fill=c)
    for o in (-1, 1): d.line([(cx + o * s * .5, cy + s * .5), (cx + o * s * .65, cy + s * .7)], fill=(109, 76, 65), width=max(4, int(s * .06)))

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im, d = bg(512, 512); machine(d, 256, 266, 158)
    im.save(os.path.join(g, "icon-512.png"), optimize=True)
    im, d = bg(1024, 500); machine(d, 780, 260, 170)
    f1 = ImageFont.truetype(FONT, 80); f2 = ImageFont.truetype(FONT, 30)
    d.text((40, 80), "Time", font=f1, fill=(212, 165, 55)); d.text((40, 170), "Machine", font=f1, fill="white")
    d.text((44, 300), "Put history in order!", font=f2, fill=(209, 196, 233))
    im.save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#311B92", "#D4A537", INK, SHAPES, "Time Machine mark: an hourglass of gold and violet triangles.",
          "Time Machine", "Put history in order", ["Put history in order."], ["Offline", "Kids"], window_bg="#311B92")
    play_art()
    print("play art written")
