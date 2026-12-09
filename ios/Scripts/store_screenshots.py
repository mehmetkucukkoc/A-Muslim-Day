#!/usr/bin/env python3
"""Uploads the App Store screenshots of version 1.0 through the App Store Connect API (safe to run again).

Takes the 6.9" iPhone screenshots that CI publishes on the ios-screens branch (checked out into SHOTS_DIR):
1_today, 2_quran, 3_dhikr, 4_tools, 5_settings, in Turkish for "tr" and in English for every other
language. Replaces the screenshots already in each set. Never submits anything for review.
Env: ASC_KEY_ID, ASC_ISSUER_ID, ASC_KEY_P8, APP_ID, SHOTS_DIR.
"""
import hashlib, json, os, sys, time
import jwt, requests

API = "https://api.appstoreconnect.apple.com/v1"
APP = os.environ["APP_ID"]
SHOTS = os.environ["SHOTS_DIR"]
VERSION = "1.0"
DISPLAY = "APP_IPHONE_67"  # 6.7" / 6.9" iPhone, 1320 x 2868
NAMES = ["1_today", "2_quran", "3_dhikr", "4_tools", "5_settings"]


def token():
    now = int(time.time())
    return jwt.encode({"iss": os.environ["ASC_ISSUER_ID"], "iat": now, "exp": now + 1100, "aud": "appstoreconnect-v1"},
                      os.environ["ASC_KEY_P8"], algorithm="ES256", headers={"kid": os.environ["ASC_KEY_ID"], "typ": "JWT"})


S = requests.Session()
S.headers.update({"Authorization": "Bearer " + token(), "Content-Type": "application/json"})


def call(method, path, body=None):
    r = S.request(method, API + path, data=json.dumps(body) if body else None)
    if r.status_code not in (200, 201, 204):
        raise RuntimeError(f"{method} {path} -> {r.status_code}\n{r.text[:1500]}")
    return r.json() if r.text else {}


def upload(set_id, path):
    data = open(path, "rb").read()
    shot = call("POST", "/appScreenshots", {"data": {"type": "appScreenshots",
        "attributes": {"fileName": os.path.basename(path), "fileSize": len(data)},
        "relationships": {"appScreenshotSet": {"data": {"type": "appScreenshotSets", "id": set_id}}}}})["data"]
    for op in shot["attributes"]["uploadOperations"]:
        part = data[op["offset"]:op["offset"] + op["length"]]
        headers = {h["name"]: h["value"] for h in op.get("requestHeaders", [])}
        r = requests.request(op["method"], op["url"], data=part, headers=headers)
        r.raise_for_status()
    call("PATCH", f"/appScreenshots/{shot['id']}", {"data": {"type": "appScreenshots", "id": shot["id"], "attributes": {
        "uploaded": True, "sourceFileChecksum": hashlib.md5(data).hexdigest()}}})


versions = call("GET", f"/apps/{APP}/appStoreVersions?filter[platform]=IOS&filter[versionString]={VERSION}")["data"]
if not versions:
    sys.exit(f"No iOS version {VERSION} found.")
locs = call("GET", f"/appStoreVersions/{versions[0]['id']}/appStoreVersionLocalizations")["data"]
failed = []
for loc in locs:
    code = loc["attributes"]["locale"]
    lang = "tr" if code == "tr" else "en"
    files = [os.path.join(SHOTS, f"{n}_{lang}.png") for n in NAMES]
    files = [f for f in files if os.path.exists(f)]
    try:
        sets = call("GET", f"/appStoreVersionLocalizations/{loc['id']}/appScreenshotSets")["data"]
        s = next((x for x in sets if x["attributes"]["screenshotDisplayType"] == DISPLAY), None)
        if s:
            for old in call("GET", f"/appScreenshotSets/{s['id']}/appScreenshots")["data"]:
                call("DELETE", f"/appScreenshots/{old['id']}")
        else:
            s = call("POST", "/appScreenshotSets", {"data": {"type": "appScreenshotSets", "attributes": {"screenshotDisplayType": DISPLAY},
                "relationships": {"appStoreVersionLocalization": {"data": {"type": "appStoreVersionLocalizations", "id": loc["id"]}}}}})["data"]
        for f in files:
            upload(s["id"], f)
        print(f"{code}: {len(files)} screenshots ({lang})")
    except Exception as e:
        print(f"{code}: FAILED\n{e}")
        failed.append(code)

print("\nFAILED: " + ", ".join(failed) if failed else "\nAll done.")
sys.exit(1 if failed else 0)
