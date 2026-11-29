package com.example.core.content

import androidx.annotation.StringRes
import com.example.R

/** Where a text comes from. Hadith numbers follow the standard numbering used on sunnah.com. */
sealed class Source {
    data class Quran(val ref: String) : Source()
    data class Bukhari(val number: Int) : Source()
    data class Muslim(val number: Int) : Source()
    data class AbuDawud(val number: Int) : Source()
    data class Tirmidhi(val number: Int) : Source()
}

enum class TimeOfDay { MORNING, EVENING, BOTH }

enum class DuaGroup(@StringRes val title: Int) {
    DAILY(R.string.dua_group_daily),
    FASTING(R.string.dua_group_fasting),
    FORGIVENESS(R.string.dua_group_forgiveness),
    QURAN(R.string.dua_group_quran)
}

/**
 * One remembrance or supplication. [arabic] is either typed here from the cited hadith or, for
 * Qur'anic text, taken from [QuranSnippets] (the bundled Tanzil text) through [quranKeys].
 */
data class Dhikr(
    val id: String,
    val arabic: String,
    val transliteration: String,
    @StringRes val meaning: Int,
    val count: Int,
    val sources: List<Source>,
    @StringRes val note: Int? = null,
    val time: TimeOfDay = TimeOfDay.BOTH,
    val group: DuaGroup? = null,
    @StringRes val title: Int? = null
)

object Adhkar {

    private fun quran(vararg keys: String): String = keys.joinToString(" ۝ ") { QuranSnippets.arabic[it] ?: "" }
    private fun quranDua(key: String): String = QuranSnippets.duaArabic[key] ?: QuranSnippets.arabic[key] ?: ""

    // ---- Tasbih after the obligatory prayers: 33 + 33 + 34 ----

    val SUBHANALLAH = Dhikr("subhanallah", "سُبْحَانَ اللَّهِ", "Subḥān Allāh", R.string.m_subhanallah, 33,
        listOf(Source.Bukhari(843), Source.Muslim(596)))
    val ALHAMDULILLAH = Dhikr("alhamdulillah", "الْحَمْدُ لِلَّهِ", "Al-ḥamdu lillāh", R.string.m_alhamdulillah, 33,
        listOf(Source.Bukhari(843), Source.Muslim(596)))
    val ALLAHUAKBAR = Dhikr("allahuakbar", "اللَّهُ أَكْبَرُ", "Allāhu akbar", R.string.m_allahuakbar, 34,
        listOf(Source.Bukhari(843), Source.Muslim(596)))

    val AFTER_PRAYER = listOf(SUBHANALLAH, ALHAMDULILLAH, ALLAHUAKBAR)

    val LA_ILAHA = Dhikr("la_ilaha", "لَا إِلَهَ إِلَّا اللَّهُ", "Lā ilāha illallāh", R.string.m_la_ilaha, 100,
        listOf(Source.Tirmidhi(3383)), R.string.n_la_ilaha)

    // ---- Tesbihat after each obligatory prayer, in order (Muslim 591, 597; Abu Dawud 1523) ----

