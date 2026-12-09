#!/usr/bin/env python3
"""Human Body Lab artwork: a smiling child with a big X-ray lens showing ribs and a red heart (original)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"
SHAPES = [("poly", [(24, 44), (48, 44), (48, 68), (24, 68)], "#FF6B81", "H"), ("poly", [(54, 40), (80, 40), (80, 66), (54, 66)], "#7FD8FF", "X")]

def E(d, cx, cy, rx, ry, **k): d.ellipse([cx - rx, cy - ry, cx + rx, cy + ry], **k)

def bg(w, h):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=(int(127 - 85 * k), int(216 - 89 * k), int(255 - 59 * k)))
    for i in range(20, w, 48):
        for j in range(20, h, 48):
            k = j / (h - 1); c = (int(127 - 85 * k) + 22, int(216 - 89 * k) + 18, min(255, int(255 - 59 * k) + 10))
            d.line([(i - 6, j), (i + 6, j)], fill=c, width=3); d.line([(i, j - 6), (i, j + 6)], fill=c, width=3)
    return im, d

def kid(d, x, y, W, skin="#C68642", shirt="#3D8BFF"):
    """Body box top-left (x, y), width W, height 2W."""
    P = lambda a, b: (x + a * W, y + b * 2 * W)
    L = W * .12
    for a in (.39, .61): d.line([P(a, .58), P(a, .93)], fill=skin, width=int(L * 1.15))
    for a in (.37, .63): E(d, *P(a, .945), W * .1, W * .045, fill="#3B2A20")
    d.line([P(.27, .26), P(.13, .52)], fill=skin, width=int(L)); d.line([P(.73, .26), P(.87, .52)], fill=skin, width=int(L))
    E(d, *P(.12, .535), L * .75, L * .75, fill=skin); E(d, *P(.88, .535), L * .75, L * .75, fill=skin)
    d.rectangle([P(.27, .5), P(.73, .64)], fill="#2B3A8C")
    d.rounded_rectangle([P(.24, .215), P(.76, .55)], radius=int(W * .12), fill=shirt) if hasattr(d, "rounded_rectangle") else d.rectangle([P(.24, .215), P(.76, .55)], fill=shirt)
    d.rectangle([P(.44, .18), P(.56, .23)], fill=skin)
    cx, cy = P(.5, .105); E(d, cx, cy, W * .21, W * .21, fill=skin)
    d.pieslice([cx - W * .22, cy - W * .23, cx + W * .22, cy + W * .07], 180, 360, fill="#1E1A18")
    for s in (-1, 1): E(d, cx + s * W * .075, cy + W * .0, W * .025, W * .032, fill=INK); E(d, cx + s * W * .13, cy + W * .06, W * .035, W * .025, fill="#FF8A80")
    d.arc([cx - W * .07, cy + W * .02, cx + W * .07, cy + W * .12], 20, 160, fill=INK, width=max(2, int(W * .018)))

def xray_patch(im, x, y, W, cx, cy, R):
    """Draws the X-ray view of the chest inside a circle (cx, cy, R)."""
    lay = Image.new("RGB", im.size, (10, 35, 64)); d = ImageDraw.Draw(lay)
    P = lambda a, b: (x + a * W, y + b * 2 * W)
    ghost = (46, 110, 158)
    kid(d, x, y, W, skin=ghost, shirt=ghost)
    for k in range(10): d.rounded_rectangle([P(.475, .2 + k * .023), P(.525, .218 + k * .023)], radius=3, fill="#F3F6FA") if hasattr(d, "rounded_rectangle") else d.rectangle([P(.475, .2 + k * .023), P(.525, .218 + k * .023)], fill="#F3F6FA")
    E(d, *P(.38, .315), W * .1, W * .13, fill=(255, 122, 138)); E(d, *P(.64, .305), W * .09, W * .1, fill=(255, 122, 138))
    for k in range(5):
        yy = .26 + k * .028; wd = .38 - k * .02
        d.arc([P(.5 - wd / 2, yy), P(.5 + wd / 2, yy + .05)], 200, 340, fill=(243, 246, 250), width=int(W * .022))
    hx, hy = P(.53, .345); s = W * .075
    d.polygon([(hx, hy + s * .9), (hx - s * 1.1, hy - s * .1), (hx, hy - s * .3), (hx + s * 1.1, hy - s * .1)], fill="#E53950")
    E(d, hx - s * .5, hy - s * .35, s * .55, s * .5, fill="#E53950"); E(d, hx + s * .5, hy - s * .35, s * .55, s * .5, fill="#E53950")
    mask = Image.new("L", im.size, 0); E(ImageDraw.Draw(mask), cx, cy, R, R, fill=255)
    im.paste(lay, (0, 0), mask)
    d = ImageDraw.Draw(im)
    E(d, cx, cy, R, R, outline="#37474F", width=int(R * .12))
    E(d, cx - R * .1, cy - R * .1, R * .78, R * .78, outline=(255, 255, 255), width=max(2, int(R * .03)))
    d.line([(cx + R * .75, cy + R * .75), (cx + R * 1.55, cy + R * 1.55)], fill="#37474F", width=int(R * .22))
    d.line([(cx + R * .95, cy + R * .95), (cx + R * 1.55, cy + R * 1.55)], fill="#FF8A3D", width=int(R * .17))

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im, d = bg(512, 512); W = 270; x, y = 121, 80
    kid(d, x, y, W); xray_patch(im, x, y, W, x + W * .5, y + W * 2 * .34, 112)
    im.save(os.path.join(g, "icon-512.png"), optimize=True)
    im, d = bg(1024, 500); W = 225; x, y = 680, 20
    kid(d, x, y, W); xray_patch(im, x, y, W, x + W * .5, y + W * 2 * .36, 92)
    f1 = ImageFont.truetype(FONT, 76); f2 = ImageFont.truetype(FONT, 30)
    d = ImageDraw.Draw(im)
    d.text((44, 90), "Human Body", font=f1, fill="white"); d.text((44, 180), "Lab", font=f1, fill=INK)
    d.text((46, 290), "X-ray and find what's inside!", font=f2, fill="white")
    im.save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#1F6FB5", "#FF6B81", INK, SHAPES, "Human Body Lab mark: a heart and an X-ray square.",
          "Human Body Lab", "X-ray and find what's inside", ["X-ray and find what's inside."], ["Offline", "Kids"], window_bg="#1F6FB5")
    play_art()
    print("play art written")
