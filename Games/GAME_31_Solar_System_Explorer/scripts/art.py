#!/usr/bin/env python3
"""Solar System Explorer artwork: a smiling Sun, dashed orbits, a ringed planet, Earth and Mars on a starry sky (original)."""
import math, os, random, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont, ImageFilter

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"
SHAPES = [("poly", [(20, 40), (44, 40), (44, 64), (20, 64)], "#FFC233", "S"), ("poly", [(54, 50), (80, 50), (80, 74), (54, 74)], "#8FE3E8", "P")]

def E(d, cx, cy, rx, ry, **k): d.ellipse([cx - rx, cy - ry, cx + rx, cy + ry], **k)

def sky(w, h, seed=3):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=(int(11 + 31 * k), int(15 + 6 * k), int(46 + 34 * k)))
    glow = Image.new("RGB", (w, h), (0, 0, 0)); g = ImageDraw.Draw(glow)
    E(g, w * .85, h * .2, w * .35, h * .35, fill=(60, 40, 140)); E(g, w * .1, h * .85, w * .3, h * .3, fill=(110, 30, 110))
    im = Image.blend(im, Image.composite(glow, im, glow.convert("L").point(lambda v: 255 if v else 0)).filter(ImageFilter.GaussianBlur(w / 8)), .5)
    d = ImageDraw.Draw(im); r = random.Random(seed)
    for _ in range(int(w * h / 2500)):
        x, y, s = r.random() * w, r.random() * h, r.random() * 2.2 + .6
        E(d, x, y, s, s, fill=(255, 255, 255))
    return im, d

def sun(im, cx, cy, R):
    halo = Image.new("RGBA", im.size, (0, 0, 0, 0)); h = ImageDraw.Draw(halo)
    E(h, cx, cy, R * 2.1, R * 2.1, fill=(255, 194, 51, 110)); halo = halo.filter(ImageFilter.GaussianBlur(R * .5))
    im.paste(halo, (0, 0), halo); d = ImageDraw.Draw(im)
    for k in range(12):
        a = k * math.pi / 6; L = R * (1.5 if k % 2 == 0 else 1.32)
        d.line([(cx + math.cos(a) * R * .9, cy + math.sin(a) * R * .9), (cx + math.cos(a) * L, cy + math.sin(a) * L)], fill="#FFB300", width=int(R * .17))
    for i in range(20, 0, -1):
        k = i / 20; col = (255, int(143 + 100 * (1 - k)), int(0 + 157 * (1 - k) ** 2))
        E(d, cx - R * .25 * (1 - k), cy - R * .25 * (1 - k), R * k, R * k, fill=col)
    for sx in (-1, 1):
        E(d, cx + sx * R * .33, cy - R * .12, R * .11, R * .13, fill="#6D3B00")
        E(d, cx + sx * R * .55, cy + R * .17, R * .15, R * .1, fill="#FF8A65")
    d.arc([cx - R * .35, cy - R * .05, cx + R * .35, cy + R * .45], 20, 160, fill="#6D3B00", width=max(3, int(R * .08)))

def ball(im, cx, cy, r, base, dark, light=(-.6, -.6)):
    lay = Image.new("RGBA", im.size, (0, 0, 0, 0)); d = ImageDraw.Draw(lay)
    for i in range(24, 0, -1):
        k = i / 24
        c = tuple(int(dark[j] + (base[j] - dark[j]) * (1 - k) ** .7 + (255 - base[j]) * max(0, .5 - k) * .6) for j in range(3))
        E(d, cx + light[0] * r * (1 - k) * .6, cy + light[1] * r * (1 - k) * .6, r * k, r * k, fill=c + (255,))
    mask = Image.new("L", im.size, 0); E(ImageDraw.Draw(mask), cx, cy, r, r, fill=255)
    im.paste(lay, (0, 0), mask)
    return mask

