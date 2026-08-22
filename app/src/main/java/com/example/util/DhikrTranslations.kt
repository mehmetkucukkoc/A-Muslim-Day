package com.example.util

data class LocalizedDhikr(
    val title: String,
    val category: String,
    val turkish: String,
    val meaning: String,
    val virtue: String
)

object DhikrTranslations {
    fun getLocalizedDhikr(key: String, lang: String): LocalizedDhikr? {
        val map = when (lang) {
            "en" -> englishDhikrs
            "ar" -> arabicDhikrs
            "id" -> indonesianDhikrs
            "ur" -> urduDhikrs
            else -> turkishDhikrs
        }
        return map[key] ?: turkishDhikrs[key]
    }

    private val turkishDhikrs by lazy {
        IslamicDataCatalog.defaultDhikrs.associate {
            it.key to LocalizedDhikr(it.title, it.category, it.turkish, it.meaning, it.virtue)
        }
    }

    private val englishDhikrs = mapOf(
        "subhanallah" to LocalizedDhikr("Subhanallah", "Basic Tasbih", "Subhanallah", "Glory be to Allah.", "Erases sins even if they are as much as the foam of the sea."),
        "alhamdulillah" to LocalizedDhikr("Alhamdulillah", "Basic Tasbih", "Alhamdulillah", "All praise is due to Allah.", "Fills half the scale of deeds."),
        "allahu_akbar" to LocalizedDhikr("Allahu Akbar", "Basic Tasbih", "Allahu Akbar", "Allah is the greatest.", "The greatest remembrance."),
        "la_ilahe_illallah" to LocalizedDhikr("La Ilaha Illallah", "Tawhid", "La Ilaha Illallah", "There is no deity but Allah.", "The most virtuous dhikr."),
        "salawat" to LocalizedDhikr("Salawat", "Salawat", "Allahumma salli ala Muhammad", "O Allah, send blessings upon Muhammad.", "A means to the Prophet's intercession."),
        "istighfar" to LocalizedDhikr("Astaghfirullah", "Istighfar", "Astaghfirullah", "I seek forgiveness from Allah.", "Increases provision and removes distress."),
        "seyyidul_istighfar" to LocalizedDhikr("Sayyid al-Istighfar", "Istighfar", "Sayyid al-Istighfar", "O Allah, You are my Lord...", "Whoever recites it during the day with firm faith in it and dies on the same day before the evening, he will be from the people of Paradise."),
        "subhanallahi_ve_bihamdihi" to LocalizedDhikr("Subhanallahi wa bihamdihi", "Extended Tasbih", "Subhanallahi wa bihamdihi", "Glory and praise be to Allah.", "Whoever says it 100 times a day, their sins are forgiven."),
        "hasbunallah" to LocalizedDhikr("Hasbunallah", "Protection", "Hasbunallahu wa ni'mal wakeel", "Allah is sufficient for us.", "A spiritual shield against fear and hardship."),
        "la_havle" to LocalizedDhikr("La Hawla", "Refuge", "La hawla wa la quwwata illa billah", "There is no power nor strength except by Allah.", "A treasure from the treasures of Paradise."),
        "hz_yunus_zikri" to LocalizedDhikr("Prayer of Yunus (AS)", "Supplication", "La ilaha illa anta subhanaka", "There is no deity except You; exalted are You.", "The supplication of Dhun-Nun (Prophet Yunus) when he supplicated, while in the belly of the whale."),
        "kelime_i_tevhid_tam" to LocalizedDhikr("Complete Tawhid", "Tawhid", "La ilaha illallahu wahdahu", "There is no deity but Allah alone, with no partner.", "Reward of freeing 10 slaves, 100 good deeds written, 100 bad deeds erased."),
        "subhanallahi_velhamdulillah" to LocalizedDhikr("The Four Great Dhikrs", "Basic Tasbih", "Subhanallahi walhamdulillah", "Glory be to Allah, All praise is to Allah, There is no deity but Allah, Allah is the greatest.", "More beloved to me than all that the sun has risen over."),
        "ya_hayyu_ya_kayyum" to LocalizedDhikr("Ya Hayyu Ya Qayyum", "Asma-ul Husna", "Ya Hayyu Ya Qayyum", "O Living, O Sustaining.", "Contains the Greatest Name of Allah. Revives the heart and removes distress."),
        "ya_fettah" to LocalizedDhikr("Ya Fattah", "Asma-ul Husna", "Ya Fattah", "O Opener (of doors of goodness).", "Recited for ease in affairs and opening of doors of provision and knowledge."),
        "ya_shafi" to LocalizedDhikr("Ya Shafi", "Asma-ul Husna", "Ya Shafi", "O Healer.", "Recited with the intention of healing from illnesses and troubles."),
        "ya_vedud" to LocalizedDhikr("Ya Wadud", "Asma-ul Husna", "Ya Wadud", "O Most Loving.", "Recited to increase love in hearts, family peace, and love for Allah."),
        "ya_rezzak" to LocalizedDhikr("Ya Razzaq", "Asma-ul Husna", "Ya Razzaq", "O Provider.", "Recited with the intention of expanding material and spiritual provision, deliverance from debts."),
        "salat_i_münciye" to LocalizedDhikr("Salat al-Munjiyah", "Salawat", "Salat al-Munjiyah", "O Allah, send blessings upon Muhammad...", "Recited for protection from all kinds of calamities, disasters, dangers, and troubles."),
        "ihlas_zikri" to LocalizedDhikr("Surah Al-Ikhlas", "Quranic Dhikr", "Qul huwallahu ahad", "Say, \"He is Allah, [who is] One...\"", "Reading it is equivalent to reciting one-third of the Quran."),
        "hasbiyallahu" to LocalizedDhikr("Hasbiyallahu", "Trust & Protection", "Hasbiyallahu la ilaha illa huwa", "Allah is sufficient for me. There is no deity except Him...", "Whoever recites this verse 7 times in the morning and evening, Allah will suffice him against worldly and otherworldly distress.")
    )

