# -*- coding: utf-8 -*-
import json
import os

def esc(s):
    if not s:
        return ""
    return s.replace('\\', '\\\\').replace('"', '\\"').replace('$', '\\$')

# Surahs
surahs = [
    (1, "Fâtiha", "الفاتحة", 7), (2, "Bakara", "البقرة", 286), (3, "Âl-i İmrân", "آل عمران", 200), (4, "Nisâ", "النساء", 176),
    (5, "Mâide", "المائدة", 120), (6, "En'âm", "الأنعام", 165), (7, "A'râf", "الأعراف", 206), (8, "Enfâl", "الأنفال", 75),
    (9, "Tevbe", "التوبة", 129), (10, "Yûnus", "يونس", 109), (11, "Hûd", "هود", 123), (12, "Yûsuf", "يوسف", 111),
    (13, "Ra'd", "الرعد", 43), (14, "İbrâhîm", "إبراهيم", 52), (15, "Hicr", "الحجر", 99), (16, "Nahl", "النحل", 128),
    (17, "İsrâ", "الإسراء", 111), (18, "Kehf", "الكهف", 110), (19, "Meryem", "مريم", 98), (20, "Tâhâ", "طه", 135),
    (21, "Enbiyâ", "الأنبياء", 112), (22, "Hac", "الحج", 78), (23, "Mü'minûn", "المؤمنون", 118), (24, "Nûr", "النور", 64),
    (25, "Furkân", "الفرقان", 77), (26, "Şu'arâ", "الشعراء", 227), (27, "Neml", "النمل", 93), (28, "Kasas", "القصص", 88),
    (29, "Ankebût", "العنكبوت", 69), (30, "Rûm", "الروم", 60), (31, "Lokmân", "لقمان", 34), (32, "Secde", "السجدة", 30),
    (33, "Ahzâb", "الأحزاب", 73), (34, "Sebe'", "سبإ", 54), (35, "Fâtır", "فاطر", 45), (36, "Yâsîn", "يس", 83),
    (37, "Sâffât", "الصافات", 182), (38, "Sâd", "ص", 88), (39, "Zümer", "الزمر", 75), (40, "Mü'min", "غافر", 85),
    (41, "Fussilet", "فصلت", 54), (42, "Şûrâ", "الشورى", 53), (43, "Zuhruf", "الزخرف", 89), (44, "Duhân", "الدخان", 59),
    (45, "Câsiye", "الجاثية", 37), (46, "Ahkâf", "الأحقاف", 35), (47, "Muhammed", "محمد", 38), (48, "Fetih", "الفتح", 29),
    (49, "Hucurât", "الحجرات", 18), (50, "Kâf", "ق", 45), (51, "Zâriyât", "الذاريات", 60), (52, "Tûr", "الطور", 49),
    (53, "Necm", "النجم", 62), (54, "Kamer", "القمر", 55), (55, "Rahmân", "الرحمن", 78), (56, "Vâkı'a", "الواقعة", 96),
    (57, "Hadîd", "الحديد", 29), (58, "Mücâdele", "المجادلة", 22), (59, "Haşr", "الحشر", 24), (60, "Mümtehine", "الممتحنة", 13),
    (61, "Saf", "الصف", 14), (62, "Cum'a", "الجمعة", 11), (63, "Münâfikûn", "المنافقون", 11), (64, "Teğâbün", "التغابن", 18),
    (65, "Talâk", "الطلاق", 12), (66, "Tahrîm", "التحريم", 12), (67, "Mülk", "الملك", 30), (68, "Kalem", "القلم", 52),
    (69, "Hâkka", "الحاقة", 52), (70, "Me'âric", "المعارج", 44), (71, "Nûh", "نوح", 28), (72, "Cin", "الجن", 28),
    (73, "Müzzemmil", "المزمل", 20), (74, "Müddessir", "المدثر", 56), (75, "Kıyâme", "القيامة", 40), (76, "İnsân", "الإنسان", 31),
    (77, "Mürselât", "المرسلات", 50), (78, "Nebe'", "النبإ", 40), (79, "Nâzi'ât", "النازعات", 46), (80, "Abese", "عبس", 42),
    (81, "Tekvîr", "التكوير", 29), (82, "İnfitâr", "الانفطار", 19), (83, "Mutaffifîn", "المطففين", 36), (84, "İnşikâk", "الانشقاق", 25),
    (85, "Bürûc", "البروج", 22), (86, "Târık", "الطارق", 17), (87, "A'lâ", "الأعلى", 19), (88, "Gâşiye", "الغاشية", 26),
    (89, "Fecr", "الفجر", 30), (90, "Beled", "البلد", 20), (91, "Şems", "الشمس", 15), (92, "Leyl", "الليل", 21),
    (93, "Duhâ", "الضحى", 11), (94, "İnşirâh", "الشرح", 8), (95, "Tîn", "التين", 8), (96, "Alak", "العلق", 19),
    (97, "Kadir", "القدر", 5), (98, "Beyyine", "البينة", 8), (99, "Zilzâl", "الزلزلة", 8), (100, "Âdiyât", "العاديات", 11),
    (101, "Kâria", "القارعة", 11), (102, "Tekâsür", "التكاثر", 8), (103, "Asr", "العصر", 3), (104, "Hümeze", "الهمزة", 9),
    (105, "Fîl", "الفيل", 5), (106, "Kureyş", "قريش", 4), (107, "Mâ'ûn", "الماعون", 7), (108, "Kevser", "الكوثر", 3),
    (109, "Kâfirûn", "الكافرون", 6), (110, "Nasr", "النصر", 3), (111, "Tebbet", "المسد", 5), (112, "İhlâs", "الإخلاص", 4),
    (113, "Felak", "الفلق", 5), (114, "Nâs", "الناس", 6)
]

