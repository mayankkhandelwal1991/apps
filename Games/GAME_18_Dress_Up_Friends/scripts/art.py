#!/usr/bin/env python3
"""Dress Up Friends artwork: a bunny in a party hat and dress beside a clothes rail (original)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"
SHAPES = [("circle", 54, 46, 20, "#FFFFFF", "A"), ("poly", [(34, 92), (74, 92), (64, 62), (44, 62)], "#FFD54F", "B")]

def grad(w, h, top, bottom):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    t, b = [int(top[i:i + 2], 16) for i in (1, 3, 5)], [int(bottom[i:i + 2], 16) for i in (1, 3, 5)]
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=tuple(int(t[c] + (b[c] - t[c]) * k) for c in range(3)))
    return im

def E(d, cx, cy, rx, ry, fill): d.ellipse([cx - rx, cy - ry, cx + rx, cy + ry], fill=fill)

def bunny(d, x, y, u):
    fur = "#F4F0F7"
    for s in (-1, 1):
        d.rounded_rectangle([x + s * .2 * u - .09 * u, y + .4 * u, x + s * .2 * u + .09 * u, y + .82 * u], radius=int(.08 * u), fill=fur) if hasattr(d, "rounded_rectangle") else d.rectangle([x + s * .2 * u - .09 * u, y + .4 * u, x + s * .2 * u + .09 * u, y + .82 * u], fill=fur)
        E(d, x + s * .2 * u, y + .82 * u, .15 * u, .08 * u, "#E8333F")
        E(d, x + s * .42 * u, y + .1 * u, .08 * u, .2 * u, fur)
    d.polygon([(x - .25 * u, y - .2 * u), (x + .25 * u, y - .2 * u), (x + .5 * u, y + .5 * u), (x - .5 * u, y + .5 * u)], fill="#FF6FB5")
    for k in range(6): E(d, x - .35 * u + k * .14 * u, y + .38 * u, .025 * u, .025 * u, "white")
    for s in (-1, 1):
        E(d, x + s * .12 * u, y - .9 * u, .08 * u, .24 * u, fur); E(d, x + s * .12 * u, y - .88 * u, .04 * u, .17 * u, "#FFB3C7")
    E(d, x, y - .55 * u, .34 * u, .34 * u, fur)
    for s in (-1, 1): E(d, x + s * .13 * u, y - .6 * u, .04 * u, .05 * u, INK); E(d, x + s * .22 * u, y - .48 * u, .06 * u, .06 * u, "#FFC2D1")
    E(d, x, y - .5 * u, .05 * u, .035 * u, INK)
    d.arc([x - .1 * u, y - .55 * u, x + .1 * u, y - .4 * u], 15, 165, fill=INK, width=max(2, int(.025 * u)))
    d.polygon([(x - .22 * u, y - .8 * u), (x, y - 1.3 * u), (x + .22 * u, y - .8 * u)], fill="#A259FF"); E(d, x, y - 1.3 * u, .06 * u, .06 * u, "#FF4D6D")
    for k in range(3): E(d, x - .08 * u + k * .08 * u, y - .92 * u - k * .1 * u, .03 * u, .03 * u, "#FFC233")

def rail(d, x0, x1, y, h):
    d.line([(x0, y), (x1, y)], fill="#8A6D4F", width=8); d.line([(x0, y), (x0, y + h)], fill="#8A6D4F", width=8); d.line([(x1, y), (x1, y + h)], fill="#8A6D4F", width=8)
    cols = ["#3D8BFF", "#FFC233", "#2ECC71", "#FF4D6D", "#1EC8C8"]
    step = (x1 - x0) / (len(cols) + 1)
    for k, c in enumerate(cols):
        cx = x0 + step * (k + 1); d.arc([cx - 12, y - 14, cx + 12, y + 10], 180, 360, fill=INK, width=3)
        d.polygon([(cx - 30, y + 8), (cx + 30, y + 8), (cx + 38, y + 100), (cx - 38, y + 100)], fill=c)

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im = grad(512, 512, "#FFC6E3", "#B06AE0"); d = ImageDraw.Draw(im)
    for k in range(12): E(d, 40 + (k * 97) % 440, 40 + (k * 61) % 200, 6, 6, "#FFFFFF")
    bunny(d, 256, 300, 200); im.save(os.path.join(g, "icon-512.png"), optimize=True)
    im = grad(1024, 500, "#FFC6E3", "#B06AE0"); d = ImageDraw.Draw(im)
    rail(d, 640, 1000, 120, 330); bunny(d, 530, 310, 150)
    f1 = ImageFont.truetype(FONT, 72); f2 = ImageFont.truetype(FONT, 28)
    d.text((40, 60), "Dress Up", font=f1, fill="white"); d.text((40, 140), "Friends", font=f1, fill=INK)
    d.text((42, 250), "Snow, rain, beach,", font=f2, fill=INK); d.text((42, 290), "party and bedtime!", font=f2, fill=INK)
    im.save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#B04FD9", "#FF7A59", INK, SHAPES, "Dress Up Friends mark: a face and a dress.",
          "Dress Up Friends", "Dress for the day", ["Dress for the day."], ["Offline", "Kids"], window_bg="#B04FD9")
    play_art()
    print("play art written")
