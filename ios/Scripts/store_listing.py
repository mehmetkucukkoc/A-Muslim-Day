#!/usr/bin/env python3
"""Fills the App Store listing of version 1.0 through the App Store Connect API (safe to run again).

Sets: categories, age rating (4+), content rights, the name / subtitle / privacy policy URL of every
language, the description / keywords / promotional text / support URL of every language, copyright and
the App Review contact. Reads the texts from ios/AppStore/<locale>/. Never submits anything for review.
Env: ASC_KEY_ID, ASC_ISSUER_ID, ASC_KEY_P8, APP_ID.
"""
import json, os, sys, time
import jwt, requests

API = "https://api.appstoreconnect.apple.com/v1"
APP = os.environ["APP_ID"]
ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "AppStore")
VERSION = "1.0"
PRIVACY_URL = "https://sites.google.com/view/mslmannbirgngizlilikpolitikas/home"
SUPPORT_URL = PRIVACY_URL
COPYRIGHT = "2026 Mehmet Küçükkoç"
CONTACT = {"contactFirstName": "Mehmet", "contactLastName": "Kucukkoc",
           "contactPhone": "+905421422436", "contactEmail": "mhmtkckkc@icloud.com"}
REVIEW_NOTES = """Purpose and audience: A Muslim's Day is a free daily companion for Muslims. It plans the day around the five daily prayers: prayer times for the user's city, the sunnah and voluntary prayers around them, reminders, morning and evening adhkar, the Qur'an with recitation audio, a dhikr counter, qibla and fasting days, in 10 languages.

Setup and main features: No account or sign-in. On first launch the user picks a language and either allows location or chooses a city by hand (location is optional). Today shows the day's prayers and reminders; Qur'an lists the surahs with audio; Dhikr has the counter and adhkar; Tools has qibla, calendar and more; Settings holds calculation method, madhhab, notifications and backup. No credentials or sample files needed.

External services: AlAdhan API (prayer time data), Ezan Vakti / emushaf.net (Diyanet prayer times for Turkey), Al Quran Cloud (Qur'an text), EveryAyah (recitation audio), Apple Core Location and MapKit (optional location, city search). No authentication, payments, analytics, ads or AI services. No personal data is collected.

Regional differences: The app works the same in all regions; only the default calculation method follows the user's country and can be changed in Settings.

Regulated industry / protected material: Not a regulated industry. Qur'an text and recitations come from the public sources above, which allow free non-commercial use.

In-App Purchases: None. The app is completely free, with no subscriptions, paid features or ads."""
FAILED = []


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


def step(name, fn):
    try:
        fn()
        print(f"{name}: ok")
    except Exception as e:  # keep going, report at the end
        print(f"{name}: FAILED\n{e}")
        FAILED.append(name)


def text(locale, name):
    p = os.path.join(ROOT, locale, name + ".txt")
    return open(p, encoding="utf-8").read().strip() if os.path.exists(p) else None


LOCALES = sorted(d for d in os.listdir(ROOT) if os.path.isdir(os.path.join(ROOT, d)))

# The app info that is still editable (the one not yet live).
infos = call("GET", f"/apps/{APP}/appInfos")["data"]
info = next((i for i in infos if i["attributes"].get("appStoreState") != "READY_FOR_SALE"), infos[0])
INFO = info["id"]


def categories():
    call("PATCH", f"/appInfos/{INFO}", {"data": {"type": "appInfos", "id": INFO, "relationships": {
        "primaryCategory": {"data": {"type": "appCategories", "id": "LIFESTYLE"}},
        "secondaryCategory": {"data": {"type": "appCategories", "id": "REFERENCE"}}}}})


def age_rating():
    d = call("GET", f"/appInfos/{INFO}/ageRatingDeclaration")["data"]
    print("age rating fields:", json.dumps(d["attributes"]))
    attrs = {}
    for k, v in d["attributes"].items():
        if k in ("kidsAgeBand", "ageRatingOverride", "ageRatingOverrideV2", "koreaAgeRatingOverride", "developerAgeRatingInfoUrl",
                 "gracRatingClassificationNumber"):
            continue
        if isinstance(v, bool) or k in ("gambling", "unrestrictedWebAccess", "lootBox", "messagingAndChat",
                                        "parentalControls", "ageAssurance", "userGeneratedContent", "advertising",
                                        "healthOrWellnessTopics", "seventeenPlus", "gamblingAndContests",
                                        "datingAndRelationships", "sharedLocation", "socialMedia",
                                        "socialMediaAgeRestricted"):
            attrs[k] = False
        else:
            attrs[k] = "NONE"
    call("PATCH", f"/ageRatingDeclarations/{d['id']}", {"data": {"type": "ageRatingDeclarations", "id": d["id"], "attributes": attrs}})


