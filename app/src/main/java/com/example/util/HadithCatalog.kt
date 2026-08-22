package com.example.util

import com.example.ui.theme.AppStrings

data class HadithModel(
    val id: String,
    val number: Int,
    val arabic: String = "",
    val text: String,
    val narrator: String,
    val source: String,
    val category: String,
    val categoryKey: String,
    val lesson: String? = null
)

data class HadithCategoryItem(
    val key: String,
    val name: String
)

object HadithCatalog {

    fun getCategories(strings: AppStrings): List<HadithCategoryItem> {
        return listOf(
            HadithCategoryItem("all", strings.hadithCatAll),
            HadithCategoryItem("faith", strings.hadithCatFaith),
            HadithCategoryItem("prayer", strings.hadithCatPrayer),
            HadithCategoryItem("morals", strings.hadithCatMorals),
            HadithCategoryItem("mercy", strings.hadithCatMercy),
            HadithCategoryItem("tongue", strings.hadithCatTongue),
            HadithCategoryItem("family", strings.hadithCatFamily),
            HadithCategoryItem("knowledge", strings.hadithCatKnowledge),
            HadithCategoryItem("repentance", strings.hadithCatRepentance)
        )
    }

    fun getHadiths(langCode: String, strings: AppStrings): List<HadithModel> {
        return when (langCode.lowercase()) {
            "en" -> getEnglishHadiths(strings)
            "ar" -> getArabicHadiths(strings)
            "id" -> getIndonesianHadiths(strings)
            "ur" -> getUrduHadiths(strings)
            else -> getTurkishHadiths(strings)
        }
    }