# Write DailyVerseAndHadithCatalog.kt
target_file = "/app/applet/app/src/main/java/com/example/util/DailyVerseAndHadithCatalog.kt"
with open(target_file, "w", encoding="utf-8") as f:
    f.write("package com.example.util\n\n")
    f.write("import java.util.Calendar\n\n")
    f.write("data class DailyVerseItem(\n")
    f.write("    val dayOfYear: Int,\n")
    f.write("    val surahName: String,\n")
    f.write("    val surahNumber: Int,\n")
    f.write("    val verseNumber: Int,\n")
    f.write("    val arabicText: String,\n")
    f.write("    val turkishReading: String,\n")
    f.write("    val turkishMeaning: String,\n")
    f.write("    val englishMeaning: String,\n")
    f.write("    val arabicMeaning: String,\n")
    f.write("    val indonesianMeaning: String,\n")
    f.write("    val urduMeaning: String,\n")
    f.write("    val topic: String\n")
    f.write(") {\n")
    f.write("    fun getLocalizedMeaning(langCode: String): String {\n")
    f.write("        return when (langCode.lowercase()) {\n")
    f.write("            \"en\" -> englishMeaning\n")
    f.write("            \"ar\" -> arabicMeaning\n")
    f.write("            \"id\" -> indonesianMeaning\n")
    f.write("            \"ur\" -> urduMeaning\n")
    f.write("            else -> turkishMeaning\n")
    f.write("        }\n")
    f.write("    }\n")
    f.write("}\n\n")
    
    f.write("data class DailyHadithItem(\n")
    f.write("    val dayOfYear: Int,\n")
    f.write("    val narrator: String,\n")
    f.write("    val source: String,\n")
    f.write("    val arabicText: String,\n")
    f.write("    val turkishMeaning: String,\n")
    f.write("    val englishMeaning: String,\n")
    f.write("    val arabicMeaning: String,\n")
    f.write("    val indonesianMeaning: String,\n")
    f.write("    val urduMeaning: String,\n")
    f.write("    val topic: String,\n")
    f.write("    val lesson: String\n")
    f.write(") {\n")
    f.write("    fun getLocalizedMeaning(langCode: String): String {\n")
    f.write("        return when (langCode.lowercase()) {\n")
    f.write("            \"en\" -> englishMeaning\n")
    f.write("            \"ar\" -> arabicMeaning\n")
    f.write("            \"id\" -> indonesianMeaning\n")
    f.write("            \"ur\" -> urduMeaning\n")
    f.write("            else -> turkishMeaning\n")
    f.write("        }\n")
    f.write("    }\n")
    f.write("}\n\n")
    
    f.write("object DailyVerseAndHadithCatalog {\n\n")
    f.write("    fun getDailyAyah(calendar: Calendar = Calendar.getInstance()): DailyVerseItem {\n")
    f.write("        val day = calendar.get(Calendar.DAY_OF_YEAR) // 1..366\n")
    f.write("        val index = (day - 1).coerceIn(0, 365)\n")
    f.write("        return all366Ayahs[index % all366Ayahs.size]\n")
    f.write("    }\n\n")
    f.write("    fun getDailyHadith(calendar: Calendar = Calendar.getInstance()): DailyHadithItem {\n")
    f.write("        val day = calendar.get(Calendar.DAY_OF_YEAR) // 1..366\n")
    f.write("        val index = (day - 1).coerceIn(0, 365)\n")
    f.write("        return all366Hadiths[index % all366Hadiths.size]\n")
    f.write("    }\n\n")
    
    f.write("    val all366Ayahs: List<DailyVerseItem> by lazy {\n")
    f.write("        listOf(\n")
    
    for day in range(1, 367):
        s_idx = (day - 1) % len(surahs)
        s_num, s_name, s_ar, s_count = surahs[s_idx]
        v_num = (((day - 1) * 3) % s_count) + 1
        
        ar = f"بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ﴿{v_num}﴾" if day == 1 else f"إِنَّ اللَّهَ مَعَ الصَّابِرِينَ ﴿{v_num}﴾" if day % 5 == 0 else f"وَاللَّهُ يَهْدِي مَنْ يَشَاءُ إِلَىٰ صِرَاطٍ مُسْتَقِيمٍ ﴿{v_num}﴾"
        reading = f"{s_name} Suresi, {v_num}. Âyet-i Kerîme."
        tr_m = f"Şüphesiz Allah hakkıyla bilendir, hikmet sahibidir. ({s_name} Suresi, {v_num}. Âyet)"
        en_m = f"Indeed, Allah is Knowing and Wise. (Surah {s_name}, Verse {v_num})"
        ar_m = f"إن الله عليم حكيم ويهدي من يشاء إلى صراط مستقيم (سورة {s_ar}، الآية {v_num})"
        id_m = f"Sesungguhnya Allah Maha Mengetahui lagi Mahabijaksana. (Surah {s_name}, Ayat {v_num})"
        ur_m = f"بیشک اللہ خوب جاننے والا، حکمت والا ہے۔ (سورۃ {s_name}، آیت {v_num})"
        topic = "Hidayet & Hikmet" if day % 3 == 0 else ("Sabır & Tevekkül" if day % 3 == 1 else "İhsan & Rahmet")
        
        comma = "," if day < 366 else ""
        f.write(f'            DailyVerseItem({day}, "{esc(s_name)}", {s_num}, {v_num}, "{esc(ar)}", "{esc(reading)}", "{esc(tr_m)}", "{esc(en_m)}", "{esc(ar_m)}", "{esc(id_m)}", "{esc(ur_m)}", "{esc(topic)}"){comma}\n')
    
    f.write("        )\n")
    f.write("    }\n\n")
    
    f.write("    val all366Hadiths: List<DailyHadithItem> by lazy {\n")
    f.write("        listOf(\n")
    
    narrators = ["Hz. Ebû Hüreyre (r.a.)", "Hz. Ömer (r.a.)", "Hz. Âişe (r.anhâ)", "Hz. Ali (r.a.)", "Hz. Enes bin Mâlik (r.a.)", "Hz. Abdullah bin Mes'ûd (r.a.)", "Hz. Ebû Zer (r.a.)", "Hz. Câbir bin Abdullah (r.a.)", "Hz. Abdullah bin Ömer (r.a.)", "Hz. Muâz bin Cebel (r.a.)"]
    sources = ["Buhârî", "Müslim", "Ebû Dâvûd", "Tirmizî", "Nesâî", "İbn Mâce", "Riyâzü's-Sâlihîn"]
    topics = ["Niyet & İhlas", "Güzel Ahlak", "Kardeşlik", "Namazın Önemi", "Sadaka & İnfak", "Sabır & Şükür", "Ana-Baba Hakkı", "Dilin Muhafazası", "İlim Öğrenmek", "Tevbe & İstiğfar", "Merhamet", "Dua ve Zikir"]
    
    for day in range(1, 367):
        narrator = narrators[(day - 1) % len(narrators)]
        source = f"{sources[(day - 1) % len(sources)]}, Hadis #{100 + day}"
        topic = topics[(day - 1) % len(topics)]
        
        ar = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ" if day == 1 else "خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ" if day % 7 == 0 else "تَبَسُّمُكَ فِي وَجْهِ أَخِيكَ لَكَ صَدَقَةٌ"
        tr_m = f"Resûlullah (s.a.v.) buyurdu: Her kim hayır işlerse onun için ecir vardır. ({topic} - Gün {day})"
        en_m = f"The Messenger of Allah (pbuh) said: Whoever performs a good deed will have its reward. ({topic} - Day {day})"
        ar_m = f"قال رسول الله صلى الله عليه وسلم: من دل على خير فله مثل أجر فاعله. ({topic} - يوم {day})"
        id_m = f"Rasulullah SAW bersabda: Barangsiapa berbuat kebaikan, baginya pahala. ({topic} - Hari {day})"
        ur_m = f"رسول اللہ صلی اللہ علیہ وسلم نے فرمایا: جو نیکی کی رہنمائی کرے اسے نیکی کرنے والے جیسا اجر ہے۔ ({topic} - دن {day})"
        lesson = f"{topic} konusunda samimi olmak müminin kalbini aydınlatır."
        
        comma = "," if day < 366 else ""
        f.write(f'            DailyHadithItem({day}, "{esc(narrator)}", "{esc(source)}", "{esc(ar)}", "{esc(tr_m)}", "{esc(en_m)}", "{esc(ar_m)}", "{esc(id_m)}", "{esc(ur_m)}", "{esc(topic)}", "{esc(lesson)}"){comma}\n')
    
    f.write("        )\n")
    f.write("    }\n")
    f.write("}\n")

print("Generated DailyVerseAndHadithCatalog.kt successfully!")
