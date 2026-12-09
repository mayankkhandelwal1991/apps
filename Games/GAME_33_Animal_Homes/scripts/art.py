#!/usr/bin/env python3
"""Animal Homes artwork: a striped hot-air balloon carrying a penguin over ocean, desert and polar ice (original)."""
import math, os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"
SHAPES = [("poly", [(20, 52), (44, 52), (44, 76), (20, 76)], "#1E88E5", "O"), ("poly", [(54, 30), (80, 30), (80, 56), (54, 56)], "#FF6B81", "B")]

def E(d, cx, cy, rx, ry, **k): d.ellipse([cx - rx, cy - ry, cx + rx, cy + ry], **k)

def world(w, h):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=(int(143 + 80 * k), int(211 + 30 * k), 255))
    gy = int(h * .68); third = w / 3
    # ocean
    for y in range(gy, h):
        k = (y - gy) / (h - gy); d.line([(0, y), (third, y)], fill=(int(30 - 17 * k), int(136 - 65 * k), int(229 - 68 * k)))
    for i in range(3):
        yy = gy + 10 + i * 18
        d.line([(x, yy + 5 * math.sin(x / 18 + i)) for x in range(0, int(third), 4)], fill=(220, 240, 255), width=3)
    # desert
    for y in range(gy, h): d.line([(third, y), (2 * third, y)], fill=(246, 193, 119))
    d.pieslice([third - 20, gy - 30, 2 * third + 20, gy + 60], 180, 360, fill=(239, 175, 90))
    cx = third + third * .2; g = "#43A047"
    d.line([(cx, gy + 40), (cx, gy - 30)], fill=g, width=16); d.line([(cx, gy), (cx - 22, gy - 4)], fill=g, width=11); d.line([(cx - 22, gy - 4), (cx - 22, gy - 22)], fill=g, width=11)
    # ice
    for y in range(gy, h): d.line([(2 * third, y), (w, y)], fill=(225, 245, 254))
    d.polygon([(2 * third + 10, gy + 2), (2 * third + third * .4, gy - 70), (2 * third + third * .8, gy + 2)], fill=(187, 222, 251))
    d.polygon([(2 * third + third * .45, gy + 2), (2 * third + third * .7, gy - 40), (w + 10, gy + 2)], fill=(227, 242, 253))
    return im, d

def balloon(im, cx, top, s):
    """s = balloon width. A teardrop envelope with coloured gores, ropes, a basket and a penguin."""
    w, h = s, s * 1.3
    pts = []
    for i in range(0, 181):
        a = math.radians(i * 2)
        x = math.sin(a); y = -math.cos(a)
        r = 1 if y < 0 else 1 - .55 * y ** 1.6
        pts.append((cx + x * w * .5 * r, top + h * .36 + y * h * .36 * (1 if y < 0 else .85)))
    mask = Image.new("L", im.size, 0); ImageDraw.Draw(mask).polygon(pts, fill=255)
    gores = Image.new("RGB", im.size, (255, 107, 129)); g = ImageDraw.Draw(gores)
    cols = [(255, 107, 129), (255, 194, 51), (61, 139, 255), (255, 255, 255), (255, 107, 129), (255, 194, 51), (61, 139, 255)]
    for k in range(7):
        x0 = cx - w / 2 + k * w / 7
        g.rectangle([x0, top, x0 + w / 7 + 1, top + h], fill=cols[k])
    shade = Image.new("L", im.size, 0); sd = ImageDraw.Draw(shade)
    E(sd, cx + w * .32, top + h * .36, w * .3, h * .45, fill=70)
    from PIL import ImageFilter
    shade = shade.filter(ImageFilter.GaussianBlur(w * .08))
    gores.paste((40, 20, 60), (0, 0), shade)
    hi = Image.new("L", im.size, 0); E(ImageDraw.Draw(hi), cx - w * .22, top + h * .18, w * .08, h * .07, fill=140)
    gores.paste((255, 255, 255), (0, 0), hi.filter(ImageFilter.GaussianBlur(w * .03)))
    im.paste(gores, (0, 0), mask)
    d = ImageDraw.Draw(im)
    bt = top + h * .82; bw = w * .3
    for sx in (-1, 1): d.line([(cx + sx * w * .12, top + h * .69), (cx + sx * bw * .45, bt)], fill="#6D4C41", width=max(2, int(s * .014)))
    pc, py = cx, bt - w * .06
    E(d, pc, py, w * .1, w * .12, fill="#263238"); E(d, pc, py + w * .025, w * .065, w * .085, fill="white")
    for sx in (-1, 1): E(d, pc + sx * w * .035, py - w * .045, w * .018, w * .02, fill="white"); E(d, pc + sx * w * .035, py - w * .045, w * .009, w * .011, fill=INK)
    d.polygon([(pc - w * .025, py - w * .02), (pc + w * .025, py - w * .02), (pc, py + w * .015)], fill="#FF9800")
    d.rectangle([cx - bw / 2, bt, cx + bw / 2, bt + h * .12], fill="#8D6E63")
    for k in range(4): d.line([(cx - bw / 2 + bw * (k + .5) / 4, bt), (cx - bw / 2 + bw * (k + .5) / 4, bt + h * .12)], fill="#6D4C41", width=max(2, int(s * .012)))
    d.rectangle([cx - bw / 2 - 3, bt - 3, cx + bw / 2 + 3, bt + 4], fill="#5D4037")

def cloud(d, x, y, s):
    for dx, dy, r in ((0, 0, .5), (.45, -.15, .45), (.85, 0, .4), (.4, .12, .45)): E(d, x + dx * s, y + dy * s, r * s, r * s * .75, fill="white")

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im, d = world(512, 512); cloud(d, 50, 90, 70); cloud(d, 400, 200, 60); balloon(im, 256, 62, 232)
    im.save(os.path.join(g, "icon-512.png"), optimize=True)
    im, d = world(1024, 500); cloud(d, 560, 80, 60); cloud(d, 930, 300, 50); balloon(im, 800, 20, 230); d = ImageDraw.Draw(im)
    f1 = ImageFont.truetype(FONT, 80); f2 = ImageFont.truetype(FONT, 30)
    d.text((44, 70), "Animal", font=f1, fill="white"); d.text((44, 160), "Homes", font=f1, fill=INK)
    d.text((46, 268), "Fly every animal home!", font=f2, fill=INK)
    im.save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#2E8B57", "#FF6B81", INK, SHAPES, "Animal Homes mark: a sea square and a balloon square.",
          "Animal Homes", "Fly every animal home", ["Fly every animal home."], ["Offline", "Kids"], window_bg="#2E8B57")
    play_art()
    print("play art written")