def content_rights():
    # The Qur'an text (Tanzil) and recitations (EveryAyah) are third-party content the app may use.
    call("PATCH", f"/apps/{APP}", {"data": {"type": "apps", "id": APP, "attributes": {
        "contentRightsDeclaration": "USES_THIRD_PARTY_CONTENT"}}})


def info_localizations():
    have = {l["attributes"]["locale"]: l["id"] for l in call("GET", f"/appInfos/{INFO}/appInfoLocalizations")["data"]}
    for loc in LOCALES:
        attrs = {"name": text(loc, "name"), "subtitle": text(loc, "subtitle"), "privacyPolicyUrl": PRIVACY_URL}
        try:
            try:
                save_info(loc, have, attrs)
            except RuntimeError as e:
                if "DUPLICATE" not in str(e):
                    raise
                # The name is taken in this language: use the English name there.
                attrs["name"] = text("en-US", "name")
                save_info(loc, have, attrs)
            print(f"  app info {loc}: ok ({attrs['name']})")
        except Exception as e:
            print(f"  app info {loc}: FAILED\n{e}")
            FAILED.append(f"app info {loc}")


def save_info(loc, have, attrs):
    if loc in have:
        call("PATCH", f"/appInfoLocalizations/{have[loc]}", {"data": {"type": "appInfoLocalizations", "id": have[loc], "attributes": attrs}})
    else:
        call("POST", "/appInfoLocalizations", {"data": {"type": "appInfoLocalizations", "attributes": {"locale": loc, **attrs},
                                                        "relationships": {"appInfo": {"data": {"type": "appInfos", "id": INFO}}}}})


versions = call("GET", f"/apps/{APP}/appStoreVersions?filter[platform]=IOS&filter[versionString]={VERSION}")["data"]
if not versions:
    sys.exit(f"No iOS version {VERSION} found.")
VER = versions[0]["id"]


def version_attrs():
    call("PATCH", f"/appStoreVersions/{VER}", {"data": {"type": "appStoreVersions", "id": VER, "attributes": {
        "copyright": COPYRIGHT, "releaseType": "MANUAL"}}})


def version_localizations():
    have = {l["attributes"]["locale"]: l["id"] for l in call("GET", f"/appStoreVersions/{VER}/appStoreVersionLocalizations")["data"]}
    for loc in LOCALES:
        attrs = {"description": text(loc, "description"), "keywords": text(loc, "keywords"),
                 "promotionalText": text(loc, "promotional_text"), "supportUrl": SUPPORT_URL}
        try:
            if loc in have:
                call("PATCH", f"/appStoreVersionLocalizations/{have[loc]}", {"data": {"type": "appStoreVersionLocalizations", "id": have[loc], "attributes": attrs}})
            else:
                call("POST", "/appStoreVersionLocalizations", {"data": {"type": "appStoreVersionLocalizations", "attributes": {"locale": loc, **attrs},
                                                                        "relationships": {"appStoreVersion": {"data": {"type": "appStoreVersions", "id": VER}}}}})
            print(f"  version {loc}: ok")
        except Exception as e:
            print(f"  version {loc}: FAILED\n{e}")
            FAILED.append(f"version {loc}")


def review_detail():
    attrs = {**CONTACT, "demoAccountRequired": False, "notes": REVIEW_NOTES}
    r = S.get(API + f"/appStoreVersions/{VER}/appStoreReviewDetail")
    d = r.json().get("data") if r.status_code == 200 else None
    if d:
        call("PATCH", f"/appStoreReviewDetails/{d['id']}", {"data": {"type": "appStoreReviewDetails", "id": d["id"], "attributes": attrs}})
    else:
        call("POST", "/appStoreReviewDetails", {"data": {"type": "appStoreReviewDetails", "attributes": attrs,
                                                         "relationships": {"appStoreVersion": {"data": {"type": "appStoreVersions", "id": VER}}}}})


step("categories", categories)
step("age rating", age_rating)
step("content rights", content_rights)
step("app info languages", info_localizations)
step("version copyright", version_attrs)
step("version languages", version_localizations)
step("review contact", review_detail)

print("\nFAILED: " + ", ".join(FAILED) if FAILED else "\nAll done.")
sys.exit(1 if FAILED else 0)