    private fun getTurkishHadiths(s: AppStrings): List<HadithModel> = listOf(
        HadithModel(
            id = "h1",
            number = 1,
            arabic = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى",
            text = "Ameller niyetlere göredir. Herkes için ancak niyet ettiği şey vardır.",
            narrator = "Hz. Ömer (r.a.)",
            source = "Buhârî, Bed'ü'l-Vahy 1; Müslim, İmâre 155",
            category = s.hadithCatFaith,
            categoryKey = "faith",
            lesson = "Her amelin ve ibadetin kabulü kalpteki halis ihlas ve niyete bağlıdır."
        ),
        HadithModel(
            id = "h2",
            number = 2,
            arabic = "الدِّينُ النَّصِيحَةُ، قُلْنَا: لِمَنْ؟ قَالَ: لِلَّهِ وَلِكِتَابِهِ وَلِرَسُولِهِ وَلأَئِمَّةِ المُسْلِمِينَ وَعَامَّتِهِمْ",
            text = "Din samimiyettir (ihlas ve nasihattir). 'Kime karşı?' dedik. 'Allah'a, Kitabına, Resulüne, Müslümanların önderlerine ve bütün Müslümanlara karşı' buyurdu.",
            narrator = "Temîm ed-Dârî (r.a.)",
            source = "Müslim, Îmân 95; Ebû Dâvûd, Edeb 59",
            category = s.hadithCatFaith,
            categoryKey = "faith",
            lesson = "Samimiyet dinin özüdür ve her alanda dürüstlük gerektirir."
        ),
        HadithModel(
            id = "h3",
            number = 3,
            arabic = "لا يُؤْمِنُ أَحَدُكُمْ حَتَّى يُحِبَّ لأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ",
            text = "Sizden biriniz, kendisi için istediğini Müslüman kardeşi için de istemedikçe (kâmil manada) iman etmiş olamaz.",
            narrator = "Enes bin Mâlik (r.a.)",
            source = "Buhârî, Îmân 7; Müslim, Îmân 71",
            category = s.hadithCatMorals,
            categoryKey = "morals",
            lesson = "Kardeşlik ve diğerkâmlık imanın kemale ermesinin şartıdır."
        ),
        HadithModel(
            id = "h4",
            number = 4,
            arabic = "مَنْ كَانَ يُؤْمِنُ بِاللَّهِ وَالْيَوْمِ الآخِرِ فَلْيَقُلْ خَيْرًا أَوْ لِيَصْمُتْ",
            text = "Kim Allah'a ve âhiret gününe inanıyorsa ya hayır söylesin ya da sussun.",
            narrator = "Ebû Hüreyre (r.a.)",
            source = "Buhârî, Edeb 31; Müslim, Îmân 74",
            category = s.hadithCatTongue,
            categoryKey = "tongue",
            lesson = "Dili faydasız ve zararlı sözlerden korumak imanın göstergesidir."
        ),
        HadithModel(
            id = "h5",
            number = 5,
            arabic = "المُسْلِمُ مَنْ سَلِمَ المُسْلِمُونَ مِنْ لِسَانِهِ وَيَدِهِ",
            text = "Müslüman, dilinden ve elinden diğer Müslümanların emniyette olduğu kimsedir.",
            narrator = "Abdullah bin Amr (r.a.)",
            source = "Buhârî, Îmân 4; Müslim, Îmân 64",
            category = s.hadithCatMorals,
            categoryKey = "morals",
            lesson = "Gerçek Müslüman, çevresine zarar vermeyen, güven ve esenlik kaynağı olan kimsedir."
        ),
        HadithModel(
            id = "h6",
            number = 6,
            arabic = "الرَّاحِمُونَ يَرْحَمُهُمُ الرَّحْمَنُ، ارْحَمُوا مَنْ فِي الأَرْضِ يَرْحَمْكُمْ مَنْ فِي السَّمَاءِ",
            text = "Merhamet edenlere Rahmân olan Allah da merhamet eder. Siz yeryüzündekilere merhamet edin ki göktekiler de size merhamet etsin.",
            narrator = "Abdullah bin Amr (r.a.)",
            source = "Tirmizî, Birr 16; Ebû Dâvûd, Edeb 58",
            category = s.hadithCatMercy,
            categoryKey = "mercy",
            lesson = "Merhamet, ilahi rahmetin celbine vesile olan en yüce ahlaki erdemdir."
        ),
        HadithModel(
            id = "h7",
            number = 7,
            arabic = "إِنَّ الصِّدْقَ يَهْدِي إِلَى البِرِّ، وَإِنَّ البِرَّ يَهْدِي إِلَى الجَنَّةِ",
            text = "Doğruluk iyiliğe götürür, iyilik de cennete iletir. İnsan doğru söyleye söyleye nihayet Allah katında sıddîk (dosdoğru) diye yazılır.",
            narrator = "İbn Mes'ûd (r.a.)",
            source = "Buhârî, Edeb 69; Müslim, Birr 105",
            category = s.hadithCatMorals,
            categoryKey = "morals",
            lesson = "Doğruluk ve dürüstlük, insanı ebedi kurtuluş ve huzura eriştiren anahtardır."
        ),
        HadithModel(
            id = "h8",
            number = 8,
            arabic = "تَبَسُّمُكَ فِي وَجْهِ أَخِيكَ لَكَ صَدَقَةٌ",
            text = "Din kardeşinin yüzüne tebessüm etmen senin için bir sadakadır.",
            narrator = "Ebû Zer (r.a.)",
            source = "Tirmizî, Birr 36",
            category = s.hadithCatMercy,
            categoryKey = "mercy",
            lesson = "Mütevazı bir tebessüm dahi kalpleri ısıtan ve sevap kazandıran bir iyiliktir."
        ),
        HadithModel(
            id = "h9",
            number = 9,
            arabic = "كَلِمَتَانِ خَفِيفَتَانِ عَلَى اللِّسَانِ، ثَقِيلَتَانِ فِي المِيزَانِ، حَبِيبَتَانِ إِلَى الرَّحْمَنِ: سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ العَظِيمِ",
            text = "Dile hafif, mizanda ağır, Rahmân'a pek sevgili iki kelime vardır: 'Sübhânallâhi ve bi-hamdihî, sübhânallâhi'l-azîm' (Allah'ı hamdiyle tesbih ederim, Yüce Allah'ı tenzih ederim).",
            narrator = "Ebû Hüreyre (r.a.)",
            source = "Buhârî, Daavât 65; Müslim, Zikir 31",
            category = s.hadithCatPrayer,
            categoryKey = "prayer",
            lesson = "Sürekli zikir ve tesbih, kulun manevi derecesini zahmetsizce yükseltir."
        ),
        HadithModel(
            id = "h10",
            number = 10,
            arabic = "طَلَبُ الْعِلْمِ فَرِيضَةٌ عَلَى كُلِّ مُسْلِمٍ",
            text = "İlim talep etmek (öğrenmek), her Müslümana farzdır.",
            narrator = "Enes bin Mâlik (r.a.)",
            source = "İbn Mâce, Mukaddime 17",
            category = s.hadithCatKnowledge,
            categoryKey = "knowledge",
            lesson = "Faydalı ilim öğrenmek, kulun kulluk vazifesini şuurlu yapmasının temelidir."
        ),
        HadithModel(
            id = "h11",
            number = 11,
            arabic = "التَّائِبُ مِنَ الذَّنْبِ كَمَنْ لا ذَنْبَ لَهُ",
            text = "Günahından tam olarak tövbe eden kimse, hiç günah işlememiş gibi tertemiz olur.",
            narrator = "İbn Mes'ûd (r.a.)",
            source = "İbn Mâce, Zühd 30",
            category = s.hadithCatRepentance,
            categoryKey = "repentance",
            lesson = "Samimi tövbe kapısı daima açıktır ve Allah'ın engin affına ulaştırır."
        ),
        HadithModel(
            id = "h12",
            number = 12,
            arabic = "خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ",
            text = "Sizin en hayırlınız, Kur'an'ı öğrenen ve onu başkalarına öğretendir.",
            narrator = "Hz. Osman (r.a.)",
            source = "Buhârî, Fedâilü'l-Kur'ân 21",
            category = s.hadithCatKnowledge,
            categoryKey = "knowledge",
            lesson = "Kur'an'ı okumak, anlamak ve yaşatmak Müslümanın en hayırlı meşgalesidir."
        ),
        HadithModel(
            id = "h13",
            number = 13,
            arabic = "الصَّلَاةُ عِمَادُ الدِّينِ، فَمَنْ أَقَامَهَا فَقَدْ أَقَامَ الدِّينَ",
            text = "Namaz dinin direğidir. Onu hakkıyla ikâme eden dinini ayakta tutmuş olur.",
            narrator = "Hz. Ömer (r.a.)",
            source = "Beyhakî, Şuabu'l-Îmân 2550",
            category = s.hadithCatPrayer,
            categoryKey = "prayer",
            lesson = "Namaz, müminin miracı ve İslam hayatının en temel sütunudur."
        ),
        HadithModel(
            id = "h14",
            number = 14,
            arabic = "لا يَدْخُلُ الجَنَّةَ قَاطِعُ رَحِمٍ",
            text = "Akrabalık bağlarını koparan (sıla-i rahmi terk eden) kimse cennete giremez.",
            narrator = "Cübeyr bin Mut'ım (r.a.)",
            source = "Buhârî, Edeb 11; Müslim, Birr 18",
            category = s.hadithCatFamily,
            categoryKey = "family",
            lesson = "Akraba ile iletişimi, yardımlaşmayı ve sevgiyi korumak ilahi rızanın şartıdır."
        )
    )