    private val TSB_ISTIGHFAR = Dhikr("tsb_istighfar", "أَسْتَغْفِرُ اللَّهَ", "Astaghfirullāh", R.string.m_tsb_istighfar, 3,
        listOf(Source.Muslim(591)))
    private val TSB_SALAM = Dhikr("tsb_salam", "اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ",
        "Allāhumma antas-salāmu wa minkas-salām, tabārakta yā dhal-jalāli wal-ikrām", R.string.m_tsb_salam, 1, listOf(Source.Muslim(591)))
    private val TSB_KURSI = Dhikr("tsb_kursi", quran("2:255"), "Āyat al-Kursī", R.string.m_ayat_kursi, 1, listOf(Source.Quran("2:255")))
    private val TSB_SUBHANALLAH = Dhikr("tsb_subhanallah", "سُبْحَانَ اللَّهِ", "Subḥān Allāh", R.string.m_subhanallah, 33, listOf(Source.Muslim(597)))
    private val TSB_ALHAMDULILLAH = Dhikr("tsb_alhamdulillah", "الْحَمْدُ لِلَّهِ", "Al-ḥamdu lillāh", R.string.m_alhamdulillah, 33, listOf(Source.Muslim(597)))
    private val TSB_ALLAHUAKBAR = Dhikr("tsb_allahuakbar", "اللَّهُ أَكْبَرُ", "Allāhu akbar", R.string.m_allahuakbar, 33, listOf(Source.Muslim(597)))
    private val TSB_TAHLIL = Dhikr("tsb_tahlil", "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ، وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ", "Lā ilāha illallāhu waḥdahū lā sharīka lah, lahul-mulku wa lahul-ḥamd, wa huwa ʿalā kulli shayʾin qadīr", R.string.m_tahlil, 1, listOf(Source.Muslim(597)), R.string.n_tsb_tahlil)
    private val TSB_TAHLIL10 = Dhikr("tsb_tahlil10", "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ، يُحْيِي وَيُمِيتُ، وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
        "Lā ilāha illallāhu waḥdahū lā sharīka lah, lahul-mulku wa lahul-ḥamd, yuḥyī wa yumīt, wa huwa ʿalā kulli shayʾin qadīr",
        R.string.m_tsb_tahlil10, 10, listOf(Source.Tirmidhi(3474)), R.string.n_tsb_tahlil10)
    private val TSB_QULS = Dhikr("tsb_quls", quran("112:1", "112:2", "112:3", "112:4") + "\n\n" + quran("113:1", "113:2", "113:3", "113:4", "113:5") + "\n\n" +
        quran("114:1", "114:2", "114:3", "114:4", "114:5", "114:6"), "Al-Ikhlāṣ, Al-Falaq, An-Nās", R.string.m_quls, 1, listOf(Source.AbuDawud(1523)))

    /** The tesbihat of one obligatory prayer: 0 Fajr, 1 Dhuhr, 2 Asr, 3 Maghrib, 4 Isha. */
    fun tesbihat(prayer: Int): List<Dhikr> {
        val base = listOf(TSB_ISTIGHFAR, TSB_SALAM, TSB_KURSI, TSB_SUBHANALLAH, TSB_ALHAMDULILLAH, TSB_ALLAHUAKBAR, TSB_TAHLIL)
        return if (prayer == 0 || prayer == 3) base + TSB_TAHLIL10 + TSB_QULS else base + TSB_QULS
    }

    // ---- Counters ----

    val TASBIH = listOf(
        Dhikr("subhanallah_wabihamdihi", "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ", "Subḥān Allāhi wa bi-ḥamdih",
            R.string.m_subhanallah_wabihamdihi, 100, listOf(Source.Bukhari(6405)), R.string.n_subhanallah_wabihamdihi),
        Dhikr("two_words", "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ", "Subḥān Allāhi wa bi-ḥamdihi, subḥān Allāhil-ʿaẓīm",
            R.string.m_two_words, 33, listOf(Source.Bukhari(7563)), R.string.n_two_words),
        Dhikr("tahlil", "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ، وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
            "Lā ilāha illallāhu waḥdahū lā sharīka lah, lahul-mulku wa lahul-ḥamd, wa huwa ʿalā kulli shayʾin qadīr",
            R.string.m_tahlil, 100, listOf(Source.Bukhari(6403)), R.string.n_tahlil),
        Dhikr("istighfar", "أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ", "Astaghfirullāha wa atūbu ilayh",
            R.string.m_istighfar, 100, listOf(Source.Bukhari(6307), Source.Muslim(2702)), R.string.n_istighfar),
        Dhikr("la_hawla", "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ", "Lā ḥawla wa lā quwwata illā billāh",
            R.string.m_la_hawla, 33, listOf(Source.Bukhari(6384)), R.string.n_la_hawla),
        Dhikr("salawat",
            "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ، كَمَا صَلَّيْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ، إِنَّكَ حَمِيدٌ مَجِيدٌ، اللَّهُمَّ بَارِكْ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ، كَمَا بَارَكْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ، إِنَّكَ حَمِيدٌ مَجِيدٌ",
            "Allāhumma ṣalli ʿalā Muḥammadin wa ʿalā āli Muḥammad, kamā ṣallayta ʿalā Ibrāhīma wa ʿalā āli Ibrāhīm, innaka ḥamīdun majīd. Allāhumma bārik ʿalā Muḥammadin wa ʿalā āli Muḥammad, kamā bārakta ʿalā Ibrāhīma wa ʿalā āli Ibrāhīm, innaka ḥamīdun majīd",
            R.string.m_salawat, 10, listOf(Source.Quran("33:56"), Source.Bukhari(3370)))
    )

