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
    # The iPhone app never names another store (App Store Review Guideline 2.3.10).
    s = s.replace("Google Play", "App Store")
    return s


# On iPhone the phone's own backup is iCloud, not Android/Google: the last sentence of this text
# is replaced in every language.
IOS_BACKUP_SENTENCE = {
    "en": "If your iPhone backup is turned on, iCloud may keep a copy in your Apple account, where only you can reach it.",
    "tr": "iPhone yedeklemen açıksa iCloud bir kopyasını Apple hesabında tutabilir; ona yalnızca sen erişebilirsin.",
    "ar": "إذا كان النسخ الاحتياطي لجهاز iPhone مفعّلًا، فقد يحتفظ iCloud بنسخة في حسابك على Apple لا يصل إليها غيرك.",
    "ur": "اگر آپ کے iPhone کا بیک اپ آن ہو تو iCloud آپ کے Apple اکاؤنٹ میں ایک نقل رکھ سکتا ہے جس تک صرف آپ کی رسائی ہوتی ہے۔",
    "id": "Jika pencadangan iPhone aktif, iCloud dapat menyimpan salinan di akun Apple Anda, yang hanya bisa Anda akses.",
    "bn": "আপনার iPhone-এর ব্যাকআপ চালু থাকলে iCloud আপনার Apple অ্যাকাউন্টে একটি কপি রাখতে পারে, যা শুধু আপনিই দেখতে পারেন।",
    "fa": "اگر پشتیبان‌گیری iPhone روشن باشد، iCloud ممکن است نسخه‌ای در حساب Apple شما نگه دارد که فقط خودتان به آن دسترسی دارید.",
    "ms": "Jika sandaran iPhone dihidupkan, iCloud mungkin menyimpan salinan dalam akaun Apple anda yang hanya anda boleh akses.",
    "fr": "Si la sauvegarde de votre iPhone est activée, iCloud peut en garder une copie dans votre compte Apple, accessible à vous seul.",
    "ru": "Если включено резервное копирование iPhone, iCloud может хранить копию в вашей учётной записи Apple, доступную только вам.",
}


def ios_overrides(code, values):
    v = values.get("promise_device_body")
    if v and ("Android" in v or "Google" in v or "أندرويد" in v or "অ্যান্ড্রয়েড" in v or "اندروید" in v or "اینڈرائیڈ" in v):
        parts = re.split(r"(?<=[.!?۔।])\s+", v.strip())
        values["promise_device_body"] = " ".join(parts[:-1] + [IOS_BACKUP_SENTENCE[code]])


# Texts only the iPhone needs: the location permission question shown by iOS.
INFO_PLIST = {
    "en": "Your location is used on this phone to calculate prayer times and the Qibla direction. Only a rounded location (about 1 km) is sent to the prayer-time service.",
    "tr": "Konumunuz bu telefonda namaz vakitlerini ve kıble yönünü hesaplamak için kullanılır. Vakit servisine yalnızca yuvarlanmış bir konum (yaklaşık 1 km) gönderilir.",
    "ar": "يُستخدم موقعك على هذا الهاتف لحساب مواقيت الصلاة واتجاه القبلة. لا يُرسل إلى خدمة المواقيت إلا موقع تقريبي (نحو 1 كم).",
    "ur": "آپ کا مقام اسی فون پر نماز کے اوقات اور قبلہ کی سمت معلوم کرنے کے لیے استعمال ہوتا ہے۔ اوقات کی سروس کو صرف تقریبی مقام (تقریباً 1 کلومیٹر) بھیجا جاتا ہے۔",
    "id": "Lokasi Anda dipakai di ponsel ini untuk menghitung waktu salat dan arah kiblat. Hanya lokasi yang dibulatkan (sekitar 1 km) yang dikirim ke layanan waktu salat.",
    "bn": "নামাজের সময় ও কিবলার দিক নির্ণয়ের জন্য আপনার অবস্থান এই ফোনেই ব্যবহৃত হয়। সময়সূচি পরিষেবায় শুধু আনুমানিক অবস্থান (প্রায় ১ কিমি) পাঠানো হয়।",
    "fa": "موقعیت شما در همین گوشی برای محاسبهٔ اوقات نماز و جهت قبله به کار می‌رود. تنها موقعیتی تقریبی (حدود ۱ کیلومتر) به سرویس اوقات فرستاده می‌شود.",
    "ms": "Lokasi anda digunakan pada telefon ini untuk mengira waktu solat dan arah kiblat. Hanya lokasi yang dibundarkan (kira-kira 1 km) dihantar kepada perkhidmatan waktu solat.",
    "fr": "Votre position sert sur ce téléphone à calculer les heures de prière et la direction de la qibla. Seule une position arrondie (environ 1 km) est envoyée au service des horaires.",
    "ru": "Ваше местоположение используется на этом телефоне для расчёта времени намаза и направления киблы. В службу расписания отправляется только округлённое местоположение (около 1 км).",
}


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
        ios_overrides(code, values)
        folder = os.path.join(out, code + ".lproj")
        os.makedirs(folder, exist_ok=True)
        with open(os.path.join(folder, "Localizable.strings"), "w", encoding="utf-8") as fh:
            for k in sorted(values):
                fh.write(f'"{k}" = "{ios_escape(values[k])}";\n')
        with open(os.path.join(folder, "InfoPlist.strings"), "w", encoding="utf-8") as fh:
            fh.write(f'"NSLocationWhenInUseUsageDescription" = "{ios_escape(INFO_PLIST[code])}";\n')
            display = ios_escape(values.get("intro_app_name", "A Muslim's Day"))
            fh.write('"CFBundleDisplayName" = "' + display + '";\n')
    print(f"Synced {len(base)} strings into {len(LANGS)} languages")


if __name__ == "__main__":
    main()
