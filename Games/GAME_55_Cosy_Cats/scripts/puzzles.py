#!/usr/bin/env python3
"""Cosy Cats puzzle maker (original): one cat per row, column and rug, no two touching. Every puzzle has exactly
one answer. Writes app/src/main/res/raw/puzzles.txt, one per line: size, cat column per row, rug letter per cell."""
import os, random
R = random.Random(5501)
def cats(n):
    while True:
        p = list(range(n)); R.shuffle(p)
        if all(abs(p[i] - p[i + 1]) > 1 for i in range(n - 1)): return p
def solve(n, g, limit=2):
    out = []
    def go(r, cols, rugs, prev, acc):
        if len(out) >= limit: return
        if r == n: out.append(acc); return
        for c in range(n):
            k = g[r * n + c]
            if not cols >> c & 1 and not rugs >> k & 1 and abs(c - prev) > 1: go(r + 1, cols | 1 << c, rugs | 1 << k, c, acc + [c])
    go(0, 0, 0, -9, []); return out
def near(n, c): return [c + d for d, ok in ((-1, c % n), (1, c % n < n - 1), (-n, c >= n), (n, c < n * n - n)) if ok]
def joined(n, g, k):
    cs = [i for i in range(n * n) if g[i] == k]; seen = {cs[0]}; st = [cs[0]]
    while st:
        for q in near(n, st.pop()):
            if g[q] == k and q not in seen: seen.add(q); st.append(q)
    return len(seen) == len(cs)
def make(n):
    while True:
        p = cats(n); g = [-1] * (n * n)
        for r, c in enumerate(p): g[r * n + c] = r
        w = [R.random() ** 2 + .05 for _ in range(n)]
        while -1 in g:
            k = R.choices(range(n), w)[0]
            ed = [q for i in range(n * n) if g[i] == k for q in near(n, i) if g[q] < 0]
            if ed: g[R.choice(ed)] = k
            else: w[k] = 1e-9
            if sum(w) < 1e-6: w = [1] * n
        for _ in range(60):
            s = solve(n, g, 3); alt = [x for x in s if x != p]
            if not alt: return n, p, g
            # break the other answer: hand one of its cells to a neighbouring rug
            a = alt[0]; moves = [(r * n + a[r]) for r in range(n) if a[r] != p[r]]; R.shuffle(moves); done = False
            for c in moves:
                opts = list({g[q] for q in near(n, c)} - {g[c]}); R.shuffle(opts)
                for k in opts:
                    old = g[c]; g[c] = k
                    if joined(n, g, old): done = True; break
                    g[c] = old
                if done: break
            if not done: break
SIZES = [(5, 5), (5, 6), (6, 6), (6, 7), (7, 7), (7, 8), (8, 8), (8, 9)]
def main():
    lines, seen = [], set()
    for lo, hi in SIZES + [(7, 7)] * 2:          # eight worlds of 30, then 60 dailies
        for i in range(30):
            n = lo if i < 15 else hi
            while True:
                z = make(n); key = tuple(z[2])
                if key not in seen: seen.add(key); break
            lines.append("%d %s %s" % (n, "".join(map(str, z[1])), "".join("abcdefghi"[k] for k in z[2])))
    out = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "app/src/main/res/raw/puzzles.txt")
    open(out, "w").write("\n".join(lines) + "\n"); print(len(lines), "puzzles")
main()