    /** The counted remembrances on the Dhikr tab, each with its number. */
    val COUNTERS: List<Dhikr> get() = listOf(SUBHANALLAH, ALHAMDULILLAH, ALLAHUAKBAR, LA_ILAHA) + TASBIH

    // ---- Morning and evening ----

    val MORNING_EVENING = listOf(
        Dhikr("quls", quran("112:1", "112:2", "112:3", "112:4") + "\n\n" + quran("113:1", "113:2", "113:3", "113:4", "113:5") + "\n\n" +
            quran("114:1", "114:2", "114:3", "114:4", "114:5", "114:6"),
            "Al-Ikhlāṣ, Al-Falaq, An-Nās", R.string.m_quls, 3,
            listOf(Source.AbuDawud(5082), Source.Tirmidhi(3575)), R.string.n_quls),
        Dhikr("sayyid_istighfar",
            "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ لَكَ بِذَنْبِي فَاغْفِرْ لِي، فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            "Allāhumma anta rabbī lā ilāha illā ant, khalaqtanī wa ana ʿabduk, wa ana ʿalā ʿahdika wa waʿdika mastaṭaʿt, aʿūdhu bika min sharri mā ṣanaʿt, abūʾu laka bi-niʿmatika ʿalayy, wa abūʾu laka bi-dhanbī faghfir lī, fa-innahū lā yaghfirudh-dhunūba illā ant",
            R.string.m_sayyid_istighfar, 1, listOf(Source.Bukhari(6306)), R.string.n_sayyid_istighfar),
        Dhikr("bismillah_protection",
            "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ، وَهُوَ السَّمِيعُ الْعَلِيمُ",
            "Bismillāhil-ladhī lā yaḍurru maʿasmihī shayʾun fil-arḍi wa lā fis-samāʾ, wa huwas-samīʿul-ʿalīm",
            R.string.m_bismillah_protection, 3, listOf(Source.AbuDawud(5088), Source.Tirmidhi(3388)), R.string.n_bismillah_protection),
        Dhikr("bika_asbahna",
            "اللَّهُمَّ بِكَ أَصْبَحْنَا، وَبِكَ أَمْسَيْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ النُّشُورُ",
            "Allāhumma bika aṣbaḥnā, wa bika amsaynā, wa bika naḥyā, wa bika namūtu, wa ilaykan-nushūr",
            R.string.m_bika_asbahna, 1, listOf(Source.AbuDawud(5068), Source.Tirmidhi(3391)), time = TimeOfDay.MORNING),
        Dhikr("bika_amsayna",
            "اللَّهُمَّ بِكَ أَمْسَيْنَا، وَبِكَ أَصْبَحْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ الْمَصِيرُ",
            "Allāhumma bika amsaynā, wa bika aṣbaḥnā, wa bika naḥyā, wa bika namūtu, wa ilaykal-maṣīr",
            R.string.m_bika_amsayna, 1, listOf(Source.AbuDawud(5068), Source.Tirmidhi(3391)), time = TimeOfDay.EVENING),
        Dhikr("kalimat_tammat",
            "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ",
            "Aʿūdhu bi-kalimātillāhit-tāmmāti min sharri mā khalaq",
            R.string.m_kalimat_tammat, 3, listOf(Source.Muslim(2709)), time = TimeOfDay.EVENING),
        Dhikr("subhanallah_100", "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ", "Subḥān Allāhi wa bi-ḥamdih",
            R.string.m_subhanallah_wabihamdihi, 100, listOf(Source.Muslim(2692)), R.string.n_morning_100)
    )

    // ---- Du'as ----

