#!/usr/bin/env python3
"""play_track.py <package> show | promote <from> <to> [notes_en] [notes_hi]  (STATUS=draft for apps never published): copies the releases' versionCodes of <from> to <to>, status completed."""
import sys, warnings; warnings.filterwarnings("ignore")
from google.oauth2 import service_account
from googleapiclient.discovery import build
creds = service_account.Credentials.from_service_account_file(
    "/home/mayankk/keystores/udhaaros/play-publisher.json", scopes=["https://www.googleapis.com/auth/androidpublisher"])
ed = build("androidpublisher", "v3", credentials=creds, cache_discovery=False).edits()
pkg, cmd = sys.argv[1], sys.argv[2]
import os; STATUS = os.environ.get("STATUS", "completed")
e = ed.insert(packageName=pkg, body={}).execute()["id"]
try:
    if cmd == "show":
        print("bundles:", [b["versionCode"] for b in ed.bundles().list(packageName=pkg, editId=e).execute().get("bundles", [])])
        for t in ed.tracks().list(packageName=pkg, editId=e).execute().get("tracks", []):
            print(t["track"], [(r.get("name"), r.get("status"), r.get("versionCodes")) for r in t.get("releases", [])])
        ed.delete(packageName=pkg, editId=e).execute()
    else:
        src, dst = sys.argv[3], sys.argv[4]
        rel = ed.tracks().get(packageName=pkg, editId=e, track=src).execute()["releases"][0]
        notes = []
        for lang, f in (("en-US", sys.argv[5] if len(sys.argv) > 5 else None), ("hi-IN", sys.argv[6] if len(sys.argv) > 6 else None)):
            if f: notes.append({"language": lang, "text": open(f, encoding="utf-8").read().strip()})
        body = {"track": dst, "releases": [{"name": rel.get("name") or "1.0.0 (1)", "versionCodes": rel["versionCodes"], "status": STATUS,
                                           "releaseNotes": notes or rel.get("releaseNotes", [])}]}
        ed.tracks().update(packageName=pkg, editId=e, track=dst, body=body).execute()
        ed.commit(packageName=pkg, editId=e).execute()
        print(f"{pkg}: versionCodes {rel['versionCodes']} -> {dst} (completed)")
except Exception as ex:
    ed.delete(packageName=pkg, editId=e).execute(); print(f"{pkg}: FAILED {str(ex)[:300]}")