    private fun getEnglishHadiths(s: AppStrings): List<HadithModel> = listOf(
        HadithModel(
            id = "h1",
            number = 1,
            arabic = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى",
            text = "Actions are judged by motives (intentions), and each person will have but what he intended.",
            narrator = "Umar ibn al-Khattab (r.a.)",
            source = "Sahih al-Bukhari 1; Sahih Muslim 155",
            category = s.hadithCatFaith,
            categoryKey = "faith",
            lesson = "The acceptance of every deed and worship depends upon sincere intention in the heart."
        ),
        HadithModel(
            id = "h2",
            number = 2,
            arabic = "الدِّينُ النَّصِيحَةُ، قُلْنَا: لِمَنْ؟ قَالَ: لِلَّهِ وَلِكِتَابِهِ وَلِرَسُولِهِ وَلأَئِمَّةِ المُسْلِمِينَ وَعَامَّتِهِمْ",
            text = "Religion is sincerity (and good counsel). We asked: 'To whom?' He said: 'To Allah, His Book, His Messenger, the leaders of the Muslims, and their common folk.'",
            narrator = "Tamim al-Dari (r.a.)",
            source = "Sahih Muslim 95; Abu Dawud 59",
            category = s.hadithCatFaith,
            categoryKey = "faith",
            lesson = "Sincerity is the essence of religion and requires honesty in all spheres of life."
        ),
        HadithModel(
            id = "h3",
            number = 3,
            arabic = "لا يُؤْمِنُ أَحَدُكُمْ حَتَّى يُحِبَّ لأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ",
            text = "None of you truly believes until he loves for his brother what he loves for himself.",
            narrator = "Anas ibn Malik (r.a.)",
            source = "Sahih al-Bukhari 7; Sahih Muslim 71",
            category = s.hadithCatMorals,
            categoryKey = "morals",
            lesson = "Brotherhood and selflessness are essential conditions for the perfection of faith."
        ),
        HadithModel(
            id = "h4",
            number = 4,
            arabic = "مَنْ كَانَ يُؤْمِنُ بِاللَّهِ وَالْيَوْمِ الآخِرِ فَلْيَقُلْ خَيْرًا أَوْ لِيَصْمُتْ",
            text = "Whoever believes in Allah and the Last Day should speak good or remain silent.",
            narrator = "Abu Hurairah (r.a.)",
            source = "Sahih al-Bukhari 31; Sahih Muslim 74",
            category = s.hadithCatTongue,
            categoryKey = "tongue",
            lesson = "Guarding the tongue from harm and vain speech is a direct hallmark of faith."
        ),
        HadithModel(
            id = "h5",
            number = 5,
            arabic = "المُسْلِمُ مَنْ سَلِمَ المُسْلِمُونَ مِنْ لِسَانِهِ وَيَدِهِ",
            text = "A true Muslim is the one from whose tongue and hands other Muslims are safe.",
            narrator = "Abdullah ibn Amr (r.a.)",
            source = "Sahih al-Bukhari 4; Sahih Muslim 64",
            category = s.hadithCatMorals,
            categoryKey = "morals",
            lesson = "A true believer spreads safety, peace, and trust to everyone around."
        ),
        HadithModel(
            id = "h6",
            number = 6,
            arabic = "الرَّاحِمُونَ يَرْحَمُهُمُ الرَّحْمَنُ، ارْحَمُوا مَنْ فِي الأَرْضِ يَرْحَمْكُمْ مَنْ فِي السَّمَاءِ",
            text = "The merciful will be shown mercy by the Most Merciful. Show mercy to those on earth, and the One in heaven will show mercy to you.",
            narrator = "Abdullah ibn Amr (r.a.)",
            source = "Jami' at-Tirmidhi 16; Abu Dawud 58",
            category = s.hadithCatMercy,
            categoryKey = "mercy",
            lesson = "Compassion toward all creation brings down Allah's boundless mercy."
        ),
        HadithModel(
            id = "h7",
            number = 7,
            arabic = "إِنَّ الصِّدْقَ يَهْدِي إِلَى البِرِّ، وَإِنَّ البِرَّ يَهْدِي إِلَى الجَنَّةِ",
            text = "Truthfulness leads to righteousness, and righteousness leads to Paradise. A person keeps speaking the truth until he is written with Allah as truthful.",
            narrator = "Ibn Mas'ud (r.a.)",
            source = "Sahih al-Bukhari 69; Sahih Muslim 105",
            category = s.hadithCatMorals,
            categoryKey = "morals",
            lesson = "Honesty and integrity are the direct pathways to virtue and eternal bliss."
        ),
        HadithModel(
            id = "h8",
            number = 8,
            arabic = "تَبَسُّمُكَ فِي وَجْهِ أَخِيكَ لَكَ صَدَقَةٌ",
            text = "Your smiling in the face of your brother is an act of charity for you.",
            narrator = "Abu Dharr (r.a.)",
            source = "Jami' at-Tirmidhi 36",
            category = s.hadithCatMercy,
            categoryKey = "mercy",
            lesson = "Even a simple warm smile softens hearts and earns divine reward."
        ),
        HadithModel(
            id = "h9",
            number = 9,
            arabic = "كَلِمَتَانِ خَفِيفَتَانِ عَلَى اللِّسَانِ، ثَقِيلَتَانِ فِي المِيزَانِ، حَبِيبَتَانِ إِلَى الرَّحْمَنِ: سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ العَظِيمِ",
            text = "Two words are light on the tongue, heavy in the Balance, beloved to the Most Merciful: 'Subhanallahi wa bihamdihi, Subhanallahil-Azim' (Glory and praise be to Allah, Glory be to Allah the Supreme).",
            narrator = "Abu Hurairah (r.a.)",
            source = "Sahih al-Bukhari 65; Sahih Muslim 31",
            category = s.hadithCatPrayer,
            categoryKey = "prayer",
            lesson = "Constant remembrance of Allah elevates the soul and fills the scales on the Day of Judgment."
        ),
        HadithModel(
            id = "h10",
            number = 10,
            arabic = "طَلَبُ الْعِلْمِ فَرِيضَةٌ عَلَى كُلِّ مُسْلِمٍ",
            text = "Seeking knowledge is an obligation upon every Muslim.",
            narrator = "Anas ibn Malik (r.a.)",
            source = "Sunan Ibn Majah 17",
            category = s.hadithCatKnowledge,
            categoryKey = "knowledge",
            lesson = "Pursuing beneficial knowledge enlightens the mind and empowers righteous living."
        ),
        HadithModel(
            id = "h11",
            number = 11,
            arabic = "التَّائِبُ مِنَ الذَّنْبِ كَمَنْ لا ذَنْبَ لَهُ",
            text = "The one who repents from sin is like one who has committed no sin.",
            narrator = "Ibn Mas'ud (r.a.)",
            source = "Sunan Ibn Majah 30",
            category = s.hadithCatRepentance,
            categoryKey = "repentance",
            lesson = "The door of sincere repentance is ever open to erase mistakes and cleanse the soul."
        ),
        HadithModel(
            id = "h12",
            number = 12,
            arabic = "خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ",
            text = "The best among you are those who learn the Quran and teach it.",
            narrator = "Uthman ibn Affan (r.a.)",
            source = "Sahih al-Bukhari 21",
            category = s.hadithCatKnowledge,
            categoryKey = "knowledge",
            lesson = "Engaging with the Quran through learning and teaching is the most noble deed."
        ),
        HadithModel(
            id = "h13",
            number = 13,
            arabic = "الصَّلَاةُ عِمَادُ الدِّينِ، فَمَنْ أَقَامَهَا فَقَدْ أَقَامَ الدِّينَ",
            text = "Prayer is the pillar of religion. Whoever establishes it upholds faith.",
            narrator = "Umar ibn al-Khattab (r.a.)",
            source = "Al-Bayhaqi, Shu'ab al-Iman 2550",
            category = s.hadithCatPrayer,
            categoryKey = "prayer",
            lesson = "Daily prayer is the believer's ascension and the central anchor of Islamic life."
        ),
        HadithModel(
            id = "h14",
            number = 14,
            arabic = "لا يَدْخُلُ الجَنَّةَ قَاطِعُ رَحِمٍ",
            text = "The one who severs ties of kinship will not enter Paradise.",
            narrator = "Jubayr ibn Mut'im (r.a.)",
            source = "Sahih al-Bukhari 11; Sahih Muslim 18",
            category = s.hadithCatFamily,
            categoryKey = "family",
            lesson = "Fostering kinship and caring for relatives brings divine grace and blessing."
        )
    )

