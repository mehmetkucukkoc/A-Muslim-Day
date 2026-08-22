import sys

en_add = '''    "FAJR_12" to TasbihatStepTranslation(
        title = "Intercessor of Ism-i Azam Supplication",
        subtitle = "Spiritual munajat invoking 38 Divine Names",
        timingBadge = "Recited after Dua",
        reading = "Sübhâneke yâ Allāh te'âleyte yâ Rahmân ecirnâ mine'n-nâr bi-'afvike yâ Rahmân...",
        meaning = "Glory be to You O Allah! Exalted are You O Rahman, protect us from the Fire with Your pardon O Rahman...",
        noteOrVirtue = ""
    ),
    "FAJR_13" to TasbihatStepTranslation(
        title = "Fajr Ashr-i Sharif (Surah Al-Hashr 20-24)",
        subtitle = "La Yestavi Ashabun-Nari... & Huwallahullevzi",
        timingBadge = "Ashr-i Sharif & Tilawah",
        reading = "Bismillâhir-Rahmânir-Rahîm.\\nLâ yestevî ashâbü'n-nâri ve ashâbü'l-cenneh...",
        meaning = "In the Name of Allah, the Most Gracious, the Most Merciful.\\nNot equal are the companions of the Fire and the companions of Paradise...",
        noteOrVirtue = "Reciting Surah Al-Hashr brings immense blessings and angelic protection."
    ),
    "FAJR_14" to TasbihatStepTranslation(
        title = "Completion with Surah Al-Fatihah",
        subtitle = "The tasbihat concludes by reciting the opening Surah of the Quran",
        timingBadge = "Conclusion & Seal",
        reading = "Bismillâhir-Rahmânir-Rahîm. (1) Al-hamdu lillâhi rabbi'l-'âlemîn...",
        meaning = "In the Name of Allah, the Most Gracious, the Most Merciful. [All] praise is [due] to Allah, Lord of the worlds...",
        noteOrVirtue = ""
    ),
    "MAGHRIB_12" to TasbihatStepTranslation(
        title = "Completion with Surah Al-Fatihah",
        subtitle = "The tasbihat concludes by reciting the opening Surah of the Quran",
        timingBadge = "Conclusion & Seal",
        reading = "Bismillâhir-Rahmânir-Rahîm. (1) Al-hamdu lillâhi rabbi'l-'âlemîn...",
        meaning = "In the Name of Allah, the Most Gracious, the Most Merciful. [All] praise is [due] to Allah, Lord of the worlds...",
        noteOrVirtue = ""
    )'''

ar_add = '''    "FAJR_12" to TasbihatStepTranslation(
        title = "دعاء الاسم الأعظم وتوسلاته",
        subtitle = "مناجاة مباركة بـ 38 اسماً من أسماء الله الحسنى",
        timingBadge = "يقرأ بعد الدعاء",
        reading = "سُبْحَانَكَ يَا اَللّٰهُ تَعَالَيْتَ يَا رَحْمَانُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمَانُ...",
        meaning = "سبحانك يا الله تعوليت يا رحمان، أجرنا من النار بعفوك يا رحمان...",
        noteOrVirtue = ""
    ),
    "FAJR_13" to TasbihatStepTranslation(
        title = "عشر الفجر الشريف (سورة الحشر 20-24)",
        subtitle = "لا يستوي أصحاب النار... وهو الله الخالق البارئ",
        timingBadge = "العشر الشريف والتلاوة",
        reading = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّح۪يمِ\\nلَا يَسْتَوِي أَصْحَابُ النَّارِ وَأَصْحَابُ الْجَنَّةِ...",
        meaning = "بسم الله الرحمن الرحيم. لا يستوي أصحاب النار وأصحاب الجنة هم الفائزون...",
        noteOrVirtue = "قراءة خواتيم سورة الحشر تحفظ العبد وتجلب البركة."
    ),
    "FAJR_14" to TasbihatStepTranslation(
        title = "الختم بسورة الفاتحة الشريفة",
        subtitle = "يختم التسبيحات بقراءة سورة الفاتحة المباركة",
        timingBadge = "الختم والتسليم",
        reading = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّح۪يمِ (١) اَلْحَمْدُ لِلّٰهِ رَبِّ الْعَالَم۪ينَ...",
        meaning = "بسم الله الرحمن الرحيم. الحمد لله رب العالمين...",
        noteOrVirtue = ""
    ),
    "MAGHRIB_12" to TasbihatStepTranslation(
        title = "الختم بسورة الفاتحة الشريفة",
        subtitle = "يختم التسبيحات بقراءة سورة الفاتحة المباركة",
        timingBadge = "الختم والتسليم",
        reading = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّح۪يمِ (١) اَلْحَمْدُ لِلّٰهِ رَبِّ الْعَالَم۪ينَ...",
        meaning = "بسم الله الرحمن الرحيم. الحمد لله رب العالمين...",
        noteOrVirtue = ""
    )'''

