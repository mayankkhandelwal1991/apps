#!/usr/bin/env python3
"""tracker.py <NN> "<status note>" <unit tests> <device tests> <aab MB> <screenshots> "<banner where>" "<rewarded use>" ["<device>"]
Marks game NN as Build Ready in all four RELEASE_TRACKER CSVs and in Games/README.md."""
import pathlib, sys, datetime

G = pathlib.Path(__file__).resolve().parents[2]
nn, note, unit, dev, aab, shots, banner, rewarded = sys.argv[1:9]
device = sys.argv[9] if len(sys.argv) > 9 else "OPPO CPH1859 Android 9"
dev_rows = {l.split(",")[0]: l for l in (G / "RELEASE_TRACKER/development_status.csv").read_text().splitlines()}
folder, pkg = dev_rows[nn].split(",")[1:3]

def row(name, new):
    p = G / "RELEASE_TRACKER" / name
    lines = [new if l.split(",")[0] == nn else l for l in p.read_text().splitlines()]
    p.write_text("\n".join(lines) + "\n")

row("development_status.csv", f"{nn},{folder},{pkg},Build Ready,{datetime.date.today()},{note}")
row("testing_status.csv", f"{nn},Pass ({unit}),{'Pass (' + dev + ' flow + screenshot run)' if dev != '0' else 'Written; not run yet (phone USB)'},{device},Pass (lint 0 errors; AAB {aab} MB),{folder}/docs/TESTING.md")
row("play_store_status.csv", f"{nn},Done (en-US),Done,Done ({shots}),Done (web/privacy.html),Not created,No,Ready for Manual Submission")
row("monetization_status.csv", f"{nn},play-services-ads 25.5.0,Yes (TFCD + max G; AD_ID removed),Yes (shared app),Yes (shared ~/keystores/games),{banner},After level (every 3rd; 2 min gap),{rewarded}")
r = G / "README.md"; s = r.read_text()
s = "\n".join((l.rsplit("|", 2)[0] + "| Build ready, store kit done |") if l.startswith(f"| {nn} |") else l for l in s.splitlines()) + "\n"
r.write_text(s)
print("tracker updated:", folder)
