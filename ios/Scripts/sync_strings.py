#!/usr/bin/env python3
"""Turns the Android string resources into iOS Localizable.strings files.

    sync_strings.py <android res dir> <output dir>

The Android app is the single source of every text in ten languages; this runs at build time so
the iPhone app always ships the same wording. Android placeholders (%1$s, %d, %%) become their
iOS equivalents (%1$@, %d, %%). A <string-array> becomes numbered keys: name_0, name_1, ...
"""
import os
import re
import sys
import xml.etree.ElementTree as ET

# Android resource folder suffix -> iOS language folder.
LANGS = {
    "": "en", "-tr": "tr", "-ar": "ar", "-ur": "ur", "-in": "id",
    "-bn": "bn", "-fa": "fa", "-ms": "ms", "-fr": "fr", "-ru": "ru",
}
FILES = ["core_strings.xml", "strings.xml"]


def android_unescape(s: str) -> str:
    s = s.strip()
    if len(s) >= 2 and s[0] == '"' and s[-1] == '"':
        s = s[1:-1]
    out = []
    i = 0
    while i < len(s):
        c = s[i]
        if c == "\\" and i + 1 < len(s):
            n = s[i + 1]
            out.append({"n": "\n", "t": "\t", "'": "'", '"': '"', "\\": "\\", "@": "@", "?": "?"}.get(n, n))
            i += 2
            continue
        out.append(c)
        i += 1
    return "".join(out)


def to_ios_format(s: str) -> str:
    # %1$s -> %1$@ ; %s -> %@ (Android strings are Java format strings).
    s = re.sub(r"%(\d+\$)?s", lambda m: "%" + (m.group(1) or "") + "@", s)
    return s


def ios_escape(s: str) -> str:
    return s.replace("\\", "\\\\").replace('"', '\\"').replace("\n", "\\n").replace("\t", "\\t")


def text_of(el) -> str:
    # Keeps inline markup (rare) as plain text.
    return "".join(el.itertext())


def read_values(path):
    entries = {}
    if not os.path.exists(path):
        return entries
    root = ET.parse(path).getroot()
    for el in root:
        name = el.get("name")
        if not name or el.get("translatable") == "false" and False:
            continue
        if el.tag == "string":
            entries[name] = to_ios_format(android_unescape(text_of(el)))
        elif el.tag == "string-array":
            for i, item in enumerate(el.findall("item")):
                entries[f"{name}_{i}"] = to_ios_format(android_unescape(text_of(item)))
        elif el.tag == "plurals":
            for item in el.findall("item"):
                entries[f"{name}_{item.get('quantity')}"] = to_ios_format(android_unescape(text_of(item)))
    return entries


def main():
    res, out = sys.argv[1], sys.argv[2]
    base = {}
    for f in FILES:
        base.update(read_values(os.path.join(res, "values", f)))
    for suffix, code in LANGS.items():
        values = dict(base)  # English fills any gap, as on Android.
        if suffix:
            for f in FILES:
                values.update(read_values(os.path.join(res, "values" + suffix, f)))
        folder = os.path.join(out, code + ".lproj")
        os.makedirs(folder, exist_ok=True)
        with open(os.path.join(folder, "Localizable.strings"), "w", encoding="utf-8") as fh:
            for k in sorted(values):
                fh.write(f'"{k}" = "{ios_escape(values[k])}";\n')
    print(f"Synced {len(base)} strings into {len(LANGS)} languages")


if __name__ == "__main__":
    main()