id_add = '''    "FAJR_12" to TasbihatStepTranslation(
        title = "Doa Ism-i Azam (38 Asmaul Husna)",
        subtitle = "Munajat penuh berkah dengan 38 Nama Allah",
        timingBadge = "Dibaca Setelah Doa",
        reading = "Sübhâneke yâ Allāh te'âleyte yâ Rahmân ecirnâ mine'n-nâr bi-'afvike yâ Rahmân...",
        meaning = "Maha Suci Engkau ya Allah! Maha Tinggi Engkau ya Rahman, lindungi kami dari api neraka dengan ampunan-Mu ya Rahman...",
        noteOrVirtue = ""
    ),
    "FAJR_13" to TasbihatStepTranslation(
        title = "Asy-Syarif Subuh (QS. Al-Hasyr 20-24)",
        subtitle = "La Yestavi Ashabun-Nari... & Huwallahullevzi",
        timingBadge = "Asy-Syarif & Tilawah",
        reading = "Bismillâhir-Rahmânir-Rahîm.\\nLâ yestevî ashâbü'n-nâri ve ashâbü'l-cenneh...",
        meaning = "Dengan nama Allah Yang Maha Pengasih, Maha Penyayang. Tidak sama penghuni-penghuni neraka dengan penghuni-penghuni surga...",
        noteOrVirtue = "Membaca akhir Surah Al-Hasyr mendatangkan perlindungan malaikat."
    ),
    "FAJR_14" to TasbihatStepTranslation(
        title = "Penutup dengan Surah Al-Fatihah",
        subtitle = "Tesbihat ditutup dengan membaca Surah Al-Fatihah",
        timingBadge = "Penutup & Khatam",
        reading = "Bismillâhir-Rahmânir-Rahîm. (1) Al-hamdu lillâhi rabbi'l-'âlemîn...",
        meaning = "Dengan nama Allah Yang Maha Pengasih, Maha Penyayang. Segala puji bagi Allah, Tuhan seluruh alam...",
        noteOrVirtue = ""
    ),
    "MAGHRIB_12" to TasbihatStepTranslation(
        title = "Penutup dengan Surah Al-Fatihah",
        subtitle = "Tesbihat ditutup dengan membaca Surah Al-Fatihah",
        timingBadge = "Penutup & Khatam",
        reading = "Bismillâhir-Rahmânir-Rahîm. (1) Al-hamdu lillâhi rabbi'l-'âlemîn...",
        meaning = "Dengan nama Allah Yang Maha Pengasih, Maha Penyayang. Segala puji bagi Allah, Tuhan seluruh alam...",
        noteOrVirtue = ""
    )'''

ur_add = '''    "FAJR_12" to TasbihatStepTranslation(
        title = "اسم اعظم اور 38 اسماء الحسنى کی دعا",
        subtitle = "38 اسمائے الٰهی کے ساتھ پرفیض مناجات",
        timingBadge = "دعا کے بعد پڑھا جاتا ہے",
        reading = "سُبْحَانَكَ يَا اَللّٰهُ تَعَالَيْتَ يَا رَحْمَانُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمَانُ...",
        meaning = "پاک ہے تو اے اللہ! بلند تر ہے تو اے رحمان، ہمیں اپنے عفو و کرم سے آگ سے بچا...",
        noteOrVirtue = ""
    ),
    "FAJR_13" to TasbihatStepTranslation(
        title = "فجر کا عشرہ شریف (سورہ الحشر 20-24)",
        subtitle = "لا يستوی اصحاب النار... اور هو الله الخالق",
        timingBadge = "عشرہ شریف اور تلاوت",
        reading = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّح۪يمِ\\nلَا يَسْتَوِي أَصْحَابُ النَّارِ وَأَصْحَابُ الْجَنَّةِ...",
        meaning = "شروع اللہ کے نام سے جو بڑا مہربان نہایت رحم والا ہے۔ آگ والے اور جنت والے برابر نہیں...",
        noteOrVirtue = "سورہ الحشر کی آخری آیات پڑھنا روحانی حفاظت کا ذریعہ ہے۔"
    ),
    "FAJR_14" to TasbihatStepTranslation(
        title = "سورہ فاتحہ کے ساتھ اختتام",
        subtitle = "تسبیحات کا اختتام سورہ فاتحہ کی تلاوت سے ہوتا ہے",
        timingBadge = "اختتام اور مہر",
        reading = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّح۪يمِ (١) اَلْحَمْدُ لِلّٰهِ رَبِّ الْعَالَم۪ينَ...",
        meaning = "شروع اللہ کے نام سے جو بڑا مہربان نہایت رحم والا ہے۔ سب تعریفیں اللہ کے لیے ہیں جو تمام جہانوں کا رب ہے...",
        noteOrVirtue = ""
    ),
    "MAGHRIB_12" to TasbihatStepTranslation(
        title = "سورہ فاتحہ کے ساتھ اختتام",
        subtitle = "تسبیحات کا اختتام سورہ فاتحہ کی تلاوت سے ہوتا ہے",
        timingBadge = "اختتام اور مہر",
        reading = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّح۪يمِ (١) اَلْحَمْدُ لِلّٰهِ رَبِّ الْعَالَم۪ينَ...",
        meaning = "شروع اللہ کے نام سے جو بڑا مہربان نہایت رحم والا ہے۔ سب تعریفیں اللہ کے لیے ہیں جو تمام جہانوں کا رب ہے...",
        noteOrVirtue = ""
    )'''

def add_missing(fpath, extra_entries):
    with open(fpath, "r") as f:
        content = f.read()
    if "FAJR_12" in content:
        print(fpath, "already has FAJR_12")
        return
    idx = content.rfind(")")
    if idx != -1:
        new_content = content[:idx] + ",\n" + extra_entries + "\n" + content[idx:]
        with open(fpath, "w") as f:
            f.write(new_content)
        print("Successfully updated", fpath)

add_missing("app/src/main/java/com/example/ui/theme/PrayerTasbihatTranslationsEn.kt", en_add)
add_missing("app/src/main/java/com/example/ui/theme/PrayerTasbihatTranslationsAr.kt", ar_add)
add_missing("app/src/main/java/com/example/ui/theme/PrayerTasbihatTranslationsId.kt", id_add)
add_missing("app/src/main/java/com/example/ui/theme/PrayerTasbihatTranslationsUr.kt", ur_add)
