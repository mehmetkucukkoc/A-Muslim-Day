#!/usr/bin/env python3
"""Sets up external TestFlight testing through the App Store Connect API (idempotent: safe to run again).

Creates the beta description and review contact, an external group with a public link, adds the newest
build to it and sends that build to TestFlight App Review. Prints the public link when the group has one.
Env: ASC_KEY_ID, ASC_ISSUER_ID, ASC_KEY_P8, APP_ID.
"""
import json, os, sys, time
import jwt, requests

API = "https://api.appstoreconnect.apple.com/v1"
APP = os.environ["APP_ID"]
GROUP = "Testers"
DESCRIPTION = (
    "A Muslim's Day plans your whole day around the five prayers: prayer times, the sunnah and nafl prayers "
    "around them, morning and evening adhkar, the Qur'an with audio, dhikr counter, Qibla and fasting days. "
    "Free, no ads, no account, nothing leaves your phone.\n\n"
    "Please try the onboarding, the Today screen, reminders and the Qur'an player, and send feedback from TestFlight."
)
WHATS_NEW = ("New in this build: on a dhikr card only the counter counts, a read item shows a single tick, the big counter "
             "counts from its ring, a soft bead click you can turn off with the speaker button, and counting goes on in "
             "rounds past the target (33, 66, 99...). Please report anything that looks wrong, with a screenshot if you can.")
CONTACT = {"contactFirstName": "Mehmet", "contactLastName": "Kucukkoc",
           "contactPhone": "+905421422436", "contactEmail": "mhmtkckkc@icloud.com"}
FEEDBACK_EMAIL = "mhmtkckkc@icloud.com"


def token():
    now = int(time.time())
    return jwt.encode({"iss": os.environ["ASC_ISSUER_ID"], "iat": now, "exp": now + 1100, "aud": "appstoreconnect-v1"},
                      os.environ["ASC_KEY_P8"], algorithm="ES256", headers={"kid": os.environ["ASC_KEY_ID"], "typ": "JWT"})


S = requests.Session()
S.headers.update({"Authorization": "Bearer " + token(), "Content-Type": "application/json"})


def call(method, path, body=None, ok=(200, 201, 204)):
    r = S.request(method, API + path, data=json.dumps(body) if body else None)
    if r.status_code not in ok:
        print(f"{method} {path} -> {r.status_code}\n{r.text[:1500]}")
        r.raise_for_status()
    return r.json() if r.text else {}


# Beta description and feedback email (English).
locs = call("GET", f"/apps/{APP}/betaAppLocalizations")["data"]
en = next((l for l in locs if l["attributes"]["locale"] == "en-US"), None)
attrs = {"description": DESCRIPTION, "feedbackEmail": FEEDBACK_EMAIL}
if en:
    call("PATCH", f"/betaAppLocalizations/{en['id']}", {"data": {"type": "betaAppLocalizations", "id": en["id"], "attributes": attrs}})
else:
    call("POST", "/betaAppLocalizations", {"data": {"type": "betaAppLocalizations", "attributes": {"locale": "en-US", **attrs},
                                                   "relationships": {"app": {"data": {"type": "apps", "id": APP}}}}})
print("beta description: ok")

# Contact details App Review uses; no sign-in needed to use the app.
rd = call("GET", f"/apps/{APP}/betaAppReviewDetail")["data"]
call("PATCH", f"/betaAppReviewDetails/{rd['id']}", {"data": {"type": "betaAppReviewDetails", "id": rd["id"], "attributes": {
    **CONTACT, "demoAccountRequired": False,
    "notes": "No account or sign-in. Location permission is optional; a city can be picked by hand."}}})
print("review details: ok")

# Newest build.
builds = call("GET", f"/builds?filter[app]={APP}&sort=-uploadedDate&limit=1")["data"]
if not builds:
    sys.exit("No build uploaded yet.")
build = builds[0]
print("build:", build["attributes"]["version"], build["attributes"]["processingState"])
bl = call("GET", f"/builds/{build['id']}/betaBuildLocalizations")["data"]
if not any(l["attributes"]["locale"] == "en-US" for l in bl):
    call("POST", "/betaBuildLocalizations", {"data": {"type": "betaBuildLocalizations", "attributes": {"locale": "en-US", "whatsNew": WHATS_NEW},
                                                     "relationships": {"build": {"data": {"type": "builds", "id": build["id"]}}}}})

# External group with a public link.
groups = call("GET", f"/apps/{APP}/betaGroups")["data"]
g = next((x for x in groups if x["attributes"]["name"] == GROUP), None)
if not g:
    g = call("POST", "/betaGroups", {"data": {"type": "betaGroups", "attributes": {
        "name": GROUP, "publicLinkEnabled": True, "publicLinkLimitEnabled": False, "feedbackEnabled": True},
        "relationships": {"app": {"data": {"type": "apps", "id": APP}}}}})["data"]
    print("group created")
call("POST", f"/betaGroups/{g['id']}/relationships/builds", {"data": [{"type": "builds", "id": build["id"]}]}, ok=(200, 201, 204, 409))

# Send the build to TestFlight App Review, unless it already went.
state = call("GET", f"/builds/{build['id']}/betaAppReviewSubmission").get("data") or {}
if not state:
    call("POST", "/betaAppReviewSubmissions", {"data": {"type": "betaAppReviewSubmissions",
         "relationships": {"build": {"data": {"type": "builds", "id": build["id"]}}}}}, ok=(200, 201, 409))
    state = call("GET", f"/builds/{build['id']}/betaAppReviewSubmission").get("data") or {}
print("beta review:", (state.get("attributes") or {}).get("betaReviewState"))

gid = g["id"]
g = call("GET", f"/betaGroups/{gid}")["data"]["attributes"]
link = g.get("publicLink")
print("PUBLIC LINK:", link or "(not yet)")
with open(os.environ.get("GITHUB_STEP_SUMMARY", os.devnull), "a") as f:
    f.write(f"TestFlight public link: {link}\n")

# Tester numbers: people in the external group, and installs of the newest build.
testers = call("GET", f"/betaGroups/{gid}/betaTesters?limit=200&fields[betaTesters]=inviteType,state")["data"]
print("external testers:", len(testers), {t["attributes"].get("state") for t in testers})
for path in (f"/builds/{build['id']}/metrics/betaBuildUsages", f"/betaGroups/{gid}/metrics/publicLinkUsages"):
    r = S.get(API + path)
    print(path.split("/")[-1], r.status_code, r.text[:800])
