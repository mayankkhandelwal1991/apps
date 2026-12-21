#!/usr/bin/env python3
"""
Creates one AdMob app + banner / interstitial / rewarded ad units for every game in APPS/Games,
then writes the IDs to Games/ads.json (the games read it online; a new app ID also needs a new release).

Uses the AdMob API v1beta (accounts.apps.create is "limited access": Google may answer 403, then create
the apps by hand in apps.admob.com with the exact names this script prints and run it again; it will
find them by name and only add the missing ad units).

One-time setup (Google Cloud console, the project of your choice):
  1. APIs & Services -> Library -> enable "AdMob API".
  2. OAuth consent screen -> External, add your own Google account as a test user.
  3. Credentials -> Create credentials -> OAuth client ID -> "Desktop app" -> download the JSON to
     ~/keystores/games/admob-oauth-client.json   (never put it in the repo)

Run:
  python3 Games/SHARED/tools/admob_setup.py            # dry run: shows what exists and what would be created
  python3 Games/SHARED/tools/admob_setup.py --apply    # creates what is missing, writes Games/ads.json

Standard library only (Python 3.8+). Nothing secret is printed; the refresh token is kept in
~/keystores/games/admob-token.json (mode 600).
"""
import glob, http.server, json, os, re, secrets, socket, stat, sys, threading, urllib.parse, urllib.request, webbrowser

HOME = os.path.expanduser("~")
KEYS = os.path.join(HOME, "keystores")
CLIENT = os.path.join(KEYS, "games", "admob-oauth-client.json")
TOKEN = os.path.join(KEYS, "games", "admob-token.json")
SCOPE = "https://www.googleapis.com/auth/admob.monetization https://www.googleapis.com/auth/admob.readonly"
API = "https://admob.googleapis.com/v1beta"
GAMES = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
FORMATS = [("banner", "BANNER"), ("interstitial", "INTERSTITIAL"), ("rewarded", "REWARDED")]


def private_write(path, text):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    fd = os.open(path, os.O_WRONLY | os.O_CREAT | os.O_TRUNC, stat.S_IRUSR | stat.S_IWUSR)
    with os.fdopen(fd, "w") as f:
        f.write(text)


def post_form(url, data):
    req = urllib.request.Request(url, urllib.parse.urlencode(data).encode(), {"Content-Type": "application/x-www-form-urlencoded"})
    with urllib.request.urlopen(req) as r:
        return json.load(r)


# ------------------------------------------------------------------ sign in (loopback OAuth, once)

def client_info():
    if not os.path.exists(CLIENT):
        sys.exit("Missing %s\nCreate a Desktop OAuth client (see the top of this script) and save its JSON there." % CLIENT)
    c = json.load(open(CLIENT))
    c = c.get("installed") or c.get("web") or c
    return c["client_id"], c["client_secret"]


def sign_in(cid, csec):
    state = secrets.token_urlsafe(16)
    got = {}

    class H(http.server.BaseHTTPRequestHandler):
        def do_GET(self):
            q = urllib.parse.parse_qs(urllib.parse.urlparse(self.path).query)
            if q.get("state", [""])[0] == state:
                got.update({k: v[0] for k, v in q.items()})
            self.send_response(200); self.send_header("Content-Type", "text/html"); self.end_headers()
            self.wfile.write(b"<h2>Signed in. You can close this tab and go back to the terminal.</h2>")

        def log_message(self, *a):
            pass

    s = socket.socket(); s.bind(("127.0.0.1", 0)); port = s.getsockname()[1]; s.close()
    srv = http.server.HTTPServer(("127.0.0.1", port), H)
    redirect = "http://127.0.0.1:%d/" % port
    url = "https://accounts.google.com/o/oauth2/v2/auth?" + urllib.parse.urlencode(dict(
        client_id=cid, redirect_uri=redirect, response_type="code", scope=SCOPE,
        access_type="offline", prompt="consent", state=state))
    print("\nOpen this link, sign in with the Google account that owns AdMob, and allow access:\n\n  %s\n" % url)
    try:
        webbrowser.open(url)
    except Exception:
        pass
    t = threading.Thread(target=srv.handle_request); t.start(); t.join(timeout=600); srv.server_close()
    if "code" not in got:
        sys.exit("Sign-in was not completed (%s)." % got.get("error", "no answer within 10 minutes"))
    tok = post_form("https://oauth2.googleapis.com/token", dict(
        code=got["code"], client_id=cid, client_secret=csec, redirect_uri=redirect, grant_type="authorization_code"))
    if "refresh_token" not in tok:
        sys.exit("Google did not return a refresh token; run again.")
    private_write(TOKEN, json.dumps({"refresh_token": tok["refresh_token"]}))
    return tok["access_token"]


