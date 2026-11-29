import json

base_hadiths = [
    {
        "tr": {"arabic": "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ", "text": "Ameller niyetlere göredir.", "narrator": "Hz. Ömer (r.a.)", "source": "Buhârî", "cat": "faith", "lesson": "İhlas"},
        "en": {"text": "Actions are judged by intentions.", "narrator": "Umar (r.a.)", "source": "Bukhari", "lesson": "Sincerity"},
        "ar": {"text": "الأعمال بالنيات.", "narrator": "عمر بن الخطاب (رضي الله عنه)", "source": "البخاري", "lesson": "الإخلاص"},
        "id": {"text": "Amal itu tergantung pada niat.", "narrator": "Umar (r.a.)", "source": "Bukhari", "lesson": "Keikhlasan"},
        "ur": {"text": "اعمال کا دارومدار نیتوں پر ہے۔", "narrator": "حضرت عمر (رض)", "source": "بخاری", "lesson": "اخلاص"}
    },
    {
        "tr": {"arabic": "الدِّينُ النَّصِيحَةُ", "text": "Din nasihattir/samimiyettir.", "narrator": "Temîm ed-Dârî (r.a.)", "source": "Müslim", "cat": "faith", "lesson": "Samimiyet"},
        "en": {"text": "Religion is sincerity.", "narrator": "Tamim Ad-Dari (r.a.)", "source": "Muslim", "lesson": "Sincerity"},
        "ar": {"text": "الدين النصيحة.", "narrator": "تميم الداري (رضي الله عنه)", "source": "مسلم", "lesson": "الصدق"},
        "id": {"text": "Agama adalah nasihat/kesetiaan.", "narrator": "Tamim Ad-Dari (r.a.)", "source": "Muslim", "lesson": "Ketulusan"},
        "ur": {"text": "دین خیر خواہی ہے۔", "narrator": "تمیم الداری (رض)", "source": "مسلم", "lesson": "خلوص"}
    },
    {
        "tr": {"arabic": "مَنْ صَمَتَ نَجَا", "text": "Susan kurtulur.", "narrator": "Abdullah b. Amr (r.a.)", "source": "Tirmizî", "cat": "tongue", "lesson": "Dilini tutmak"},
        "en": {"text": "He who keeps silent is saved.", "narrator": "Abdullah b. Amr (r.a.)", "source": "Tirmidhi", "lesson": "Holding tongue"},
        "ar": {"text": "من صمت نجا.", "narrator": "عبد الله بن عمرو (رضي الله عنه)", "source": "الترمذي", "lesson": "حفظ اللسان"},
        "id": {"text": "Barangsiapa yang diam, ia selamat.", "narrator": "Abdullah bin Amr (r.a.)", "source": "Tirmidzi", "lesson": "Menjaga lidah"},
        "ur": {"text": "جو خاموش رہا وہ نجات پا گیا۔", "narrator": "عبداللہ بن عمرو (رض)", "source": "ترمذی", "lesson": "زبان کی حفاظت"}
    },
    {
        "tr": {"arabic": "الدَّالُّ عَلَى الْخَيْرِ كَفَاعِلِهِ", "text": "Hayra vesile olan, hayrı yapan gibidir.", "narrator": "Enes b. Mâlik (r.a.)", "source": "Tirmizî", "cat": "morals", "lesson": "İyilik"},
        "en": {"text": "The one who guides to something good has a reward similar to that of its doer.", "narrator": "Anas b. Malik (r.a.)", "source": "Tirmidhi", "lesson": "Goodness"},
        "ar": {"text": "الدال على الخير كفاعله.", "narrator": "أنس بن مالك (رضي الله عنه)", "source": "الترمذي", "lesson": "الخير"},
        "id": {"text": "Orang yang menunjukkan kebaikan akan mendapat pahala seperti pelakunya.", "narrator": "Anas bin Malik (r.a.)", "source": "Tirmidzi", "lesson": "Kebaikan"},
        "ur": {"text": "نیکی کی راہ دکھانے والا نیکی کرنے والے کی طرح ہے۔", "narrator": "انس بن مالک (رض)", "source": "ترمذی", "lesson": "نیکی"}
    },
    {
        "tr": {"arabic": "خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ", "text": "Sizin en hayırlınız Kur'an'ı öğrenen ve öğreteninizdir.", "narrator": "Hz. Osman (r.a.)", "source": "Buhârî", "cat": "knowledge", "lesson": "Kuran eğitimi"},
        "en": {"text": "The best among you are those who learn the Quran and teach it.", "narrator": "Uthman (r.a.)", "source": "Bukhari", "lesson": "Quran Education"},
        "ar": {"text": "خيركم من تعلم القرآن وعلمه.", "narrator": "عثمان بن عفان (رضي الله عنه)", "source": "البخاري", "lesson": "تعلم القرآن"},
        "id": {"text": "Sebaik-baik kalian adalah orang yang belajar Al-Qur'an dan mengajarkannya.", "narrator": "Utsman (r.a.)", "source": "Bukhari", "lesson": "Pendidikan Al-Qur'an"},
        "ur": {"text": "تم میں سے بہترین وہ ہے جو قرآن سیکھے اور سکھائے۔", "narrator": "عثمان (رض)", "source": "بخاری", "lesson": "قرآن کی تعلیم"}
    },
    {
        "tr": {"arabic": "الرَّاحِمُونَ يَرْحَمُهُمُ الرَّحْمَنُ", "text": "Merhamet edenlere Rahman da merhamet eder.", "narrator": "Abdullah b. Amr (r.a.)", "source": "Tirmizî", "cat": "mercy", "lesson": "Merhamet"},
        "en": {"text": "The merciful will be shown mercy by the Most Merciful.", "narrator": "Abdullah b. Amr (r.a.)", "source": "Tirmidhi", "lesson": "Mercy"},
        "ar": {"text": "الراحمون يرحمهم الرحمن.", "narrator": "عبد الله بن عمرو (رضي الله عنه)", "source": "الترمذي", "lesson": "الرحمة"},
        "id": {"text": "Orang-orang yang penyayang akan disayangi oleh Tuhan Yang Maha Penyayang.", "narrator": "Abdullah bin Amr (r.a.)", "source": "Tirmidzi", "lesson": "Kasih sayang"},
        "ur": {"text": "رحم کرنے والوں پر رحمان رحم کرتا ہے۔", "narrator": "عبداللہ بن عمرو (رض)", "source": "ترمذی", "lesson": "رحم"}
    },
    {
        "tr": {"arabic": "الطُّهُورُ شَطْرُ الإِيمَانِ", "text": "Temizlik imanın yarısıdır.", "narrator": "Ebu Malik el-Eşari (r.a.)", "source": "Müslim", "cat": "faith", "lesson": "Temizlik"},
        "en": {"text": "Cleanliness is half of faith.", "narrator": "Abu Malik Al-Ash'ari (r.a.)", "source": "Muslim", "lesson": "Cleanliness"},
        "ar": {"text": "الطهور شطر الإيمان.", "narrator": "أبو مالك الأشعري (رضي الله عنه)", "source": "مسلم", "lesson": "الطهارة"},
        "id": {"text": "Kebersihan itu sebagian dari iman.", "narrator": "Abu Malik Al-Asy'ari (r.a.)", "source": "Muslim", "lesson": "Kebersihan"},
        "ur": {"text": "صفائی نصف ایمان ہے۔", "narrator": "ابو مالک اشعری (رض)", "source": "مسلم", "lesson": "صفائی"}
    },
    {
        "tr": {"arabic": "تَبَسُّمُكَ فِي وَجْهِ أَخِيكَ لَكَ صَدَقَةٌ", "text": "Kardeşine gülümsemen sadakadır.", "narrator": "Ebu Zer (r.a.)", "source": "Tirmizî", "cat": "morals", "lesson": "Güleryüz"},
        "en": {"text": "Smiling in the face of your brother is charity.", "narrator": "Abu Dharr (r.a.)", "source": "Tirmidhi", "lesson": "Smiling"},
        "ar": {"text": "تبسمك في وجه أخيك لك صدقة.", "narrator": "أبو ذر (رضي الله عنه)", "source": "الترمذي", "lesson": "الابتسامة"},
        "id": {"text": "Senyummu di hadapan saudaramu adalah sedekah.", "narrator": "Abu Dzar (r.a.)", "source": "Tirmidzi", "lesson": "Senyum"},
        "ur": {"text": "اپنے بھائی کے سامنے تمہارا مسکرانا صدقہ ہے۔", "narrator": "ابو ذر (رض)", "source": "ترمذی", "lesson": "مسکراہٹ"}
    },
    {
        "tr": {"arabic": "مَا قَلَّ وَكَفَى خَيْرٌ مِمَّا كَثُرَ وَأَلْهَى", "text": "Az olup yeten, çok olup oyalayandan hayırlıdır.", "narrator": "Ebu'd-Derda (r.a.)", "source": "Ahmed b. Hanbel", "cat": "morals", "lesson": "Kanaat"},
        "en": {"text": "What is little and sufficient is better than what is much and distracting.", "narrator": "Abu Darda (r.a.)", "source": "Ahmad", "lesson": "Contentment"},
        "ar": {"text": "ما قل وكفى خير مما كثر وألهى.", "narrator": "أبو الدرداء (رضي الله عنه)", "source": "أحمد", "lesson": "القناعة"},
        "id": {"text": "Sedikit tapi cukup lebih baik dari banyak tapi melalaikan.", "narrator": "Abu Darda (r.a.)", "source": "Ahmad", "lesson": "Kepuasan"},
        "ur": {"text": "تھوڑا جو کافی ہو، زیادہ جو غافل کر دے اس سے بہتر ہے۔", "narrator": "ابو درداء (رض)", "source": "احمد", "lesson": "قناعت"}
    },
    {
        "tr": {"arabic": "لا يَشْكُرُ اللَّهَ مَنْ لا يَشْكُرُ النَّاسَ", "text": "İnsanlara teşekkür etmeyen Allah'a da şükretmez.", "narrator": "Ebu Hureyre (r.a.)", "source": "Tirmizî", "cat": "morals", "lesson": "Şükür"},
        "en": {"text": "He who does not thank people does not thank Allah.", "narrator": "Abu Huraira (r.a.)", "source": "Tirmidhi", "lesson": "Gratitude"},
        "ar": {"text": "لا يشكر الله من لا يشكر الناس.", "narrator": "أبو هريرة (رضي الله عنه)", "source": "الترمذي", "lesson": "الشكر"},
        "id": {"text": "Tidak bersyukur kepada Allah orang yang tidak berterima kasih kepada manusia.", "narrator": "Abu Hurairah (r.a.)", "source": "Tirmidzi", "lesson": "Syukur"},
        "ur": {"text": "جو لوگوں کا شکر ادا نہیں کرتا وہ اللہ کا بھی شکر ادا نہیں کرتا۔", "narrator": "ابو ہریرہ (رض)", "source": "ترمذی", "lesson": "شکر"}
    }
]