    private fun getArabicHadiths(s: AppStrings): List<HadithModel> = listOf(
        HadithModel(
            id = "h1",
            number = 1,
            arabic = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى",
            text = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى.",
            narrator = "عمر بن الخطاب (رضي الله عنه)",
            source = "صحيح البخاري ١؛ صحيح مسلم ١٥٥",
            category = s.hadithCatFaith,
            categoryKey = "faith",
            lesson = "قبول سائر الأعمال والعبادات مشروط بالإخلاص وحسن النية في القلب."
        ),
        HadithModel(
            id = "h2",
            number = 2,
            arabic = "الدِّينُ النَّصِيحَةُ، قُلْنَا: لِمَنْ؟ قَالَ: لِلَّهِ وَلِكِتَابِهِ وَلِرَسُولِهِ وَلأَئِمَّةِ المُسْلِمِينَ وَعَامَّتِهِمْ",
            text = "الدِّينُ النَّصِيحَةُ، قُلْنَا: لِمَنْ؟ قَالَ: لِلَّهِ وَلِكِتَابِهِ وَلِرَسُولِهِ وَلأَئِمَّةِ المُسْلِمِينَ وَعَامَّتِهِمْ.",
            narrator = "تميم الداري (رضي الله عنه)",
            source = "صحيح مسلم ٩٥؛ أبو داود ٥٩",
            category = s.hadithCatFaith,
            categoryKey = "faith",
            lesson = "النصيحة والإخلاص هما جوهر الدين وعماد التعامل الصالح في المجتمع المسلم."
        ),
        HadithModel(
            id = "h3",
            number = 3,
            arabic = "لا يُؤْمِنُ أَحَدُكُمْ حَتَّى يُحِبَّ لأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ",
            text = "لا يُؤْمِنُ أَحَدُكُمْ حَتَّى يُحِبَّ لأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ.",
            narrator = "أنس بن مالك (رضي الله عنه)",
            source = "صحيح البخاري ٧؛ صحيح مسلم ٧١",
            category = s.hadithCatMorals,
            categoryKey = "morals",
            lesson = "محبة الخير للغير ونبذ الأنانية من كمال الإيمان وصدق الأخوة الإيمانية."
        ),
        HadithModel(
            id = "h4",
            number = 4,
            arabic = "مَنْ كَانَ يُؤْمِنُ بِاللَّهِ وَالْيَوْمِ الآخِرِ فَلْيَقُلْ خَيْرًا أَوْ لِيَصْمُتْ",
            text = "مَنْ كَانَ يُؤْمِنُ بِاللَّهِ وَالْيَوْمِ الآخِرِ فَلْيَقُلْ خَيْرًا أَوْ لِيَصْمُتْ.",
            narrator = "أبو هريرة (رضي الله عنه)",
            source = "صحيح البخاري ٣١؛ صحيح مسلم ٧٤",
            category = s.hadithCatTongue,
            categoryKey = "tongue",
            lesson = "حفظ اللسان من اللغو وفضول الكلام دليل عظيم على صدق الإيمان."
        ),
        HadithModel(
            id = "h5",
            number = 5,
            arabic = "المُسْلِمُ مَنْ سَلِمَ المُسْلِمُونَ مِنْ لِسَانِهِ وَيَدِهِ",
            text = "المُسْلِمُ مَنْ سَلِمَ المُسْلِمُونَ مِنْ لِسَانِهِ وَيَدِهِ.",
            narrator = "عبد الله بن عمرو (رضي الله عنهما)",
            source = "صحيح البخاري ٤؛ صحيح مسلم ٦٤",
            category = s.hadithCatMorals,
            categoryKey = "morals",
            lesson = "المسلم الحق عنوان الأمان والسلام، لا يؤذي أحداً بلسانه ولا بيده."
        ),
        HadithModel(
            id = "h6",
            number = 6,
            arabic = "الرَّاحِمُونَ يَرْحَمُهُمُ الرَّحْمَنُ، ارْحَمُوا مَنْ فِي الأَرْضِ يَرْحَمْكُمْ مَنْ فِي السَّمَاءِ",
            text = "الرَّاحِمُونَ يَرْحَمُهُمُ الرَّحْمَنُ، ارْحَمُوا مَنْ فِي الأَرْضِ يَرْحَمْكُمْ مَنْ فِي السَّمَاءِ.",
            narrator = "عبد الله بن عمرو (رضي الله عنهما)",
            source = "جامع الترمذي ١٦؛ أبو داود ٥٨",
            category = s.hadithCatMercy,
            categoryKey = "mercy",
            lesson = "الرحمة بالخلق واستشعار معاناتهم مفتاح لنيل رحمة الله الواسعة."
        ),
        HadithModel(
            id = "h7",
            number = 7,
            arabic = "إِنَّ الصِّدْقَ يَهْدِي إِلَى البِرِّ، وَإِنَّ البِرَّ يَهْدِي إِلَى الجَنَّةِ",
            text = "إِنَّ الصِّدْقَ يَهْدِي إِلَى البِرِّ، وَإِنَّ البِرَّ يَهْدِي إِلَى الجَنَّةِ، وَإِنَّ الرَّجُلَ لَيَصْدُقُ حَتَّى يُكْتَبَ عِنْدَ اللَّهِ صِدِّيقًا.",
            narrator = "ابن مسعود (رضي الله عنه)",
            source = "صحيح البخاري ٦٩؛ صحيح مسلم ١٠٥",
            category = s.hadithCatMorals,
            categoryKey = "morals",
            lesson = "الصدق في القول والعمل سبيل البر والهدى وباب النعيم المقيم."
        ),
        HadithModel(
            id = "h8",
            number = 8,
            arabic = "تَبَسُّمُكَ فِي وَجْهِ أَخِيكَ لَكَ صَدَقَةٌ",
            text = "تَبَسُّمُكَ فِي وَجْهِ أَخِيكَ لَكَ صَدَقَةٌ.",
            narrator = "أبو ذر الغفاري (رضي الله عنه)",
            source = "جامع الترمذي ٣٦",
            category = s.hadithCatMercy,
            categoryKey = "mercy",
            lesson = "طلاقة الوجه والابتسامة الصادقة صدقة جليلة تؤلف القلوب وتنشر المحبة."
        ),
        HadithModel(
            id = "h9",
            number = 9,
            arabic = "كَلِمَتَانِ خَفِيفَتَانِ عَلَى اللِّسَانِ، ثَقِيلَتَانِ فِي المِيزَانِ، حَبِيبَتَانِ إِلَى الرَّحْمَنِ: سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ العَظِيمِ",
            text = "كَلِمَتَانِ خَفِيفَتَانِ عَلَى اللِّسَانِ، ثَقِيلَتَانِ فِي المِيزَانِ، حَبِيبَتَانِ إِلَى الرَّحْمَنِ: سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ العَظِيمِ.",
            narrator = "أبو هريرة (رضي الله عنه)",
            source = "صحيح البخاري ٦٥؛ صحيح مسلم ٣١",
            category = s.hadithCatPrayer,
            categoryKey = "prayer",
            lesson = "مداومة الذكر والتسبيح من أيسر القربات وأعظمها أجراً عند الله تعالى."
        ),
        HadithModel(
            id = "h10",
            number = 10,
            arabic = "طَلَبُ الْعِلْمِ فَرِيضَةٌ عَلَى كُلِّ مُسْلِمٍ",
            text = "طَلَبُ الْعِلْمِ فَرِيضَةٌ عَلَى كُلِّ مُسْلِمٍ.",
            narrator = "أنس بن مالك (رضي الله عنه)",
            source = "سنن ابن ماجه ١٧",
            category = s.hadithCatKnowledge,
            categoryKey = "knowledge",
            lesson = "تحصيل العلم الشرعي والنافع أساس العبادة الصحيحة وبناء المجتمع الصالح."
        ),
        HadithModel(
            id = "h11",
            number = 11,
            arabic = "التَّائِبُ مِنَ الذَّنْبِ كَمَنْ لا ذَنْبَ لَهُ",
            text = "التَّائِبُ مِنَ الذَّنْبِ كَمَنْ لا ذَنْبَ لَهُ.",
            narrator = "ابن مسعود (رضي الله عنه)",
            source = "سنن ابن ماجه ٣٠",
            category = s.hadithCatRepentance,
            categoryKey = "repentance",
            lesson = "التوبة الصادقة تمحو ما قبلها من الخطايا وتفتح أبواب المغفرة والرحمة."
        ),
        HadithModel(
            id = "h12",
            number = 12,
            arabic = "خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ",
            text = "خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ.",
            narrator = "عثمان بن عفان (رضي الله عنه)",
            source = "صحيح البخاري ٢١",
            category = s.hadithCatKnowledge,
            categoryKey = "knowledge",
            lesson = "حفظ القرآن الكريم وتدبر معانيه وتعليمه من أشرف المقامات الإيمانية."
        ),
        HadithModel(
            id = "h13",
            number = 13,
            arabic = "الصَّلَاةُ عِمَادُ الدِّينِ، فَمَنْ أَقَامَهَا فَقَدْ أَقَامَ الدِّينَ",
            text = "الصَّلَاةُ عِمَادُ الدِّينِ، فَمَنْ أَقَامَهَا فَقَدْ أَقَامَ الدِّينَ.",
            narrator = "عمر بن الخطاب (رضي الله عنه)",
            source = "البيهقي، شعب الإيمان ٢٥٥٠",
            category = s.hadithCatPrayer,
            categoryKey = "prayer",
            lesson = "الصلاة عماد الدين ومعراج المؤمن وحصنه الحصين في كل وقت."
        ),
        HadithModel(
            id = "h14",
            number = 14,
            arabic = "لا يَدْخُلُ الجَنَّةَ قَاطِعُ رَحِمٍ",
            text = "لا يَدْخُلُ الجَنَّةَ قَاطِعُ رَحِمٍ.",
            narrator = "جبير بن مطعم (رضي الله عنه)",
            source = "صحيح البخاري ١١؛ صحيح مسلم ١٨",
            category = s.hadithCatFamily,
            categoryKey = "family",
            lesson = "صلة الأرحام وتفقد الأهل والأقارب من أوجب الواجبات لنيل رضا الرحمن."
        )
    )

