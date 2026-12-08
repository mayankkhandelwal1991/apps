#!/usr/bin/env python3
"""Dot to Dot Pictures artwork: numbered dots half joined into a fish, with a crayon line (original)."""
import os, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"
COLS = ["#FF4D6D", "#FF8A3D", "#FFC233", "#2ECC71", "#1EC8C8", "#3D8BFF", "#A259FF"]
FISH = [(.12, .5), (.32, .3), (.58, .3), (.74, .45), (.92, .28), (.92, .72), (.74, .55), (.58, .7), (.32, .7)]
SHAPES = [("circle", 30, 54, 10, "#FFFFFF", "A"), ("circle", 54, 30, 10, "#FFFFFF", "A"), ("circle", 78, 54, 10, "#FFFFFF", "A"), ("circle", 54, 78, 10, "#2ECC71", "B")]

def grad(w, h, top, bottom):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    t, b = [int(top[i:i + 2], 16) for i in (1, 3, 5)], [int(bottom[i:i + 2], 16) for i in (1, 3, 5)]
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=tuple(int(t[c] + (b[c] - t[c]) * k) for c in range(3)))
    return im

def picture(d, x0, y0, s, font_px):
    """A fish: coloured in, joined by rainbow lines, the last line (9 to 1) still to go."""
    pts = [(x0 + x * s, y0 + y * s) for x, y in FISH]
    d.polygon(pts, fill="#FFA24C")
    d.polygon([pts[3], pts[4], pts[5], pts[6]], fill="#FF8A3D")
    for k in range(3):
        cx = x0 + s * (.42 + k * .1); d.arc([cx - s * .05, y0 + s * .38, cx + s * .05, y0 + s * .62], -60, 60, fill="#FF7A2E", width=max(3, int(s * .015)))
    ex, ey = x0 + s * .26, y0 + s * .46
    d.ellipse([ex - s * .045, ey - s * .045, ex + s * .045, ey + s * .045], fill="white"); d.ellipse([ex - s * .02, ey - s * .02, ex + s * .03, ey + s * .03], fill=INK)
    d.arc([x0 + s * .14, y0 + s * .5, x0 + s * .26, y0 + s * .6], 20, 160, fill=INK, width=max(3, int(s * .012)))
    for k, (bx, by, br) in enumerate([(.06, .32, .03), (.1, .2, .04), (.04, .1, .025)]):
        d.ellipse([x0 + s * (bx - br), y0 + s * (by - br), x0 + s * (bx + br), y0 + s * (by + br)], outline="#5BB8F5", width=max(2, int(s * .01)))
    for i in range(1, len(pts)):
        d.line([pts[i - 1], pts[i]], fill=COLS[i % 7], width=int(s * .03))
    d.line([pts[-1], pts[0]], fill="#C9C3D8", width=int(s * .012))
    f = ImageFont.truetype(FONT, font_px); cx = sum(p[0] for p in pts) / len(pts); cy = sum(p[1] for p in pts) / len(pts)
    for i, (x, y) in enumerate(pts):
        nxt = i == 0
        r = s * (.045 if nxt else .032)
        d.ellipse([x - r, y - r, x + r, y + r], fill="#2ECC71" if nxt else COLS[i % 7], outline=INK, width=max(2, int(s * .008)))
        dx, dy = x - cx, y - cy; l = max(1, (dx * dx + dy * dy) ** .5)
        d.text((x + dx / l * s * .085, y + dy / l * s * .085), str(i + 1), font=f, fill=INK, anchor="mm")

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im = grad(512, 512, "#FFD0A8", "#F26B7A"); d = ImageDraw.Draw(im)
    d.ellipse([30, 30, 482, 482], fill="#FFFDF6")
    picture(d, 52, 52, 410, 36)
    im.save(os.path.join(g, "icon-512.png"), optimize=True)
    im = grad(1024, 500, "#FFD9B8", "#FF7A85"); d = ImageDraw.Draw(im)
    d.ellipse([580, 30, 1000, 470], fill="#FFFDF6"); picture(d, 600, 60, 380, 30)
    f1 = ImageFont.truetype(FONT, 76); f2 = ImageFont.truetype(FONT, 30)
    d.text((44, 80), "Dot to Dot", font=f1, fill="white"); d.text((44, 170), "Pictures", font=f1, fill=INK)
    d.text((46, 290), "Join 1-2-3 and A-B-C", font=f2, fill=INK); d.text((46, 332), "30 pictures come alive!", font=f2, fill=INK)
    im.save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#FF6F61", "#2ECC71", INK, SHAPES, "Dot to Dot mark: four dots.",
          "Dot to Dot Pictures", "Join the dots", ["Count and draw."], ["Offline", "Kids"], window_bg="#FF6F61")
    play_art()
    print("play art written")