def access_token():
    cid, csec = client_info()
    if os.path.exists(TOKEN):
        try:
            rt = json.load(open(TOKEN))["refresh_token"]
            return post_form("https://oauth2.googleapis.com/token", dict(
                refresh_token=rt, client_id=cid, client_secret=csec, grant_type="refresh_token"))["access_token"]
        except Exception:
            print("Saved sign-in no longer works, signing in again.")
    return sign_in(cid, csec)


# ------------------------------------------------------------------ AdMob API

class AdMob:
    def __init__(self, token):
        self.token = token

    def call(self, method, path, body=None):
        req = urllib.request.Request(API + path, None if body is None else json.dumps(body).encode(), method=method,
                                     headers={"Authorization": "Bearer " + self.token, "Content-Type": "application/json"})
        try:
            with urllib.request.urlopen(req) as r:
                return json.load(r)
        except urllib.error.HTTPError as e:
            raise RuntimeError("%s %s -> HTTP %d: %s" % (method, path, e.code, e.read().decode(errors="replace")[:600]))

    def list_all(self, path, key):
        out, page = [], None
        while True:
            r = self.call("GET", path + ("?pageSize=200" + ("&pageToken=" + page if page else "")))
            out += r.get(key, [])
            page = r.get("nextPageToken")
            if not page:
                return out


# ------------------------------------------------------------------ the games

def games():
    out = []
    for d in sorted(glob.glob(os.path.join(GAMES, "GAME_*"))):
        gradle = os.path.join(d, "app", "build.gradle.kts")
        if not os.path.exists(gradle):
            continue
        pkg = re.search(r'applicationId = "([^"]+)"', open(gradle).read()).group(1)
        name = " ".join(os.path.basename(d).split("_")[2:])
        out.append(dict(folder=os.path.basename(d), pkg=pkg, key=pkg.split(".")[-1], name=name))
    return out


def unit_body(app_id, game, fmt):
    body = {"appId": app_id, "displayName": "%s %s" % (game["name"], fmt.title()), "adFormat": fmt,
            "adTypes": ["RICH_MEDIA", "VIDEO"]}
    if fmt == "REWARDED":
        body["rewardSettings"] = {"unitAmount": "5", "unitType": "Bonus"}
    return body


def main():
    apply = "--apply" in sys.argv
    api = AdMob(access_token())
    accounts = api.call("GET", "/accounts").get("account", [])
    if not accounts:
        sys.exit("This Google account has no AdMob account.")
    acct = accounts[0]["name"]                                   # accounts/pub-XXXXXXXX
    print("AdMob account: %s (%s)" % (accounts[0].get("publisherId", acct), "creating" if apply else "dry run"))
    apps = api.list_all("/%s/apps" % acct, "apps")
    units = api.list_all("/%s/adUnits" % acct, "adUnits")
    by_name = {(a.get("manualAppInfo") or {}).get("displayName") or (a.get("linkedAppInfo") or {}).get("displayName"): a for a in apps}

    problems = 0
    for g in games():
        print("\n== %s (%s)" % (g["name"], g["pkg"]))
        app = by_name.get(g["name"])
        if app is None:
            if not apply:
                print("   would create app '%s'" % g["name"]); continue
            try:
                app = api.call("POST", "/%s/apps" % acct, {"platform": "ANDROID", "manualAppInfo": {"displayName": g["name"]}})
                print("   app created")
            except RuntimeError as e:
                problems += 1
                print("   could not create the app: %s" % e)
                if "403" in str(e):
                    print("   -> create it by hand in apps.admob.com (Android, not published yet) named exactly '%s', then run again." % g["name"])
                continue
        else:
            print("   app exists")
        app_id = app["appId"]
        ids = {"appId": app_id}
        for key, fmt in FORMATS:
            u = next((u for u in units if u.get("appId") == app_id and u.get("adFormat") == fmt), None)
            if u is None and apply:
                try:
                    u = api.call("POST", "/%s/adUnits" % acct, unit_body(app_id, g, fmt)); units.append(u)
                    print("   %s unit created" % key)
                except RuntimeError as e:
                    problems += 1; print("   could not create %s unit: %s" % (key, e))
            elif u is None:
                print("   would create %s unit" % key)
            else:
                print("   %s unit exists" % key)
            if u:
                ids[key] = u["adUnitId"]
        if apply and len(ids) == 4:
            path = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "ads.json")
            games = json.load(open(path))["games"]
            games[g["pkg"]].update((k, ids[k]) for k in ("appId", "interstitial", "rewarded"))
            with open(path, "w") as f:   # one line per game
                f.write('{\n  "games": {\n' + ",\n".join("    %s: %s" % (json.dumps(k), json.dumps(v)) for k, v in games.items()) + "\n  }\n}\n")
            print("   wrote %s" % path)
        print("   in the AdMob website still: App settings -> mark as designed for children; Blocking controls -> max rating G")

    print("\nDone with %d problem(s)." % problems if apply else "\nDry run only. Run with --apply to create what is missing.")


if __name__ == "__main__":
    main()
