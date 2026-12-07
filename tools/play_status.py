#!/usr/bin/env python3
"""play_status.py [package ...]: read-only release status for each app (default: every app folder in APPS/).
Per app: listings complete (EN/HI), production release + status, and whether the API may roll production out.
The check makes a temporary edit, marks production 'completed', runs edits.validate and deletes the edit, so nothing is committed.
  NOT_FOUND        app not created in Play Console, or not added to the play-publisher service account
  DRAFT_APP        never sent for review: the first submission must be done in Play Console
  API_CAN_RELEASE  production can be rolled out from here (tools/play_track.py)
  PROD_COMPLETED   production already sent (in review or live); public store page: 200 = live"""
import glob, os, sys, urllib.request, warnings; warnings.filterwarnings("ignore")
from google.oauth2 import service_account
from googleapiclient.discovery import build
root = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
pkgs = sys.argv[1:] or sorted("com.mayank." + os.path.basename(os.path.dirname(os.path.dirname(p))).lower() for p in glob.glob(f"{root}/*/app/build.gradle.kts"))
creds = service_account.Credentials.from_service_account_file(
    "/home/mayankk/keystores/udhaaros/play-publisher.json", scopes=["https://www.googleapis.com/auth/androidpublisher"])
ed = build("androidpublisher", "v3", credentials=creds, cache_discovery=False).edits()

def store(pkg):
    try:
        return urllib.request.urlopen(urllib.request.Request(f"https://play.google.com/store/apps/details?id={pkg}&gl=IN",
                                                             headers={"User-Agent": "Mozilla/5.0"}), timeout=20).status
    except Exception as ex:
        return getattr(ex, "code", "?")

for pkg in pkgs:
    try:
        e = ed.insert(packageName=pkg, body={}).execute()["id"]
    except Exception:
        print(f"{pkg:28} NOT_FOUND"); continue
    try:
        ls = {l["language"]: bool(l.get("title") and l.get("fullDescription")) for l in ed.listings().list(packageName=pkg, editId=e).execute().get("listings", [])}
        prod = ed.tracks().get(packageName=pkg, editId=e, track="production").execute().get("releases", [])
        res = "no production release"
        if prod and prod[0].get("status") != "completed":
            ed.tracks().update(packageName=pkg, editId=e, track="production",
                               body={"track": "production", "releases": [{**prod[0], "status": "completed"}]}).execute()
            try:
                ed.validate(packageName=pkg, editId=e).execute(); res = "API_CAN_RELEASE"
            except Exception as ex:
                m = str(ex); res = "DRAFT_APP" if "draft app" in m else "ERROR " + m[m.find("returned") + 9:][:160]
        elif prod:
            res = "PROD_COMPLETED"
        rel = f"{prod[0].get('versionCodes')} {prod[0].get('status')}" if prod else "-"
        print(f"{pkg:28} {res:16} production={rel:16} listings={ls} store_page={store(pkg)}")
    finally:
        ed.delete(packageName=pkg, editId=e).execute()
