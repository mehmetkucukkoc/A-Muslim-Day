#!/usr/bin/env python3
"""Exports the content catalogs of the Android app (Kotlin data) to JSON for the iPhone app.

    gen_content.py <repo root> <output dir>

Run it again whenever a catalog changes on Android; the iPhone app reads only these JSON files,
so both apps show exactly the same texts, references and numbers.
"""
import json
import os
import re
import sys

sys.path.insert(0, os.path.dirname(__file__))
from kotlin_data import find_value, tokenize, Parser  # noqa: E402

ROOT = sys.argv[1]
OUT = sys.argv[2]
JAVA = os.path.join(ROOT, "app/src/main/java/com/example")
os.makedirs(OUT, exist_ok=True)


def read(rel):
    with open(os.path.join(JAVA, rel), encoding="utf-8") as f:
        return f.read()


def dump(name, data):
    with open(os.path.join(OUT, name), "w", encoding="utf-8") as f:
        json.dump(data, f, ensure_ascii=False, separators=(",", ":"))
    print(f"{name}: {os.path.getsize(os.path.join(OUT, name))} bytes")


def call_args(c):
    return c["args"], c["kw"]


# ---- Surah names in five languages
src = read("util/QuranTranslations.kt")
info = {}
for lang, var in [("tr", "turkishSurahs"), ("en", "englishSurahs"), ("ar", "arabicSurahs"), ("id", "indonesianSurahs"), ("ur", "urduSurahs")]:
    m = find_value(src, rf"val {var}\s*:[^=]*=")
    info[lang] = {k: v["args"][1:4] for k, v in m.items()}
dump("surah_info.json", info)

# ---- Sample transliterations and notes from the Qur'an catalog
src = read("util/QuranCatalog.kt")
surahs = find_value(src, r"val all114SurahsInfo\s*:[^=]*=")
readings = {}
for s in surahs:
    a, _ = call_args(s)
    for v in a[9]:
        va, _ = call_args(v)
        readings[f"{a[0]}:{va[0]}"] = {"read": va[2], "note": va[4] if len(va) > 4 else ""}
dump("quran_readings.json", readings)

# ---- Thematic index
src = read("util/QuranTopicsData.kt")
topics = []
for t in find_value(src, r"val topics\s*="):
    _, kw = call_args(t)
    topics.append({"id": kw["id"], "tr": kw["titleTr"], "en": kw["titleEn"],
                   "verses": [[call_args(v)[0][0], call_args(v)[0][1]] for v in kw["verses"]]})
dump("topics.json", topics)

# ---- 99 Names
src = read("util/EsmaulHusnaCatalog.kt")
names = []
for e in find_value(src, r"val names\s*="):
    a, _ = call_args(e)
    names.append({"id": a[0], "name": a[1], "arabic": a[2], "tr": a[3], "count": a[4]})
esma = {"names": names}
for lang, f, var in [("en", "EsmaulHusnaTranslationsEn.kt", "englishEsmaTranslations"), ("ar", "EsmaulHusnaTranslationsAr.kt", None),
                     ("id", "EsmaulHusnaTranslationsId.kt", None), ("ur", "EsmaulHusnaTranslationsUr.kt", None)]:
    s = read("ui/theme/" + f)
    esma[lang] = {str(k): v for k, v in find_value(s, r"val \w+\s*(?::[^=]*)?=\s*").items()}
dump("esma.json", esma)

# ---- Qur'anic snippets (verse of the day, du'as)
src = read("core/content/QuranSnippets.kt")
snip = {}
for var in ["arabic", "duaArabic", "turkish", "surahNames"]:
    try:
        snip[var] = find_value(src, rf"val {var}\s*:[^=]*=")
    except KeyError:
        pass
dump("snippets.json", snip)

# ---- Remembrances and du'as
src = read("core/content/Adhkar.kt")
arabic = snip["arabic"]
dua_ar = snip.get("duaArabic", {})


def resolve(x):
    if isinstance(x, dict):
        if "_call" in x:
            name = x["_call"]
            a = [resolve(v) for v in x["args"]]
            if name == "quran":
                return " ۝ ".join(arabic.get(k, "") for k in a)
            if name == "quranDua":
                return dua_ar.get(a[0]) or arabic.get(a[0], "")
            if name.startswith("Source."):
                return {"src": name.split(".")[1], "ref": a[0]}
            if name == "Dhikr":
                kw = {k: resolve(v) for k, v in x["kw"].items()}
                keys = ["id", "arabic", "translit", "meaning", "count", "sources", "note"]
                d = dict(zip(keys, a))
                for k, v in kw.items():
                    d[{"transliteration": "translit"}.get(k, k)] = v
                return d
            return {"_call": name, "args": a}
        if "_name" in x:
            n = x["_name"]
            if n.startswith("R.string."):
                return n[len("R.string."):]
            if n.startswith("TimeOfDay.") or n.startswith("DuaGroup."):
                return n.split(".")[1]
            return {"_ref": n}
        if "_plus" in x:
            parts = [resolve(v) for v in x["_plus"]]
            if all(isinstance(p, str) for p in parts):
                return "".join(parts)
            return {"_plus": parts}
        return {k: resolve(v) for k, v in x.items()}
    if isinstance(x, list):
        return [resolve(v) for v in x]
    return x


defs = {}
for m in re.finditer(r"(?:private )?val (\w+)(?:\s*:\s*[\w<>]+)?\s*(?:get\(\)\s*)?=", src):
    var = m.group(1)
    toks = tokenize(src[m.end():])
    try:
        defs[var] = resolve(Parser(toks).expr())
    except Exception as e:  # function bodies etc.
        pass


def flatten(v):
    """Turns references to other vals into their values."""
    if isinstance(v, dict) and "_ref" in v:
        return flatten(defs[v["_ref"]])
    if isinstance(v, dict) and "_plus" in v:
        out = []
        for p in v["_plus"]:
            f = flatten(p)
            out += f if isinstance(f, list) else [f]
        return out
    if isinstance(v, list):
        out = []
        for p in v:
            f = flatten(p)
            out.append(f)
        return out
    return v


adhkar = {}
for var in ["AFTER_PRAYER", "LA_ILAHA", "TASBIH", "MORNING_EVENING", "DUAS",
            "TSB_ISTIGHFAR", "TSB_SALAM", "TSB_KURSI", "TSB_SUBHANALLAH", "TSB_ALHAMDULILLAH",
            "TSB_ALLAHUAKBAR", "TSB_TAHLIL", "TSB_TAHLIL10", "TSB_QULS"]:
    adhkar[var] = flatten(defs[var])
dump("adhkar.json", adhkar)