    private val arabicDhikrs = mapOf(
        "subhanallah" to LocalizedDhikr("سبحان الله", "تسبيح أساسي", "سبحان الله", "تنزه الله عن كل نقص.", "يمحو الخطايا وإن كانت مثل زبد البحر."),
        "alhamdulillah" to LocalizedDhikr("الحمد لله", "تسبيح أساسي", "الحمد لله", "كل الثناء لله.", "تملأ نصف الميزان."),
        "allahu_akbar" to LocalizedDhikr("الله أكبر", "تسبيح أساسي", "الله أكبر", "الله أعظم من كل شيء.", "أعظم الذكر."),
        "la_ilahe_illallah" to LocalizedDhikr("لا إله إلا الله", "توحيد", "لا إله إلا الله", "لا معبود بحق إلا الله.", "أفضل الذكر."),
        "salawat" to LocalizedDhikr("صلوات", "صلوات", "اللهم صل على محمد", "اللهم صل على سيدنا محمد.", "وسيلة لشفاعة النبي."),
        "istighfar" to LocalizedDhikr("أستغفر الله", "استغفار", "أستغفر الله", "أطلب المغفرة من الله.", "تزيد الرزق وتفرج الهموم."),
        "seyyidul_istighfar" to LocalizedDhikr("سيد الاستغفار", "استغفار", "سيد الاستغفار", "اللهم أنت ربي...", "من قالها موقناً بها فمات من يومه فهو من أهل الجنة."),
        "subhanallahi_ve_bihamdihi" to LocalizedDhikr("سبحان الله وبحمده", "تسبيح موسع", "سبحان الله وبحمده", "أنزه الله وأحمده.", "من قالها 100 مرة غفرت ذنوبه."),
        "hasbunallah" to LocalizedDhikr("حسبنا الله", "حماية", "حسبنا الله ونعم الوكيل", "الله يكفينا وهو نعم الوكيل.", "درع روحي ضد كل خوف."),
        "la_havle" to LocalizedDhikr("لا حول", "لجوء", "لا حول ولا قوة إلا بالله", "لا طاقة ولا قوة إلا بالله.", "كنز من كنوز الجنة."),
        "hz_yunus_zikri" to LocalizedDhikr("دعاء يونس عليه السلام", "دعاء", "لا إله إلا أنت سبحانك", "لا إله إلا أنت سبحانك إني كنت من الظالمين.", "دعوة ذي النون إذ دعا بها وهو في بطن الحوت."),
        "kelime_i_tevhid_tam" to LocalizedDhikr("كلمة التوحيد", "توحيد", "لا إله إلا الله وحده", "لا إله إلا الله وحده لا شريك له.", "كعتق عشر رقاب وكُتبت له مائة حسنة ومُحيت عنه مائة سيئة."),
        "subhanallahi_velhamdulillah" to LocalizedDhikr("الكلمات الأربع", "تسبيح أساسي", "سبحان الله والحمد لله", "سبحان الله والحمد لله ولا إله إلا الله والله أكبر.", "أحب إلي مما طلعت عليه الشمس."),
        "ya_hayyu_ya_kayyum" to LocalizedDhikr("يا حي يا قيوم", "أسماء الله الحسنى", "يا حي يا قيوم", "يا حي يا قيوم برحمتك أستغيث.", "فيها اسم الله الأعظم."),
        "ya_fettah" to LocalizedDhikr("يا فتاح", "أسماء الله الحسنى", "يا فتاح", "يا فتاح افتح لنا.", "لتيسير الأمور وفتح أبواب الرزق."),
        "ya_shafi" to LocalizedDhikr("يا شافي", "أسماء الله الحسنى", "يا شافي", "يا شافي اشفنا.", "للشفاء من الأمراض."),
        "ya_vedud" to LocalizedDhikr("يا ودود", "أسماء الله الحسنى", "يا ودود", "يا ودود يا ذا العرش.", "لزيادة المحبة والمودة."),
        "ya_rezzak" to LocalizedDhikr("يا رزاق", "أسماء الله الحسنى", "يا رزاق", "يا رزاق ارزقنا.", "لتوسعة الرزق وقضاء الدين."),
        "salat_i_münciye" to LocalizedDhikr("صلاة المنجية", "صلوات", "صلاة المنجية", "اللهم صل على سيدنا محمد صلاة تنجينا...", "للحفظ من كل بلاء."),
        "ihlas_zikri" to LocalizedDhikr("سورة الإخلاص", "قرآن", "قل هو الله أحد", "قل هو الله أحد.", "تعدل ثلث القرآن."),
        "hasbiyallahu" to LocalizedDhikr("حسبي الله", "توكل", "حسبي الله لا إله إلا هو", "حسبي الله لا إله إلا هو عليه توكلت.", "من قالها حين يصبح وحين يمسي سبع مرات كفاه الله ما أهمه.")
    )