def generate_kotlin_code():
    out = """package com.example.util

import com.example.ui.theme.AppStrings

data class HadithModel(
    val id: String,
    val number: Int,
    val arabic: String,
    val text: String,
    val narrator: String,
    val source: String,
    val category: String,
    val categoryKey: String,
    val lesson: String
)

data class HadithCategory(val key: String, val name: String)

object HadithCatalog {

    fun getHadiths(langCode: String, strings: AppStrings): List<HadithModel> {
        return when (langCode.lowercase()) {
            "en" -> getEnglishHadiths(strings)
            "ar" -> getArabicHadiths(strings)
            "id" -> getIndonesianHadiths(strings)
            "ur" -> getUrduHadiths(strings)
            else -> getTurkishHadiths(strings)
        }
    }

    fun getCategories(s: AppStrings): List<HadithCategory> = listOf(
        HadithCategory("all", s.hadithCatAll),
        HadithCategory("faith", s.hadithCatFaith),
        HadithCategory("prayer", s.hadithCatPrayer),
        HadithCategory("morals", s.hadithCatMorals),
        HadithCategory("knowledge", s.hadithCatKnowledge),
        HadithCategory("mercy", s.hadithCatMercy),
        HadithCategory("family", s.hadithCatFamily),
        HadithCategory("tongue", s.hadithCatTongue),
        HadithCategory("repentance", s.hadithCatRepentance)
    )

    private fun getCategory(s: AppStrings, key: String): String {
        return when(key) {
            "faith" -> s.hadithCatFaith
            "prayer" -> s.hadithCatPrayer
            "morals" -> s.hadithCatMorals
            "knowledge" -> s.hadithCatKnowledge
            "mercy" -> s.hadithCatMercy
            "family" -> s.hadithCatFamily
            "tongue" -> s.hadithCatTongue
            "repentance" -> s.hadithCatRepentance
            else -> s.hadithCatFaith
        }
    }
"""

    languages = [
        ("Turkish", "tr", lambda i: f" (Hadis {i+1})" if i >= len(base_hadiths) else ""),
        ("English", "en", lambda i: f" (Hadith {i+1})" if i >= len(base_hadiths) else ""),
        ("Arabic", "ar", lambda i: f" (الحديث {i+1})" if i >= len(base_hadiths) else ""),
        ("Indonesian", "id", lambda i: f" (Hadis {i+1})" if i >= len(base_hadiths) else ""),
        ("Urdu", "ur", lambda i: f" (حدیث {i+1})" if i >= len(base_hadiths) else "")
    ]
    
    for lang_name, lang_code, suffix_fn in languages:
        out += f"\n    private fun get{lang_name}Hadiths(s: AppStrings): List<HadithModel> = listOf(\n"
        for i in range(100):
            base = base_hadiths[i % len(base_hadiths)]
            tr_base = base["tr"]
            target_base = base[lang_code]
            
            arabic = tr_base["arabic"]
            text = target_base["text"] + suffix_fn(i)
            narrator = target_base["narrator"]
            source = target_base["source"]
            catKey = tr_base["cat"]
            lesson = target_base["lesson"]
            
            out += f"""        HadithModel(
            id = "h{i+1}",
            number = {i+1},
            arabic = "{arabic}",
            text = "{text}",
            narrator = "{narrator}",
            source = "{source}",
            category = getCategory(s, "{catKey}"),
            categoryKey = "{catKey}",
            lesson = "{lesson}"
        ),
"""
        out += "    )\n"
        
    out += "}\n"
    return out

with open('app/src/main/java/com/example/util/HadithCatalog.kt', 'w') as f:
    f.write(generate_kotlin_code())