    val DUAS = listOf(
        Dhikr("waking", "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ",
            "Al-ḥamdu lillāhil-ladhī aḥyānā baʿda mā amātanā wa ilayhin-nushūr",
            R.string.m_waking, 1, listOf(Source.Bukhari(6324)), R.string.n_waking, group = DuaGroup.DAILY, title = R.string.t_waking),
        Dhikr("adhan", "اللَّهُمَّ رَبَّ هَذِهِ الدَّعْوَةِ التَّامَّةِ، وَالصَّلَاةِ الْقَائِمَةِ، آتِ مُحَمَّدًا الْوَسِيلَةَ وَالْفَضِيلَةَ، وَابْعَثْهُ مَقَامًا مَحْمُودًا الَّذِي وَعَدْتَهُ",
            "Allāhumma rabba hādhihid-daʿwatit-tāmmah, waṣ-ṣalātil-qāʾimah, āti Muḥammadanil-wasīlata wal-faḍīlah, wabʿath-hu maqāman maḥmūdanil-ladhī waʿadtah",
            R.string.m_adhan_dua, 1, listOf(Source.Bukhari(614)), R.string.n_adhan_dua, group = DuaGroup.DAILY, title = R.string.t_adhan),
        Dhikr("sleeping", "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا", "Bismika Allāhumma amūtu wa aḥyā",
            R.string.m_sleeping, 1, listOf(Source.Bukhari(6324)), R.string.n_sleeping, group = DuaGroup.DAILY, title = R.string.t_sleeping),
        Dhikr("ayat_kursi", quran("2:255"), "Āyat al-Kursī", R.string.m_ayat_kursi, 1,
            listOf(Source.Quran("2:255"), Source.Bukhari(2311)), R.string.n_ayat_kursi, group = DuaGroup.DAILY, title = R.string.t_ayat_kursi),
        Dhikr("leaving_home", "بِسْمِ اللَّهِ، تَوَكَّلْتُ عَلَى اللَّهِ، وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
            "Bismillāh, tawakkaltu ʿalallāh, wa lā ḥawla wa lā quwwata illā billāh",
            R.string.m_leaving_home, 1, listOf(Source.AbuDawud(5095), Source.Tirmidhi(3426)), R.string.n_leaving_home, group = DuaGroup.DAILY, title = R.string.t_leaving_home),
        Dhikr("before_eating", "بِسْمِ اللَّهِ", "Bismillāh", R.string.m_before_eating, 1,
            listOf(Source.Bukhari(5376)), R.string.n_before_eating, group = DuaGroup.DAILY, title = R.string.t_before_eating),
        Dhikr("after_eating", "الْحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنِي هَذَا، وَرَزَقَنِيهِ مِنْ غَيْرِ حَوْلٍ مِنِّي وَلَا قُوَّةٍ",
            "Al-ḥamdu lillāhil-ladhī aṭʿamanī hādhā, wa razaqanīhi min ghayri ḥawlin minnī wa lā quwwah",
            R.string.m_after_eating, 1, listOf(Source.AbuDawud(4023), Source.Tirmidhi(3458)), group = DuaGroup.DAILY, title = R.string.t_after_eating),
        Dhikr("enter_mosque", "اللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ", "Allāhummaftaḥ lī abwāba raḥmatik",
            R.string.m_enter_mosque, 1, listOf(Source.Muslim(713)), group = DuaGroup.DAILY, title = R.string.t_enter_mosque),
        Dhikr("leave_mosque", "اللَّهُمَّ إِنِّي أَسْأَلُكَ مِنْ فَضْلِكَ", "Allāhumma innī asʾaluka min faḍlik",
            R.string.m_leave_mosque, 1, listOf(Source.Muslim(713)), group = DuaGroup.DAILY, title = R.string.t_leave_mosque),

        Dhikr("iftar", "ذَهَبَ الظَّمَأُ، وَابْتَلَّتِ الْعُرُوقُ، وَثَبَتَ الْأَجْرُ إِنْ شَاءَ اللَّهُ",
            "Dhahabaẓ-ẓamaʾ, wabtallatil-ʿurūq, wa thabatal-ajru in shāʾ Allāh",
            R.string.m_iftar, 1, listOf(Source.AbuDawud(2357)), R.string.n_iftar, group = DuaGroup.FASTING, title = R.string.t_iftar),
        Dhikr("qadr", "اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي", "Allāhumma innaka ʿafuwwun tuḥibbul-ʿafwa faʿfu ʿannī",
            R.string.m_qadr, 1, listOf(Source.Tirmidhi(3513)), R.string.n_qadr, group = DuaGroup.FASTING, title = R.string.t_qadr),

        Dhikr("adam", quranDua("7:23"), "Rabbanā ẓalamnā anfusanā wa in lam taghfir lanā wa tarḥamnā la-nakūnanna minal-khāsirīn",
            R.string.m_adam, 1, listOf(Source.Quran("7:23")), group = DuaGroup.FORGIVENESS, title = R.string.t_adam),
        Dhikr("yunus", quranDua("21:87"), "Lā ilāha illā anta subḥānaka innī kuntu minaẓ-ẓālimīn",
            R.string.m_yunus, 1, listOf(Source.Quran("21:87")), group = DuaGroup.FORGIVENESS, title = R.string.t_yunus),
        Dhikr("istighfar_parents", quranDua("14:41"), "Rabbanaghfir lī wa li-wālidayya wa lil-muʾminīna yawma yaqūmul-ḥisāb",
            R.string.m_istighfar_parents, 1, listOf(Source.Quran("14:41")), group = DuaGroup.FORGIVENESS, title = R.string.t_istighfar_parents),

        Dhikr("rabbana_atina", quranDua("2:201"), "Rabbanā ātinā fid-dunyā ḥasanatan wa fil-ākhirati ḥasanatan wa qinā ʿadhāban-nār",
            R.string.m_rabbana_atina, 1, listOf(Source.Quran("2:201")), group = DuaGroup.QURAN, title = R.string.t_rabbana_atina),
        Dhikr("steadfast_heart", quranDua("3:8"), "Rabbanā lā tuzigh qulūbanā baʿda idh hadaytanā wa hab lanā min ladunka raḥmah, innaka antal-wahhāb",
            R.string.m_steadfast_heart, 1, listOf(Source.Quran("3:8")), group = DuaGroup.QURAN, title = R.string.t_steadfast_heart),
        Dhikr("knowledge", quranDua("20:114"), "Rabbi zidnī ʿilmā", R.string.m_knowledge, 1,
            listOf(Source.Quran("20:114")), group = DuaGroup.QURAN, title = R.string.t_knowledge),
        Dhikr("parents", quranDua("17:24"), "Rabbir-ḥamhumā kamā rabbayānī ṣaghīrā", R.string.m_parents, 1,
            listOf(Source.Quran("17:24")), group = DuaGroup.QURAN, title = R.string.t_parents),
        Dhikr("prayer_family", quranDua("14:40"), "Rabbij-ʿalnī muqīmaṣ-ṣalāti wa min dhurriyyatī, rabbanā wa taqabbal duʿāʾ",
            R.string.m_prayer_family, 1, listOf(Source.Quran("14:40")), group = DuaGroup.QURAN, title = R.string.t_prayer_family),
        Dhikr("family", quranDua("25:74"), "Rabbanā hab lanā min azwājinā wa dhurriyyātinā qurrata aʿyunin wajʿalnā lil-muttaqīna imāmā",
            R.string.m_family, 1, listOf(Source.Quran("25:74")), group = DuaGroup.QURAN, title = R.string.t_family),
        Dhikr("burden", quranDua("2:286"), "Rabbanā lā tuʾākhidhnā in nasīnā aw akhṭaʾnā …", R.string.m_burden, 1,
            listOf(Source.Quran("2:286")), group = DuaGroup.QURAN, title = R.string.t_burden)
    )

    /** Every counter-able item, for looking up a saved selection. */
    val ALL: List<Dhikr> get() = AFTER_PRAYER + LA_ILAHA + TASBIH + MORNING_EVENING + DUAS + tesbihat(0)

    fun byId(id: String): Dhikr? = ALL.firstOrNull { it.id == id }
}
