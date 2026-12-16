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

# ---- Texts of the first version's screens (five languages)
src = read("ui/theme/AppStrings.kt")
base = dict(re.findall(r'open val (\w+): String = "((?:\\.|[^"\\])*)"', src))
legacy = {"tr": {k: json.loads('"' + v + '"') for k, v in base.items()}}
for obj, code in [("EnglishStrings", "en"), ("ArabicStrings", "ar"), ("IndonesianStrings", "id"), ("UrduStrings", "ur")]:
    m = re.search(r"object " + obj + r"\s*:\s*AppStrings\(\)\s*\{(.*?)\n\}", src, re.S)
    vals = dict(legacy["tr"])
    if m:
        for k, v in re.findall(r'override val (\w+) get\(\) = "((?:\\.|[^"\\])*)"', m.group(1)):
            vals[k] = json.loads('"' + v + '"')
    legacy[code] = vals
dump("legacy_strings.json", legacy)

# ---- Hadiths in five languages
src = read("util/HadithCatalog.kt")
hadiths = {}
for code, fn in [("tr", "getTurkishHadiths"), ("en", "getEnglishHadiths"), ("ar", "getArabicHadiths"), ("id", "getIndonesianHadiths"), ("ur", "getUrduHadiths")]:
    items = find_value(src, rf"private fun {fn}\(s: AppStrings\): List<HadithModel> =")
    out = []
    for h in items:
        kw = h["kw"]
        out.append({k: kw[k] for k in ["id", "number", "arabic", "text", "narrator", "source", "categoryKey", "lesson"] if k in kw})
    hadiths[code] = out
dump("hadiths.json", hadiths)

# ---- Ilmihal in five languages
src = read("util/IlmihalCatalog.kt")
ilm = {"topics": {}, "categories": {}}
cats = find_value(src, r"fun getCategories\(lang: String\): List<String> =")["_when"]
for code, var in [("tr", "turkishTopics"), ("en", "englishTopics"), ("ar", "arabicTopics"), ("id", "indonesianTopics"), ("ur", "urduTopics")]:
    items = find_value(src, rf"private val {var}\s*=")
    ilm["topics"][code] = [{k: v for k, v in it["kw"].items()} for it in items]
    ilm["categories"][code] = cats.get(code, cats["else"])
dump("ilmihal.json", ilm)

# ---- Cevşen: the 101 chapters with reading and meaning, built exactly as CevsenCatalog.getBabs
src = read("util/CevsenCatalog.kt")
raw = [(m.group(1), json.loads('"' + m.group(2) + '"')) for m in re.finditer(r'RawCevsenItem\("(cevsen_\d+)", "((?:\\.|[^"\\])*)"\)', src)]
meanings = find_value(src, r"private fun getBabMeaning\(babNumber: Int, lang: String\): String \{\s*return")["_when"]


def body_of(fn):
    i = src.index(fn)
    j = src.index("{", i)
    depth = 0
    for k in range(j, len(src)):
        depth += src[k] == "{"
        depth -= src[k] == "}"
        if depth == 0:
            return src[j:k]


def lang_branches(text):
    """Splits `when (lang) { "en", "id" -> {...} else -> {...} }` into {lang: block}."""
    out = {}
    for m in re.finditer(r'((?:"[a-z]+"(?:,\s*)?)+|else)\s*->\s*\{', text):
        start = m.end()
        depth = 1
        k = start
        while depth:
            depth += text[k] == "{"
            depth -= text[k] == "}"
            k += 1
        block = text[start:k - 1]
        keys = re.findall(r'"([a-z]+)"', m.group(1)) or ["else"]
        for key in keys:
            out[key] = block
    return out


def two_strings(block):
    s = [json.loads('"' + x + '"') for x in re.findall(r'"((?:\\.|[^"\\])*)"', block)]
    return s[0], s[1]  # (hallisna, ajirna)


