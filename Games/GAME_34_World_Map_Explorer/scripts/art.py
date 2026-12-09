#!/usr/bin/env python3
"""World Map Explorer artwork: a globe drawn from the game's own continent outlines, with a little red plane (original)."""
import math, os, re, sys
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "..", "..", "tools"))
from brand_art import build
from PIL import Image, ImageDraw, ImageFont, ImageFilter

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
INK = "#2B2140"
SHAPES = [("poly", [(20, 40), (46, 40), (46, 66), (20, 66)], "#FFD54F", "A"), ("poly", [(54, 48), (80, 48), (80, 74), (54, 74)], "#9CCC65", "S")]
COLS = {"NORTH_AMERICA": (255, 138, 101), "SOUTH_AMERICA": (156, 204, 101), "EUROPE": (186, 104, 200), "AFRICA": (255, 213, 79),
        "ASIA": (255, 112, 67), "AUSTRALIA": (77, 208, 225), "ANTARCTICA": (236, 239, 241)}

src = open(os.path.join(ROOT, "app/src/main/java/com/mayank/worldmapexplorer/Logic.kt")).read()
LAND = []
for m in re.finditer(r'Place\.(\w+) to p\(([-\d, ]+)\)', src):
    v = [int(x) for x in m.group(2).split(',')]; LAND.append((m.group(1), list(zip(v[::2], v[1::2]))))

def inside(poly, x, y):
    c = False; j = len(poly) - 1
    for i in range(len(poly)):
        xi, yi = poly[i]; xj, yj = poly[j]
        if (yi > y) != (yj > y) and x < (xj - xi) * (y - yi) / (yj - yi) + xi: c = not c
        j = i
    return c

def land(lon, lat):
    for n, p in LAND:
        if inside(p, lon, lat): return n
    return None

def globe(R, lon0=10, lat0=15):
    """Orthographic globe of radius R (RGBA)."""
    n = 2 * R; im = Image.new("RGBA", (n, n), (0, 0, 0, 0)); px = im.load()
    la0 = math.radians(lat0); lo0 = math.radians(lon0)
    for j in range(n):
        for i in range(n):
            x = (i - R + .5) / R; y = (R - j - .5) / R; rr = x * x + y * y
            if rr > 1: continue
            z = math.sqrt(1 - rr)
            lat = math.asin(y * math.cos(la0) + z * math.sin(la0))
            lon = lo0 + math.atan2(x, z * math.cos(la0) - y * math.sin(la0))
            lon = (math.degrees(lon) + 540) % 360 - 180; lat = math.degrees(lat)
            c = COLS.get(land(lon, lat)) or (30 + int(40 * (1 - z)), 136 - int(30 * (1 - z)), 229 - int(40 * (1 - z)))
            light = .55 + .45 * max(0, (-x * .5 + y * .5 + z * .7))
            px[i, j] = (int(min(255, c[0] * light)), int(min(255, c[1] * light)), int(min(255, c[2] * light)), 255)
    return im

def plane(d, cx, cy, s, ang):
    def P(dx, dy):
        ca, sa = math.cos(ang), math.sin(ang); return (cx + dx * ca - dy * sa, cy + dx * sa + dy * ca)
    d.polygon([P(-s * .15, -s * 1.1), P(s * .25, -s * .2), P(s * .25, s * .2), P(-s * .15, s * 1.1), P(-s * .05, s * .15), P(-s * .05, -s * .15)], fill=(235, 235, 235))
    d.polygon([P(-s * .85, -s * .5), P(-s * .7, -s * .1), P(-s * .7, s * .1), P(-s * .85, s * .5), P(-s * .95, 0)], fill=(235, 235, 235))
    d.polygon([P(s * 1.0, 0), P(s * .7, -s * .2), P(-s * 1.0, -s * .18), P(-s * 1.0, s * .18), P(s * .7, s * .2)], fill=(229, 57, 80))
    d.ellipse([P(s * .55, 0)[0] - s * .12, P(s * .55, 0)[1] - s * .12, P(s * .55, 0)[0] + s * .12, P(s * .55, 0)[1] + s * .12], fill=(144, 202, 249))

def sky(w, h):
    im = Image.new("RGB", (w, h)); d = ImageDraw.Draw(im)
    for y in range(h):
        k = y / (h - 1); d.line([(0, y), (w, y)], fill=(int(79 - 53 * k), int(195 - 102 * k), int(247 - 66 * k)))
    return im, d

def scene(w, h, cx, cy, R, end=335):
    im, d = sky(w, h)
    halo = Image.new("RGBA", (w, h), (0, 0, 0, 0)); ImageDraw.Draw(halo).ellipse([cx - R * 1.12, cy - R * 1.12, cx + R * 1.12, cy + R * 1.12], fill=(255, 255, 255, 90))
    halo = halo.filter(ImageFilter.GaussianBlur(R * .08)); im.paste(halo, (0, 0), halo)
    g = globe(R // 2).resize((2 * R, 2 * R), Image.LANCZOS); im.paste(g, (cx - R, cy - R), g)
    d = ImageDraw.Draw(im)
    for a in range(200, end - 5, 9):
        t = math.radians(a); d.ellipse([cx + math.cos(t) * R * 1.22 - 4, cy + math.sin(t) * R * .62 - R * .05 - 4, cx + math.cos(t) * R * 1.22 + 4, cy + math.sin(t) * R * .62 - R * .05 + 4], fill="white")
    t = math.radians(end); plane(d, cx + math.cos(t) * R * 1.22, cy + math.sin(t) * R * .62 - R * .05, R * .3, math.radians(28))
    return im, d

def play_art():
    g = os.path.join(ROOT, "play/graphics")
    im, d = scene(512, 512, 256, 268, 152, 318)
    im.save(os.path.join(g, "icon-512.png"), optimize=True)
    im, d = scene(1024, 500, 790, 260, 160)
    f1 = ImageFont.truetype(FONT, 76); f2 = ImageFont.truetype(FONT, 30)
    d.text((44, 80), "World Map", font=f1, fill="white"); d.text((44, 170), "Explorer", font=f1, fill="#FFD54F")
    d.text((46, 282), "Fly around the world!", font=f2, fill="white")
    im.save(os.path.join(g, "feature-1024x500.png"), optimize=True)

if __name__ == "__main__":
    build(ROOT, "#1A5DB5", "#FFD54F", INK, SHAPES, "World Map Explorer mark: two continent squares.",
          "World Map Explorer", "Fly around the world", ["Fly around the world."], ["Offline", "Kids"], window_bg="#1A5DB5")
    play_art()
    print("play art written")
