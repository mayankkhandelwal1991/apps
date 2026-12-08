#!/usr/bin/env python3
"""ABC Tracing artwork: a big dotted letter A half-traced in rainbow by a crayon (original)."""
import math, os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#24304A"
RAINBOW = ["#FF4D6D", "#FF8A3D", "#FFC233", "#2ECC71", "#1EC8C8", "#3D8BFF", "#A259FF"]
SHAPES = [("poly", [(54, 14), (22, 94), (36, 94), (54, 46), (72, 94), (86, 94)], "#FFFFFF", "A"), ("circle", 54, 70, 6, "#FFC233", None)]

def grad(w, h, top, bottom):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    t, b = [int(top[i:i + 2], 16) for i in (1, 3, 5)], [int(bottom[i:i + 2], 16) for i in (1, 3, 5)]
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=tuple(int(t[c] + (b[c] - t[c]) * k) for c in range(3)))
    return im

def seg(a, b, n):
    return [(a[0] + (b[0] - a[0]) * i / n, a[1] + (b[1] - a[1]) * i / n) for i in range(n + 1)]

def letter_a(d, x, y, s, traced):
    """A at (x, y) size s; [traced] 0..1 of the left leg + part of the right leg in rainbow."""
    top, bl, br = (x, y), (x - s * .38, y + s), (x + s * .38, y + s)
    w = int(s * .17)
    for a, b in ((top, bl), (top, br), ((x - s * .22, y + s * .6), (x + s * .22, y + s * .6))):
        d.line([a, b], fill=(255, 255, 255, 235), width=w); d.ellipse([a[0] - w / 2, a[1] - w / 2, a[0] + w / 2, a[1] + w / 2], fill=(255, 255, 255, 235)); d.ellipse([b[0] - w / 2, b[1] - w / 2, b[0] + w / 2, b[1] + w / 2], fill=(255, 255, 255, 235))
        for px, py in seg(a, b, 9)[1:-1]: d.ellipse([px - s * .012, py - s * .012, px + s * .012, py + s * .012], fill="#C9CFE0")
    pts = seg(top, bl, 30)[: int(31 * traced)]
    for i, (px, py) in enumerate(pts):
        r = w * .42; d.ellipse([px - r, py - r, px + r, py + r], fill=RAINBOW[i * len(RAINBOW) // 31])
    d.ellipse([top[0] - w * .55, top[1] - w * .55, top[0] + w * .55, top[1] + w * .55], fill="#2ECC71")
    return pts[-1] if pts else top

def crayon(im, tip, s, col):
    """Crayon whose tip touches [tip], body going up and right."""
    n = int(s * 2); c = Image.new("RGBA", (n, n), (0, 0, 0, 0)); d = ImageDraw.Draw(c)
    x0, h = n / 2, s * .3; y0 = n / 2 - h / 2
    d.polygon([(x0, n / 2), (x0 + s * .22, y0 + h * .12), (x0 + s * .22, y0 + h * .88)], fill="#F4D7A8")
    d.polygon([(x0, n / 2), (x0 + s * .08, y0 + h * .36), (x0 + s * .08, y0 + h * .64)], fill=col)
    d.rectangle([x0 + s * .22, y0 + h * .12, x0 + s * .95, y0 + h * .88], fill=col)
    d.rectangle([x0 + s * .4, y0 + h * .12, x0 + s * .52, y0 + h * .88], fill="#FFFFFF")
    d.rectangle([x0 + s * .22, y0 + h * .12, x0 + s * .95, y0 + h * .32], fill=(255, 255, 255, 80))
    c = c.rotate(40, resample=Image.BICUBIC)
    im.paste(c, (int(tip[0] - n / 2), int(tip[1] - n / 2)), c)

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im = grad(512, 512, "#7FD6FF", "#2F7BEA").convert("RGBA"); d = ImageDraw.Draw(im, "RGBA")
    for i, (x, y, ch) in enumerate([(70, 70, "B"), (440, 95, "C"), (430, 430, "1")]):
        d.text((x - 28, y - 34), ch, font=ImageFont.truetype(FONT, 64), fill=(255, 255, 255, 110))
    tip = letter_a(d, 256, 95, 330, .78); crayon(im, tip, 190, "#FF4D6D")
    im.convert("RGB").save(os.path.join(g, "icon-512.png"), optimize=True)
    im = grad(1024, 500, "#9BE0FF", "#3D8BFF").convert("RGBA"); d = ImageDraw.Draw(im, "RGBA")
    tip = letter_a(d, 790, 70, 360, .65); crayon(im, tip, 180, "#FF8A3D")
    f1 = ImageFont.truetype(FONT, 80); f2 = ImageFont.truetype(FONT, 30)
    d.text((44, 80), "ABC", font=f1, fill="white"); d.text((44, 170), "Tracing", font=f1, fill=INK)
    d.text((46, 290), "Trace A-Z, a-z and 0-9", font=f2, fill=INK); d.text((46, 332), "with a magic crayon!", font=f2, fill=INK)
    im.convert("RGB").save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#3D8BFF", "#FFC233", INK, SHAPES, "ABC Tracing mark: a dotted letter A.",
          "ABC Tracing", "Letters for kids", ["Trace and learn."], ["Offline", "Kids"], window_bg="#3D8BFF")
    play_art()
    print("play art written")