    private fun getIndonesianHadiths(s: AppStrings): List<HadithModel> = listOf(
        HadithModel(
            id = "h1",
            number = 1,
            arabic = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى",
            text = "Sesungguhnya setiap amal perbuatan tergantung pada niatnya, dan setiap orang akan mendapatkan sesuai dengan apa yang ia niatkan.",
            narrator = "Umar bin Khattab (r.a.)",
            source = "HR. Bukhari no. 1; Muslim no. 155",
            category = s.hadithCatFaith,
            categoryKey = "faith",
            lesson = "Diterimanya setiap amal dan ibadah bergantung pada keikhlasan niat di dalam hati."
        ),
        HadithModel(
            id = "h2",
            number = 2,
            arabic = "الدِّينُ النَّصِيحَةُ، قُلْنَا: لِمَنْ؟ قَالَ: لِلَّهِ وَلِكِتَابِهِ وَلِرَسُولِهِ وَلأَئِمَّةِ المُسْلِمِينَ وَعَامَّتِهِمْ",
            text = "Agama adalah ketulusan (nasihat). Kami bertanya: 'Bagi siapa?' Beliau bersabda: 'Bagi Allah, Kitab-Nya, Rasul-Nya, para pemimpin kaum muslimin, dan kaum muslimin seluruhnya.'",
            narrator = "Tamim ad-Dari (r.a.)",
            source = "HR. Muslim no. 95; Abu Dawud no. 59",
            category = s.hadithCatFaith,
            categoryKey = "faith",
            lesson = "Keikhlasan dan saling menasihati adalah inti ajaran agama."
        ),
        HadithModel(
            id = "h3",
            number = 3,
            arabic = "لا يُؤْمِنُ أَحَدُكُمْ حَتَّى يُحِبَّ لأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ",
            text = "Tidaklah beriman salah seorang di antara kalian sampai ia mencintai untuk saudaranya apa yang ia cintai untuk dirinya sendiri.",
            narrator = "Anas bin Malik (r.a.)",
            source = "HR. Bukhari no. 7; Muslim no. 71",
            category = s.hadithCatMorals,
            categoryKey = "morals",
            lesson = "Persaudaraan dan kepedulian adalah syarat kesempurnaan iman."
        ),
        HadithModel(
            id = "h4",
            number = 4,
            arabic = "مَنْ كَانَ يُؤْمِنُ بِاللَّهِ وَالْيَوْمِ الآخِرِ فَلْيَقُلْ خَيْرًا أَوْ لِيَصْمُتْ",
            text = "Barangsiapa beriman kepada Allah dan hari akhir, hendaklah ia berkata yang baik atau diam.",
            narrator = "Abu Hurairah (r.a.)",
            source = "HR. Bukhari no. 31; Muslim no. 74",
            category = s.hadithCatTongue,
            categoryKey = "tongue",
            lesson = "Menjaga lisan dari perkataan sia-sia merupakan cerminan keimanan."
        ),
        HadithModel(
            id = "h5",
            number = 5,
            arabic = "المُسْلِمُ مَنْ سَلِمَ المُسْلِمُونَ مِنْ لِسَانِهِ وَيَدِهِ",
            text = "Seorang muslim sejati adalah orang yang muslim lainnya selamat dari gangguan lisan dan tangannya.",
            narrator = "Abdullah bin Amr (r.a.)",
            source = "HR. Bukhari no. 4; Muslim no. 64",
            category = s.hadithCatMorals,
            categoryKey = "morals",
            lesson = "Muslim sejati selalu memberikan rasa aman dan tidak merugikan orang lain."
        ),
        HadithModel(
            id = "h6",
            number = 6,
            arabic = "الرَّاحِمُونَ يَرْحَمُهُمُ الرَّحْمَنُ، ارْحَمُوا مَنْ فِي الأَرْضِ يَرْحَمْكُمْ مَنْ فِي السَّمَاءِ",
            text = "Orang-orang yang penyayang akan disayangi oleh Dzat Yang Maha Penyayang. Sayangilah siapa yang ada di bumi, niscaya yang di langit akan menyayangimu.",
            narrator = "Abdullah bin Amr (r.a.)",
            source = "HR. Tirmidzi no. 16; Abu Dawud no. 58",
            category = s.hadithCatMercy,
            categoryKey = "mercy",
            lesson = "Kasih sayang kepada sesama makhluk mengundang rahmat Allah yang luas."
        ),
        HadithModel(
            id = "h7",
            number = 7,
            arabic = "إِنَّ الصِّدْقَ يَهْدِي إِلَى البِرِّ، وَإِنَّ البِرَّ يَهْدِي إِلَى الجَنَّةِ",
            text = "Sesungguhnya kejujuran menuntun kepada kebaikan, dan kebaikan menuntun ke Surga. Seseorang senantiasa jujur hingga dicatat di sisi Allah sebagai orang yang jujur.",
            narrator = "Ibnu Mas'ud (r.a.)",
            source = "HR. Bukhari no. 69; Muslim no. 105",
            category = s.hadithCatMorals,
            categoryKey = "morals",
            lesson = "Kejujuran adalah pondasi utama kebaikan dan keselamatan abadi."
        ),
        HadithModel(
            id = "h8",
            number = 8,
            arabic = "تَبَسُّمُكَ فِي وَجْهِ أَخِيكَ لَكَ صَدَقَةٌ",
            text = "Senyumanmu di hadapan saudaramu adalah sedekah bagimu.",
            narrator = "Abu Dzar (r.a.)",
            source = "HR. Tirmidzi no. 36",
            category = s.hadithCatMercy,
            categoryKey = "mercy",
            lesson = "Senyuman tulus adalah sedekah ringan yang merekatkan persaudaraan."
        ),
        HadithModel(
            id = "h9",
            number = 9,
            arabic = "كَلِمَتَانِ خَفِيفَتَانِ عَلَى اللِّسَانِ، ثَقِيلَتَانِ فِي المِيزَانِ، حَبِيبَتَانِ إِلَى الرَّحْمَنِ: سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ العَظِيمِ",
            text = "Dua kalimat yang ringan di lisan, berat di timbangan, dan dicintai oleh Ar-Rahman: 'Subhanallahi wa bihamdihi, Subhanallahil 'Azhim' (Maha Suci Allah dengan memuji-Nya, Maha Suci Allah Yang Maha Agung).",
            narrator = "Abu Hurairah (r.a.)",
            source = "HR. Bukhari no. 65; Muslim no. 31",
            category = s.hadithCatPrayer,
            categoryKey = "prayer",
            lesson = "Dzikir yang istiqomah membawa pahala berlimpah di sisi Allah."
        ),
        HadithModel(
            id = "h10",
            number = 10,
            arabic = "طَلَبُ الْعِلْمِ فَرِيضَةٌ عَلَى كُلِّ مُسْلِمٍ",
            text = "Menuntut ilmu itu wajib atas setiap muslim.",
            narrator = "Anas bin Malik (r.a.)",
            source = "HR. Ibnu Majah no. 17",
            category = s.hadithCatKnowledge,
            categoryKey = "knowledge",
            lesson = "Menuntut ilmu yang bermanfaat adalah pondasi ketaatan seorang muslim."
        ),
        HadithModel(
            id = "h11",
            number = 11,
            arabic = "التَّائِبُ مِنَ الذَّنْبِ كَمَنْ لا ذَنْبَ لَهُ",
            text = "Orang yang bertaubat dari dosa seperti orang yang tidak memiliki dosa.",
            narrator = "Ibnu Mas'ud (r.a.)",
            source = "HR. Ibnu Majah no. 30",
            category = s.hadithCatRepentance,
            categoryKey = "repentance",
            lesson = "Pintu taubat yang tulus senantiasa terbuka dan menghapus kesalahan."
        ),
        HadithModel(
            id = "h12",
            number = 12,
            arabic = "خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ",
            text = "Sebaik-baik kalian adalah orang yang belajar Al-Qur'an dan mengajarkannya.",
            narrator = "Utsman bin Affan (r.a.)",
            source = "HR. Bukhari no. 21",
            category = s.hadithCatKnowledge,
            categoryKey = "knowledge",
            lesson = "Mempelajari dan mengajarkan Al-Qur'an adalah amal yang paling mulia."
        ),
        HadithModel(
            id = "h13",
            number = 13,
            arabic = "الصَّلَاةُ عِمَادُ الدِّينِ، فَمَنْ أَقَامَهَا فَقَدْ أَقَامَ الدِّينَ",
            text = "Shalat adalah tiang agama. Barangsiapa menegakkannya maka ia telah menegakkan agama.",
            narrator = "Umar bin Khattab (r.a.)",
            source = "Al-Baihaqi, Syu'abul Iman no. 2550",
            category = s.hadithCatPrayer,
            categoryKey = "prayer",
            lesson = "Shalat fardhu adalah pilar utama yang menjaga kokohnya keimanan seorang mukmin."
        ),
        HadithModel(
            id = "h14",
            number = 14,
            arabic = "لا يَدْخُلُ الجَنَّةَ قَاطِعُ رَحِمٍ",
            text = "Tidak akan masuk surga orang yang memutus tali silaturahmi.",
            narrator = "Jubair bin Muth'im (r.a.)",
            source = "HR. Bukhari no. 11; Muslim no. 18",
            category = s.hadithCatFamily,
            categoryKey = "family",
            lesson = "Menjaga silaturahmi dengan keluarga dan kerabat mendatangkan keberkahan hidup."
        )
    )

