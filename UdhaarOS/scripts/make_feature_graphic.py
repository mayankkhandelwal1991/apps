#!/usr/bin/env python3
"""Render the 1024x500 Google Play feature graphic to play/graphics/feature-1024x500.png.
Original artwork: the UdhaarOS mark (scripts/make_icons.py) plus text on the brand colours."""
import os, sys
from PIL import Image, ImageDraw, ImageFont

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from make_icons import mark, EMERALD, SAFFRON, WHITE  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
W, H, SS = 1024, 500, 2
FONT_BOLD = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
FONT_REG = "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
DEEP = (9, 64, 53)
MINT = (190, 226, 214)


def font(path, px):
    return ImageFont.truetype(path, px * SS)


def pill(d, box, fill):
    """Rounded pill (Pillow 7 has no rounded_rectangle)."""
    x0, y0, x1, y1 = box
    r = (y1 - y0) // 2
    d.rectangle([x0 + r, y0, x1 - r, y1], fill=fill)
    d.ellipse([x0, y0, x0 + 2 * r, y1], fill=fill)
    d.ellipse([x1 - 2 * r, y0, x1, y1], fill=fill)


def main():
    S = lambda v: int(v * SS)
    img = Image.new("RGB", (S(W), S(H)), EMERALD)
    d = ImageDraw.Draw(img)

    # Soft background shapes
    d.ellipse([S(620), S(-260), S(1260), S(380)], fill=DEEP)
    d.ellipse([S(-180), S(330), S(260), S(770)], fill=DEEP)
    d.rectangle([0, S(H - 14), S(W), S(H)], fill=SAFFRON)

    # App mark (with a subtle shadow)
    size = 250
    icon = mark(S(size), full_bleed=False)
    # Round the tile corners (22% radius, like the Play icon mask)
    r = int(icon.size[0] * 0.22)
    m = Image.new("L", icon.size, 0)
    md = ImageDraw.Draw(m)
    n = icon.size[0] - 1
    md.rectangle([r, 0, n - r, n], fill=255)
    md.rectangle([0, r, n, n - r], fill=255)
    for ex, ey in ((0, 0), (n - 2 * r, 0), (0, n - 2 * r), (n - 2 * r, n - 2 * r)):
        md.ellipse([ex, ey, ex + 2 * r, ey + 2 * r], fill=255)
    icon.putalpha(m)
    shadow = Image.new("RGBA", icon.size, (0, 0, 0, 0))
    shadow.paste((0, 0, 0, 70), (0, 0), icon.split()[3])
    x0, y0 = S(W - 80 - size), S((H - size) // 2 - 6)
    img.paste(shadow, (x0 + S(8), y0 + S(10)), shadow)
    img.paste(icon, (x0, y0), icon)

    # Text block
    x = S(72)
    d.text((x, S(92)), "UdhaarOS", font=font(FONT_BOLD, 76), fill=WHITE)
    d.text((x, S(196)), "Digital khata for your shop", font=font(FONT_BOLD, 34), fill=SAFFRON)
    d.text((x, S(250)), "Record udhaar & payments.", font=font(FONT_REG, 27), fill=MINT)
    d.text((x, S(286)), "Know who owes you, always.", font=font(FONT_REG, 27), fill=MINT)

    # Feature chips
    cx, cy = x, S(356)
    f = font(FONT_BOLD, 17)
    for label in ("WhatsApp reminders", "Works offline", "English + Hindi"):
        tw = d.textsize(label, font=f)[0]
        pill(d, [cx, cy, cx + tw + S(28), cy + S(38)], WHITE)
        d.text((cx + S(14), cy + S(9)), label, font=f, fill=EMERALD)
        cx += tw + S(38)

    out = os.path.join(ROOT, "play/graphics/feature-1024x500.png")
    img.resize((W, H), Image.LANCZOS).save(out, optimize=True)
    print(out)


if __name__ == "__main__":
    main()