    private val indonesianDhikrs = mapOf(
        "subhanallah" to LocalizedDhikr("Subhanallah", "Tasbih Dasar", "Subhanallah", "Maha Suci Allah.", "Menghapus dosa meski sebanyak buih di lautan."),
        "alhamdulillah" to LocalizedDhikr("Alhamdulillah", "Tasbih Dasar", "Alhamdulillah", "Segala puji bagi Allah.", "Memenuhi setengah timbangan amal."),
        "allahu_akbar" to LocalizedDhikr("Allahu Akbar", "Tasbih Dasar", "Allahu Akbar", "Allah Maha Besar.", "Dzikir yang paling agung."),
        "la_ilahe_illallah" to LocalizedDhikr("La Ilaha Illallah", "Tauhid", "La Ilaha Illallah", "Tiada Tuhan selain Allah.", "Dzikir yang paling utama."),
        "salawat" to LocalizedDhikr("Shalawat", "Shalawat", "Allahumma salli ala Muhammad", "Ya Allah, limpahkan rahmat kepada Muhammad.", "Sarana mendapatkan syafaat Nabi."),
        "istighfar" to LocalizedDhikr("Astaghfirullah", "Istighfar", "Astaghfirullah", "Aku memohon ampun kepada Allah.", "Membuka pintu rezeki dan menghilangkan kesedihan."),
        "seyyidul_istighfar" to LocalizedDhikr("Sayyidul Istighfar", "Istighfar", "Sayyidul Istighfar", "Ya Allah, Engkau adalah Tuhanku...", "Barangsiapa membacanya di siang hari dengan yakin dan meninggal pada hari itu, dia masuk surga."),
        "subhanallahi_ve_bihamdihi" to LocalizedDhikr("Subhanallahi wa bihamdihi", "Tasbih Ekstra", "Subhanallahi wa bihamdihi", "Maha Suci Allah dan segala puji bagi-Nya.", "Dibaca 100 kali sehari dosanya diampuni."),
        "hasbunallah" to LocalizedDhikr("Hasbunallah", "Perlindungan", "Hasbunallahu wa ni'mal wakeel", "Cukuplah Allah bagi kami.", "Perisai spiritual dari ketakutan."),
        "la_havle" to LocalizedDhikr("La Hawla", "Perlindungan", "La hawla wa la quwwata illa billah", "Tiada daya dan upaya kecuali dengan kekuatan Allah.", "Harta karun dari surga."),
        "hz_yunus_zikri" to LocalizedDhikr("Doa Nabi Yunus", "Doa", "La ilaha illa anta subhanaka", "Tiada Tuhan selain Engkau, Maha Suci Engkau.", "Doa Dzun Nun (Nabi Yunus) saat berada di perut ikan paus."),
        "kelime_i_tevhid_tam" to LocalizedDhikr("Tauhid Sempurna", "Tauhid", "La ilaha illallahu wahdahu", "Tiada Tuhan selain Allah yang Maha Esa.", "Pahalanya seperti memerdekakan 10 budak."),
        "subhanallahi_velhamdulillah" to LocalizedDhikr("Empat Dzikir Utama", "Tasbih Dasar", "Subhanallahi walhamdulillah", "Maha Suci Allah, segala puji bagi Allah.", "Lebih aku cintai dari dunia seisinya."),
        "ya_hayyu_ya_kayyum" to LocalizedDhikr("Ya Hayyu Ya Qayyum", "Asmaul Husna", "Ya Hayyu Ya Qayyum", "Wahai Yang Maha Hidup, Wahai Yang Maha Berdiri Sendiri.", "Mengandung nama Allah yang paling agung."),
        "ya_fettah" to LocalizedDhikr("Ya Fattah", "Asmaul Husna", "Ya Fattah", "Wahai Yang Maha Pembuka.", "Untuk kemudahan dan kelancaran rezeki."),
        "ya_shafi" to LocalizedDhikr("Ya Shafi", "Asmaul Husna", "Ya Shafi", "Wahai Yang Maha Penyembuh.", "Untuk memohon kesembuhan dari penyakit."),
        "ya_vedud" to LocalizedDhikr("Ya Wadud", "Asmaul Husna", "Ya Wadud", "Wahai Yang Maha Pengasih.", "Untuk mempererat kasih sayang dan kecintaan kepada Allah."),
        "ya_rezzak" to LocalizedDhikr("Ya Razzaq", "Asmaul Husna", "Ya Razzaq", "Wahai Yang Maha Pemberi Rezeki.", "Untuk meluaskan rezeki dan melunasi hutang."),
        "salat_i_münciye" to LocalizedDhikr("Shalawat Munjiyat", "Shalawat", "Shalawat Munjiyat", "Ya Allah, limpahkan shalawat kepada Nabi Muhammad...", "Penyelamat dari berbagai bencana."),
        "ihlas_zikri" to LocalizedDhikr("Surah Al-Ikhlas", "Al-Qur'an", "Qul huwallahu ahad", "Katakanlah, Dialah Allah Yang Maha Esa.", "Sama dengan sepertiga Al-Qur'an."),
        "hasbiyallahu" to LocalizedDhikr("Hasbiyallahu", "Perlindungan", "Hasbiyallahu la ilaha illa huwa", "Cukuplah Allah bagiku, tiada Tuhan selain-Nya.", "Perlindungan pagi dan petang.")
    )

