#!/usr/bin/env python3
"""Rocket Lander artwork: a little rocket with a face, flame on, above a landing pad and a waving alien (original)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"
SHAPES = [("poly", [(50, 16), (64, 40), (64, 70), (36, 70), (36, 40)], "#FFFFFF", "A"), ("poly", [(40, 74), (50, 92), (60, 74)], "#FF8A3D", "B")]

def E(d, cx, cy, rx, ry, fill, **k): d.ellipse([cx - rx, cy - ry, cx + rx, cy + ry], fill=fill, **k)

def scene(w, h, s, ox, oy):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=(int(18 + 89 * k), int(11 + 68 * k), int(58 + 142 * k)))
    for i in range(30): E(d, (i * 197) % w, (i * 113) % int(h * .7), 2 + i % 3, 2 + i % 3, "white")
    E(d, w - 70 * s, 70 * s, 45 * s, 45 * s, "#FF8FB1")
    d.rectangle([0, oy + 440 * s, w, h], fill="#B8B3D6"); d.rectangle([0, oy + 440 * s, w, oy + 446 * s], fill="#D5D1EC")
    px, top = ox + 256 * s, oy + 390 * s
    d.rectangle([px - 40 * s, top, px + 40 * s, oy + 440 * s], fill="#7A729E")
    d.rounded_rectangle([px - 110 * s, top - 6 * s, px + 110 * s, top + 22 * s], radius=int(8 * s), fill="#E6E2F5") if hasattr(d, "rounded_rectangle") else d.rectangle([px - 110 * s, top - 6 * s, px + 110 * s, top + 22 * s], fill="#E6E2F5")
    for k in range(4): d.rectangle([px - 110 * s + (k + .25) * 55 * s, top, px - 110 * s + (k + .75) * 55 * s, top + 14 * s], fill="#FFC233")
    # alien
    ax, ay = px + 80 * s, top - 40 * s
    d.line([(ax, ay), (ax - 10 * s, ay - 40 * s)], fill="#7ED957", width=int(5 * s)); E(d, ax - 10 * s, ay - 42 * s, 7 * s, 7 * s, "#7ED957")
    E(d, ax, ay, 28 * s, 28 * s, "#7ED957"); E(d, ax, ay - 4 * s, 11 * s, 11 * s, "white"); E(d, ax, ay - 4 * s, 5 * s, 5 * s, INK)
    d.line([(ax - 26 * s, ay), (ax - 50 * s, ay - 26 * s)], fill="#7ED957", width=int(8 * s))
    # rocket
    rx, ry, u = ox + 220 * s, oy + 200 * s, 120 * s
    d.polygon([(rx - .22 * u, ry + .45 * u), (rx, ry + 1.25 * u), (rx + .22 * u, ry + .45 * u)], fill="#FF8A3D")
    d.polygon([(rx - .12 * u, ry + .45 * u), (rx, ry + .95 * u), (rx + .12 * u, ry + .45 * u)], fill="#FFE07A")
    for sx in (-1, 1):
        d.line([(rx + sx * .25 * u, ry + .3 * u), (rx + sx * .45 * u, ry + .6 * u)], fill="#6B6580", width=int(.07 * u))
        d.polygon([(rx + sx * .28 * u, ry), (rx + sx * .55 * u, ry + .45 * u), (rx + sx * .28 * u, ry + .35 * u)], fill="#E8333F")
    d.rounded_rectangle([rx - .3 * u, ry - .45 * u, rx + .3 * u, ry + .5 * u], radius=int(.3 * u), fill="#F4F4F8") if hasattr(d, "rounded_rectangle") else E(d, rx, ry, .3 * u, .48 * u, "#F4F4F8")
    d.chord([rx - .3 * u, ry - .92 * u, rx + .3 * u, ry + .1 * u], 180, 360, fill="#E8333F")
    E(d, rx, ry - .05 * u, .17 * u, .17 * u, "#7FD6FF", outline="#3D8BFF", width=int(.05 * u))
    for sx in (-1, 1): E(d, rx + sx * .06 * u, ry - .08 * u, .03 * u, .03 * u, INK)
    d.arc([rx - .06 * u, ry - .06 * u, rx + .06 * u, ry + .02 * u], 20, 160, fill=INK, width=max(2, int(.025 * u)))
    return im, d

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im, d = scene(512, 512, 1.0, 20, 0); im.save(os.path.join(g, "icon-512.png"), optimize=True)
    im, d = scene(1024, 500, .98, 560, 0)
    f1 = ImageFont.truetype(FONT, 78); f2 = ImageFont.truetype(FONT, 30)
    d.text((44, 70), "Rocket", font=f1, fill="white"); d.text((44, 160), "Lander", font=f1, fill="#FFD54F")
    d.text((46, 280), "Hold to fly,", font=f2, fill="white"); d.text((46, 322), "land gently!", font=f2, fill="white")
    im.save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#5B3FD0", "#FF8A3D", INK, SHAPES, "Rocket Lander mark: a rocket and its flame.",
          "Rocket Lander", "Fly gently, land softly", ["Fly gently, land softly."], ["Offline", "Kids"], window_bg="#5B3FD0")
    play_art()
    print("play art written")