ref_read = {k: two_strings(v) for k, v in lang_branches(body_of("private fun getRefrainReading")).items() if k != "else"}
ref_mean = {k: two_strings(v) for k, v in lang_branches(body_of("private fun getRefrainMeaning")).items()}
# The Latin readings of the 101 babs (refrain excluded), as CevsenCatalog takes them from CevsenReadings (v24):
# Turkish style for "tr", scholarly style for "en" and "id"; Arabic-script languages read the Arabic itself.
readings_src = read("util/CevsenReadings.kt")


def kt_list(name):
    blk = readings_src.split(f"val {name}: List<String> = listOf(")[1].split("\n    )")[0]
    return [json.loads('"' + x + '"') for x in re.findall(r'"((?:\\.|[^"\\])*)"', blk)]


READ_TR, READ_LATIN = kt_list("turkish"), kt_list("latin")
assert len(READ_TR) == 101 and len(READ_LATIN) == 101, (len(READ_TR), len(READ_LATIN))
fmt_body = body_of("private fun formatArabicWithAyahSeparators")
special = {int(n): json.loads('"' + t + '"') for n, t in re.findall(r'if \(babNumber == (\d+)\) \{\s*return "((?:\\.|[^"\\])*)"', fmt_body)}
intro = [json.loads('"' + x + '"') for x in re.findall(r'"((?:\\.|[^"\\])*)"', fmt_body.split("introPrefixes = listOf(")[1].split(")")[0])]


def fmt_arabic(body, n):
    if n in special:
        return special[n]
    for p in intro:
        if body.startswith(p):
            rest = body[len(p):].strip().replace(" يَا ", " ۝ يَا ").replace(" يَٓا ", " ۝ يَٓا ")
            return f"{p}:\n{rest} ۝"
    return body.replace(" يَا ", " ۝ يَا ").replace(" يَٓا ", " ۝ يَٓا ") + " ۝"


# The refrain strings, the "contains" tests and the Turkish refrain readings, taken verbatim from the source.
getbabs = body_of("fun getBabs")
lit = [json.loads('"' + x + '"') for x in re.findall(r'"((?:\\.|[^"\\])*)"', getbabs)]
HALLISNA_MARK, LA_MARK = lit[0], lit[1]
REF_LA_H, REF_LA_A, REF_YA_H, REF_YA_A = lit[2], lit[3], lit[4], lit[5]
tr_block = lang_branches(body_of("private fun getRefrainReading"))["else"]
tr_lit = [json.loads('"' + x + '"') for x in re.findall(r'"((?:\\.|[^"\\])*)"', tr_block)]
# tr_lit: [startsWith-mark, la+hallisna, ya+hallisna, startsWith-mark, la+ajirna, ya+ajirna]

cevsen = {}
for code in ["tr", "en", "ar", "id", "ur"]:
    titles = legacy[code]
    out = []
    for i, (_, full) in enumerate(raw):
        n = i + 1
        hallisna = HALLISNA_MARK in full
        if LA_MARK in full:
            refrain = REF_LA_H if hallisna else REF_LA_A
        else:
            refrain = REF_YA_H if hallisna else REF_YA_A
        body = full.replace(refrain, "").strip()
        if code in ref_read and code != "else":
            rr = ref_read[code][0] if hallisna else ref_read[code][1]
        else:
            starts_la = refrain.startswith(tr_lit[0])
            rr = (tr_lit[1] if starts_la else tr_lit[2]) if hallisna else (tr_lit[4] if starts_la else tr_lit[5])
        rm = ref_mean.get(code, ref_mean["else"])
        reading = READ_TR[i] if code == "tr" else READ_LATIN[i] if code in ("en", "id") else ""
        mw = meanings.get(code, meanings["else"])["_when"]
        meaning = mw.get(str(n), mw["else"])
        title = titles["cevsenHatimeBabTitle"] if n == 101 else titles["cevsenGenericBabTitle"].replace("%d", str(n))
        out.append({"n": n, "title": title, "ar": fmt_arabic(body, n), "refAr": refrain, "read": reading,
                    "refRead": rr, "mean": meaning, "refMean": rm[0] if hallisna else rm[1]})
    cevsen[code] = out
dump("cevsen.json", cevsen)
