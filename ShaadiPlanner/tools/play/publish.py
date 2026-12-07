#!/usr/bin/env python3
"""Upload a signed ShaadiPlanner bundle to a Google Play testing track.

    python3 tools/play/publish.py app-release.aab --notes play/release-notes/1.0.0.txt --track internal

* Needs a service account JSON key (default ~/keystores/shaadiplanner/play-publisher.json, or
  $SHAADIPLANNER_PLAY_KEY) invited in Play Console with release rights for ShaadiPlanner only.
* Refuses the production track: promotion to production is done by the owner in Play Console.
* The very first upload of a new app must be made by hand in Play Console (API limitation).
* Install deps once:  python3 -m pip install --user -r tools/play/requirements.txt
"""
import argparse
import os
import sys

PACKAGE = "com.mayank.shaadiplanner"
ALLOWED_TRACKS = ("internal", "alpha", "beta")  # alpha = closed, beta = open testing
DEFAULT_KEY = os.path.expanduser("~/keystores/shaadiplanner/play-publisher.json")
NOTES_LIMIT = 500


def main() -> int:
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("aab")
    p.add_argument("--notes", required=True, help="en-US release notes file (max 500 chars)")
    p.add_argument("--notes-hi", help="optional hi-IN release notes file")
    p.add_argument("--track", default="internal", choices=ALLOWED_TRACKS)
    p.add_argument("--draft", action="store_true", help="create a draft release instead of rolling out to testers")
    p.add_argument("--key", default=os.environ.get("SHAADIPLANNER_PLAY_KEY", DEFAULT_KEY))
    a = p.parse_args()

    if not os.path.isfile(a.aab):
        sys.exit(f"bundle not found: {a.aab}")
    if not os.path.isfile(a.key):
        sys.exit(f"service account key not found: {a.key}")
    notes = [("en-US", a.notes)] + ([("hi-IN", a.notes_hi)] if a.notes_hi else [])
    release_notes = []
    for lang, path in notes:
        text = open(path, encoding="utf-8").read().strip()
        if not text or len(text) > NOTES_LIMIT:
            sys.exit(f"{path}: release notes must be 1..{NOTES_LIMIT} characters (got {len(text)})")
        release_notes.append({"language": lang, "text": text})

    try:
        from google.oauth2 import service_account
        from googleapiclient.discovery import build
        from googleapiclient.http import MediaFileUpload
    except ImportError:
        sys.exit("missing libraries: python3 -m pip install --user -r tools/play/requirements.txt")

    creds = service_account.Credentials.from_service_account_file(
        a.key, scopes=["https://www.googleapis.com/auth/androidpublisher"])
    edits = build("androidpublisher", "v3", credentials=creds, cache_discovery=False).edits()

    edit_id = edits.insert(packageName=PACKAGE, body={}).execute()["id"]
    try:
        media = MediaFileUpload(a.aab, mimetype="application/octet-stream", resumable=True)
        version_code = edits.bundles().upload(packageName=PACKAGE, editId=edit_id, media_body=media).execute()["versionCode"]
        print(f"uploaded versionCode {version_code}")
        edits.tracks().update(packageName=PACKAGE, editId=edit_id, track=a.track, body={
            "track": a.track,
            "releases": [{
                "versionCodes": [str(version_code)],
                "status": "draft" if a.draft else "completed",
                "releaseNotes": release_notes,
            }],
        }).execute()
        edits.commit(packageName=PACKAGE, editId=edit_id).execute()
    except Exception:
        edits.delete(packageName=PACKAGE, editId=edit_id).execute()
        raise
    print(f"versionCode {version_code} {'drafted on' if a.draft else 'released to'} track '{a.track}'")
    return 0


if __name__ == "__main__":
    sys.exit(main())