    private fun getUrduHadiths(s: AppStrings): List<HadithModel> = listOf(
        HadithModel(
            id = "h1",
            number = 1,
            arabic = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى",
            text = "اعمال کا دارومدار نیتوں پر ہے اور ہر شخص کے لیے وہی ہے جس کی اس نے نیت کی۔",
            narrator = "حضرت عمر بن خطاب (رضی اللہ عنہ)",
            source = "صحیح بخاری 1؛ صحیح مسلم 155",
            category = s.hadithCatFaith,
            categoryKey = "faith",
            lesson = "ہر عمل اور عبادت کی قبولیت کا انحصار دل کے خالص اخلاص اور نیت پر ہے۔"
        ),
        HadithModel(
            id = "h2",
            number = 2,
            arabic = "الدِّينُ النَّصِيحَةُ، قُلْنَا: لِمَنْ؟ قَالَ: لِلَّهِ وَلِكِتَابِهِ وَلِرَسُولِهِ وَلأَئِمَّةِ المُسْلِمِينَ وَعَامَّتِهِمْ",
            text = "دین خیر خواہی اور اخلاص کا نام ہے۔ ہم نے عرض کیا: کس کے لیے؟ آپ نے فرمایا: اللہ، اس کی کتاب، اس کے رسول، مسلمانوں کے ائمہ اور عام مسلمانوں کے لیے۔",
            narrator = "حضرت تمیم داری (رضی اللہ عنہ)",
            source = "صحیح مسلم 95؛ ابو داؤد 59",
            category = s.hadithCatFaith,
            categoryKey = "faith",
            lesson = "اخلاص اور خیر خواہی دین کی بنیادی روح ہے۔"
        ),
        HadithModel(
            id = "h3",
            number = 3,
            arabic = "لا يُؤْمِنُ أَحَدُكُمْ حَتَّى يُحِبَّ لأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ",
            text = "تم میں سے کوئی شخص اس وقت تک سچا مومن نہیں ہو سکتا جب تک وہ اپنے بھائی کے لیے وہی پسند نہ کرے جو اپنے لیے پسند کرتا ہے۔",
            narrator = "حضرت انس بن مالک (رضی اللہ عنہ)",
            source = "صحیح بخاری 7؛ صحیح مسلم 71",
            category = s.hadithCatMorals,
            categoryKey = "morals",
            lesson = "اپنے بھائی کے لیے خیر کی تمنا کرنا کامل ایمان کا تقاضا ہے۔"
        ),
        HadithModel(
            id = "h4",
            number = 4,
            arabic = "مَنْ كَانَ يُؤْمِنُ بِاللَّهِ وَالْيَوْمِ الآخِرِ فَلْيَقُلْ خَيْرًا أَوْ لِيَصْمُتْ",
            text = "جو شخص اللہ اور قیامت کے دن پر ایمان رکھتا ہے، وہ اچھی بات کہے یا خاموش رہے۔",
            narrator = "حضرت ابو ہریرہ (رضی اللہ عنہ)",
            source = "صحیح بخاری 31؛ صحیح مسلم 74",
            category = s.hadithCatTongue,
            categoryKey = "tongue",
            lesson = "زبان کی حفاظت اور فضول باتوں سے پرہیز ایمان کی علامت ہے۔"
        ),
        HadithModel(
            id = "h5",
            number = 5,
            arabic = "المُسْلِمُ مَنْ سَلِمَ المُسْلِمُونَ مِنْ لِسَانِهِ وَيَدِهِ",
            text = "مسلمان وہ ہے جس کی زبان اور ہاتھ سے دوسرے مسلمان محفوظ رہیں۔",
            narrator = "حضرت عبد اللہ بن عمرو (رضی اللہ عنہ)",
            source = "صحیح بخاری 4؛ صحیح مسلم 64",
            category = s.hadithCatMorals,
            categoryKey = "morals",
            lesson = "حقیقی مسلمان امن و سلامتی کا پیکر ہوتا ہے جو کسی کو تکلیف نہیں پہنچاتا۔"
        ),
        HadithModel(
            id = "h6",
            number = 6,
            arabic = "الرَّاحِمُونَ يَرْحَمُهُمُ الرَّحْمَنُ، ارْحَمُوا مَنْ فِي الأَرْضِ يَرْحَمْكُمْ مَنْ فِي السَّمَاءِ",
            text = "رحم کرنے والوں پر رحمان رحم فرماتا ہے۔ تم زمین والوں پر رحم کرو، آسمان والا تم پر رحم فرمائے گا۔",
            narrator = "حضرت عبد اللہ بن عمرو (رضی اللہ عنہ)",
            source = "ترمذی 16؛ ابو داؤد 58",
            category = s.hadithCatMercy,
            categoryKey = "mercy",
            lesson = "مخلوقِ خدا پر شفقت و مہربانی اللہ کے فضل و کرم کا سب سے بڑا ذریعہ ہے۔"
        ),
        HadithModel(
            id = "h7",
            number = 7,
            arabic = "إِنَّ الصِّدْقَ يَهْدِي إِلَى البِرِّ، وَإِنَّ البِرَّ يَهْدِي إِلَى الجَنَّةِ",
            text = "سچائی نیکی کی طرف لے جاتی ہے اور نیکی جنت کا راستہ دکھاتی ہے، اور انسان سچ بولتا رہتا ہے یہاں تک کہ اللہ کے ہاں سچا لکھ دیا جاتا ہے۔",
            narrator = "حضرت عبد اللہ بن مسعود (رضی اللہ عنہ)",
            source = "صحیح بخاری 69؛ صحیح مسلم 105",
            category = s.hadithCatMorals,
            categoryKey = "morals",
            lesson = "سچائی انسان کو نیکی اور ابدی کامیابی سے ہمکنار کرتی ہے۔"
        ),
        HadithModel(
            id = "h8",
            number = 8,
            arabic = "تَبَسُّمُكَ فِي وَجْهِ أَخِيكَ لَكَ صَدَقَةٌ",
            text = "اپنے مسلمان بھائی کے سامنے مسکرانا تمہارے لیے صدقہ ہے۔",
            narrator = "حضرت ابو ذر غفاری (رضی اللہ عنہ)",
            source = "ترمذی 36",
            category = s.hadithCatMercy,
            categoryKey = "mercy",
            lesson = "خندہ پیشانی اور مسکراہٹ دلوں کو جوڑتی ہے اور صدقہ کا ثواب دیتی ہے۔"
        ),
        HadithModel(
            id = "h9",
            number = 9,
            arabic = "كَلِمَتَانِ خَفِيفَتَانِ عَلَى اللِّسَانِ، ثَقِيلَتَانِ فِي المِيزَانِ، حَبِيبَتَانِ إِلَى الرَّحْمَنِ: سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ العَظِيمِ",
            text = "دو کلمے زبان پر ہلکے، میزان میں بھاری اور رحمان کو بہت محبوب ہیں: 'سبحان اللہ وبحمدہ، سبحان اللہ العظیم'۔",
            narrator = "حضرت ابو ہریرہ (رضی اللہ عنہ)",
            source = "صحیح بخاری 65؛ صحیح مسلم 31",
            category = s.hadithCatPrayer,
            categoryKey = "prayer",
            lesson = "ذکر الٰہی کی پابندی آخرت کے ترازو کو وزنی بنانے کا آسان اور بہترین عمل ہے۔"
        ),
        HadithModel(
            id = "h10",
            number = 10,
            arabic = "طَلَبُ الْعِلْمِ فَرِيضَةٌ عَلَى كُلِّ مُسْلِمٍ",
            text = "علم حاصل کرنا ہر مسلمان پر فرض ہے۔",
            narrator = "حضرت انس بن مالک (رضی اللہ عنہ)",
            source = "سنن ابن ماجہ 17",
            category = s.hadithCatKnowledge,
            categoryKey = "knowledge",
            lesson = "نیک اور فائدہ مند علم حاصل کرنا صحیح بندگی کی بنیاد ہے۔"
        ),
        HadithModel(
            id = "h11",
            number = 11,
            arabic = "التَّائِبُ مِنَ الذَّنْبِ كَمَنْ لا ذَنْبَ لَهُ",
            text = "گناہ سے سچی توبہ کرنے والا ایسا ہے جیسے اس نے کوئی گناہ کیا ہی نہ ہو۔",
            narrator = "حضرت عبد اللہ بن مسعود (رضی اللہ عنہ)",
            source = "سنن ابن ماجہ 30",
            category = s.hadithCatRepentance,
            categoryKey = "repentance",
            lesson = "سچی توبہ گناہوں کو مٹا دیتی ہے اور اللہ کی بخشش کا دروازہ کھولتی ہے۔"
        ),
        HadithModel(
            id = "h12",
            number = 12,
            arabic = "خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ",
            text = "تم میں سے بہترین وہ شخص ہے جس نے قرآن سیکھا اور دوسروں کو سکھایا۔",
            narrator = "حضرت عثمان بن عفان (رضی اللہ عنہ)",
            source = "صحیح بخاری 21",
            category = s.hadithCatKnowledge,
            categoryKey = "knowledge",
            lesson = "قرآن پاک کو سیکھنا، سمجھنا اور سکھانا سب سے افضل عمل ہے۔"
        ),
        HadithModel(
            id = "h13",
            number = 13,
            arabic = "الصَّلَاةُ عِمَادُ الدِّينِ، فَمَنْ أَقَامَهَا فَقَدْ أَقَامَ الدِّينَ",
            text = "نماز دین کا ستون ہے۔ جس نے اسے قائم کیا اس نے دین کو قائم رکھا۔",
            narrator = "حضرت عمر بن خطاب (رضی اللہ عنہ)",
            source = "بیہقی، شعب الایمان 2550",
            category = s.hadithCatPrayer,
            categoryKey = "prayer",
            lesson = "نماز مومن کی معراج اور اسلامی زندگی کا سب سے مضبوط ستون ہے۔"
        ),
        HadithModel(
            id = "h14",
            number = 14,
            arabic = "لا يَدْخُلُ الجَنَّةَ قَاطِعُ رَحِمٍ",
            text = "قطع رحمی (رشتہ داریاں توڑنے) والا شخص جنت میں داخل نہیں ہوگا۔",
            narrator = "حضرت جبیر بن مطعم (رضی اللہ عنہ)",
            source = "صحیح بخاری 11؛ صحیح مسلم 18",
            category = s.hadithCatFamily,
            categoryKey = "family",
            lesson = "رشتہ داروں کے ساتھ حسن سلوک اور صلہ رحمی اللہ کی خوشنودی کا سبب ہے۔"
        )
    )
}
