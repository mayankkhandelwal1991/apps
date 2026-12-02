#!/usr/bin/env python3
"""Render the 1024x500 Google Play feature graphic to play/graphics/feature-1024x500.png.
Original artwork: the PaisaTrack icon (scripts/make_icons.py) plus text on the brand colours."""
import os, sys
from PIL import Image, ImageDraw, ImageFont

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from make_icons import icon, INDIGO, CORAL, WHITE  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
W, H, SS = 1024, 500, 2
FONT_BOLD = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
FONT_REG = "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
DEEP = (28, 35, 102)
LAVENDER = (205, 210, 255)


def font(path, px):
    return ImageFont.truetype(path, px * SS)


def pill(d, box, fill):
    x0, y0, x1, y1 = box
    r = (y1 - y0) // 2
    d.rectangle([x0 + r, y0, x1 - r, y1], fill=fill)
    d.ellipse([x0, y0, x0 + 2 * r, y1], fill=fill)
    d.ellipse([x1 - 2 * r, y0, x1, y1], fill=fill)


def main():
    S = lambda v: int(v * SS)
    img = Image.new("RGB", (S(W), S(H)), INDIGO)
    d = ImageDraw.Draw(img)
    d.ellipse([S(620), S(-260), S(1260), S(380)], fill=DEEP)
    d.ellipse([S(-180), S(330), S(260), S(770)], fill=DEEP)
    d.rectangle([0, S(H - 14), S(W), S(H)], fill=CORAL)

    size = 250
    tile = icon(S(size)).convert("RGBA")
    r = int(tile.size[0] * 0.22)
    m = Image.new("L", tile.size, 0)
    md = ImageDraw.Draw(m)
    n = tile.size[0] - 1
    md.rectangle([r, 0, n - r, n], fill=255)
    md.rectangle([0, r, n, n - r], fill=255)
    for ex, ey in ((0, 0), (n - 2 * r, 0), (0, n - 2 * r), (n - 2 * r, n - 2 * r)):
        md.ellipse([ex, ey, ex + 2 * r, ey + 2 * r], fill=255)
    tile.putalpha(m)
    shadow = Image.new("RGBA", tile.size, (0, 0, 0, 0))
    shadow.paste((0, 0, 0, 80), (0, 0), tile.split()[3])
    x0, y0 = S(W - 80 - size), S((H - size) // 2 - 6)
    img.paste(shadow, (x0 + S(8), y0 + S(10)), shadow)
    img.paste(tile, (x0, y0), tile)

    x = S(72)
    d.text((x, S(92)), "PaisaTrack", font=font(FONT_BOLD, 76), fill=WHITE)
    d.text((x, S(196)), "Expense & family budget", font=font(FONT_BOLD, 34), fill=CORAL)
    d.text((x, S(250)), "Note every rupee in seconds.", font=font(FONT_REG, 27), fill=LAVENDER)
    d.text((x, S(286)), "See where your money goes.", font=font(FONT_REG, 27), fill=LAVENDER)

    cx, cy = x, S(356)
    f = font(FONT_BOLD, 17)
    for label in ("No sign-up", "Works offline", "English + Hindi"):
        tw = d.textsize(label, font=f)[0]
        pill(d, [cx, cy, cx + tw + S(28), cy + S(38)], WHITE)
        d.text((cx + S(14), cy + S(9)), label, font=f, fill=INDIGO)
        cx += tw + S(38)

    out = os.path.join(ROOT, "play/graphics/feature-1024x500.png")
    img.resize((W, H), Image.LANCZOS).save(out, optimize=True)
    print(os.path.relpath(out, ROOT))


if __name__ == "__main__":
    main()