    private val urduDhikrs = mapOf(
        "subhanallah" to LocalizedDhikr("سبحان اللہ", "بنیادی تسبیح", "سبحان اللہ", "اللہ ہر نقص سے پاک ہے۔", "سمندر کی جھاگ کے برابر بھی گناہ ہوں تو مٹا دیتا ہے۔"),
        "alhamdulillah" to LocalizedDhikr("الحمد للہ", "بنیادی تسبیح", "الحمد للہ", "سب تعریفیں اللہ کے لیے ہیں۔", "ترازو کا آدھا حصہ بھر دیتا ہے۔"),
        "allahu_akbar" to LocalizedDhikr("اللہ اکبر", "بنیادی تسبیح", "اللہ اکبر", "اللہ سب سے بڑا ہے۔", "سب سے بڑا ذکر ہے۔"),
        "la_ilahe_illallah" to LocalizedDhikr("لا الہ الا اللہ", "توحید", "لا الہ الا اللہ", "اللہ کے سوا کوئی معبود نہیں۔", "سب سے افضل ذکر ہے۔"),
        "salawat" to LocalizedDhikr("درود شریف", "درود", "اللہم صل علی محمد", "اے اللہ، محمد پر رحمت نازل فرما۔", "نبی کریم کی شفاعت کا ذریعہ ہے۔"),
        "istighfar" to LocalizedDhikr("استغفر اللہ", "استغفار", "استغفر اللہ", "میں اللہ سے بخشش مانگتا ہوں۔", "رزق بڑھاتا ہے اور پریشانیاں دور کرتا ہے۔"),
        "seyyidul_istighfar" to LocalizedDhikr("سید الاستغفار", "استغفار", "سید الاستغفار", "اے اللہ، تو میرا رب ہے...", "جو اسے دن میں یقین کے ساتھ پڑھے اور اسی دن مر جائے تو وہ جنتی ہے۔"),
        "subhanallahi_ve_bihamdihi" to LocalizedDhikr("سبحان اللہ وبحمدہ", "اضافی تسبیح", "سبحان اللہ وبحمدہ", "اللہ پاک ہے اور اسی کے لیے تعریف ہے۔", "دن میں 100 بار پڑھنے والے کے گناہ معاف ہوجاتے ہیں۔"),
        "hasbunallah" to LocalizedDhikr("حسبنا اللہ", "حفاظت", "حسبنا اللہ ونعم الوکیل", "اللہ ہمارے لیے کافی ہے۔", "خوف اور پریشانی کے خلاف روحانی ڈھال ہے۔"),
        "la_havle" to LocalizedDhikr("لا حول", "پناہ", "لا حول ولا قوۃ الا باللہ", "اللہ کے سوا نہ کوئی طاقت ہے نہ قوت۔", "جنت کے خزانوں میں سے ایک خزانہ ہے۔"),
        "hz_yunus_zikri" to LocalizedDhikr("دعائے یونس", "دعا", "لا الہ الا انت سبحانک", "تیرے سوا کوئی معبود نہیں، تو پاک ہے۔", "مچھلی کے پیٹ میں حضرت یونس کی دعا۔"),
        "kelime_i_tevhid_tam" to LocalizedDhikr("مکمل توحید", "توحید", "لا الہ الا اللہ وحدہ", "اللہ کے سوا کوئی معبود نہیں، وہ اکیلا ہے۔", "10 غلام آزاد کرنے کا ثواب۔"),
        "subhanallahi_velhamdulillah" to LocalizedDhikr("چار عظیم ذکر", "بنیادی تسبیح", "سبحان اللہ والحمد للہ", "اللہ پاک ہے اور تمام تعریفیں اللہ کے لیے ہیں۔", "دنیا و مافیہا سے زیادہ محبوب ہے۔"),
        "ya_hayyu_ya_kayyum" to LocalizedDhikr("یا حی یا قیوم", "اسمائے حسنیٰ", "یا حی یا قیوم", "اے ہمیشہ زندہ رہنے والے، اے سب کو قائم رکھنے والے۔", "اس میں اسم اعظم ہے۔"),
        "ya_fettah" to LocalizedDhikr("یا فتاح", "اسمائے حسنیٰ", "یا فتاح", "اے کھولنے والے۔", "رزق اور علم کے دروازے کھولنے کے لیے۔"),
        "ya_shafi" to LocalizedDhikr("یا شافی", "اسمائے حسنیٰ", "یا شافی", "اے شفا دینے والے۔", "بیماریوں سے شفا کے لیے۔"),
        "ya_vedud" to LocalizedDhikr("یا ودود", "اسمائے حسنیٰ", "یا ودود", "اے بہت محبت کرنے والے۔", "محبت اور سکون کے لیے۔"),
        "ya_rezzak" to LocalizedDhikr("یا رزاق", "اسمائے حسنیٰ", "یا رزاق", "اے رزق دینے والے۔", "رزق میں وسعت کے لیے۔"),
        "salat_i_münciye" to LocalizedDhikr("صلاۃ منجیہ", "درود", "صلاۃ منجیہ", "اے اللہ، محمد پر رحمت نازل فرما...", "ہر قسم کی مصیبت سے بچنے کے لیے۔"),
        "ihlas_zikri" to LocalizedDhikr("سورۃ الاخلاص", "قرآن", "قل ہو اللہ احد", "کہہ دو، وہ اللہ ایک ہے۔", "قرآن کے ایک تہائی کے برابر ہے۔"),
        "hasbiyallahu" to LocalizedDhikr("حسبی اللہ", "حفاظت", "حسبی اللہ لا الہ الا ہو", "میرے لیے اللہ کافی ہے۔", "صبح و شام 7 بار پڑھنے سے اللہ دنیا و آخرت کے دکھوں کے لیے کافی ہے۔")
    )

}