def saturn(im, cx, cy, r):
    d = ImageDraw.Draw(im)
    d.arc([cx - r * 2.1, cy - r * .62, cx + r * 2.1, cy + r * .62], 180, 360, fill="#E9D3A0", width=int(r * .3))
    m = ball(im, cx, cy, r, (235, 203, 130), (150, 110, 50))
    bands = Image.new("RGBA", im.size, (0, 0, 0, 0)); b = ImageDraw.Draw(bands)
    for y, col in ((-.45, (216, 178, 106, 170)), (.05, (246, 226, 176, 170)), (.45, (216, 178, 106, 170))):
        b.rectangle([cx - r, cy + y * r, cx + r, cy + y * r + r * .22], fill=col)
    im.paste(bands, (0, 0), Image.composite(bands.split()[3], Image.new("L", im.size, 0), m))
    d = ImageDraw.Draw(im)
    d.arc([cx - r * 2.1, cy - r * .62, cx + r * 2.1, cy + r * .62], 0, 180, fill="#E9D3A0", width=int(r * .3))
    d.arc([cx - r * 1.8, cy - r * .5, cx + r * 1.8, cy + r * .5], 0, 180, fill="#B79A60", width=int(r * .09))

def earth(im, cx, cy, r):
    m = ball(im, cx, cy, r, (61, 139, 255), (20, 50, 130))
    land = Image.new("RGBA", im.size, (0, 0, 0, 0)); l = ImageDraw.Draw(land)
    E(l, cx - r * .3, cy - r * .1, r * .38, r * .45, fill=(76, 175, 80, 255)); E(l, cx + r * .45, cy + r * .35, r * .3, r * .22, fill=(76, 175, 80, 255))
    E(l, cx, cy - r * .92, r * .55, r * .2, fill=(255, 255, 255, 230))
    im.paste(land, (0, 0), Image.composite(land.split()[3], Image.new("L", im.size, 0), m))

def mars(im, cx, cy, r):
    m = ball(im, cx, cy, r, (224, 96, 58), (120, 40, 20))
    cap = Image.new("RGBA", im.size, (0, 0, 0, 0)); E(ImageDraw.Draw(cap), cx, cy - r * .95, r * .45, r * .2, fill=(255, 255, 255, 240))
    im.paste(cap, (0, 0), Image.composite(cap.split()[3], Image.new("L", im.size, 0), m))

def scene(w, h, sx, sy, R, sc):
    im, d = sky(w, h)
    for i, rr in enumerate((1.9, 2.75, 3.6, 4.5)):
        box = [sx - R * rr, sy - R * rr, sx + R * rr, sy + R * rr]
        for a in range(0, 360, 8): d.arc(box, a, a + 4, fill=(255, 255, 255), width=max(2, int(R * .03)))
    sun(im, sx, sy, R)
    return im

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    R = 70; sx, sy = 175, 330
    im = scene(512, 512, sx, sy, R, 1)
    mars(im, sx + R * 1.9 * math.cos(-1.1), sy + R * 1.9 * math.sin(-1.1), 22)
    earth(im, sx + R * 2.75 * math.cos(-.35), sy + R * 2.75 * math.sin(-.35), 30)
    saturn(im, sx + R * 3.5 * math.cos(-.88), sy + R * 3.5 * math.sin(-.88), 40)
    im.save(os.path.join(g, "icon-512.png"), optimize=True)
    R = 62; sx, sy = 760, 270
    im = scene(1024, 500, sx, sy, R, 1)
    mars(im, sx + R * 1.9 * math.cos(2.4), sy + R * 1.9 * math.sin(2.4), 18)
    earth(im, sx + R * 2.75 * math.cos(-2.6), sy + R * 2.75 * math.sin(-2.6), 26)
    saturn(im, sx + R * 3.3 * math.cos(-.95), sy + R * 3.3 * math.sin(-.95), 34)
    d = ImageDraw.Draw(im); f1 = ImageFont.truetype(FONT, 68); f2 = ImageFont.truetype(FONT, 30)
    d.text((44, 90), "Solar System", font=f1, fill="white"); d.text((44, 172), "Explorer", font=f1, fill="#FFC233")
    d.text((46, 284), "Put every planet in its place!", font=f2, fill="white")
    im.save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#1B1550", "#FFC233", INK, SHAPES, "Solar System Explorer mark: the Sun and a planet.",
          "Solar System Explorer", "Put every planet in its place", ["Put every planet in its place."], ["Offline", "Kids"], window_bg="#1B1550")
    play_art()
    print("play art written")
