package com.example.util

import com.example.ui.theme.AppStrings

data class TasbihatStep(
    val stepOrder: Int,
    val title: String,
    val subtitle: String = "",
    val timingBadge: String = "Farzdan Sonra Okunur",
    val countTarget: Int = 1,
    val arabicText: String,
    val turkishReading: String,
    val turkishMeaning: String,
    val noteOrVirtue: String = ""
)

data class PrayerTasbihatData(
    val prayerKey: String, // "FAJR", "DHUHR", "ASR", "MAGHRIB", "ISHA"
    val prayerName: String, // "Sabah Namazı", "Öğle Namazı", etc.
    val tabName: String, // "Sabah", "Öğle", "İkindi", "Akşam", "Yatsı"
    val asrSharifTitle: String,
    val steps: List<TasbihatStep>
)

object PrayerTasbihatCatalog {

    val allPrayerTasbihats: List<PrayerTasbihatData> = listOf(
        // =========================================================================
        // 1. SABAH NAMAZI TESBİHATI
        // =========================================================================
        PrayerTasbihatData(
            prayerKey = "FAJR",
            prayerName = "Sabah Namazı Tesbihatı",
            tabName = "Sabah",
            asrSharifTitle = "Haşr Sûresi (Lâ Yestevî & Huvallâhüllezî)",
            steps = listOf(
                TasbihatStep(
                    stepOrder = 1,
                    title = "İstiğfar ve Selâm Duası",
                    subtitle = "Farzın selâmından hemen sonra 3 istiğfar ile okunur",
                    timingBadge = "Farzdan Hemen Sonra Okunur",
                    countTarget = 1,
                    arabicText = "اَللّٰهُمَّ اَنْتَ السَّلاَمُ وَ مِنْكَ السَّلاَمُ تَبَارَكْتَ يَا ذَا الْجَلاَلِ وَ اْلاِكْرَامِ",
                    turkishReading = "Allāhümme ente's-selâmü ve minke's-selâm, tebârekte yâ ze'l-celâli ve'l-ikrâm.",
                    turkishMeaning = "Allah'ım! Sen selamsın ve selamet ancak Sendendir. Ey Celal ve İkram sahibi Rabbimiz! Sen pek yücesin, her türlü noksanlıktan münezzeh ve bereketi sonsuz olansın.",
                    noteOrVirtue = "Peygamberimiz (a.s.m.) farz namazdan çıkınca üç defa istiğfar eder ve bu selam duasını okurdu."
                ),
                TasbihatStep(
                    stepOrder = 2,
                    title = "Salâten Tüncînâ (Salât-ı Münciye)",
                    subtitle = "Eller yukarı kaldırılıp açılarak okunur",
                    timingBadge = "Farzdan Sonra Okunur",
                    countTarget = 1,
                    arabicText = "اَللّٰهُمَّ صَلِّ عَلٰى سَيِّدِنَا مُحَمَّدٍ وَ عَلَٓى اٰلِ سَيِّدِنَا مُحَمَّدٍ صَلاَةً تُنْج۪ينَا بِهَا مِنْ جَم۪يعِ اْلاَهْوَالِ وَ اْلاٰفَاتِ وَ تَقْض۪ى لَنَا بِهَا جَم۪يعَ الْحَاجَاتِ وَ تُطَهِّرُنَا بِهَا مِنْ جَم۪يعِ السَّيِّئَاتِ وَ تَرْفَعُنَا بِهَا عِنْدَكَ اَعْلَى الدَّرَجَاتِ وَ تُبَلِّغُنَا بِهَٓا اَقْصَى الْغَايَاتِ مِنْ جَم۪يعِ الْخَيْرَاتِ فِى الْحَيَاةِ وَ بَعْدَ الْمَمَاتِ اٰم۪ينَ يَا مُج۪يبَ الدَّعَوَاتِ وَالْحَمْدُ لِلّٰهِ رَبِّ الْعَالَم۪ينَ",
                    turkishReading = "Allāhümme salli 'alâ seyyidinâ Muhammedin ve 'alâ âli seyyidinâ Muhammedin salâten tüncînâ bihâ min cemî'i'l-ehvâli ve'l-âfât, ve takdî lenâ bihâ cemî'a'l-hâcât, ve tutahhirunâ bihâ min cemî'i's-seyyi'ât, ve terfe'unâ bihâ 'ındeke a'le'd-derecât, ve tübelliğunâ bihâ aksa'l-gāyât, min cemî'i'l-hayrâti fi'l-hayâti ve ba'de'l-memât. Âmîn yâ mücîbe'd-da'avât, ve'l-hamdü lillâhi rabbi'l-'âlemîn.",
                    turkishMeaning = "Allah'ım! Efendimiz Muhammed'e ve âline öyle bir salât eyle ki; o salât hürmetine bizi bütün korkulardan, felaketlerden ve afetlerden kurtarasın. Bütün ihtiyaçlarımızı gideresin. Bizi bütün günahlardan ve kötülüklerden tertemiz arındırasın. Bizi katındaki en yüce derecelere yükseltesin. Ve gerek hayatta gerekse vefattan sonra bütün hayırların en son gayelerine ulaştırasın. Âmin ey dualara icabet eden Rabbimiz! Bütün hamdler âlemlerin Rabbi olan Allah'a mahsustur.",
                    noteOrVirtue = "Bütün bela ve afetlerden korunmak, hayırlı muratlara nail olmak için okunan mübarek salavattır."
                ),
                TasbihatStep(
                    stepOrder = 3,
                    title = "10 Tehlilât (Kelime-i Tevhid)",
                    subtitle = "1 defa Takdime, 9 defa Tehlilât, 10'uncuda 've ileyhi'l-masîr' eklenir",
                    timingBadge = "Farzdan Sonra Okunur",
                    countTarget = 10,
                    arabicText = "اَللّٰهُمَّ اِنَّا نُقَدِّمُ اِلَيْكَ بَيْنَ يَدَىْ كُلِّ نَفَسٍ وَ لَمْحَةٍ وَ لَحْظَةٍ وَ طَرْفَةٍ يَطْرِفُ بِهَٓا اَهْلُ السَّمٰوَاتِ وَ اَهْلُ اْلاَرَض۪ينَ شَهَادَةً اَشْهَدُ اَنْ\n\nلآَ اِلٰهَ اِلاَّ اللّٰهُ وَحْدَهُ لآَ شَر۪يكَ لَهُ لَهُ الْمُلْكُ وَ لَهُ الْحَمْدُ يُحْي۪ى وَ يُم۪يتُ وَ هُوَ حَىٌّ لاَ يَمُوتُ بِيَدِهِ الْخَيْرُ وَ هُوَ عَلٰى كُلِّ شَىْءٍ قَد۪يرٌ (٩)\n\nلآَ اِلٰهَ اِلاَّ اللّٰهُ وَحْدَهُ لآَ شَر۪يكَ لَهُ لَهُ الْمُلْكُ وَ لَهُ الْحَمْدُ يُحْي۪ى وَ يُم۪يتُ وَ هُوَ حَىٌّ لاَ يَمُوتُ بِيَدِهِ الْخَيْرُ وَ هُوَ عَلٰى كُلِّ شَىْءٍ قَد۪يرٌ وَ اِلَيْهِ الْمَص۪يرُ (١٠)",
                    turkishReading = "Takdime (1 defa):\nAllāhümme innâ nukaddimü ileyke beyne yedey külli nefesin ve lemhatin ve lahzatin ve tarfetin yatrifu bihâ ehlü's-semâvâti ve ehlü'l-aradîne şehâdeten eşhedü en:\n\n9 Defa:\nLâ ilâhe illallāhu vahdehû lâ şerîke leh, lehü'l-mülkü ve lehü'l-hamdü yuhyî ve yumît ve hüve hayyun lâ yemût bi-yedihi'l-hayr ve hüve 'alâ külli şey'in kadîr.\n\n10. Tamamlama:\nLâ ilâhe illallāhu vahdehû lâ şerîke leh, lehü'l-mülkü ve lehü'l-hamdü yuhyî ve yumît ve hüve hayyun lâ yemût bi-yedihi'l-hayr ve hüve 'alâ külli şey'in kadîr ve ileyhi'l-masîr.",
                    turkishMeaning = "Allah'tan başka hiçbir ilah yoktur; O birdir, ortağı yoktur. Mülk O'nundur, hamd O'na mahsustur. O diriltir ve öldürür. O hiç ölmeyen ebedî Hayy'dır. Bütün hayır O'nun kudret elindedir ve O her şeye hakkıyla kâdirdir. (10.da: Ve nihai dönüş yalnız O'nadır.)",
                    noteOrVirtue = "\"Kim sabah namazından sonra konuşmadan 10 defa bunu söylerse, kendisine on sevap yazılır, on günahı silinir, derecesi on kat yükselir.\" (Tirmizî)"
                ),
                TasbihatStep(
                    stepOrder = 4,
                    title = "7 İstiaze (Cehennemden Sığınma)",
                    subtitle = "Avuç içleri aşağıya çevrilerek 7 defa 'Allāhümme ecirnâ mine'n-nâr' okunur",
                    timingBadge = "Farzdan Sonra Okunur",
                    countTarget = 7,
                    arabicText = "اَللّٰهُمَّ اَجِرْنَا مِنَ النَّارِ (٧)\n\nاَللّٰهُمَّ اَجِرْنَا مِنْ كُلِّ نَارٍ ٭ اَللّٰهُمَّ اَجِرْنَا مِنْ فِتْنَةِ الدّ۪ينِيَّةِ وَ الدُّنْيَوِيَّةِ ٭ اَللّٰهُمَّ اَجِرْنَا مِنْ فِتْنَةِ اٰخِرِ الزَّمَانِ ٭ اَللّٰهُمَّ اَجِرْنَا مِنْ فِتْنَةِ الْمَس۪يحِ الدَّجَّالِ وَ السُّفْيَانِ ٭ اَللّٰهُمَّ اَجِرْنَا مِنَ الضَّلاَلاَتِ وَ الْبِدْعِيَّاتِ وَ الْبَلِيَّاتِ ٭ اَللّٰهُمَّ اَجِرْنَا مِنْ شَرِّ النَّفْسِ اْلاَمَّارَةِ ٭ اَللّٰهُمَّ اَجِرْنَا مِنْ عَذَابِ الْقَبْرِ ٭ اَللّٰهُمَّ اَجِرْنَا مِنْ عَذَابِ يَوْمِ الْقِيٰمَةِ ٭ اَللّٰهُمَّ اَجِرْنَا مِنْ عَذَابِ جَهَنَّمَ ٭ اَللّٰهُمَّ اَجِرْنَا وَ اَجِرْ وَالِدَيْنَا وَ اَحْبَابَنَا الْمُؤْمِن۪ينَ مِنَ النَّارِ",
                    turkishReading = "Allāhümme ecirnâ mine'n-nâr (7 defa).\n\nAllāhümme ecirnâ min külli nâr. Allāhümme ecirnâ min fitneti'd-dîniyyeti ve'd-dünyeviyyeh. Allāhümme ecirnâ min fitneti âhiri'z-zamân. Allāhümme ecirnâ min fitneti'l-Mesîhi'd-Deccâli ve's-Süfyân. Allāhümme ecirnâ mine'd-dalâlâti ve'l-bid'ıyyâti ve'l-beliyyât. Allāhümme ecirnâ min şerri'n-nefsi'l-emmârah. Allāhümme ecirnâ min 'azâbi'l-kabr. Allāhümme ecirnâ min 'azâbi yevmi'l-kıyâmeh. Allāhümme ecirnâ min 'azâbi cehennem. Allāhümme ecirnâ ve ecir vâlideynâ ve ahbâbene'l-mü'minîne mine'n-nâr.",
                    turkishMeaning = "Allah'ım! Bizi ateşten koru. Allah'ım! Bizi her türlü ateşten, dînî ve dünyevî fitnelerden, ahir zaman fitnesinden, Deccal ve Süfyan'ın şerrinden, nefsin şerrinden, kabir, kıyamet ve cehennem azabından koru. Bizi, anne-babamızı ve bütün müminleri cehennem ateşinden muhafaza eyle!",
                    noteOrVirtue = "Kim sabah namazından sonra konuşmadan 7 defa 'Allahümme ecirnî minen-nâr' derse o gün vefat ederse cehennemden berat verilir. (Ebû Dâvûd)"
                ),
                TasbihatStep(
                    stepOrder = 5,
                    title = "Cennete Giriş ve Şefaat Niyazı",
                    subtitle = "Avuç içleri yukarı çevrilerek okunur",
                    timingBadge = "Farzdan Sonra Okunur",
                    countTarget = 1,
                    arabicText = "بِعَفْوِكَ يَا مُج۪يرُ بِفَضْلِكَ يَا غَفَّارُ ٭ اَللّٰهُمَّ اَدْخِلْنَا الْجَنَّةَ مَعَ اْلاَبْرَارِ ٭ اَللّٰهُمَّ اَدْخِلْنَا الْجَنَّةَ مَعَ اْلاَبْرَارِ ٭ اَللّٰهُمَّ اَدْخِلْنَا وَ وَالِدَيْنَا وَ اِخْوَانَنَا وَ اَخَوَاتِنَا وَ اَقْرِبَٓائَنَا وَ اَحْبَابَنَا الْمُؤْمِن۪ينَ الْمُخْلِص۪ينَ ف۪ى خِدْمَةِ اْلا۪يمَانِ وَ الْقُرْاٰنِ اَلْجَنَّةَ مَعَ اْلاَبْرَارِ صَلِّ عَلٰى نَبِيِّكَ الْمُخْتَارِ وَ اٰلِه۪ اْلاَطْهَارِ وَ اَصْحَابِهِ اْلاَخْيَارِ وَ سَلِّمْ مَادَامَ الَّيْلُ وَ النَّهَارُ اٰم۪ينَ وَالْحَمْدُ لِلّٰهِ رَبِّ الْعَالَم۪ينَ",
                    turkishReading = "Bi-'afvike yâ Mücîr, bi-fadlike yâ Gaffâr. Allāhümme edhılne'l-cennete me'a'l-ebrâr. Allāhümme edhılne'l-cennete me'a'l-ebrâr. Allāhümme edhılnâ ve vâlideynâ ve ihvânenâ ve ehavâtinâ ve akribâenâ ve ahbâbene'l-mü'minîne'l-muhlisîne fî hidmeti'l-îmâni ve'l-Kur'ân, el-cennete me'a'l-ebrâr. Salli 'alâ nebiyyike'l-muhtâr ve âlihi'l-athâr ve ashâbihi'l-ahyâr, ve sellim mâ dâme'l-leylü ve'n-nehâr. Âmîn ve'l-hamdü lillâhi rabbi'l-'âlemîn.",
                    turkishMeaning = "Affınla ey kurtarıcı Mücîr! Fazlınla ey bağışlayıcı Gaffâr! Allah'ım! Bizi, ana-babamızı, kardeşlerimizi, akrabalarımızı ve iman kardeşlerimizi iyilerle (ebrâr) beraber cennete dahil eyle! Âmin."
                ),
                TasbihatStep(
                    stepOrder = 6,
                    title = "Tesbih Öncesi Tenzih ve Tevhid",
                    subtitle = "Tesbihattan önce okunan faziletli giriş zikri",
                    timingBadge = "Tesbih Öncesi Okunur",
                    countTarget = 1,
                    arabicText = "سُبْحَانَ اللَّهِ وَ الْحَمْدُ لِلَّهِ وَ لَا إِلَهَ إِلَّا اللَّهُ وَاللَّهُ أَكْبَرُ وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ الْعَلِيِّ الْعَظِيمِ",
                    turkishReading = "Sübhânallâhi ve'l-hamdü lillâhi ve lâ ilâhe illallāhu vallāhu ekber, ve lâ havle ve lâ kuvvete illâ billâhi'l-'Aliyyi'l-'Azîm.",
                    turkishMeaning = "Allah bütün eksikliklerden münezzehtir; hamd Allah'a mahsustur; Allah'tan başka ilah yoktur ve Allah en büyüktür. Güç ve kuvvet ancak pek yüce ve azametli olan Allah'tandır."
                ),
                TasbihatStep(
                    stepOrder = 7,
                    title = "Âyetü'l-Kürsî (Bakara 255)",
                    subtitle = "Kur'an-ı Kerim'in en faziletli âyeti",
                    timingBadge = "Tesbih Öncesi Okunur",
                    countTarget = 1,
                    arabicText = "اَللّٰهُ لَٓا اِلٰهَ اِلاَّ هُوَۚ اَلْحَيُّ الْقَيُّومُۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌۜ لَهُ مَا فِي السَّمٰوَاتِ وَمَا فِي الْاَرْضِۜ مَنْ ذَا الَّذ۪ي يَشْفَعُ عِنْدَهُٓ اِلَّا بِاِذْنِه۪ۜ يَعْلَمُ مَا بَيْنَ اَيْد۪يهِمْ وَمَا خَلْفَهُمْۚ وَلَا يُح۪يطُونَ بِشَيْءٍ مِنْ عِلْمِه۪ٓ اِلَّا بِمَا شَٓاءَۚ وَسِعَ كُرْسِيُّهُ السَّمٰوَاتِ وَالْاَرْضِۚ وَلَا يَؤُ۫دُهُ حِفْظُهُمَاۚ وَهُوَ الْعَلِيُّ الْعَظ۪يمُ",
                    turkishReading = "Allāhü lâ ilâhe illâ hüve'l-Hayyü'l-Kayyûm, lâ te'huzühû sinetüv-velâ nevm, lehû mâ fi's-semâvâti ve mâ fi'l-ard, men zellezî yeşfe'u 'ındehû illâ bi-iznih, ya'lemü mâ beyne eydîhim ve mâ halfehüm, ve lâ yuhîtûne bi-şey'im-min 'ılmihî illâ bimâ şâ', vesi'a kürsiyyühü's-semâvâti ve'l-ard, ve lâ yeûdühû hıfzuhümâ, ve hüve'l-'Aliyyü'l-'Azîm.",
                    turkishMeaning = "Allah, Kendisinden başka hiçbir ilah olmayandır; Hayy'dır, Kayyûm'dur. O'nu ne bir uyuklama tutabilir ne de uyku. Göklerde ve yerde ne varsa hepsi O'nundur. İzni olmadan katında şefaat edecek kimdir? O, kulların önlerindekini ve arkalarındakini bilir. O, çok yücedir, çok büyüktür.",
                    noteOrVirtue = "\"Kim farz namazın ardından Âyetü'l-Kürsî'yi okursa cennete girmesine sadece ölüm mani olur.\" (Nesâî)"
                ),
                TasbihatStep(
                    stepOrder = 8,
                    title = "33'er Tesbihat (Sübhânallâh, Elhamdülillâh, Allâhu Ekber)",
                    subtitle = "33 Sübhânallâh + 33 Elhamdülillâh + 33 Allâhu Ekber & Tevhid",
                    timingBadge = "Tesbih ve Zikir",
                    countTarget = 99,
                    arabicText = "سُبْحَانَ اللّٰهِ (٣٣)\nاَلْحَمْدُ لِلّٰهِ (٣٣)\nاَللّٰهُ اَكْبَرُ (٣٣)\n\nلاۤ اِلٰهَ اِلاَّ اللّٰهُ وَحْدَهُ لاَ شَرِيكَ لَهُ لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ يُحْيِى وَيُمِيتُ وَهُوَ حَىٌّ لاَ يَمُوتُ بِيَدِهِ الْخَيْرُ وَهُوَ عَلٰى كُلِّ شَىْءٍ قَدِيرٌ وَاِلَيْهِ الْمَصِيرُ",
                    turkishReading = "33 defa: Sübhânallâh\n33 defa: Elhamdülillâh\n33 defa: Allāhu Ekber\n\n100'e tamamlama:\nLâ ilâhe illallāhu vahdehû lâ şerîke leh, lehü'l-mülkü ve lehü'l-hamdü yuhyî ve yumît ve hüve hayyun lâ yemût bi-yedihi'l-hayr ve hüve 'alâ külli şey'in kadîr ve ileyhi'l-masîr.",
                    turkishMeaning = "Allah her türlü eksiklikten münezzehtir (33)\nHamd yalnız Allah'a mahsustur (33)\nAllah en büyüktür (33)\n\n100'üncü kelime: Allah'tan başka ilah yoktur; O birdir, ortağı yoktur. Mülk O'nundur, hamd O'na mahsustur. O diriltir ve öldürür. O hiç ölmeyen ebedî Hayy'dır. Bütün hayır O'nun elindedir, O her şeye kadirdir.",
                    noteOrVirtue = "\"Her farz namazın ardından bunu yapan kimsenin günahları deniz köpüğü kadar da olsa bağışlanır.\" (Müslim)"
                ),
                TasbihatStep(
                    stepOrder = 9,
                    title = "33 Kelime-i Tevhid",
                    subtitle = "1 defa 'Fâ'lem ennehû' denilerek 33 defa Kelime-i Tevhid zikredilir",
                    timingBadge = "Duadan Sonra Okunur",
                    countTarget = 33,
                    arabicText = "فَاعْلَمْ اَنَّهُ\n\nلاۤ اِلٰهَ اِلاَّ اللّٰهُ (٣٣)\n\nمُحَمَّدٌ رَسُولُ اللّٰهِ صَلَّى اللّٰهُ تَعَالٰى عَلَيْهِ وَ سَلَّمَ",
                    turkishReading = "Fâ'lem ennehû:\n33 defa: Lâ ilâhe illallāh\n\nTamamlama:\nMuhammedü'r-Rasûlüllāhi sallallāhu te'âlâ 'aleyhi ve sellem.",
                    turkishMeaning = "İyi bil ki:\n33 defa: Allah'tan başka hiçbir ilah yoktur.\n\nSonunda: Muhammed (s.a.v.) Allah'ın elçisidir.",
                    noteOrVirtue = "Zikirlerin en efdali 'Lâ ilâhe illallâh'tır."
                ),
                TasbihatStep(
                    stepOrder = 10,
                    title = "10 Melikü'l-Hakku'l-Mübîn",
                    subtitle = "10 defa zikredilir",
                    timingBadge = "Duadan Sonra Okunur",
                    countTarget = 10,
                    arabicText = "لآَ اِلٰهَ اِلاَّ اللّٰهُ اَلْمَلِكُ الْحَقُّ الْمُب۪ينُ مُحَمَّدٌ رَسُولُ اللّٰهِ صَادِقُ الْوَعْدِ اْلاَم۪ينُ (١٠)",
                    turkishReading = "Lâ ilâhe illallāhu'l-Melikü'l-Hakku'l-Mübîn, Muhammedü'r-Rasûlüllāhi sâdiku'l-va'di'l-emîn. (10 defa)",
                    turkishMeaning = "Mülkün yegâne sahibi, varlığı apaçık ve hak olan Allah'tan başka ilah yoktur. Sözünde dâima sadık ve emin olan Hz. Muhammed (s.a.v.) Allah'ın elçisidir.",
                    noteOrVirtue = "Rızkın celbine, fakirliğin def'ine ve kabir yalnızlığından kurtuluşa vesiledir."
                ),
                TasbihatStep(
                    stepOrder = 11,
                    title = "Salavatlar ve Şefaat Niyazı",
                    subtitle = "Ahzab 56 ile başlanıp 3'er salavat ve şefaat niyazı okunur",
                    timingBadge = "Duadan Sonra Okunur",
                    countTarget = 1,
                    arabicText = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّح۪يمِ\n\nاِنَّ اللّٰهَ وَ مَلَٓئِكَتَهُ يُصَلُّونَ عَلَى النَّبِىِّ يَٓا اَيُّهَا الَّذ۪ينَ اٰمَنُوا صَلُّوا عَلَيْهِ وَ سَلِّمُوا تَسْل۪يمًا ٭ لَبَّيْكَ\n\nاَللّٰهُمَّ صَلِّ عَلٰى سَيِّدِنَا مُحَمَّدٍ وَعَلَٓى اٰلِ سَيِّدِنَا مُحَمَّدٍ بِعَدَدِ كُلِّ دَٓاءٍ وَدَوَٓاءٍ وَبَارِكْ وَسَلِّمْ عَلَيْهِ وَعَلَيْهِمْ كَث۪يرًا (٣)\n\nصَلِّ وَ سَلِّمْ يَا رَبِّ عَلٰى حَب۪يبِكَ مُحَمَّدٍ وَ عَلٰى جَم۪يعِ اْلاَنْبِيَٓاءِ وَ الْمُرْسَل۪ينَ وَ عَلَٓى اٰلِ كُلٍّ وَ صَحْبِ كُلٍّ اَجْمَع۪ينَ اٰم۪ينَ وَالْحَمْدُ لِلّٰهِ رَبِّ الْعَالَم۪ينَ\n\nاَلْفُ اَلْفِ صَلاَةٍ وَ اَلْفُ اَلْفِ سَلاَمٍ عَلَيْكَ يَا رَسُولَ اللّٰهِ\nاَلْفُ اَلْفِ صَلاَةٍ وَ اَلْفُ اَلْفِ سَلاَمٍ عَلَيْكَ يَا حَب۪يبَ اللّٰهِ\nاَلْفُ اَلْفِ صَلاَةٍ وَ اَلْفُ اَلْفِ سَلاَمٍ عَلَيْكَ يَٓا اَم۪ينَ وَحْىِ اللّٰهِ",
                    turkishReading = "Bismillâhi'r-Rahmâni'r-Rahîm. İnnallāhe ve melâiketehû yusallûne 'ale'n-nebiyy... Allāhümme salli 'alâ seyyidinâ Muhammedin ve 'alâ âli seyyidinâ Muhammedin bi-'adedi külli dâin ve devâin ve bârik ve sellim 'aleyhi ve 'aleyhim kesîrâ (3 defa)...",
                    turkishMeaning = "Peygamber Efendimiz'e (s.a.v.) salat ve selamlar."
                ),
                TasbihatStep(
                    stepOrder = 12,
                    title = "Tercüman-ı İsm-i A'zâm Duası",
                    subtitle = "38 Esmâ-i Hüsnâ ile feyizli münacat",
                    timingBadge = "Duadan Sonra Okunur",
                    countTarget = 1,
                    arabicText = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّح۪يمِ\n\nسُبْحَانَكَ يَٓا اَللّٰهُ تَعَالَيْتَ يَا رَحْمٰنُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا رَح۪يمُ تَعَالَيْتَ يَا كَر۪يمُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا حَم۪يدُ تَعَالَيْتَ يَا حَك۪يمُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا مَج۪يدُ تَعَالَيْتَ يَا مَلِكُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا قُدُّوسُ تَعَالَيْتَ يَا سَلاَمُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا مُؤْمِنُ تَعَالَيْتَ يَا مُهَيْمِنُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا عَز۪يزُ تَعَالَيْتَ يَا جَبَّارُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا مُتَكَبِّرُ تَعَالَيْتَ يَا خَالِقُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\n\nاَللّٰهُمَّ اَجِرْنَا مِنَ النَّارِ وَ مِنْ نَارِ جَهَنَّمَ وَ مِنْ كُلِّ نَارٍ وَ خَلِّصْنَا مِنَ النَّارِ وَ عَافِنَا مِنَ النَّارِ وَ اَدْخِلْنَا الْجَنَّةَ مَعَ اْلاَبْرَارِ بِعَفْوِكَ يَا مُج۪يرُ بِفَضْلِكَ يَا كَر۪يمُ يَا غَفَّارُ يَا سَتَّارُ يَا عَفُوُّ يَا غَفُورُ يَا رَح۪يمُ يَا وَدُودُ",
                    turkishReading = "Sübhâneke yâ Allāh te'âleyte yâ Rahmân ecirnâ mine'n-nâr bi-'afvike yâ Rahmân... Allāhümme ecirnâ mine'n-nâr ve min nâri cehennem...",
                    turkishMeaning = "Sübhansın ey Allah! Yücesin ey Rahmân! Affınla bizi ateşten koru ey Rahmân! Allah'ım! Bizi cehennem ateşinden koru ve iyilerle cennete dahil eyle."
                ),
                TasbihatStep(
                    stepOrder = 13,
                    title = "Sabah Aşr-ı Şerifi (Haşr Sûresi 20-24)",
                    subtitle = "Lâ Yestevî Ashâbü'n-Nâri... & Huvallāhüllezî",
                    timingBadge = "Aşr-ı Şerif & Tilavet",
                    countTarget = 1,
                    arabicText = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّح۪يمِ\n\nلاَ يَسْتَو۪ٓى اَصْحَابُ النَّارِ وَاَصْحَابُ الْجَنَّةِۜ اَصْحَابُ الْجَنَّةِ هُمُ الْفَٓائِزُونَ ﴿٢٠﴾\n\nلَوْ اَنْزَلْنَا هٰذَا الْقُرْاٰنَ عَلٰى جَبَلٍ لَرَاَيْتَهُ خَاشِعًا مُتَصَدِّعًا مِنْ خَشْيَةِ اللّٰهِۜ وَتِلْكَ اْلاَمْثَالُ نَضْرِبُهَا لِلنَّاسِ لَعَلَّهُمْ يَتَفَكَّرُونَ ﴿٢١﴾\n\nهُوَ اللّٰهُ الَّذ۪ى لآَ اِلٰهَ اِلاَّ هُوَۚ عَالِمُ الْغَيْبِ وَالشَّهَادَةِۚ هُوَ الرَّحْمٰنُ الرَّح۪يمُ ﴿٢٢﴾\n\nهُوَ اللّٰهُ الَّذ۪ى لآَ اِلٰهَ اِلاَّ هُوَۚ اَلْمَلِكُ الْقُدُّوسُ السَّلاَمُ الْمُؤْمِنُ الْمُهَيْمِنُ الْعَز۪يزُ الْجَبَّارُ الْمُتَكَبِّرُۜ سُبْحَانَ اللّٰهِ عَمَّا يُشْرِكُونَ ﴿٢٣﴾\n\nهُوَ اللّٰهُ الْخَالِقُ الْبَارِىُٔ الْمُصَوِّرُ لَهُ اْلاَسْمَٓاءُ الْحُسْنٰىۜ يُسَبِّحُ لَهُ مَا فِى السَّمٰوَاتِ وَاْلاَرْضِۚ وَهُوَ الْعَز۪يزُ الْحَك۪يمُ ﴿٢٤﴾",
                    turkishReading = "Bismillâhir-Rahmânir-Rahîm.\nLâ yestevî ashâbü'n-nâri ve ashâbü'l-cenneh, ashâbü'l-cenneti hümü'l-fâizûn. (20)\nLev enzelnâ hâze'l-kur'âne 'alâ cebelin leraeytehû hâşi'am-mutesaddi'am-min haşyetillâh, ve tilke'l-emsâlü nadribuhâ lin-nâsi le'allehüm yetefekkerûn. (21)\nHüvallāhüllezî lâ ilâhe illâ hû, 'âlimü'l-gaybi ve'ş-şehâdeh, hüve'r-Rahmânü'r-Rahîm. (22)\nHüvallāhüllezî lâ ilâhe illâ hüve'l-Melikü'l-Kuddûsü's-Selâmü'l-Mü'minü'l-Müheyminü'l-'Azîzü'l-Cebbâru'l-Mütekebbir, sübhânallāhi 'ammâ yüşrikûn. (23)\nHüvallāhü'l-Hâliku'l-Bâriü'l-Musavviru lehü'l-esmâü'l-hüsnâ, yüsebbihu lehû mâ fi's-semâvâti ve'l-ard, ve hüve'l-'Azîzü'l-Hakîm. (24)",
                    turkishMeaning = "Rahmân ve Rahîm olan Allah'ın adıyla.\nCehennemliklerle cennetlikler bir olmaz. Kurtuluşa ve büyük zafere erenler ancak cennetliklerdir. (20)\nEğer biz bu Kur'an'ı bir dağın üzerine indirseydik, muhakkak ki onu Allah korkusundan baş eğip parça parça olmuş görürdün... O, Kendisinden başka hiçbir ilah bulunmayan Allah'tır. Gaybı da görünen âlemi de bilendir. O, Rahmândır, Rahîmdir... (21-24)",
                    noteOrVirtue = "\"Kim sabahleyin Haşr suresinin sonunu okursa, Allah akşama kadar ona dua edecek yetmiş bin melek vazifelendirir.\" (Tirmizî)"
                ),
                TasbihatStep(
                    stepOrder = 14,
                    title = "Fâtiha-i Şerîfe ile Hatim",
                    subtitle = "Tesbihatın sonunda Fâtiha okunur",
                    timingBadge = "Hatim & Kapanış",
                    countTarget = 1,
                    arabicText = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّح۪يمِ ﴿١﴾ اَلْحَمْدُ لِلّٰهِ رَبِّ الْعَالَم۪ينَۙ ﴿٢﴾ اَلرَّحْمٰنِ الرَّح۪يمِۙ ﴿٣﴾ مَالِكِ يَوْمِ الدّ۪ينِۜ ﴿٤﴾ اِيَّاكَ نَعْبُدُ وَاِيَّاكَ نَسْتَع۪ينُۜ ﴿٥﴾ اِهْدِنَا الصِّرَاطَ الْمُسْتَق۪يمَۙ ﴿٦﴾ صِرَاطَ الَّذ۪ينَ اَنْعَمْتَ عَلَيْهِمْۙ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّٓالّ۪ينَ ﴿٧﴾",
                    turkishReading = "Bismillâhir-Rahmânir-Rahîm. (1) Elhamdü lillâhi rabbi'l-'âlemîn. (2) Er-Rahmâni'r-Rahîm. (3) Mâliki yevmi'd-dîn. (4) İyyâke na'büdü ve iyyâke neste'în. (5) İhdine's-sırâta'l-mustakîm. (6) Sırâtallezîne en'amte 'aleyhim, gayri'l-mağdûbi 'aleyhim veled-dāllîn. Âmîn. (7)",
                    turkishMeaning = "Rahmân ve Rahîm olan Allah'ın adıyla. Hamd, âlemlerin Rabbi olan Allah'a mahsustur. O, Rahmândır, Rahîmdir. Din gününün tek mâlikidir. Yalnız Sana kulluk eder ve yalnız Senden yardım dileriz. Bizi dosdoğru yola ilet. (Âmin)"
                )
            )
        ),

        // =========================================================================
        // 2. ÖĞLE NAMAZI TESBİHATI
        // =========================================================================
        PrayerTasbihatData(
            prayerKey = "DHUHR",
            prayerName = "Öğle Namazı Tesbihatı",
            tabName = "Öğle",
            asrSharifTitle = "Fetih Sûresi (Lekad Sadakallâh & Muhammedür-Resûlullâh)",
            steps = listOf(
                TasbihatStep(
                    stepOrder = 1,
                    title = "Farz Selâmı Sonrası Selâm Duası",
                    subtitle = "Öğle namazının farzını kılıp selâm verdikten sonra okunur",
                    timingBadge = "Farzdan Hemen Sonra Okunur",
                    countTarget = 1,
                    arabicText = "اَللّٰهُمَّ اَنْتَ السَّلاَمُ وَ مِنْكَ السَّلاَمُ تَبَارَكْتَ يَا ذَا الْجَلاَلِ وَ اْلاِكْرَامِ",
                    turkishReading = "Allāhümme ente's-selâmü ve minke's-selâm, tebârekte yâ ze'l-celâli ve'l-ikrâm.",
                    turkishMeaning = "Allah'ım! Sen selamsın ve selamet ancak Sendendir. Ey Celal ve İkram sahibi Rabbimiz! Sen pek yücesin, her türlü noksanlıktan münezzeh ve bereketi sonsuz olansın.",
                    noteOrVirtue = "Farz namazın selamından sonra ilk okunan sünnet selâm duasıdır."
                ),
                TasbihatStep(
                    stepOrder = 2,
                    title = "Salâten Tüncînâ (Salât-ı Münciye)",
                    subtitle = "Eller yukarı kaldırılıp açılarak okunur",
                    timingBadge = "Farzdan Sonra Okunur",
                    countTarget = 1,
                    arabicText = "اَللّٰهُمَّ صَلِّ عَلٰى سَيِّدِنَا مُحَمَّدٍ وَ عَلَٓى اٰلِ سَيِّدِنَا مُحَمَّدٍ صَلاَةً تُنْج۪ينَا بِهَا مِنْ جَم۪يعِ اْلاَهْوَالِ وَ اْلاٰفَاتِ وَ تَقْض۪ى لَنَا بِهَا جَم۪يعَ الْحَاجَاتِ وَ تُطَهِّرُنَا بِهَا مِنْ جَم۪يعِ السَّيِّئَاتِ وَ تَرْفَعُنَا بِهَا عِنْدَكَ اَعْلَى الدَّرَجَاتِ وَ تُبَلِّغُنَا بِهَٓا اَقْصَى الْغَايَاتِ مِنْ جَم۪يعِ الْخَيْرَاتِ فِى الْحَيَاةِ وَ بَعْدَ الْمَمَاتِ اٰم۪ينَ يَا مُج۪يبَ الدَّعَوَاتِ وَالْحَمْدُ لِلّٰهِ رَبِّ الْعَالَم۪ينَ",
                    turkishReading = "Allāhümme salli 'alâ seyyidinâ Muhammedin ve 'alâ âli seyyidinâ Muhammedin salâten tüncînâ bihâ min cemî'i'l-ehvâli ve'l-âfât, ve takdî lenâ bihâ cemî'a'l-hâcât, ve tutahhirunâ bihâ min cemî'i's-seyyi'ât, ve terfe'unâ bihâ 'ındeke a'le'd-derecât, ve tübelliğunâ bihâ aksa'l-gāyât, min cemî'i'l-hayrâti fi'l-hayâti ve ba'de'l-memât. Âmîn yâ mücîbe'd-da'avât, ve'l-hamdü lillâhi rabbi'l-'âlemîn.",
                    turkishMeaning = "Allah'ım! Efendimiz Muhammed'e ve âline öyle bir salât eyle ki; o salât hürmetine bizi bütün korkulardan, felaketlerden ve afetlerden kurtarasın. Bütün ihtiyaçlarımızı gideresin. Bizi bütün günahlardan arındırasın. Bizi katındaki en yüce derecelere yükseltesin. Hayatta ve vefattan sonra bütün hayırların en son gayelerine ulaştırasın. Âmin ey dualara icabet eden Rabbimiz! Hamd âlemlerin Rabbi olan Allah'a mahsustur.",
                    noteOrVirtue = "Bütün belalardan, sıkıntılardan ve musibetlerden muhafaza vesilesi olan pek faziletli salavattır."
                ),
                TasbihatStep(
                    stepOrder = 3,
                    title = "Tesbih Öncesi Salavat ve Tenzih Duası",
                    subtitle = "Öğle namazının son sünneti kılındıktan sonra okunur",
                    timingBadge = "Son Sünnetten Sonra Okunur",
                    countTarget = 1,
                    arabicText = "سُبْحَانَ اللَّهِ وَ الْحَمْدُ لِلَّهِ وَ لَا إِلَهَ إِلَّا اللَّهُ وَاللَّهُ أَكْبَرُ وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ الْعَلِيِّ الْعَظِيمِ",
                    turkishReading = "Sübhânallâhi ve'l-hamdü lillâhi ve lâ ilâhe illallāhu vallāhu ekber, ve lâ havle ve lâ kuvvete illâ billâhi'l-'Aliyyi'l-'Azîm.",
                    turkishMeaning = "Allah bütün eksikliklerden münezzehtir; hamd Allah'a mahsustur; Allah'tan başka hiçbir ilah yoktur ve Allah en büyüktür. Güç ve kuvvet ancak pek yüce ve pek azametli olan Allah'tandır."
                ),
                TasbihatStep(
                    stepOrder = 4,
                    title = "Âyetü'l-Kürsî (Bakara Sûresi 255)",
                    subtitle = "Kur'an-ı Kerim'in en faziletli ve azametli âyeti",
                    timingBadge = "Son Sünnetten Sonra Okunur",
                    countTarget = 1,
                    arabicText = "اَللّٰهُ لَٓا اِلٰهَ اِلاَّ هُوَۚ اَلْحَيُّ الْقَيُّومُۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌۜ لَهُ مَا فِي السَّمٰوَاتِ وَمَا فِي الْاَرْضِۜ مَنْ ذَا الَّذ۪ي يَشْفَعُ عِنْدَهُٓ اِلَّا بِاِذْنِه۪ۜ يَعْلَمُ مَا بَيْنَ اَيْد۪يهِمْ وَمَا خَلْفَهُمْۚ وَلَا يُح۪يطُونَ بِشَيْءٍ مِنْ عِلْمِه۪ٓ اِلَّا بِمَا شَٓاءَۚ وَسِعَ كُرْسِيُّهُ السَّمٰوَاتِ وَالْاَرْضِۚ وَلَا يَؤُ۫دُهُ حِفْظُهُمَاۚ وَهُوَ الْعَلِيُّ الْعَظ۪يمُ",
                    turkishReading = "Allāhü lâ ilâhe illâ hüve'l-Hayyü'l-Kayyûm, lâ te'huzühû sinetüv-velâ nevm, lehû mâ fi's-semâvâti ve mâ fi'l-ard, men zellezî yeşfe'u 'ındehû illâ bi-iznih, ya'lemü mâ beyne eydîhim ve mâ halfehüm, ve lâ yuhîtûne bi-şey'im-min 'ılmihî illâ bimâ şâ', vesi'a kürsiyyühü's-semâvâti ve'l-ard, ve lâ yeûdühû hıfzuhümâ, ve hüve'l-'Aliyyü'l-'Azîm.",
                    turkishMeaning = "Allah, Kendisinden başka hiçbir ilah olmayandır; Hayy'dır (ebedî diridir), Kayyûm'dur (bütün varlığı ayakta tutandır). O'nu ne bir uyuklama tutabilir ne de bir uyku. Göklerde ve yerde ne varsa hepsi O'nundur. İzni olmadan O'nun katında şefaat edebilecek kimdir? O, kulların önlerindekini de arkalarındakini de bilir. Onlar O'nun ilminden, dilediği kadarından başka hiçbir şeyi kavrayamazlar. O'nun kürsüsü gökleri ve yeri kuşatmıştır. Onları koruyup gözetmek O'na asla ağır gelmez. O, çok yücedir, çok büyüktür.",
                    noteOrVirtue = "\"Kim farz namazın ardından Âyetü'l-Kürsî'yi okursa cennete girmesine sadece ölüm mani olur.\" (Nesâî)"
                ),
                TasbihatStep(
                    stepOrder = 5,
                    title = "33'er Tesbihat (Sübhânallâh, Elhamdülillâh, Allâhu Ekber)",
                    subtitle = "33 Sübhânallâh + 33 Elhamdülillâh + 33 Allâhu Ekber & Tevhid",
                    timingBadge = "Tesbih ve Zikir",
                    countTarget = 99,
                    arabicText = "سُبْحَانَ اللّٰهِ (٣٣)\n\nاَلْحَمْدُ لِلّٰهِ (٣٣)\n\nاَللّٰهُ اَكْبَرُ (٣٣)\n\nلاۤ اِلٰهَ اِلاَّ اللّٰهُ وَحْدَهُ لاَ شَرِيكَ لَهُ لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ يُحْيِى وَيُمِيتُ وَهُوَ حَىٌّ لاَ يَمُوتُ بِيَدِهِ الْخَيْرُ وَهُوَ عَلٰى كُلِّ شَىْءٍ قَدِيرٌ وَاِلَيْهِ الْمَصِيرُ",
                    turkishReading = "33 defa: Sübhânallâh\n33 defa: Elhamdülillâh\n33 defa: Allāhu Ekber\n\n100'e tamamlama:\nLâ ilâhe illallāhu vahdehû lâ şerîke leh, lehü'l-mülkü ve lehü'l-hamdü yuhyî ve yumît ve hüve hayyun lâ yemût bi-yedihi'l-hayr ve hüve 'alâ külli şey'in kadîr ve ileyhi'l-masîr.",
                    turkishMeaning = "Allah her türlü noksanlıktan münezzehtir (33 defa).\nHamd yalnız Allah'a mahsustur (33 defa).\nAllah en büyüktür (33 defa).\n\n100. Kelime: Allah'tan başka ilah yoktur; O tektir, ortağı yoktur. Mülk O'nundur, hamd O'na aittir. O diriltir ve öldürür. O hiç ölmeyen ebedî Hayy'dır. Bütün hayır O'nun kudret elindedir ve O her şeye hakkıyla kâdirdir. Dönüş O'nadır.",
                    noteOrVirtue = "\"Her farz namazın ardından bunu yapan kimsenin günahları deniz köpüğü kadar da olsa bağışlanır.\" (Müslim)"
                ),
                TasbihatStep(
                    stepOrder = 6,
                    title = "33 Kelime-i Tevhid",
                    subtitle = "Duadan sonra 1 defa 'Fâ'lem ennehû' denilerek 33 defa zikredilir",
                    timingBadge = "Duadan Sonra Okunur",
                    countTarget = 33,
                    arabicText = "فَاعْلَمْ اَنَّهُ\n\nلاۤ اِلٰهَ اِلاَّ اللّٰهُ (٣٣)\n\nمُحَمَّدٌ رَسُولُ اللّٰهِ صَلَّى اللّٰهُ تَعَالٰى عَلَيْهِ وَ سَلَّمَ",
                    turkishReading = "Fâ'lem ennehû:\n33 defa: Lâ ilâhe illallāh\n\nTamamlama:\nMuhammedü'r-Rasûlüllāhi sallallāhu te'âlâ 'aleyhi ve sellem.",
                    turkishMeaning = "İyi bil ki:\n33 defa: Allah'tan başka hiçbir ilah yoktur.\n\nTamamlama: Muhammed (s.a.v.) Allah'ın elçisidir.",
                    noteOrVirtue = "Zikirlerin en efdali ve faziletlisi 'Lâ ilâhe illallâh'tır."
                ),
                TasbihatStep(
                    stepOrder = 7,
                    title = "Salâvat-ı Şerîfeler ve Şefaat Niyazı",
                    subtitle = "Ahzab 56 ile başlanıp salavatlar ve şefaat duaları okunur",
                    timingBadge = "Duadan Sonra Okunur",
                    countTarget = 1,
                    arabicText = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّح۪يمِ\n\nاِنَّ اللّٰهَ وَ مَلَٓئِكَتَهُ يُصَلُّونَ عَلَى النَّبِىِّ يَٓا اَيُّهَا الَّذ۪ينَ اٰمَنُوا صَلُّوا عَلَيْهِ وَ سَلِّمُوا تَسْل۪يمًا ٭ لَبَّيْكَ\n\nاَللّٰهُمَّ صَلِّ عَلٰى سَيِّدِنَا مُحَمَّدٍ وَعَلَٓى اٰلِ سَيِّدِنَا مُحَمَّدٍ بِعَدَدِ كُلِّ دَٓاءٍ وَدَوَٓاءٍ وَبَارِكْ وَسَلِّمْ عَلَيْهِ وَعَلَيْهِمْ كَث۪يرًا\n\nاَللّٰهُمَّ صَلِّ عَلٰى سَيِّدِنَا مُحَمَّدٍ وَعَلَٓى اٰلِ سَيِّدِنَا مُحَمَّدٍ بِعَدَدِ كُلِّ دَٓاءٍ وَدَوَٓاءٍ وَبَارِكْ وَسَلِّمْ عَلَيْهِ وَعَلَيْهِمْ كَث۪يرًا\n\nاَللّٰهُمَّ صَلِّ عَلٰى سَيِّدِنَا مُحَمَّدٍ وَعَلَٓى اٰلِ سَيِّدِنَا مُحَمَّدٍ بِعَدَدِ كُلِّ دَٓاءٍ وَدَوَٓاءٍ وَبَارِكْ وَسَلِّمْ عَلَيْهِ وَعَلَيْهِمْ كَث۪يرًا كَث۪يرًا\n\nصَلِّ وَ سَلِّمْ يَا رَبِّ عَلٰى حَب۪يبِكَ مُحَمَّدٍ وَ عَلٰى جَم۪يعِ اْلاَنْبِيَٓاءِ وَ الْمُرْسَل۪ينَ وَ عَلَٓى اٰلِ كُلٍّ وَ صَحْبِ كُلٍّ اَجْمَع۪ينَ اٰم۪ينَ وَالْحَمْدُ لِلّٰهِ رَبِّ الْعَالَم۪ينَ\n\nاَلْفُ اَلْفِ صَلاَةٍ وَ اَلْفُ اَلْفِ سَلاَمٍ عَلَيْكَ يَا رَسُولَ اللّٰهِ\nاَلْفُ اَلْفِ صَلاَةٍ وَ اَلْفُ اَلْفِ سَلاَمٍ عَلَيْكَ يَا حَب۪يبَ اللّٰهِ\nاَلْفُ اَلْفِ صَلاَةٍ وَ اَلْفُ اَلْفِ سَلاَمٍ عَلَيْكَ يَٓا اَم۪ينَ وَحْىِ اللّٰهِ\n\nاَللّٰهُمَّ صَلِّ وَ سَلِّمْ وَ بَارِكْ عَلٰى سَيِّدِنَا مُحَمَّدٍ وَعَلَٓى اٰلِه۪ وَ أَصْحَابِهِ بِعَدَدِ اَوْرَاقِ اْلاَشْجَارِ وَ اَمْوَاجِ الْبِحَارِ وَ قَطَرَاتِ اْلاَمْطَارِ وَ اغْفِرْلَنَا وَ ارْحَمْنَا وَ الْطُفْ بِنَا وَ بِاُسْتَادِنَا سَع۪يدِ النُّورْس۪ى رَضِىَ اللّٰهُ عَنْهُ وَ وَالِدَيْنَا وَ بِطَلَبَةِ رَسَٓائِلِ النُّورِ الصَّدِق۪ينَ يَٓا اِلٰهَنَا بِكُلِّ صَلاَةٍ مِنْهَٓا اَشْهَدُ اَنْ لآَ اِلٰهَ اِلاَّ اللّٰهُ وَ اَشْهَدُ اَنَّ مُحَمَّدًا رَسُولُ اللّٰهِ صَلَّى اللّٰهُ تَعَالٰى عَلَيْهِ وَ سَلَّمْ",
                    turkishReading = "Bismillâhi'r-Rahmâni'r-Rahîm.\nİnnallāhe ve melâiketehû yusallûne 'ale'n-nebiyyi yâ eyyühellezîne âmenû sallû 'aleyhi ve sellimû teslîmâ. Lebbeyk!\n\nAllāhümme salli 'alâ seyyidinâ Muhammedin ve 'alâ âli seyyidinâ Muhammedin bi-'adedi külli dâin ve devâin ve bârik ve sellim 'aleyhi ve 'aleyhim kesîrâ. (3 defa)\n\nSalli ve sellim yâ Rabbi 'alâ habîbike Muhammedin ve 'alâ cemî'i'l-enbiyâi ve'l-mürselîne ve 'alâ âli küllin ve sahbi küllin ecma'în. Âmîn ve'l-hamdü lillâhi rabbi'l-'âlemîn.\n\nElfü elfi salâtin ve elfü elfi selâmin 'aleyke yâ Rasûlallâh.\nElfü elfi salâtin ve elfü elfi selâmin 'aleyke yâ Habîballâh.\nElfü elfi salâtin ve elfü elfi selâmin 'aleyke yâ emîne vahyillâh.\n\nAllāhümme salli ve sellim ve bârik 'alâ seyyidinâ Muhammedin ve 'alâ âlihî ve ashâbihî bi-'adedi evrâkı'l-eşcâr, ve emvâci'l-bihâr, ve katarâti'l-emtâr. Vagfir lenâ verhamnâ veltuf binâ ve bi-üstâdinâ Sa'îdi'n-Nûrsî radiyallāhu 'anhu ve vâlideynâ ve bi-talebeti Rasâili'n-Nûri's-sâdıkîne yâ ilâhenâ bi-külli salâtin minhâ. Eşhedü en lâ ilâhe illallāh ve eşhedü enne Muhammeden Rasûlüllāhi sallallāhu te'âlâ 'aleyhi ve sellem.",
                    turkishMeaning = "Rahmân ve Rahîm olan Allah'ın adıyla.\nŞüphesiz Allah ve melekleri Peygamber'e salât ederler. Ey iman edenler! Siz de O'na salât edin ve tam bir teslimiyetle selâm verin. Emret Allah'ım!\n\nAllah'ım! Efendimiz Muhammed'e ve âline, bütün dertlerin ve devâların sayısınca salât eyle, bereket ihsan eyle ve pek çok selâm eyle!\n\nEy Rabbimiz! Sevgilin Muhammed'e, bütün peygamberlere ve elçilere, hepsinin âl ve ashabına salât ve selâm eyle. Âmin, hamd âlemlerin Rabbi Allah'a mahsustur.\n\nSana milyonlarca salât ve milyonlarca selâm olsun ey Allah'ın Elçisi! Sana milyonlarca salât ve milyonlarca selâm olsun ey Allah'ın Sevgilisi! Sana milyonlarca salât ve milyonlarca selâm olsun ey Allah'ın vahyinin güvenilir emîni!\n\nAllah'ım! Ağaçların yaprakları, denizlerin dalgaları ve yağmurların damlaları adedince Efendimiz Muhammed'e, âline ve ashabına salât, selâm ve bereket ihsan eyle. Bu salavatların her biri hürmetine bizi bağışla, bize merhamet et, bize, Üstadımız Said Nursî'ye (r.a.), anne ve babalarımıza ve Risale-i Nur'un sadık talebelerine lütfunla muamele eyle. Şahadet ederim ki Allah'tan başka ilah yoktur ve şahadet ederim ki Muhammed (s.a.v.) Allah'ın elçisidir."
                ),
                TasbihatStep(
                    stepOrder = 8,
                    title = "Öğle Namazı İsm-i A'zâm Duası (44 Esmâ)",
                    subtitle = "44 Esmâ-i Hüsnâ ile feyizli münacat",
                    timingBadge = "Duadan Sonra Okunur",
                    countTarget = 1,
                    arabicText = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّح۪يمِ\n\nيَا جَم۪يلُ يَٓا اَللّٰهُ ٭ يَا قَر۪يبُ يَٓا اَللّٰهُ\nيَا مُج۪يبُ يَٓا اَللّٰهُ ٭ يَا حَب۪يبُ يَٓا اَللّٰهُ\nيَا رَؤُفُ يَٓا اَللّٰهُ ٭ يَا عَطُوفُ يَٓا اَللّٰهُ\nيَا مَعْرُوفُ يَٓا اَللّٰهُ ٭ يَا لَط۪يفُ يَٓا اَللّٰهُ\nيَا عَظ۪يمُ يَٓا اَللّٰهُ ٭ يَا حَنَّانُ يَٓا اَللّٰهُ\nيَا مَنَّانُ يَٓا اَللّٰهُ ٭ يَا دَيَّانُ يَٓا اَللّٰهُ\nيَا سُبْحَانُ يَٓا اَللّٰهُ ٭ يَٓا اَمَانُ يَٓا اَللّٰهُ\nيَا بُرْهَانُ يَٓا اَللّٰهُ ٭ يَا سُلْطَانُ يَٓا اَللّٰهُ\nيَا مُسْتَعَانُ يَٓا اَللّٰهُ ٭ يَا مُحْسِنُ يَٓا اَللّٰهُ\nيَا مُتَعَالُ يَٓا اَللّٰهُ ٭ يَا رَحْمٰنُ يَٓا اَللّٰهُ\nيَا رَح۪يمُ يَٓا اَللّٰهُ ٭ يَا كَر۪يمُ يَٓا اَللّٰهُ\nيَا مَج۪يدُ يَٓا اَللّٰهُ ٭ يَا فَرْدُ يَٓا اَللّٰهُ\nيَا وِتْرُ يَٓا اَللّٰهُ ٭ يَٓا اَحَدُ يَٓا اَللّٰهُ\nيَا صَمَدُ يَٓا اَللّٰهُ ٭ يَا مَحْمُودُ يَٓا اَللّٰهُ\nيَا صَادِقَ الْوَعْدِ يَٓا اَللّٰهُ ٭ يَا عَلِىُّ يَٓا اَللّٰهُ\nيَا غَنِىُّ يَٓا اَللّٰهُ ٭ يَا شَاف۪ى يَٓا اَللّٰهُ\nيَا كَاف۪ى يَٓا اَللّٰهُ ٭ يَا مُعَاف۪ى يَٓا اَللّٰهُ\nيَا بَاق۪ى يَٓا اَللّٰهُ ٭ يَا هَاد۪ى يَٓا اَللّٰهُ\nيَا قَادِرُ يَٓا اَللّٰهُ ٭ يَا سَاتِرُ يَٓا اَللّٰهُ\nيَا قَهَّارُ يَٓا اَللّٰهُ ٭ يَا جَبَّارُ يَٓا اَللّٰهُ\nيَا غَفَّارُ يَٓا اَللّٰهُ ٭ يَا فَتَّاحُ يَٓا اَللّٰهُ",
                    turkishReading = "Bismillâhi'r-Rahmâni'r-Rahîm.\nYâ Cemîlü yâ Allâh, Yâ Karîbü yâ Allâh\nYâ Mücîbü yâ Allâh, Yâ Habîbü yâ Allâh\nYâ Raûfü yâ Allâh, Yâ 'Atûfü yâ Allâh\nYâ Ma'rûfü yâ Allâh, Yâ Latîfü yâ Allâh\nYâ 'Azîmü yâ Allâh, Yâ Hannânü yâ Allâh\nYâ Mennânü yâ Allâh, Yâ Deyyânü yâ Allâh\nYâ Sübhânü yâ Allâh, Yâ Emânü yâ Allâh\nYâ Bürhânü yâ Allâh, Yâ Sultânü yâ Allâh\nYâ Müste'ânü yâ Allâh, Yâ Muhsinü yâ Allâh\nYâ Müte'âlü yâ Allâh, Yâ Rahmânü yâ Allâh\nYâ Rahîmü yâ Allâh, Yâ Kerîmü yâ Allâh\nYâ Mecîdü yâ Allâh, Yâ Ferdü yâ Allâh\nYâ Vitrü yâ Allâh, Yâ Ehadü yâ Allâh\nYâ Samedü yâ Allâh, Yâ Mahmûdü yâ Allâh\nYâ Sâdıka'l-va'di yâ Allâh, Yâ 'Aliyyü yâ Allâh\nYâ Ganıyyü yâ Allâh, Yâ Şâfî yâ Allâh\nYâ Kâfî yâ Allâh, Yâ Mu'âfî yâ Allâh\nYâ Bâkî yâ Allâh, Yâ Hâdî yâ Allâh\nYâ Kâdiru yâ Allâh, Yâ Sâtiru yâ Allâh\nYâ Kahhâru yâ Allâh, Yâ Cebbâru yâ Allâh\nYâ Gaffâru yâ Allâh, Yâ Fettâhu yâ Allâh.",
                    turkishMeaning = "Rahmân ve Rahîm olan Allah'ın adıyla.\nEy sonsuz Cemâl sahibi Yâ Allâh! Ey kullarına pek yakın olan Yâ Allâh! Ey dualara icabet eden Yâ Allâh! Ey hakiki Sevgili Yâ Allâh! Ey sonsuz şefkat sahibi Raûf Yâ Allâh! Ey sonsuz lütufkâr Latîf Yâ Allâh! Ey sonsuz Azamet sahibi Yâ Allâh! Ey Hannân, Mennân, Deyyân Yâ Allâh! Ey Rahmân, Rahîm, Kerîm, Mecîd Yâ Allâh! Ey Ferd, Vitr, Ehad, Samed Yâ Allâh! Ey Şâfî, Kâfî, Muâfî, Bâkî, Hâdî, Kâdir, Sâtir, Kahhâr, Cebbâr, Gaffâr, Fettâh Yâ Allâh!"
                ),
                TasbihatStep(
                    stepOrder = 9,
                    title = "İsm-i A'zâm Duası Hitamı (Niyaz)",
                    subtitle = "Avuçlar yukarı gelecek şekilde açılarak okunur",
                    timingBadge = "Duadan Sonra Okunur",
                    countTarget = 1,
                    arabicText = "يَا رَبَّ السَّمٰوَاتِ وَ اْلاَرْضِ يَا ذَا الْجَلاَلِ وَ اْلاِكْرَامِ\n\nاَسْئَلُكَ بِحَقِّ هٰذِهِ اْلاَسْمَٓاءِ كُلِّهَٓا اَنْ تُصَلِّىَ عَلٰى سَيِّدِنَا مُحَمَّدٍ وَ عَلٰٓى اٰلِ مُحَمَّدٍ وَ ارْحَمْ مُحَمَّدًا كَمَا صَلَّيْتَ وَ سَلَّمْتَ وَ بَارَكْتَ وَ رَحِمْتَ وَ تَرَحَّمْتَ عَلٰٓى اِبرَاه۪يمَ وَ عَلٰٓى اٰلِ اِبْرَاه۪يمَ فِى الْعَالَم۪ينَ رَبَّنَٓا اِنَّكَ حَم۪يدٌ مَج۪يدٌ بِرَحْمَتِكَ يَٓا اَرْحَمَ الرَّاحِم۪ينَ وَ الْحَمْدُ لِلّٰهِ رَبِّ الْعَالَم۪ينَ",
                    turkishReading = "Yâ Rabbe's-semâvâti ve'l-ardi yâ ze'l-celâli ve'l-ikrâm.\n\nEs'elüke bi-hakkı hâzihi'l-esmâi küllihâ en tusalliye 'alâ seyyidinâ Muhammedin ve 'alâ âli Muhammed, verham Muhammeden kemâ salleyte ve sellemte ve bârakte ve rahimte ve terahhamte 'alâ İbrâhîme ve 'alâ âli İbrâhîme fi'l-'âlemîn, Rabbenâ inneke hamîdüm-mecîd. Bi-rahmetike yâ erhame'r-râhimîn, ve'l-hamdü lillâhi rabbi'l-'âlemîn.",
                    turkishMeaning = "Ey göklerin ve yerin Rabbi! Ey Celal ve İkram sahibi Allah'ım! Bu yüce isimlerin tamamının hakkı için Senden niyaz ediyorum ki; Efendimiz Muhammed'e ve âline salât eyle ve Muhammed'e merhamet eyle; nitekim âlemlerde İbrahim'e ve İbrahim'in âline salât, selâm, bereket ve merhamet ihsan ettiğin gibi. Rabbimiz! Şüphesiz Sen Hamîd'sin, Mecîd'sin. Rahmetinle ey merhametlilerin en merhametlisi! Hamd âlemlerin Rabbi Allah'a mahsustur."
                ),
                TasbihatStep(
                    stepOrder = 10,
                    title = "Öğle Aşr-ı Şerifi (Fetih Sûresi 27-29)",
                    subtitle = "Lekad Sadakallāhu Rasûlehü'r-Ru'yâ... & Muhammedü'r-Rasûlüllâh...",
                    timingBadge = "Aşr-ı Şerif & Tilavet",
                    countTarget = 1,
                    arabicText = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّح۪يمِ\n\nلَقَدْ صَدَقَ اللّٰهُ رَسُولَهُ الرُّءْيَا بِالْحَقِّۚ لَتَدْخُلُنَّ الْمَسْجِدَ الْحَرَامَ اِنْ شَٓاءَ اللّٰهُ اٰمِن۪ينَۙ مُحَلِّق۪ينَ رُوُ۫ٔسَكُمْ وَمُقَصِّر۪ينَۙ لاَ تَخَافُونَۜ فَعَلِمَ مَا لَمْ تَعْلَمُوا فَجَعَلَ مِنْ دُونِ ذٰلِكَ فَتْحًا قَر۪يبًا ﴿٢٧﴾\n\nهُوَ الَّذ۪ٓى اَرْسَلَ رَسُولَهُ بِالْهُدٰى وَد۪ينِ الْحَقِّ لِيُظْهِرَهُ عَلَى الدّ۪ينِ كُلِّه۪ۜ وَكَفٰى بِاللّٰهِ شَه۪يدًۜا ﴿٢٨﴾\n\nمُحَمَّدٌ رَسُولُ اللّٰهِۜ وَالَّذ۪ينَ مَعَهُٓ اَشِدَّٓاءُ عَلَى الْكُفَّارِ رُحَمَٓاءُ بَيْنَهُمْ تَرٰيهُمْ رُكَّعًا سُجَّدًا يَبْتَغُونَ فَضْلاً مِنَ اللّٰهِ وَرِضْوَانًۘا س۪يمَاهُمْ ف۪ى وُجُوهِهِمْ مِنْ اَثَرِ السُّجُودِۜ ذٰلِكَ مَثَلُهُمْ فِى التَّوْرٰيةِۚۛ وَمَثَلُهُمْ فِى اْلاِنْج۪يلِ۠ۛ كَزَرْعٍ اَخْرَجَ شَطْئَهُ فَاٰزَرَهُ فَاسْتَغْلَظَ فَاسْتَوٰى عَلٰى سُوقِه۪ يُعْجِبُ الزُّرَّاعَ لِيَغ۪يظَ بِهِمُ الْكُفَّارَۜ وَعَدَ اللّٰهُ الَّذ۪ينَ اٰمَنُوا وَعَمِلُوا الصَّالِحَاتِ مِنْهُمْ مَغْفِرَةً وَاَجْرًا عَظ۪يمًا ﴿٢٩﴾",
                    turkishReading = "Bismillâhir-Rahmânir-Rahîm.\nLekad sadakallāhu rasûlehü'r-ru'yâ bi'l-hakk, letedhulünne'l-Mescide'l-Harâme in şâallāhu âminîne muhallikîne ruûseküm ve mukassırîne lâ tehâfûn, fe'alime mâ lem ta'lemû fece'ale min dûni zâlike fethan karîbâ. (27)\n\nHüvellezî ersele rasûlehû bi'l-hüdâ ve dîni'l-hakkı li-yuzhirahû 'ale'd-dîni küllih, ve kefâ billâhi şehîdâ. (28)\n\nMuhammedü'r-Rasûlüllāh, vellezîne me'ahû eşiddâü 'ale'l-küffâri ruhemâü beynehüm terâhüm rukke'an süccedey-yebteğûne fadlem-minallāhi ve rıdvânâ, sîmâhüm fî vücûhihim min eseri's-sücûd, zâlike meselühüm fi't-tevrât, ve meselühüm fi'l-incîli kezer'ın ahrace şat'ehû fe'âzerahû festağleza festevâ 'alâ sûkıhî yu'cibü'z-zürrâ'a li-yeğîza bihimü'l-küffâr, ve'adallāhüllezîne âmenû ve 'amilu's-sâlihâti minhüm mağfiratev-ve ecran 'azîmâ. (29)",
                    turkishMeaning = "Rahmân ve Rahîm olan Allah'ın adıyla.\nAndolsun ki Allah, Peygamberinin rüyasını hak ile doğru çıkardı. Allah dilerse siz muhakkak Mescid-i Haram'a güven içinde, başlarınızı tıraş etmiş ve kısaltmış olarak korkusuzca gireceksiniz. Allah sizin bilmediğinizi bildi de bundan önce yakın bir fetih nasip etti. (27)\n\nBütün dinlerin üzerindeki üstünlüğünü göstermek üzere Peygamberini hidayet ve hak din ile gönderen O'dur. Şahit olarak Allah yeter. (28)\n\nMuhammed Allah'ın elçisidir. O'nun yanında bulunanlar da kâfirlere karşı çetin, kendi aralarında gayet merhametlidirler. Onları rükû ve secde ederken, Allah'ın lütuf ve rızasını ararken görürsün. Yüzlerinde secde eseri olan nişanları vardır. İşte onların Tevrat'taki vasıfları budur. İncil'deki misalleri ise şöyledir: Bir ekin gibidirler ki filizini çıkarmış, derken onu kuvvetlendirmiş, kalınlaşmış ve nihayet gövdesi üzerine dimdik dikilmiştir; çiftçilerin hoşuna gider. Allah onlarla kâfirleri öfkelendirmek için böyle yapar. Allah onlardan iman edip salih ameller işleyenlere mağfiret ve büyük bir mükâfat vaat etmiştir. (29)",
                    noteOrVirtue = "Öğle namazından sonra Fetih Sûresi'nin son üç âyetini tilavet etmek, kalplerin inşirahına, manevî fetihlere ve hayırlara vesiledir."
                ),
                TasbihatStep(
                    stepOrder = 11,
                    title = "Fâtiha-i Şerîfe ile Hatim",
                    subtitle = "Tesbihatın sonunda Fâtiha-i Şerife okunarak tamamlanır",
                    timingBadge = "Hatim & Kapanış",
                    countTarget = 1,
                    arabicText = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّح۪يمِ ﴿١﴾ اَلْحَمْدُ لِلّٰهِ رَبِّ الْعَالَم۪ينَۙ ﴿٢﴾ اَلرَّحْمٰنِ الرَّح۪يمِۙ ﴿٣﴾ مَالِكِ يَوْمِ الدّ۪ينِۜ ﴿٤﴾ اِيَّاكَ نَعْبُدُ وَاِيَّاكَ نَسْتَع۪ينُۜ ﴿٥﴾ اِهْدِنَا الصِّرَاطَ الْمُسْتَق۪يمَۙ ﴿٦﴾ صِرَاطَ الَّذ۪ينَ اَنْعَمْتَ عَلَيْهِمْۙ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّٓالّ۪ينَ ﴿٧﴾",
                    turkishReading = "Bismillâhir-Rahmânir-Rahîm. (1) Elhamdü lillâhi rabbi'l-'âlemîn. (2) Er-Rahmâni'r-Rahîm. (3) Mâliki yevmi'd-dîn. (4) İyyâke na'büdü ve iyyâke neste'în. (5) İhdine's-sırâta'l-mustakîm. (6) Sırâtallezîne en'amte 'aleyhim, gayri'l-mağdûbi 'aleyhim veled-dāllîn. Âmîn. (7)",
                    turkishMeaning = "Rahmân ve Rahîm olan Allah'ın adıyla. Hamd, âlemlerin Rabbi olan Allah'a mahsustur. O, Rahmândır, Rahîmdir. Din gününün tek mâlikidir. Yalnız Sana kulluk eder ve yalnız Senden yardım dileriz. Bizi dosdoğru yola ilet. Nimet verdiğin kimselerin yoluna; gazaba uğramışların ve sapmışların yoluna değil. (Âmin)"
                )
            )
        ),

        // =========================================================================
        // 3. İKİNDİ NAMAZI TESBİHATI
        // =========================================================================
        PrayerTasbihatData(
            prayerKey = "ASR",
            prayerName = "İkindi Namazı Tesbihatı",
            tabName = "İkindi",
            asrSharifTitle = "Nebe' (Amme) Sûresi",
            steps = listOf(
                TasbihatStep(
                    stepOrder = 1,
                    title = "Farz Selâmı Sonrası Selâm Duası",
                    subtitle = "İkindi namazının farzını kılıp selâm verdikten sonra okunur",
                    timingBadge = "Farzdan Hemen Sonra Okunur",
                    countTarget = 1,
                    arabicText = "اَللّٰهُمَّ اَنْتَ السَّلاَمُ وَ مِنْكَ السَّلاَمُ تَبَارَكْتَ يَا ذَا الْجَلاَلِ وَ اْلاِكْرَامِ",
                    turkishReading = "Allāhümme ente's-selâmü ve minke's-selâm, tebârekte yâ ze'l-celâli ve'l-ikrâm.",
                    turkishMeaning = "Allah'ım! Sen selâmsın ve selâmet Sendendir. Ey Celâl ve İkrâm sahibi Rabbimiz! Sen pek yücesin, çok mübareksin."
                ),
                TasbihatStep(
                    stepOrder = 2,
                    title = "Salâten Tüncînâ (Salât-ı Münciye)",
                    subtitle = "Eller yukarı kaldırılıp açılarak okunur",
                    timingBadge = "Farzdan Sonra Okunur",
                    countTarget = 1,
                    arabicText = "اَللّٰهُمَّ صَلِّ عَلٰى سَيِّدِنَا مُحَمَّدٍ وَ عَلَٓى اٰلِ سَيِّدِنَا مُحَمَّدٍ صَلاَةً تُنْج۪ينَا بِهَا مِنْ جَم۪يعِ اْلاَهْوَالِ وَ اْلاٰفَاتِ وَ تَقْض۪ى لَنَا بِهَا جَم۪يعَ الْحَاجَاتِ وَ تُطَهِّرُنَا بِهَا مِنْ جَم۪يعِ السَّيِّئَاتِ وَ تَرْفَعُنَا بِهَا عِنْدَكَ اَعْلَى الدَّرَجَاتِ وَ تُبَلِّغُنَا بِهَٓا اَقْصَى الْغَايَاتِ مِنْ جَم۪يعِ الْخَيْرَاتِ فِى الْحَيَاةِ وَ بَعْدَ الْمَمَاتِ اٰم۪ينَ يَا مُج۪يبَ الدَّعَوَاتِ وَالْحَمْدُ لِلّٰهِ رَبِّ الْعَالَم۪ينَ",
                    turkishReading = "Allāhümme salli 'alâ seyyidinâ Muhammedin ve 'alâ âli seyyidinâ Muhammedin salâten tüncînâ bihâ min cemî'i'l-ehvâli ve'l-âfât, ve takdî lenâ bihâ cemî'a'l-hâcât, ve tutahhirunâ bihâ min cemî'i's-seyyi'ât, ve terfe'unâ bihâ 'ındeke a'le'd-derecât, ve tübelliğunâ bihâ aksa'l-gāyât, min cemî'i'l-hayrâti fi'l-hayâti ve ba'de'l-memât. Âmîn yâ mücîbe'd-da'avât, ve'l-hamdü lillâhi rabbi'l-'âlemîn.",
                    turkishMeaning = "Allah'ım! Efendimiz Muhammed'e ve âline öyle bir salât eyle ki; o salât hürmetine bizi bütün korkulardan, felaketlerden ve afetlerden kurtarasın. Bütün ihtiyaçlarımızı gideresin. Bizi bütün günahlardan arındırasın. Bizi katındaki en yüce derecelere yükseltesin. Hayatta ve vefattan sonra bütün hayırların en son gayelerine ulaştırasın. Âmin ey dualara icabet eden Rabbimiz! Hamd âlemlerin Rabbi olan Allah'a mahsustur.",
                    noteOrVirtue = "Bütün belalardan, sıkıntılardan ve musibetlerden muhafaza vesilesi olan pek faziletli salavattır."
                ),
                TasbihatStep(
                    stepOrder = 3,
                    title = "Tesbih Öncesi Salavat ve Tenzih Duası",
                    subtitle = "Salâvat-ı Şerife getirilip bu dua okunur",
                    timingBadge = "Farzdan Sonra Okunur",
                    countTarget = 1,
                    arabicText = "سُبْحَانَ اللَّهِ وَ الْحَمْدُ لِلَّهِ وَ لَا إِلَهَ إِلَّا اللَّهُ وَاللَّهُ أَكْبَرُ وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ الْعَلِيِّ الْعَظِيمِ",
                    turkishReading = "Sübhânallâhi ve'l-hamdü lillâhi ve lâ ilâhe illallāhu vallāhu ekber, ve lâ havle ve lâ kuvvete illâ billâhi'l-'Aliyyi'l-'Azîm.",
                    turkishMeaning = "Allah bütün eksikliklerden münezzehtir; hamd Allah'a mahsustur; Allah'tan başka hiçbir ilah yoktur ve Allah en büyüktür. Güç ve kuvvet ancak pek yüce ve pek azametli olan Allah'tandır."
                ),
                TasbihatStep(
                    stepOrder = 4,
                    title = "Âyetü'l-Kürsî (Bakara Sûresi 255)",
                    subtitle = "Kur'an-ı Kerim'in en faziletli ve azametli âyeti",
                    timingBadge = "Farzdan Sonra Okunur",
                    countTarget = 1,
                    arabicText = "اَللّٰهُ لَٓا اِلٰهَ اِلاَّ هُوَۚ اَلْحَيُّ الْقَيُّومُۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌۜ لَهُ مَا فِي السَّمٰوَاتِ وَمَا فِي الْاَرْضِۜ مَنْ ذَا الَّذ۪ي يَشْفَعُ عِنْدَهُٓ اِلَّا بِاِذْنِه۪ۜ يَعْلَمُ مَا بَيْنَ اَيْد۪يهِمْ وَمَا خَلْفَهُمْۚ وَلَا يُح۪يطُونَ بِشَيْءٍ مِنْ عِلْمِه۪ٓ اِلَّا بِمَا شَٓاءَۚ وَسِعَ كُرْسِيُّهُ السَّمٰوَاتِ وَالْاَرْضِۚ وَلَا يَؤُ۫دُهُ حِفْظُهُمَاۚ وَهُوَ الْعَلِيُّ الْعَظ۪يمُ",
                    turkishReading = "Allāhü lâ ilâhe illâ hüve'l-Hayyü'l-Kayyûm, lâ te'huzühû sinetüv-velâ nevm, lehû mâ fi's-semâvâti ve mâ fi'l-ard, men zellezî yeşfe'u 'ındehû illâ bi-iznih, ya'lemü mâ beyne eydîhim ve mâ halfehüm, ve lâ yuhîtûne bi-şey'im-min 'ılmihî illâ bimâ şâ', vesi'a kürsiyyühü's-semâvâti ve'l-ard, ve lâ yeûdühû hıfzuhümâ, ve hüve'l-'Aliyyü'l-'Azîm.",
                    turkishMeaning = "Allah, Kendisinden başka hiçbir ilah olmayandır; Hayy'dır (ebedî diridir), Kayyûm'dur (bütün varlığı ayakta tutandır). O'nu ne bir uyuklama tutabilir ne de bir uyku. Göklerde ve yerde ne varsa hepsi O'nundur. İzni olmadan O'nun katında şefaat edebilecek kimdir? O, kulların önlerindekini de arkalarındakini de bilir. Onlar O'nun ilminden, dilediği kadarından başka hiçbir şeyi kavrayamazlar. O'nun kürsüsü gökleri ve yeri kuşatmıştır. Onları koruyup gözetmek O'na asla ağır gelmez. O, çok yücedir, çok büyüktür.",
                    noteOrVirtue = "\"Kim farz namazın ardından Âyetü'l-Kürsî'yi okursa cennete girmesine sadece ölüm mani olur.\" (Nesâî)"
                ),
                TasbihatStep(
                    stepOrder = 5,
                    title = "33'er Tesbihat (Sübhânallâh, Elhamdülillâh, Allâhu Ekber)",
                    subtitle = "33 Sübhânallâh + 33 Elhamdülillâh + 33 Allâhu Ekber & Tevhid",
                    timingBadge = "Tesbih ve Zikir",
                    countTarget = 99,
                    arabicText = "سُبْحَانَ اللّٰهِ (٣٣)\n\nاَلْحَمْدُ لِلّٰهِ (٣٣)\n\nاَللّٰهُ اَكْبَرُ (٣٣)\n\nلاۤ اِلٰهَ اِلاَّ اللّٰهُ وَحْدَهُ لاَ شَرِيكَ لَهُ لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ يُحْيِى وَيُمِيتُ وَهُوَ حَىٌّ لاَ يَمُوتُ بِيَدِهِ الْخَيْرُ وَهُوَ عَلٰى كُلِّ شَىْءٍ قَدِيرٌ وَاِلَيْهِ الْمَصِيرُ",
                    turkishReading = "33 defa: Sübhânallâh\n33 defa: Elhamdülillâh\n33 defa: Allāhu Ekber\n\n100'e tamamlama:\nLâ ilâhe illallāhu vahdehû lâ şerîke leh, lehü'l-mülkü ve lehü'l-hamdü yuhyî ve yumît ve hüve hayyun lâ yemût bi-yedihi'l-hayr ve hüve 'alâ külli şey'in kadîr ve ileyhi'l-masîr.",
                    turkishMeaning = "Allah her türlü noksanlıktan münezzehtir (33 defa).\nHamd yalnız Allah'a mahsustur (33 defa).\nAllah en büyüktür (33 defa).\n\n100. Kelime: Allah'tan başka ilah yoktur; O tektir, ortağı yoktur. Mülk O'nundur, hamd O'na aittir. O diriltir ve öldürür. O hiç ölmeyen ebedî Hayy'dır. Bütün hayır O'nun kudret elindedir ve O her şeye hakkıyla kâdirdir. Dönüş O'nadır.",
                    noteOrVirtue = "Denildikten sonra dua edilir."
                ),
                TasbihatStep(
                    stepOrder = 6,
                    title = "33 Kelime-i Tevhid",
                    subtitle = "Duadan sonra 1 defa 'Fâ'lem ennehû' denilerek 33 defa zikredilir",
                    timingBadge = "Duadan Sonra Okunur",
                    countTarget = 33,
                    arabicText = "فَاعْلَمْ اَنَّهُ\n\nلاۤ اِلٰهَ اِلاَّ اللّٰهُ (٣٣)\n\nمُحَمَّدٌ رَسُولُ اللّٰهِ صَلَّى اللّٰهُ تَعَالٰى عَلَيْهِ وَ سَلَّمَ",
                    turkishReading = "Fâ'lem ennehû:\n33 defa: Lâ ilâhe illallāh\n\nTamamlama:\nMuhammedü'r-Rasûlüllāhi sallallāhu te'âlâ 'aleyhi ve sellem.",
                    turkishMeaning = "İyi bil ki:\n33 defa: Allah'tan başka hiçbir ilah yoktur.\n\nTamamlama: Muhammed (s.a.v.) Allah'ın elçisidir.",
                    noteOrVirtue = "Zikirlerin en efdali ve faziletlisi 'Lâ ilâhe illallâh'tır."
                ),
                TasbihatStep(
                    stepOrder = 7,
                    title = "Salâvat-ı Şerîfeler ve Şefaat Niyazı",
                    subtitle = "Ahzab 56 ile başlanıp salavatlar ve şefaat duaları okunur",
                    timingBadge = "Duadan Sonra Okunur",
                    countTarget = 1,
                    arabicText = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّح۪يمِ\n\nاِنَّ اللّٰهَ وَ مَلَٓئِكَتَهُ يُصَلُّونَ عَلَى النَّبِىِّ يَٓا اَيُّهَا الَّذ۪ينَ اٰمَنُوا صَلُّوا عَلَيْهِ وَ سَلِّمُوا تَسْل۪يمًا ٭ لَبَّيْكَ\n\nاَللّٰهُمَّ صَلِّ عَلٰى سَيِّدِنَا مُحَمَّدٍ وَعَلَٓى اٰلِ سَيِّدِنَا مُحَمَّدٍ بِعَدَدِ كُلِّ دَٓاءٍ وَدَوَٓاءٍ وَبَارِكْ وَسَلِّمْ عَلَيْهِ وَعَلَيْهِمْ كَث۪يرًا\n\nاَللّٰهُمَّ صَلِّ عَلٰى سَيِّدِنَا مُحَمَّدٍ وَعَلَٓى اٰلِ سَيِّدِنَا مُحَمَّدٍ بِعَدَدِ كُلِّ دَٓاءٍ وَدَوَٓاءٍ وَبَارِكْ وَسَلِّمْ عَلَيْهِ وَعَلَيْهِمْ كَث۪يرًا\n\nاَللّٰهُمَّ صَلِّ عَلٰى سَيِّدِنَا مُحَمَّدٍ وَعَلَٓى اٰلِ سَيِّدِنَا مُحَمَّدٍ بِعَدَدِ كُلِّ دَٓاءٍ وَدَوَٓاءٍ وَبَارِكْ وَسَلِّمْ عَلَيْهِ وَعَلَيْهِمْ كَث۪يرًا كَث۪يرًا\n\nصَلِّ وَ سَلِّمْ يَا رَبِّ عَلٰى حَب۪يبِكَ مُحَمَّدٍ وَ عَلٰى جَم۪يعِ اْلاَنْبِيَٓاءِ وَ الْمُرْسَل۪ينَ وَ عَلَٓى اٰلِ كُلٍّ وَ صَحْبِ كُلٍّ اَجْمَع۪ينَ اٰم۪ينَ وَالْحَمْدُ لِلّٰهِ رَبِّ الْعَالَم۪ينَ\n\nاَلْفُ اَلْفِ صَلاَةٍ وَ اَلْفُ اَلْفِ سَلاَمٍ عَلَيْكَ يَا رَسُولَ اللّٰهِ\nاَلْفُ اَلْفِ صَلاَةٍ وَ اَلْفُ اَلْفِ سَلاَمٍ عَلَيْكَ يَا حَب۪يبَ اللّٰهِ\nاَلْفُ اَلْفِ صَلاَةٍ وَ اَلْفُ اَلْفِ سَلاَمٍ عَلَيْكَ يَٓا اَم۪ينَ وَحْىِ اللّٰهِ\n\nاَللّٰهُمَّ صَلِّ وَ سَلِّمْ وَ بَارِكْ عَلٰى سَيِّدِنَا مُحَمَّدٍ وَعَلَٓى اٰلِه۪ وَ أَصْحَابِهِ بِعَدَدِ اَوْرَاقِ اْلاَشْجَارِ وَ اَمْوَاجِ الْبِحَارِ وَ قَطَرَاتِ اْلاَمْطَارِ وَ اغْفِرْلَنَا وَ ارْحَمْنَا وَ الْطُفْ بِنَا وَ بِاُسْتَادِنَا سَع۪يدِ النُّورْس۪ى رَضِىَ اللّٰهُ عَنْهُ وَ وَالِدَيْنَا وَ بِطَلَبَةِ رَسَٓائِلِ النُّورِ الصَّدِق۪ينَ يَٓا اِلٰهَنَا بِكُلِّ صَلاَةٍ مِنْهَٓا اَشْهَدُ اَنْ لآَ اِلٰهَ اِلاَّ اللّٰهُ وَ اَشْهَدُ اَنَّ مُحَمَّدًا رَسُولُ اللّٰهِ صَلَّى اللّٰهُ تَعَالٰى عَلَيْهِ وَ سَلَّمْ",
                    turkishReading = "Bismillâhi'r-Rahmâni'r-Rahîm.\nİnnallāhe ve melâiketehû yusallûne 'ale'n-nebiyyi yâ eyyühellezîne âmenû sallû 'aleyhi ve sellimû teslîmâ. Lebbeyk!\n\nAllāhümme salli 'alâ seyyidinâ Muhammedin ve 'alâ âli seyyidinâ Muhammedin bi-'adedi külli dâin ve devâin ve bârik ve sellim 'aleyhi ve 'aleyhim kesîrâ. (3 defa)\n\nSalli ve sellim yâ Rabbi 'alâ habîbike Muhammedin ve 'alâ cemî'i'l-enbiyâi ve'l-mürselîne ve 'alâ âli küllin ve sahbi küllin ecma'în. Âmîn ve'l-hamdü lillâhi rabbi'l-'âlemîn.\n\nElfü elfi salâtin ve elfü elfi selâmin 'aleyke yâ Rasûlallâh.\nElfü elfi salâtin ve elfü elfi selâmin 'aleyke yâ Habîballâh.\nElfü elfi salâtin ve elfü elfi selâmin 'aleyke yâ emîne vahyillâh.\n\nAllāhümme salli ve sellim ve bârik 'alâ seyyidinâ Muhammedin ve 'alâ âlihî ve ashâbihî bi-'adedi evrâkı'l-eşcâr, ve emvâci'l-bihâr, ve katarâti'l-emtâr. Vagfir lenâ verhamnâ veltuf binâ ve bi-üstâdinâ Sa'îdi'n-Nûrsî radiyallāhu 'anhu ve vâlideynâ ve bi-talebeti Rasâili'n-Nûri's-sâdıkîne yâ ilâhenâ bi-külli salâtin minhâ. Eşhedü en lâ ilâhe illallāh ve eşhedü enne Muhammeden Rasûlüllāhi sallallāhu te'âlâ 'aleyhi ve sellem.",
                    turkishMeaning = "Rahmân ve Rahîm olan Allah'ın adıyla.\nŞüphesiz Allah ve melekleri Peygamber'e salât ederler. Ey iman edenler! Siz de O'na salât edin ve tam bir teslimiyetle selâm verin. Emret Allah'ım!\n\nAllah'ım! Efendimiz Muhammed'e ve âline, bütün dertlerin ve devâların sayısınca salât eyle, bereket ihsan eyle ve pek çok selâm eyle!\n\nEy Rabbimiz! Sevgilin Muhammed'e, bütün peygamberlere ve elçilere, hepsinin âl ve ashabına salât ve selâm eyle. Âmin, hamd âlemlerin Rabbi Allah'a mahsustur.\n\nSana milyonlarca salât ve milyonlarca selâm olsun ey Allah'ın Elçisi! Sana milyonlarca salât ve milyonlarca selâm olsun ey Allah'ın Sevgilisi! Sana milyonlarca salât ve milyonlarca selâm olsun ey Allah'ın vahyinin güvenilir emîni!\n\nAllah'ım! Ağaçların yaprakları, denizlerin dalgaları ve yağmurların damlaları adedince Efendimiz Muhammed'e, âline ve ashabına salât, selâm ve bereket ihsan eyle. Bu salavatların her biri hürmetine bizi bağışla, bize merhamet et, bize, Üstadımız Said Nursî'ye (r.a.), anne ve babalarımıza ve Risale-i Nur'un sadık talebelerine lütfunla muamele eyle. Şahadet ederim ki Allah'tan başka ilah yoktur ve şahadet ederim ki Muhammed (s.a.v.) Allah'ın elçisidir."
                ),
                TasbihatStep(
                    stepOrder = 8,
                    title = "Tercüman-ı İsm-i A'zâm Duası",
                    subtitle = "38 Esmâ-i Hüsnâ ile cehennem ateşinden sığınma münacatı",
                    timingBadge = "Duadan Sonra Okunur",
                    countTarget = 1,
                    arabicText = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّح۪يمِ\n\nسُبْحَانَكَ يَٓا اَللّٰهُ تَعَالَيْتَ يَا رَحْمٰنُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا رَح۪يمُ تَعَالَيْتَ يَا كَر۪يمُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا حَم۪يدُ تَعَالَيْتَ يَا حَك۪يمُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا مَج۪يدُ تَعَالَيْتَ يَا مَلِكُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا قُدُّوسُ تَعَالَيْتَ يَا سَلاَمُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا مُؤْمِنُ تَعَالَيْتَ يَا مُهَيْمِنُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا عَز۪يزُ تَعَالَيْتَ يَا جَبَّارُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا مُتَكَبِّرُ تَعَالَيْتَ يَا خَالِقُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَٓا اَوَّلُ تَعَالَيْتَ يَٓا اٰخِرُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا ظَاهِرُ تَعَالَيْتَ يَا بَاطِنُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا بَارِىءُ تَعَالَيْتَ يَا مُصَوِّرُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا تَوَّابُ تَعَالَيْتَ يَا وَهَّابُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا بَاعِثُ تَعَالَيْتَ يَا وَارِثُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا قَد۪يمُ تَعَالَيْتَ يَا مُق۪يمُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا فَرْدُ تَعَالَيْتَ يَا وِتْرُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا نُورُ تَعَالَيْتَ يَا سَتَّارُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا جَل۪يلُ تَعَالَيْتَ يَا جَم۪يلُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا قَاهِرُ تَعَالَيْتَ يَا قَادِرُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا مَل۪يكُ تَعَالَيْتَ يَا مُقْتَدِرُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا عَل۪يمُ تَعَالَيْتَ يَا عَلاَّمُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا عَظ۪يمُ تَعَالَيْتَ يَا غَفُورُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا حَل۪يمُ تَعَالَيْتَ يَا وَدُودُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا شَه۪يدُ تَعَالَيْتَ يَا شَاهِدُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا كَب۪يرُ تَعَالَيْتَ يَا مُتَعَالُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا نُورُ تَعَالَيْتَ يَا لَط۪يفُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا سَم۪يعُ تَعَالَيْتَ يَا كَف۪يلُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا قَر۪يبُ تَعَالَيْتَ يَا بَص۪يرُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا حَقُّ تَعَالَيْتَ يَا مُب۪ينُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا رَؤُفُ تَعَالَيْتَ يَا رَح۪يمُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا طَاهِرُ تَعَالَيْتَ يَا مُطَهِّرُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا مُجَمِّلُ تَعَالَيْتَ يَا مُفَضِّلُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا مُظْهِرُ تَعَالَيْتَ يَا مُنْعِمُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا دَيَّانُ تَعَالَيْتَ يَا سُلْطَانُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا حَنَّانُ تَعَالَيْتَ يَا مَنَّانُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَٓا اَحَدُ تَعَالَيْتَ يَا صَمَدُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا حَىُّ تَعَالَيْتَ يَا قَيُّومُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا عَدْلُ تَعَالَيْتَ يَا حَكَمُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ\nسُبْحَانَكَ يَا فَرْدُ تَعَالَيْتَ يَا قُدُّوسُ اَجِرْنَا مِنَ النَّارِ بِعَفْوِكَ يَا رَحْمٰنُ",
                    turkishReading = "Bismillâhi'r-Rahmâni'r-Rahîm.\nSübhâneke yâ Allāh te'âleyte yâ Rahmân ecirnâ mine'n-nâr bi-'afvike yâ Rahmân.\nSübhâneke yâ Rahîm te'âleyte yâ Kerîm ecirnâ mine'n-nâr bi-'afvike yâ Rahmân.\nSübhâneke yâ Hamîd te'âleyte yâ Hakîm ecirnâ mine'n-nâr bi-'afvike yâ Rahmân.\nSübhâneke yâ Mecîd te'âleyte yâ Melik ecirnâ mine'n-nâr bi-'afvike yâ Rahmân.\nSübhâneke yâ Kuddûs te'âleyte yâ Selâm ecirnâ mine'n-nâr bi-'afvike yâ Rahmân.\nSübhâneke yâ Mü'min te'âleyte yâ Müheymin ecirnâ mine'n-nâr bi-'afvike yâ Rahmân.\nSübhâneke yâ 'Azîz te'âleyte yâ Cebbâr ecirnâ mine'n-nâr bi-'afvike yâ Rahmân.\nSübhâneke yâ Mütekebbir te'âleyte yâ Hālık ecirnâ mine'n-nâr bi-'afvike yâ Rahmân.\nSübhâneke yâ Evvel te'âleyte yâ Âhır ecirnâ mine'n-nâr bi-'afvike yâ Rahmân.\nSübhâneke yâ Zâhir te'âleyte yâ Bâtın ecirnâ mine'n-nâr bi-'afvike yâ Rahmân.\nSübhâneke yâ Bâri' te'âleyte yâ Musavvir ecirnâ mine'n-nâr bi-'afvike yâ Rahmân.\nSübhâneke yâ Tevvâb te'âleyte yâ Vehhâb ecirnâ mine'n-nâr bi-'afvike yâ Rahmân.\nSübhâneke yâ Bâ'ıs te'âleyte yâ Vâris ecirnâ mine'n-nâr bi-'afvike yâ Rahmân.\nSübhâneke yâ Kadîm te'âleyte yâ Mukîm ecirnâ mine'n-nâr bi-'afvike yâ Rahmân.\nSübhâneke yâ Ferd te'âleyte yâ Vitr ecirnâ mine'n-nâr bi-'afvike yâ Rahmân.\nSübhâneke yâ Nûr te'âleyte yâ Settâr ecirnâ mine'n-nâr bi-'afvike yâ Rahmân.\nSübhâneke yâ Celîl te'âleyte yâ Cemîl ecirnâ mine'n-nâr bi-'afvike yâ Rahmân.\nSübhâneke yâ Kāhir te'âleyte yâ Kādir ecirnâ mine'n-nâr bi-'afvike yâ Rahmân.\nSübhâneke yâ Melîk te'âleyte yâ Muktedir ecirnâ mine'n-nâr bi-'afvike yâ Rahmân.\nSübhâneke yâ 'Alîm te'âleyte yâ 'Allâm ecirnâ mine'n-nâr bi-'afvike yâ Rahmân.\nSübhâneke yâ 'Azîm te'âleyte yâ Gafûr ecirnâ mine'n-nâr bi-'afvike yâ Rahmân.\nSübhâneke yâ Halîm te'âleyte yâ Vedûd ecirnâ mine'n-nâr bi-'afvike yâ Rahmân.\nSübhâneke yâ Şehîd te'âleyte yâ Şâhid ecirnâ mine'n-nâr bi-'afvike yâ Rahmân.\nSübhâneke yâ Kebîr te'âleyte yâ Müte'âl ecirnâ mine'n-nâr bi-'afvike yâ Rahmân.\nSübhâneke yâ Nûr te'âleyte yâ Latîf ecirnâ mine'n-nâr bi-'afvike yâ Rahmân.\nSübhâneke yâ Semî' te'âleyte yâ Kefîl ecirnâ mine'n-nâr bi-'afvike yâ Rahmân.\nSübhâneke yâ Karîb te'âleyte yâ Basîr ecirnâ mine'n-nâr bi-'afvike yâ Rahmân.\nSübhâneke yâ Hakk te'âleyte yâ Mübîn ecirnâ mine'n-nâr bi-'afvike yâ Rahmân.\nSübhâneke yâ Raûf te'âleyte yâ Rahîm ecirnâ mine'n-nâr bi-'afvike yâ Rahmân.\nSübhâneke yâ Tâhir te'âleyte yâ Mutahhir ecirnâ mine'n-nâr bi-'afvike yâ Rahmân.\nSübhâneke yâ Mücemmil te'âleyte yâ Mufaddıl ecirnâ mine'n-nâr bi-'afvike yâ Rahmân.\nSübhâneke yâ Muzhir te'âleyte yâ Mün'ım ecirnâ mine'n-nâr bi-'afvike yâ Rahmân.\nSübhâneke yâ Deyyân te'âleyte yâ Sultân ecirnâ mine'n-nâr bi-'afvike yâ Rahmân.\nSübhâneke yâ Hannân te'âleyte yâ Mennân ecirnâ mine'n-nâr bi-'afvike yâ Rahmân.\nSübhâneke yâ Ehad te'âleyte yâ Samed ecirnâ mine'n-nâr bi-'afvike yâ Rahmân.\nSübhâneke yâ Hayy te'âleyte yâ Kayyûm ecirnâ mine'n-nâr bi-'afvike yâ Rahmân.\nSübhâneke yâ 'Adl te'âleyte yâ Hakem ecirnâ mine'n-nâr bi-'afvike yâ Rahmân.\nSübhâneke yâ Ferd te'âleyte yâ Kuddûs ecirnâ mine'n-nâr bi-'afvike yâ Rahmân.",
                    turkishMeaning = "Rahmân ve Rahîm olan Allah'ın adıyla.\nEy Allâh! Sen bütün eksikliklerden münezzehsin. Yüceler yücesisin ey Rahmân! Affınla bizi cehennem ateşinden koru ey Rahmân!\nEy Rahîm! Sen münezzehsin, yücesin ey Kerîm! Affınla bizi ateşten koru ey Rahmân!\nEy Hamîd, Hakîm, Mecîd, Melik, Kuddûs, Selâm, Mü'min, Müheymin, Azîz, Cebbâr, Mütekebbir, Hâlık, Evvel, Âhir, Zâhir, Bâtın, Bâri', Musavvir, Tevvâb, Vehhâb, Bâis, Vâris, Kadîm, Mukîm, Ferd, Vitr, Nûr, Settâr, Celîl, Cemîl, Kâhir, Kâdir, Melîk, Muktedir, Alîm, Allâm, Azîm, Gafûr, Halîm, Vedûd, Şehîd, Şâhid, Kebîr, Müteâl, Nûr, Latîf, Semî', Kefîl, Karîb, Basîr, Hak, Mübîn, Raûf, Rahîm, Tâhir, Mutahhir, Mücemmil, Mufaddıl, Muzhir, Mün'ım, Deyyân, Sultân, Hannân, Mennân, Ehad, Samed, Hayy, Kayyûm, Adl, Hakem, Ferd, Kuddûs! Sen noksan sıfatlardan münezzehsin, affınla bizi cehennem ateşinden kurtar ey Rahmân!"
                ),
                TasbihatStep(
                    stepOrder = 9,
                    title = "Tercüman-ı İsm-i A'zâm Münâcatı & Sığınma",
                    subtitle = "Avuçlar yukarı -> avuç içleri aşağı -> avuçlar yukarı yapılarak okunur",
                    timingBadge = "Duadan Sonra Okunur",
                    countTarget = 1,
                    arabicText = "سُبْحَانَكَ اٰهِيًّا شَرَاهِيًّا تَعَالَيْتَ لآَ اِلٰهَ اِلآَّ اَنْتَ اَجِرْنَا وَ اَجِرْ اُسْتَادَنَا سَع۪يدَ النُّورْس۪ى رَضِىَ اللّٰهُ عَنْهُ وَ وَالِدَيْنَا وَ اِخْوَانَنَا وَ اَخَوَاتَنَا وَ طَلَبَةَ رَسَٓائِلِ النُّورِ وَ رُفَقَٓائَنَا وَ اَحْبَابَنَا الْمُخْلِص۪ينَ مِنَ النَّارِ\n\n(Avuç içleri aşağıya çevrilir:)\nوَ مِنْ كُلِّ نَارٍ وَ احْفَظْنَا مِنْ شَرِّ النَّفْسِ وَ الشَّيْطَانِ وَ مِنْ شَرِّ الْجِنِّ وَ اْلاِنْسَانِ وَ مِنْ شَرِّ الْبِدْعَةِ وَ الضَّلاَلاَتِ وَ اْلاِلْحَادِ وَ الطُّغْيَانِ\n\n(Avuçlar tekrar yukarı çevrilir:)\nبِعَفْوِكَ يَا مُج۪يرُ بِفَضْلِكَ يَا غَفَّارُ بِرَحْمَتِكَ يَٓا اَرْحَمَ الرَّاحِم۪ينَ اَللّٰهُمَّ اَدْخِلْنَا الْجَنَّةَ مَعَ اْلاَبْرَارِ بِشَفَاعَةِ نَبِيِّكَ الْمُخْتَارِ اٰم۪ينَ وَالْحَمْدُ لِلّٰهِ رَبِّ الْعَالَم۪ينَ",
                    turkishReading = "Sübhâneke âhiyyen şerâhiyyen te'âleyte lâ ilâhe illâ ente ecirnâ ve ecir üstâdenâ Sa'îde'n-Nûrsî radiyallāhu 'anhu ve vâlideynâ ve ihvânenâ ve ehavâtinâ ve talebete Rasâili'n-Nûri ve rufe-kâenâ ve ahbâbene'l-muhlisîne mine'n-nâr.\n\nVe min külli nâr, vahfeznâ min şerri'n-nefsi ve'ş-şeytân, ve min şerri'l-cinni ve'l-insân, ve min şerri'l-bid'ati ve'd-dalâlâti ve'l-ilhâdi ve't-tuğyân.\n\nBi-'afvike yâ Mücîr, bi-fadlike yâ Gaffâr, bi-rahmetike yâ erhame'r-râhimîn. Allāhümme edhılne'l-cennete me'a'l-ebrâr bi-şefâ'ati nebiyyike'l-muhtâr. Âmîn ve'l-hamdü lillâhi rabbi'l-'âlemîn.",
                    turkishMeaning = "Sen münezzehsin ey Kadîm ve Dâim olan Allâh! Senden başka ilah yoktur, Sen yücesin. Bizi, Üstadımız Said Nursî'yi (r.a.), anne babalarımızı, kardeşlerimizi, Risale-i Nur talebelerini, yol arkadaşlarımızı ve ihlaslı sevdiklerimizi cehennem ateşinden kurtar!\n\n(Avuç içleri aşağıya çevrilerek:) Ve her türlü ateşten koru. Bizi nefsin ve şeytanın şerrinden, cin ve insanların şerrinden, bid'atlerin, sapkınlıkların, dinsizliğin ve taşkınlıkların şerrinden muhafaza eyle!\n\n(Avuçlar yukarı açılarak:) Affınla ey koruyan Mücîr! Fazlınla ey bağışlayan Gaffâr! Rahmetinle ey merhametlilerin en merhametlisi! Allah'ım, seçkin Peygamberinin şefaatiyle bizi iyilerle birlikte cennete dahil eyle. Âmin, hamd âlemlerin Rabbi Allah'a mahsustur."
                ),
                TasbihatStep(
                    stepOrder = 10,
                    title = "İkindi Aşr-ı Şerifi (Nebe' Sûresi)",
                    subtitle = "'Amme yetesâelûn... Sûrenin tamamı (1-40 Âyetler)",
                    timingBadge = "Aşr-ı Şerif & Tilavet",
                    countTarget = 1,
                    arabicText = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّح۪يمِ\n\nعَمَّ يَتَسَٓاءَلُونَۚ ﴿١﴾\nعَنِ النَّبَأِالْعَظ۪يمِۙ ﴿٢﴾\nاَلَّذ۪ى هُمْ ف۪يهِ مُخْتَلِفُونَۜ ﴿٣﴾\nكَلَّا سَيَعْلَمُونَۙ ﴿٤﴾\nثُمَّ كَلَّا سَيَعْلَمُونَ ﴿٥﴾\nاَلَمْ نَجْعَلِ اْلاَرْضَ مِهَادًۙا ﴿٦﴾\nوَالْجِبَالَ اَوْتَادًۖا ﴿٧﴾\nوَخَلَقْنَاكُمْ اَزْوَاجًۙا ﴿٨﴾\nوَجَعَلْنَا نَوْمَكُمْ سُبَاتًۙا ﴿٩﴾\nوَجَعَلْنَا الَّيْلَ لِبَاسًۙا ﴿١٠﴾\nوَجَعَلْنَا النَّهَارَ مَعَاشًۖا ﴿١١﴾\nوَبَنَيْنَا فَوْقَكُمْ سَبْعًا شِدَادًۙا ﴿١٢﴾\nوَجَعَلْنَا سِرَاجًا وَهَّاجًۖا ﴿١٣﴾\nوَاَنْزَلْنَا مِنَ الْمُعْصِرَاتِ مَٓاءً ثَجَّاجًۙا ﴿١٤﴾\nلِنُخْرِجَ بِه۪ حَبًّا وَنَبَاتًۙا ﴿١٥﴾\nوَجَنَّاتٍ اَلْفَافًۜا ﴿١٦﴾\nاِنَّ يَوْمَ الْفَصْلِ كَانَ م۪يقَاتًۙا ﴿١٧﴾\nيَوْمَ يُنْفَخُ فِى الصُّورِ فَتَاْتُونَ اَفْوَاجًۙا ﴿١٨﴾\nوَفُتِحَتِ السَّمَٓاءُ فَكَانَتْ اَبْوَابًۙا ﴿١٩﴾\nوَسُيِّرَتِ الْجِبَالُ فَكَانَتْ سَرَابًۜا ﴿٢٠﴾\nاِنَّ جَهَنَّمَ كَانَتْ مِرْصَادًۙا ﴿٢١﴾\nلِلطَّاغ۪ينَ مَاٰبًۙا ﴿٢٢﴾\nلاَبِث۪ينَ ف۪يهَٓا اَحْقَابًۚا ﴿٢٣﴾\nلاَيَذُوقُونَ ف۪يهَا بَرْدًا وَلاَ شَرَابًۙا ﴿٢٤﴾\nاِلاَّ حَم۪يمًا وَغَسَّاقًۙا ﴿٢٥﴾\nجَزَٓاءً وِفَاقًا ﴿٢٦﴾\nاِنَّهُمْ كَانُوا لاَيَرْجُونَ حِسَابًۙا ﴿٢٧﴾\nوَكَذَّبُوا بِاٰيَاتِنَا كِذَّابًۜا ﴿٢٨﴾\nوَكُلَّ شَىْءٍ اَحْصَيْنَاهُ كِتَابًا ﴿٢٩﴾\nفَذُوقُوا فَلَنْ نَز۪يدَكُمْ اِلاَّ عَذَابً۟ا ﴿٣٠﴾\nاِنَّ لِلْمُتَّق۪ينَ مَفَازًۙا ﴿٣١﴾\nحَدَٓائِقَ وَاَعْنَابًۙا ﴿٣٢﴾\nوَكَوَاعِبَ اَتْرَابًۙا ﴿٣٣﴾\nوَكَاْسًا دِهَاقًۜا ﴿٣٤﴾\nلاَيَسْمَعُونَ ف۪يهَالَغْوًا وَلاَ كِذَّابًۚا ﴿٣٥﴾\nجَزَٓاءً مِنْ رَبِّكَ عَطَٓاءً حِسَابًۙا ﴿٣٦﴾\nرَبِّ السَّمٰوَاتِ وَاْلاَرْضِ وَمَا بَيْنَهُمَاۙ الرَّحْمٰنِ لاَيَمْلِكُونَ مِنْهُ خِطَابًۙا ﴿٣٧﴾\nيَوْمَ يَقُومُ الرُّوحُ وَالْمَلٰٓئِكَةُ صَفًّاۜ لاَيَتَكَلَّمُونَ اِلاَّ مَنْ اَذِنَ لَهُ الرَّحْمٰنُ وَقَالَ صَوَابًا ﴿٣٨﴾\nذٰلِكَ الْيَوْمُ الْحَقُّ ۚ فَمَنْ شَٓاءَ اتَّخَذَ اِلٰى رَبِّه۪ مَاٰبًا ﴿٣٩﴾\nاِنَّٓا اَنْذَرْنَاكُمْ عَذَابًا قَر۪يبًۚا يَوْمَ يَنْظُرُ الْمَرْءُ مَا قَدَّمَتْ يَدَاهُ وَيَقُولُ الْكَافِرُ يَالَيْتَن۪ى كُنْتُ تُرَابًا ﴿٤٠﴾",
                    turkishReading = "Bismillâhir-Rahmânir-Rahîm.\n'Amme yetesâelûn. (1) 'Ani'n-nebe'i'l-'azîm. (2) Ellezî hüm fîhi muhtelifûn. (3) Kellâ se-ya'lemûn. (4) Sümme kellâ se-ya'lemûn. (5) Elem nec'ali'l-arda mihâdâ. (6) Ve'l-cibâle evtâdâ. (7) Ve halaknâküm ezvâcâ. (8) Ve ce'alnâ nevmeküm sübâtâ. (9) Ve ce'alne'l-leyle libâsâ. (10) Ve ce'alne'n-nehâra me'âşâ. (11) Ve beneynâ fevkaküm seb'an şidâdâ. (12) Ve ce'alnâ sirâcev-vehhâcâ. (13) Ve enzelnâ mine'l-mu'sırâti mâen seccâcâ. (14) Li-nuhrica bihî habbev-ve nebâtâ. (15) Ve cennâtin elfâfâ. (16) İnne yevme'l-fasli kâne mîkātâ. (17) Yevme yünfehu fi's-sûri fe-te'tûne efvâcâ. (18) Ve fütihati's-semâü fe-kânet ebvâbâ. (19) Ve süyyirati'l-cibâlü fe-kânet serâbâ. (20) İnne cehenneme kânet mirsâdâ. (21) Lit-tâğîne meâbâ. (22) Lâbisîne fîhâ ahkābâ. (23) Lâ yezûkûne fîhâ berdev-velâ şerâbâ. (24) İllâ hamîmev-ve gassâkā. (25) Cezâev-vifâkā. (26) İnnehüm kânû lâ yercûne hisâbâ. (27) Ve kezzebû bi-âyâtinâ kizzâbâ. (28) Ve külle şey'in ahsaynâhü kitâbâ. (29) Fe-zûkū fe-len nezîdeküm illâ 'azâbâ. (30) İnne li'l-müttekîne mefâzâ. (31) Hadâika ve a'nâbâ. (32) Ve kevâ'ıbe etrâbâ. (33) Ve ke'sen dihâkā. (34) Lâ yesme'ûne fîhâ lağvev-velâ kizzâbâ. (35) Cezâem-mir-Rabbike 'atâen hisâbâ. (36) Rabbi's-semâvâti ve'l-ardı ve mâ beynehüme'r-Rahmâni lâ yemlikûne minhü hıtābâ. (37) Yevme yekûmu'r-rûhu ve'l-melâiketü saffâ, lâ yetekellemûne illâ men ezine lehü'r-Rahmânü ve kāle sevâbâ. (38) Zâlike'l-yevmü'l-hakk, fe-men şâettehaze ilâ Rabbihî meâbâ. (39) İnnâ enzernâküm 'azâben karîbâ, yevme yenzuru'l-mer'ü mâ kaddemet yedâhü ve yekûlü'l-kâfiru yâ leytenî küntü türâbâ. (40)",
                    turkishMeaning = "Rahmân ve Rahîm olan Allah'ın adıyla.\nNeyi soruşturup duruyorlar? O büyük haberi mi? Hani hakkında ihtilaf edip durdukları haberi... Hayır! Yakında bilecekler. Sonra yine hayır! Yakında bilecekler. Biz yeryüzünü bir beşik, dağları da birer kazık yapmadık mı? Sizi çift çift yarattık. Uykunuzu bir dinlenme kıldık. Geceyi bir örtü, gündüzü de geçim zamanı yaptık. Üstünüze yedi sağlam gök bina ettik. Oraya pırıl pırıl parlayan bir kandil astık. Taneler, bitkiler ve sarmaş dolaş bahçeler çıkaralım diye sıkışan bulutlardan şarıl şarıl su indirdik. Şüphesiz hüküm günü belirlenmiş bir vakittir. Sûra üflendiği gün bölük bölük gelirsiniz. Gök açılmış, kapı kapı olmuştur. Dağlar yürütülmüş, serap olmuştur. Şüphesiz cehennem pusuda beklemektedir; azgınlar için bir barınaktır. Orada çağlar boyu kalırlar. Orada ne bir serinlik tadarlar ne de bir içecek; kaynar su ve irinden başka! Uygun bir karşılık olarak... Çünkü onlar hesaba çekilmeyi ummuyorlardı. Âyetlerimizi yalanladıkça yalanlamışlardı. Biz ise her şeyi bir kitapta sayıp kaydettik. Şimdi tadın! Artık size azaptan başka bir şey artırmayacağız. Şüphesiz muttakiler (korkan ve korunanlar) için kurtuluş ve mükâfat vardır: Bahçeler, üzüm bağları, göğüsleri tomurcuklanmış yaşıt dilberler ve dopdolu kadehler! Orada ne boş bir söz işitirler ne de bir yalan. Rabbinden bir karşılık, yeterli bir bağış olarak... O, göklerin, yerin ve ikisi arasındakilerin Rabbidir; Rahmân'dır. O'nun huzurunda söze güç yetiremezler. Ruh ve meleklerin saf saf durduğu gün, Rahmân'ın izin verdiği ve doğruyu söyleyenden başkası konuşamaz. İşte o hak gündür; artık dileyen Rabbine varan bir yol tutsun! Şüphesiz Biz sizi yakın bir azap ile uyardık; o gün insan ellerinin önden ne gönderdiğine bakar ve kâfir der ki: 'Ah ne olurdu, keşke ben bir toprak olsaydım!'",
                    noteOrVirtue = "İkindi namazından sonra Nebe' (Amme) Sûresini tilavet etmek sünnettir."
                ),
                TasbihatStep(
                    stepOrder = 11,
                    title = "Fâtiha-i Şerîfe ile Hatim",
                    subtitle = "Tesbihatın sonunda Fâtiha-i Şerife okunarak tamamlanır",
                    timingBadge = "Hatim & Kapanış",
                    countTarget = 1,
                    arabicText = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّح۪يمِ ﴿١﴾ اَلْحَمْدُ لِلّٰهِ رَبِّ الْعَالَم۪ينَۙ ﴿٢﴾ اَلرَّحْمٰنِ الرَّح۪يمِۙ ﴿٣﴾ مَالِكِ يَوْمِ الدّ۪ينِۜ ﴿٤﴾ اِيَّاكَ نَعْبُدُ وَاِيَّاكَ نَسْتَع۪ينُۜ ﴿٥﴾ اِهْدِنَا الصِّرَاطَ الْمُسْتَق۪يمَۙ ﴿٦﴾ صِرَاطَ الَّذ۪ينَ اَنْعَمْتَ عَلَيْهِمْۙ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّٓالّ۪ينَ ﴿٧﴾",
                    turkishReading = "Bismillâhir-Rahmânir-Rahîm. (1) Elhamdü lillâhi rabbi'l-'âlemîn. (2) Er-Rahmâni'r-Rahîm. (3) Mâliki yevmi'd-dîn. (4) İyyâke na'büdü ve iyyâke neste'în. (5) İhdine's-sırâta'l-mustakîm. (6) Sırâtallezîne en'amte 'aleyhim, gayri'l-mağdûbi 'aleyhim veled-dāllîn. Âmîn. (7)",
                    turkishMeaning = "Rahmân ve Rahîm olan Allah'ın adıyla. Hamd, âlemlerin Rabbi olan Allah'a mahsustur. O, Rahmândır, Rahîmdir. Din gününün tek mâlikidir. Yalnız Sana kulluk eder ve yalnız Senden yardım dileriz. Bizi dosdoğru yola ilet. Nimet verdiğin kimselerin yoluna; gazaba uğramışların ve sapmışların yoluna değil. (Âmin)"
                )
            )
        ),

        // =========================================================================
        // 4. AKŞAM NAMAZI TESBİHATI
        // =========================================================================
        PrayerTasbihatData(
            prayerKey = "MAGHRIB",
            prayerName = "Akşam Namazı Tesbihatı",
            tabName = "Akşam",
            asrSharifTitle = "Haşr Sûresi (Lâ Yestevî... 20-24)",
            steps = listOf(
                TasbihatStep(
                    stepOrder = 1,
                    title = "Farz Selâmı Sonrası Selâm Duası",
                    subtitle = "Akşam namazının farzını kılıp selâm verdikten sonra okunur",
                    timingBadge = "Farzdan Hemen Sonra Okunur",
                    countTarget = 1,
                    arabicText = "اَللّٰهُمَّ اَنْتَ السَّلاَمُ وَ مِنْكَ السَّلاَمُ تَبَارَكْتَ يَا ذَا الْجَلاَلِ وَ اْلاِكْرَامِ",
                    turkishReading = "Allāhümme ente's-selâmü ve minke's-selâm, tebârekte yâ ze'l-celâli ve'l-ikrâm.",
                    turkishMeaning = "Allah'ım! Sen selâmsın ve selâmet Sendendir. Ey Celâl ve İkrâm sahibi Rabbimiz! Sen pek yücesin, çok mübareksin."
                ),
                TasbihatStep(
                    stepOrder = 2,
                    title = "Salâten Tüncînâ (Salât-ı Münciye)",
                    subtitle = "Eller yukarı kaldırılıp açılarak okunur",
                    timingBadge = "Farzdan Sonra Okunur",
                    countTarget = 1,
                    arabicText = "اَللّٰهُمَّ صَلِّ عَلٰى سَيِّدِنَا مُحَمَّدٍ وَ عَلَٓى اٰلِ سَيِّدِنَا مُحَمَّدٍ صَلاَةً تُنْج۪ينَا بِهَا مِنْ جَم۪يعِ اْلاَهْوَالِ وَ اْلاٰفَاتِ وَ تَقْض۪ى لَنَا بِهَا جَم۪يعَ الْحَاجَاتِ وَ تُطَهِّرُنَا بِهَا مِنْ جَم۪يعِ السَّيِّئَاتِ وَ تَرْفَعُنَا بِهَا عِنْدَكَ اَعْلَى الدَّرَجَاتِ وَ تُبَلِّغُنَا بِهَٓا اَقْصَى الْغَايَاتِ مِنْ جَم۪يعِ الْخَيْرَاتِ فِى الْحَيَاةِ وَ بَعْدَ الْمَمَاتِ اٰم۪ينَ يَا مُج۪يبَ الدَّعَوَاتِ وَالْحَمْدُ لِلّٰهِ رَبِّ الْعَالَم۪ينَ",
                    turkishReading = "Allāhümme salli 'alâ seyyidinâ Muhammedin ve 'alâ âli seyyidinâ Muhammedin salâten tüncînâ bihâ min cemî'i'l-ehvâli ve'l-âfât, ve takdî lenâ bihâ cemî'a'l-hâcât, ve tutahhirunâ bihâ min cemî'i's-seyyi'ât, ve terfe'unâ bihâ 'ındeke a'le'd-derecât, ve tübelliğunâ bihâ aksa'l-gāyât, min cemî'i'l-hayrâti fi'l-hayâti ve ba'de'l-memât. Âmîn yâ mücîbe'd-da'avât, ve'l-hamdü lillâhi rabbi'l-'âlemîn.",
                    turkishMeaning = "Allah'ım! Efendimiz Muhammed'e ve âline öyle bir salât eyle ki; o salât hürmetine bizi bütün korkulardan, felaketlerden ve afetlerden kurtarasın. Bütün ihtiyaçlarımızı gideresin. Bizi bütün günahlardan arındırasın. Bizi katındaki en yüce derecelere yükseltesin. Hayatta ve vefattan sonra bütün hayırların en son gayelerine ulaştırasın. Âmin ey dualara icabet eden Rabbimiz! Hamd âlemlerin Rabbi olan Allah'a mahsustur.",
                    noteOrVirtue = "Akşam namazının 2 rekat son sünneti kılındıktan sonra tesbihata devam edilir."
                ),
                TasbihatStep(
                    stepOrder = 3,
                    title = "10 Tehlilât (Kelime-i Tevhid)",
                    subtitle = "Son sünnetten sonra 1 defa 'Âmennâ bi-ennehû' deyip 9 defa + 10.da uzun hali okunur",
                    timingBadge = "Sünnetten Sonra Okunur",
                    countTarget = 10,
                    arabicText = "اٰمَنَّا بِاَنَّهُ\n\n(9 Defa:)\nلآَ اِلٰهَ اِلاَّ اللّٰهُ وَحْدَهُ لآَ شَر۪يكَ لَهُ لَهُ الْمُلْكُ وَ لَهُ الْحَمْدُ يُحْي۪ى وَ يُم۪يتُ بِيَدِهِ الْخَيْرُ وَ هُوَ عَلٰى كُلِّ شَىْءٍ قَد۪يرٌ\n\n(10. Defada:)\nلآَ اِلٰهَ اِلاَّ اللّٰهُ وَحْدَهُ لآَ شَر۪يكَ لَهُ لَهُ الْمُلْكُ وَ لَهُ الْحَمْدُ يُحْي۪ى وَ يُم۪يتُ وَ هُوَ حَىٌّ لاَ يَمُوتُ بِيَدِهِ الْخَيْرُ وَ هُوَ عَلٰى كُلِّ شَىْءٍ قَد۪يرٌ وَ اِلَيْهِ الْمَص۪يرُ",
                    turkishReading = "Âmennâ bi-ennehû:\n(9 defa:) Lâ ilâhe illallāhu vahdehû lâ şerîke leh, lehü'l-mülkü ve lehü'l-hamdü yuhyî ve yumît bi-yedihi'l-hayr ve hüve 'alâ külli şey'in kadîr.\n\n(10. defada:) Lâ ilâhe illallāhu vahdehû lâ şerîke leh, lehü'l-mülkü ve lehü'l-hamdü yuhyî ve yumît ve hüve hayyun lâ yemût bi-yedihi'l-hayr ve hüve 'alâ külli şey'in kadîr ve ileyhi'l-masîr.",
                    turkishMeaning = "İnandık ve tasdik ettik ki:\n(9 defa) Allah'tan başka ilah yoktur; O tektir, ortağı yoktur. Mülk O'nundur, hamd O'na mahsustur. O diriltir ve öldürür. Bütün hayır O'nun elindedir ve O her şeye hakkıyla kâdirdir.\n\n(10. defada) ...O hiç ölmeyen ebedî Hayy'dır. Bütün hayır O'nun kudret elindedir, O her şeye hakkıyla kâdirdir ve dönüş O'nadır.",
                    noteOrVirtue = "Akşam namazından sonra 10 tehlilât getirmek büyük manevî sevap ve kalbî huzur vesilesidir."
                ),
                TasbihatStep(
                    stepOrder = 4,
                    title = "Cehennemden ve Şerlerden Sığınma Duası",
                    subtitle = "Avuç içleri aşağı -> Avuçlar yukarı yapılarak okunur",
                    timingBadge = "Sünnetten Sonra Okunur",
                    countTarget = 1,
                    arabicText = "(Avuç içleri aşağı çevrilip 3, 5 veya 7 defa:)\nاَللّٰهُمَّ اَجِرْنَا مِنَ النَّارِ (٧)\n\n(Müteakiben avuç içleri aşağı olarak:)\nاَللّٰهُمَّ اَجِرْنَا مِنْ كُلِّ نَارٍ ٭ اَللّٰهُمَّ اَجِرْنَا مِنْ فِتْنَةِ الدّ۪ينِيَّةِ وَ الدُّنْيَوِيَّةِ ٭ اَللّٰهُمَّ اَجِرْنَا مِنْ فِتْنَةِ اٰخِرِ الزَّمَانِ ٭ اَللّٰهُمَّ اَجِرْنَا مِنْ فِتْنَةِ الْمَس۪يحِ الدَّجَّالِ وَ السُّفْيَانِ ٭ اَللّٰهُمَّ اَجِرْنَا مِنَ الضَّلاَلاَتِ وَ الْبِدْعِيَّاتِ وَ الْبَلِيَّاتِ ٭ اَللّٰهُمَّ اَجِرْنَا مِنْ شَرِّ النَّفْسِ اْلاَمَّارَةِ ٭ اَللّٰهُمَّ اَجِرْنَا مِنْ شُرُورِ النُّفُوسِ اْلاَمَّارَاتِ الْفِرْعَوْنِيَّةِ ٭ اَللّٰهُمَّ اَجِرْنَا مِنْ شَرِّ النِّسَٓاءِ ٭ اَللّٰهُمَّ اَجِرْنَا مِنْ بَلآَءِ النِّسَٓاءِ ٭ اَللّٰهُمَّ اَجِرْنَا مِنْ فِتْنَةِ النِّسَٓاءِ ٭ اَللّٰهُمَّ اَجِرْنَا مِنْ عَذَابِ الْقَبْرِ ٭ اَللّٰهُمَّ اَجِرْنَا مِنْ عَذَابِ يَوْمِ الْقِيٰمَةِ ٭ اَللّٰهُمَّ اَجِرْنَا مِنْ عَذَابِ جَهَنَّمَ ٭ اَللّٰهُمَّ اَجِرْنَا مِنْ عَذَابِ قَهْرِكَ ٭ اَللّٰهُمَّ اَجِرْنَا مِنْ نَارِ قَهْرِكَ ٭ اَللّٰهُمَّ اَجِرْنَا مِنْ عَذَابِ الْقَبْرِ وَ النِّرَانِ ٭ اَللّٰهُمَّ اَجِرْنَا مِنَ الرِّيَاءِ وَ السُّمْعَةِ وَ الْعُجُبِ وَ الْفَخْرِ ٭ اَللّٰهُمَّ اَجِرْنَا مِنْ تَجَاوُزِ الْمُلْحِد۪ينَ ٭ اَللّٰهُمَّ اَجِرْنَا مِنْ شَرِّ الْمُنَافِق۪ينَ ٭ اَللّٰهُمَّ اَجِرْنَا مِنْ فِتْنَةِ الْفَاسِق۪ينَ ٭ اَللّٰهُمَّ اَجِرْنَا وَ اَجِرْ وَالِدَيْنَا وَ طَلَبَةَ رَسَٓائِلِ النُّورِ الصَّدِق۪ينَ ف۪ى خِدْمَةِ الْقُرْاٰنِ وَ اْلا۪يمَانِ وَ اَحْبَابَنَا الْمُؤْمِن۪ينَ الْمُخْلِص۪ينَ وَ اَقْرِبَٓائَنَا وَ اَجْدَادَنَا مِنَ النَّارِ\n\n(Avuç içleri yukarı çevrilerek:)\nبِعَفْوِكَ يَا مُج۪يرُ بِفَضْلِكَ يَا غَفَّارُ ٭ اَللّٰهُمَّ اَدْخِلْنَا الْجَنَّةَ مَعَ اْلاَبْرَارِ ٭ اَللّٰهُمَّ اَدْخِلْنَا الْجَنَّةَ مَعَ اْلاَبْرَارِ ٭ اَللّٰهُمَّ اَدْخِلْنَا وَ اَدْخِلْ اُسْتَادَنَا سَع۪يدَ النُّورْس۪ى رَضِىَ اللّٰهُ عَنْهُ وَ وَالِدَيْنَا وَ طَلَبَةَ رَسَٓائِلِ النُّورِ الصَّدِق۪ينَ وَ اِخْوَانَنَا وَ اَخَوَاتِنَا وَ اَقْرِبَٓائَنَا وَ اَجْدَادَنَا وَ اَحْبَابَنَا الْمُؤْمِن۪ينَ الْمُخْلِص۪ينَ ف۪ى خِدْمَةِ اْلا۪يمَانِ وَ الْقُرْاٰنِ اَلْجَنَّةَ مَعَ اْلاَبْرَارِ صَلِّ عَلٰى نَبِيِّكَ الْمُخْتَارِ وَ اٰلِه۪ اْلاَطْهَارِ وَ اَصْحَابِهِ اْلاَخْيَارِ وَ سَلِّمْ مَادَامَ الَّيْلُ وَ النَّهَارُ اٰم۪ينَ وَالْحَمْدُ لِلّٰهِ رَبِّ الْعَالَم۪ينَ",
                    turkishReading = "(Avuç içleri aşağı bakacak şekilde:)\nAllāhümme ecirnâ mine'n-nâr (3, 5 veya 7 defa).\n\nAllāhümme ecirnâ min külli nâr. Allāhümme ecirnâ min fitneti'd-dîniyyeti ve'd-dünyeviyyeh. Allāhümme ecirnâ min fitneti âhiri'z-zamân. Allāhümme ecirnâ min fitneti'l-Mesîhi'd-Deccâli ve's-Süfyân. Allāhümme ecirnâ mine'd-dalâlâti ve'l-bid'ıyyâti ve'l-beliyyât. Allāhümme ecirnâ min şerri'n-nefsi'l-emmârah. Allāhümme ecirnâ min şurûri'n-nüfûsi'l-emmârâti'l-fir'avniyyeh. Allāhümme ecirnâ min şerri'n-nisâ', Allāhümme ecirnâ min belâi'n-nisâ', Allāhümme ecirnâ min fitneti'n-nisâ'. Allāhümme ecirnâ min 'azâbi'l-kabr. Allāhümme ecirnâ min 'azâbi yevmi'l-kıyâmeh. Allāhümme ecirnâ min 'azâbi cehennem. Allāhümme ecirnâ min 'azâbi kahrik. Allāhümme ecirnâ min nâri kahrik. Allāhümme ecirnâ min 'azâbi'l-kabri ve'n-nîrân. Allāhümme ecirnâ mine'r-riyâi ve's-süm'ati ve'l-'ucbi ve'l-fahr. Allāhümme ecirnâ min tecâvüzi'l-mülhidîn. Allāhümme ecirnâ min şerri'l-münâfikîn. Allāhümme ecirnâ min fitneti'l-fâsikîn. Allāhümme ecirnâ ve ecir vâlideynâ ve talebete Rasâili'n-Nûri's-sâdıkîne fî hıdmeti'l-Kur'âni ve'l-îmân ve ahbâbene'l-mü'minîne'l-muhlisîne ve akribâenâ ve ecdâdenâ mine'n-nâr.\n\n(Avuçlar yukarı çevrilerek:)\nBi-'afvike yâ Mücîr bi-fadlike yâ Gaffâr. Allāhümme edhılne'l-cennete me'a'l-ebrâr. Allāhümme edhılne'l-cennete me'a'l-ebrâr. Allāhümme edhılnâ ve edhıl üstâdenâ Sa'îde'n-Nûrsî radiyallāhu 'anhu ve vâlideynâ ve talebete Rasâili'n-Nûri's-sâdıkîne ve ihvânenâ ve ehavâtinâ ve akribâenâ ve ecdâdenâ ve ahbâbene'l-mü'minîne'l-muhlisîne fî hıdmeti'l-îmâni ve'l-Kur'ân el-cennete me'a'l-ebrâr. Salli 'alâ nebiyyike'l-muhtâr ve âlihi'l-athâr ve ashâbihi'l-ahyâr ve sellim mâ dâme'l-leylü ve'n-nehâr. Âmîn ve'l-hamdü lillâhi rabbi'l-'âlemîn.",
                    turkishMeaning = "Allah'ım! Bizi cehennem ateşinden, din ve dünya fitnelerinden, ahir zaman fitnesinden, Deccal ve Süfyan fitnesinden, dalaletlerden, bid'atlardan, nefsin ve firavunlaşmış nefislerin şerrinden, kabir ve kıyamet azabından, riya, gösteriş ve gururdan, dinsizlerin tecavüzünden, münafıkların şerrinden ve fasıkların fitnesinden muhafaza eyle!\nBizi, anne babamızı, Kur'an ve iman hizmetindeki sadık Risale-i Nur talebelerini, ihlaslı mümin sevdiklerimizi, akrabalarımızı ve ecdadımızı cehennem ateşinden kurtar!\n\n(Avuçlar yukarı:) Affınla ey Mücîr, fazlınla ey Gaffâr! Allah'ım, bizi, Üstadımız Said Nursî'yi (r.a.), anne babamızı, Nur talebelerini, kardeşlerimizi, akraba ve ecdadımızı iyilerle beraber cennete dahil eyle! Gece ve gündüz devam ettiği müddetçe seçkin Peygamberine, tertemiz âline ve hayırlı ashabına salât ve selâm eyle. Âmin, âlemlerin Rabbi olan Allah'a hamdolsun.",
                    noteOrVirtue = "\"Kim akşam namazından sonra konuşmadan yedi defa 'Allahümme ecirnî minen-nâr' derse ve o gece vefat ederse cehennemden berat verilir.\" (Ebû Dâvûd)"
                ),
                TasbihatStep(
                    stepOrder = 5,
                    title = "Tesbih Öncesi Salavat ve Tenzih Duası",
                    subtitle = "Salâvat-ı Şerife getirilip bu dua okunur",
                    timingBadge = "Sünnetten Sonra Okunur",
                    countTarget = 1,
                    arabicText = "سُبْحَانَ اللَّهِ وَ الْحَمْدُ لِلَّهِ وَ لَا إِلَهَ إِلَّا اللَّهُ وَاللَّهُ أَكْبَرُ وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ الْعَلِيِّ الْعَظِيمِ",
                    turkishReading = "Sübhânallâhi ve'l-hamdü lillâhi ve lâ ilâhe illallāhu vallāhu ekber, ve lâ havle ve lâ kuvvete illâ billâhi'l-'Aliyyi'l-'Azîm.",
                    turkishMeaning = "Allah bütün eksikliklerden münezzehtir; hamd Allah'a mahsustur; Allah'tan başka hiçbir ilah yoktur ve Allah en büyüktür. Güç ve kuvvet ancak pek yüce ve pek azametli olan Allah'tandır."
                ),
                TasbihatStep(
                    stepOrder = 6,
                    title = "Âyetü'l-Kürsî (Bakara Sûresi 255)",
                    subtitle = "Kur'an-ı Kerim'in en faziletli ve azametli âyeti",
                    timingBadge = "Sünnetten Sonra Okunur",
                    countTarget = 1,
                    arabicText = "اَللّٰهُ لَٓا اِلٰهَ اِلاَّ هُوَۚ اَلْحَيُّ الْقَيُّومُۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌۜ لَهُ مَا فِي السَّمٰوَاتِ وَمَا فِي الْاَرْضِۜ مَنْ ذَا الَّذ۪ي يَشْفَعُ عِنْدَهُٓ اِلَّا بِاِذْنِه۪ۜ يَعْلَمُ مَا بَيْنَ اَيْد۪يهِمْ وَمَا خَلْفَهُمْۚ وَلَا يُح۪يطُونَ بِشَيْءٍ مِنْ عِلْمِه۪ٓ اِلَّا بِمَا شَٓاءَۚ وَسِعَ كُرْسِيُّهُ السَّمٰوَاتِ وَالْاَرْضِۚ وَلَا يَؤُ۫دُهُ حِفْظُهُمَاۚ وَهُوَ الْعَلِيُّ الْعَظ۪يمُ",
                    turkishReading = "Allāhü lâ ilâhe illâ hüve'l-Hayyü'l-Kayyûm, lâ te'huzühû sinetüv-velâ nevm, lehû mâ fi's-semâvâti ve mâ fi'l-ard, men zellezî yeşfe'u 'ındehû illâ bi-iznih, ya'lemü mâ beyne eydîhim ve mâ halfehüm, ve lâ yuhîtûne bi-şey'im-min 'ılmihî illâ bimâ şâ', vesi'a kürsiyyühü's-semâvâti ve'l-ard, ve lâ yeûdühû hıfzuhümâ, ve hüve'l-'Aliyyü'l-'Azîm.",
                    turkishMeaning = "Allah, Kendisinden başka hiçbir ilah olmayandır; Hayy'dır (ebedî diridir), Kayyûm'dur (bütün varlığı ayakta tutandır). O'nu ne bir uyuklama tutabilir ne de bir uyku. Göklerde ve yerde ne varsa hepsi O'nundur. İzni olmadan O'nun katında şefaat edebilecek kimdir? O, kulların önlerindekini de arkalarındakini de bilir. Onlar O'nun ilminden, dilediği kadarından başka hiçbir şeyi kavrayamazlar. O'nun kürsüsü gökleri ve yeri kuşatmıştır. Onları koruyup gözetmek O'na asla ağır gelmez. O, çok yücedir, çok büyüktür.",
                    noteOrVirtue = "\"Kim farz namazın ardından Âyetü'l-Kürsî'yi okursa cennete girmesine sadece ölüm mani olur.\" (Nesâî)"
                ),
                TasbihatStep(
                    stepOrder = 7,
                    title = "33'er Tesbihat (Sübhânallâh, Elhamdülillâh, Allâhu Ekber)",
                    subtitle = "33 Sübhânallâh + 33 Elhamdülillâh + 33 Allâhu Ekber & Tevhid",
                    timingBadge = "Tesbih ve Zikir",
                    countTarget = 99,
                    arabicText = "سُبْحَانَ اللّٰهِ (٣٣)\n\nاَلْحَمْدُ لِلّٰهِ (٣٣)\n\nاَللّٰهُ اَكْبَرُ (٣٣)\n\nلاۤ اِلٰهَ اِلاَّ اللّٰهُ وَحْدَهُ لاَ شَرِيكَ لَهُ لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ يُحْيِى وَيُمِيتُ وَهُوَ حَىٌّ لاَ يَمُوتُ بِيَدِهِ الْخَيْرُ وَهُوَ عَلٰى كُلِّ شَىْءٍ قَدِيرٌ وَاِلَيْهِ الْمَصِيرُ",
                    turkishReading = "33 defa: Sübhânallâh\n33 defa: Elhamdülillâh\n33 defa: Allāhu Ekber\n\n100'e tamamlama:\nLâ ilâhe illallāhu vahdehû lâ şerîke leh, lehü'l-mülkü ve lehü'l-hamdü yuhyî ve yumît ve hüve hayyun lâ yemût bi-yedihi'l-hayr ve hüve 'alâ külli şey'in kadîr ve ileyhi'l-masîr.",
                    turkishMeaning = "Allah her türlü noksanlıktan münezzehtir (33 defa).\nHamd yalnız Allah'a mahsustur (33 defa).\nAllah en büyüktür (33 defa).\n\n100. Kelime: Allah'tan başka ilah yoktur; O tektir, ortağı yoktur. Mülk O'nundur, hamd O'na aittir. O diriltir ve öldürür. O hiç ölmeyen ebedî Hayy'dır. Bütün hayır O'nun kudret elindedir ve O her şeye hakkıyla kâdirdir. Dönüş O'nadır.",
                    noteOrVirtue = "Denildikten sonra dua edilir."
                ),
                TasbihatStep(
                    stepOrder = 8,
                    title = "33 Kelime-i Tevhid",
                    subtitle = "Duadan sonra 1 defa 'Fâ'lem ennehû' denilerek 33 defa zikredilir",
                    timingBadge = "Duadan Sonra Okunur",
                    countTarget = 33,
                    arabicText = "فَاعْلَمْ اَنَّهُ\n\nلاۤ اِلٰهَ اِلاَّ اللّٰهُ (٣٣)\n\nمُحَمَّدٌ رَسُولُ اللّٰهِ صَلَّى اللّٰهُ تَعَالٰى عَلَيْهِ وَ سَلَّمَ",
                    turkishReading = "Fâ'lem ennehû:\n33 defa: Lâ ilâhe illallāh\n\nTamamlama:\nMuhammedü'r-Rasûlüllāhi sallallāhu te'âlâ 'aleyhi ve sellem.",
                    turkishMeaning = "İyi bil ki:\n33 defa: Allah'tan başka hiçbir ilah yoktur.\n\nTamamlama: Muhammed (s.a.v.) Allah'ın elçisidir.",
                    noteOrVirtue = "Zikirlerin en efdali ve faziletlisi 'Lâ ilâhe illallâh'tır."
                ),
                TasbihatStep(
                    stepOrder = 9,
                    title = "Salâvat-ı Şerîfeler ve Şefaat Niyazı",
                    subtitle = "Ahzab 56 ile başlanıp salavatlar ve şefaat duaları okunur",
                    timingBadge = "Duadan Sonra Okunur",
                    countTarget = 1,
                    arabicText = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّح۪يمِ\n\nاِنَّ اللّٰهَ وَ مَلَٓئِكَتَهُ يُصَلُّونَ عَلَى النَّبِىِّ يَٓا اَيُّهَا الَّذ۪ينَ اٰمَنُوا صَلُّوا عَلَيْهِ وَ سَلِّمُوا تَسْل۪يمًا ٭ لَبَّيْكَ\n\nاَللّٰهُمَّ صَلِّ عَلٰى سَيِّدِنَا مُحَمَّدٍ وَعَلَٓى اٰلِ سَيِّدِنَا مُحَمَّدٍ بِعَدَدِ كُلِّ دَٓاءٍ وَدَوَٓاءٍ وَبَارِكْ وَسَلِّمْ عَلَيْهِ وَعَلَيْهِمْ كَث۪يرًا\n\nاَللّٰهُمَّ صَلِّ عَلٰى سَيِّدِنَا مُحَمَّدٍ وَعَلَٓى اٰلِ سَيِّدِنَا مُحَمَّدٍ بِعَدَدِ كُلِّ دَٓاءٍ وَدَوَٓاءٍ وَبَارِكْ وَسَلِّمْ عَلَيْهِ وَعَلَيْهِمْ كَث۪يرًا\n\nاَللّٰهُمَّ صَلِّ عَلٰى سَيِّدِنَا مُحَمَّدٍ وَعَلَٓى اٰلِ سَيِّدِنَا مُحَمَّدٍ بِعَدَدِ كُلِّ دَٓاءٍ وَدَوَٓاءٍ وَبَارِكْ وَسَلِّمْ عَلَيْهِ وَعَلَيْهِمْ كَث۪يرًا كَث۪يرًا\n\nصَلِّ وَ سَلِّمْ يَا رَبِّ عَلٰى حَب۪يبِكَ مُحَمَّدٍ وَ عَلٰى جَم۪يعِ اْلاَنْبِيَٓاءِ وَ الْمُرْسَل۪ينَ وَ عَلَٓى اٰلِ كُلٍّ وَ صَحْبِ كُلٍّ اَجْمَع۪ينَ اٰم۪ينَ وَالْحَمْدُ لِلّٰهِ رَبِّ الْعَالَم۪ينَ\n\nاَلْفُ اَلْفِ صَلاَةٍ وَ اَلْفُ اَلْفِ سَلاَمٍ عَلَيْكَ يَا رَسُولَ اللّٰهِ\nاَلْفُ اَلْفِ صَلاَةٍ وَ اَلْفُ اَلْفِ سَلاَمٍ عَلَيْكَ يَا حَب۪يبَ اللّٰهِ\nاَلْفُ اَلْفِ صَلاَةٍ وَ اَلْفُ اَلْفِ سَلاَمٍ عَلَيْكَ يَٓا اَم۪ينَ وَحْىِ اللّٰهِ\n\nاَللّٰهُمَّ صَلِّ وَ سَلِّمْ وَ بَارِكْ عَلٰى سَيِّدِنَا مُحَمَّدٍ وَعَلَٓى اٰلِه۪ وَ أَصْحَابِهِ بِعَدَدِ اَوْرَاقِ اْلاَشْجَارِ وَ اَمْوَاجِ الْبِحَارِ وَ قَطَرَاتِ اْلاَمْطَارِ وَ اغْفِرْلَنَا وَ ارْحَمْنَا وَ الْطُفْ بِنَا وَ بِاُسْتَادِنَا سَع۪يدِ النُّورْس۪ى رَضِىَ اللّٰهُ عَنْهُ وَ وَالِدَيْنَا وَ بِطَلَبَةِ رَسَٓائِلِ النُّورِ الصَّدِق۪ينَ يَٓا اِلٰهَنَا بِكُلِّ صَلاَةٍ مِنْهَٓا اَشْهَدُ اَنْ لآَ اِلٰهَ اِلاَّ اللّٰهُ وَ اَشْهَدُ اَنَّ مُحَمَّدًا رَسُولُ اللّٰهِ صَلَّى اللّٰهُ تَعَالٰى عَلَيْهِ وَ سَلَّمْ",
                    turkishReading = "Bismillâhi'r-Rahmâni'r-Rahîm.\nİnnallāhe ve melâiketehû yusallûne 'ale'n-nebiyyi yâ eyyühellezîne âmenû sallû 'aleyhi ve sellimû teslîmâ. Lebbeyk!\n\nAllāhümme salli 'alâ seyyidinâ Muhammedin ve 'alâ âli seyyidinâ Muhammedin bi-'adedi külli dâin ve devâin ve bârik ve sellim 'aleyhi ve 'aleyhim kesîrâ. (3 defa)\n\nSalli ve sellim yâ Rabbi 'alâ habîbike Muhammedin ve 'alâ cemî'i'l-enbiyâi ve'l-mürselîne ve 'alâ âli küllin ve sahbi küllin ecma'în. Âmîn ve'l-hamdü lillâhi rabbi'l-'âlemîn.\n\nElfü elfi salâtin ve elfü elfi selâmin 'aleyke yâ Rasûlallâh.\nElfü elfi salâtin ve elfü elfi selâmin 'aleyke yâ Habîballâh.\nElfü elfi salâtin ve elfü elfi selâmin 'aleyke yâ emîne vahyillâh.\n\nAllāhümme salli ve sellim ve bârik 'alâ seyyidinâ Muhammedin ve 'alâ âlihî ve ashâbihî bi-'adedi evrâkı'l-eşcâr, ve emvâci'l-bihâr, ve katarâti'l-emtâr. Vagfir lenâ verhamnâ veltuf binâ ve bi-üstâdinâ Sa'îdi'n-Nûrsî radiyallāhu 'anhu ve vâlideynâ ve bi-talebeti Rasâili'n-Nûri's-sâdıkîne yâ ilâhenâ bi-külli salâtin minhâ. Eşhedü en lâ ilâhe illallāh ve eşhedü enne Muhammeden Rasûlüllāhi sallallāhu te'âlâ 'aleyhi ve sellem.",
                    turkishMeaning = "Rahmân ve Rahîm olan Allah'ın adıyla.\nŞüphesiz Allah ve melekleri Peygamber'e salât ederler. Ey iman edenler! Siz de O'na salât edin ve tam bir teslimiyetle selâm verin. Emret Allah'ım!\n\nAllah'ım! Efendimiz Muhammed'e ve âline, bütün dertlerin ve devâların sayısınca salât eyle, bereket ihsan eyle ve pek çok selâm eyle!\n\nEy Rabbimiz! Sevgilin Muhammed'e, bütün peygamberlere ve elçilere, hepsinin âl ve ashabına salât ve selâm eyle. Âmin, hamd âlemlerin Rabbi Allah'a mahsustur.\n\nSana milyonlarca salât ve milyonlarca selâm olsun ey Allah'ın Elçisi! Sana milyonlarca salât ve milyonlarca selâm olsun ey Allah'ın Sevgilisi! Sana milyonlarca salât ve milyonlarca selâm olsun ey Allah'ın vahyinin güvenilir emîni!\n\nAllah'ım! Ağaçların yaprakları, denizlerin dalgaları ve yağmurların damlaları adedince Efendimiz Muhammed'e, âline ve ashabına salât, selâm ve bereket ihsan eyle. Bu salavatların her biri hürmetine bizi bağışla, bize merhamet et, bize, Üstadımız Said Nursî'ye (r.a.), anne ve babalarımıza ve Risale-i Nur'un sadık talebelerine lütfunla muamele eyle. Şahadet ederim ki Allah'tan başka ilah yoktur ve şahadet ederim ki Muhammed (s.a.v.) Allah'ın elçisidir."
                ),
                TasbihatStep(
                    stepOrder = 10,
                    title = "İsm-i A'zâm Duası (44 Esmâ)",
                    subtitle = "Cenâb-ı Hakk'ın 44 mübarek ismiyle münâcat",
                    timingBadge = "Duadan Sonra Okunur",
                    countTarget = 1,
                    arabicText = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّح۪يمِ\n\nيَا جَم۪يلُ يَٓا اَللّٰهُ ٭ يَا قَر۪يبُ يَٓا اَللّٰهُ\nيَا مُج۪يبُ يَٓا اَللّٰهُ ٭ يَا حَب۪يبُ يَٓا اَللّٰهُ\nيَا رَؤُفُ يَٓا اَللّٰهُ ٭ يَا عَطُوفُ يَٓا اَللّٰهُ\nيَا مَعْرُوفُ يَٓا اَللّٰهُ ٭ يَا لَط۪يفُ يَٓا اَللّٰهُ\nيَا عَظ۪يمُ يَٓا اَللّٰهُ ٭ يَا حَنَّانُ يَٓا اَللّٰهُ\nيَا مَنَّانُ يَٓا اَللّٰهُ ٭ يَا دَيَّانُ يَٓا اَللّٰهُ\nيَا سُبْحَانُ يَٓا اَللّٰهُ ٭ يَٓا اَمَانُ يَٓا اَللّٰهُ\nيَا بُرْهَانُ يَٓا اَللّٰهُ ٭ يَا سُلْطَانُ يَٓا اَللّٰهُ\nيَا مُسْتَعَانُ يَٓا اَللّٰهُ ٭ يَا مُحْسِنُ يَٓا اَللّٰهُ\nيَا مُتَعَالُ يَٓا اَللّٰهُ ٭ يَا رَحْمٰنُ يَٓا اَللّٰهُ\nيَا رَح۪يمُ يَٓا اَللّٰهُ ٭ يَا كَر۪يمُ يَٓا اَللّٰهُ\nيَا مَج۪يدُ يَٓا اَللّٰهُ ٭ يَا فَرْدُ يَٓا اَللّٰهُ\nيَا وِتْرُ يَٓا اَللّٰهُ ٭ يَٓا اَحَدُ يَٓا اَللّٰهُ\nيَا صَمَدُ يَٓا اَللّٰهُ ٭ يَا مَحْمُودُ يَٓا اَللّٰهُ\nيَا صَادِقَ الْوَعْدِ يَٓا اَللّٰهُ ٭ يَا عَلِىُّ يَٓا اَللّٰهُ\nيَا غَنِىُّ يَٓا اَللّٰهُ ٭ يَا شَاف۪ى يَٓا اَللّٰهُ\nيَا كَاف۪ى يَٓا اَللّٰهُ ٭ يَا مُعَاف۪ى يَٓا اَللّٰهُ\nيَا بَاق۪ى يَٓا اَللّٰهُ ٭ يَا هَاد۪ى يَٓا اَللّٰهُ\nيَا قَادِرُ يَٓا اَللّٰهُ ٭ يَا سَاتِرُ يَٓا اَللّٰهُ\nيَا قَهَّارُ يَٓا اَللّٰهُ ٭ يَا جَبَّارُ يَٓا اَللّٰهُ\nيَا غَفَّارُ يَٓا اَللّٰهُ ٭ يَا فَتَّاحُ يَٓا اَللّٰهُ\n\n(Avuçlar yukarı gelecek şekilde eller açılır:)\nيَا رَبَّ السَّمٰوَاتِ وَ اْلاَرْضِ يَا ذَا الْجَلاَلِ وَ اْلاِكْرَامِ\nاَسْئَلُكَ بِحَقِّ هٰذِهِ اْلاَسْمَٓاءِ كُلِّهَٓا اَنْ تُصَلِّىَ عَلٰى سَيِّدِنَا مُحَمَّدٍ وَ عَلٰٓى اٰلِ مُحَمَّدٍ وَ ارْحَمْ مُحَمَّدًا كَمَا صَلَّيْتَ وَ سَلَّمْتَ وَ بَارَكْتَ وَ رَحِمْتَ وَ تَرَحَّمْتَ عَلٰٓى اِبرَاه۪يمَ وَ عَلٰٓى اٰلِ اِبْرَاه۪يمَ فِى الْعَالَم۪ينَ رَبَّنَٓا اِنَّكَ حَم۪يدٌ مَج۪يدٌ بِرَحْمَتِكَ يَٓا اَرْحَمَ الرَّاحِم۪ينَ وَ الْحَمْدُ لِلّٰهِ رَبِّ الْعَالَم۪ينَ",
                    turkishReading = "Bismillâhi'r-Rahmâni'r-Rahîm.\nYâ Cemîlü Yâ Allāh, Yâ Karîbü Yâ Allāh, Yâ Mücîbü Yâ Allāh, Yâ Habîbü Yâ Allāh, Yâ Raûfü Yâ Allāh, Yâ 'Atûfü Yâ Allāh, Yâ Ma'rûfü Yâ Allāh, Yâ Latîfü Yâ Allāh, Yâ 'Azîmü Yâ Allāh, Yâ Hannânü Yâ Allāh, Yâ Mennânü Yâ Allāh, Yâ Deyyânü Yâ Allāh, Yâ Sübhânü Yâ Allāh, Yâ Emânü Yâ Allāh, Yâ Bürhânü Yâ Allāh, Yâ Sultânü Yâ Allāh, Yâ Müste'ânü Yâ Allāh, Yâ Muhsinü Yâ Allāh, Yâ Müte'âlü Yâ Allāh, Yâ Rahmânü Yâ Allāh, Yâ Rahîmü Yâ Allāh, Yâ Kerîmü Yâ Allāh, Yâ Mecîdü Yâ Allāh, Yâ Ferdü Yâ Allāh, Yâ Vitrü Yâ Allāh, Yâ Ehadü Yâ Allāh, Yâ Samedü Yâ Allāh, Yâ Mahmûdü Yâ Allāh, Yâ Sâdıka'l-Va'di Yâ Allāh, Yâ 'Aliyyü Yâ Allāh, Yâ Ganiyyü Yâ Allāh, Yâ Şâfî Yâ Allāh, Yâ Kâfî Yâ Allāh, Yâ Mu'âfî Yâ Allāh, Yâ Bâkī Yâ Allāh, Yâ Hâdî Yâ Allāh, Yâ Kādiru Yâ Allāh, Yâ Sâtiru Yâ Allāh, Yâ Kahhâru Yâ Allāh, Yâ Cebbâru Yâ Allāh, Yâ Gaffâru Yâ Allāh, Yâ Fettâhu Yâ Allāh.\n\n(Avuçlar yukarı:)\nYâ Rabbe's-semâvâti ve'l-ardı Yâ Ze'l-celâli ve'l-ikrâm! Es'elüke bi-hakkı hâzihi'l-esmâi küllihâ en tusalliye 'alâ seyyidinâ Muhammedin ve 'alâ âli Muhammed, verham Muhammeden kemâ salleyte ve sellemte ve bârekte ve rahimte ve terahhamte 'alâ İbrâhîme ve 'alâ âli İbrâhîme fi'l-'âlemîn, rabbenâ inneke hamîdün mecîd, bi-rahmetike yâ erhame'r-râhimîn, ve'l-hamdü lillâhi rabbi'l-'âlemîn.",
                    turkishMeaning = "Rahmân ve Rahîm olan Allah'ın adıyla.\nEy Cemîl, Karîb, Mücîb, Habîb, Raûf, Atûf, Ma'rûf, Latîf, Azîm, Hannân, Mennân, Deyyân, Sübhân, Emân, Bürhân, Sultân, Müste'ân, Muhsin, Müteâl, Rahmân, Rahîm, Kerîm, Mecîd, Ferd, Vitr, Ehad, Samed, Mahmûd, Sâdıku'l-Va'd, Aliyy, Ganiyy, Şâfî, Kâfî, Muâfî, Bâkî, Hâdî, Kâdir, Sâtir, Kahhâr, Cebbâr, Gaffâr, Fettâh olan Allâh!\n\n(Avuçlar yukarı:) Ey göklerin ve yerin Rabbi, ey Celâl ve İkrâm sahibi Rabbimiz! Bu mübarek isimlerinin tamamının hakkı için Efendimiz Muhammed'e ve âline salât eylemeni, Hz. İbrahim'e ve âline salât ettiğin ve merhamet buyurduğun gibi Efendimiz Muhammed'e merhamet eylemeni niyaz ederiz. Şüphesiz Sen Hamîd ve Mecîd'sin. Rahmetinle muamele eyle ey merhametlilerin en merhametlisi! Hamd âlemlerin Rabbi Allah'a mahsustur."
                ),
                TasbihatStep(
                    stepOrder = 11,
                    title = "Akşam Aşr-ı Şerifi (Haşr Sûresi 20-24)",
                    subtitle = "Lâ yestevî ashâbün-nâri ve ashâbül-cenneh...",
                    timingBadge = "Aşr-ı Şerif & Tilavet",
                    countTarget = 1,
                    arabicText = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّح۪يمِ\n\nلَا يَسْتَو۪ٓي اَصْحَابُ النَّارِ وَاَصْحَابُ الْجَنَّةِۜ اَصْحَابُ الْجَنَّةِ هُمُ الْفَٓائِزُونَ ﴿٢٠﴾\n\nلَوْ اَنْزَلْنَا هٰذَا الْقُرْاٰنَ عَلٰى جَبَلٍ لَرَاَيْتَهُ خَاشِعًا مُتَصَدِّعًا مِنْ خَشْيَةِ اللّٰهِۜ وَتِلْكَ اْلاَمْثَالُ نَضْرِبُهَا لِلنَّاسِ لَعَلَّهُمْ يَتَفَكَّرُونَ ﴿٢١﴾\n\nهُوَ اللّٰهُ الَّذ۪ي لَٓا اِلٰهَ اِلَّا هُوَۚ عَالِمُ الْغَيْبِ وَالشَّهَادَةِۚ هُوَ الرَّحْمٰنُ الرَّح۪يمُ ﴿٢٢﴾\n\nهُوَ اللّٰهُ الَّذ۪ي لَٓا اِلٰهَ اِلَّا هُوَۚ اَلْمَلِكُ الْقُدُّوسُ السَّلَامُ الْمُؤْمِنُ الْمُهَيْمِنُ الْعَز۪يزُ الْجَبَّارُ الْمُتَكَبِّرُۜ سُبْحَانَ اللّٰهِ عَمَّا يُشْرِكُونَ ﴿٢٣﴾\n\nهُوَ اللّٰهُ الْخَالِقُ الْبَارِئُ الْمُصَوِّرُ لَهُ اْلاَسْمَٓاءُ الْحُسْنٰىۜ يُسَبِّحُ لَهُ مَا فِي السَّمٰوَاتِ وَالْاَرْضِۚ وَهُوَ الْعَز۪يزُ الْحَك۪يمُ ﴿٢٤﴾",
                    turkishReading = "Bismillâhir-Rahmânir-Rahîm.\nLâ yestevî ashâbü'n-nâri ve ashâbü'l-cenneh, ashâbü'l-cenneti hümü'l-fâizûn. (20)\n\nLev enzelnâ hâze'l-kur'âne 'alâ cebelin leraeytehû hâşi'am-mutesaddi'am-min haşyetillâh, ve tilke'l-emsâlü nadribuhâ lin-nâsi le'allehüm yetefekkerûn. (21)\n\nHüvallāhüllezî lâ ilâhe illâ hû, 'âlimü'l-ğaybi ve'ş-şehâdeh, hüve'r-Rahmânü'r-Rahîm. (22)\n\nHüvallāhüllezî lâ ilâhe illâ hû, el-Melikü'l-Kuddûsü's-Selâmü'l-Mü'minü'l-Müheyminü'l-'Azîzü'l-Cebbâru'l-Mütekebbir, sübhânallāhi 'ammâ yüşrikûn. (23)\n\nHüvallāhu'l-Hāliku'l-Bâriü'l-Musavviru lehü'l-esmâü'l-hüsnâ, yüsebbihu lehû mâ fi's-semâvâti ve'l-ard, ve hüve'l-'Azîzü'l-Hakîm. (24)",
                    turkishMeaning = "Rahmân ve Rahîm olan Allah'ın adıyla.\n(20) Cehennem ehli ile cennet ehli bir olmaz. Cennet ehli kurtuluşa ve saadete erenlerin ta kendileridir.\n(21) Eğer Biz bu Kur'an'ı bir dağa indirseydik, muhakkak ki onu Allah korkusundan baş eğmiş, parça parça olmuş görürdün. Biz bu misalleri insanlara düşünsünler diye veriyoruz.\n(22) O, Kendisinden başka hiçbir ilah olmayan Allah'tır; gaybı da görünen âlemi de bilendir. O, Rahmân'dır, Rahîm'dir.\n(23) O, Kendisinden başka hiçbir ilah bulunmayan Allah'tır; Mülkün gerçek sahibi (Melik), her türlü eksiklikten münezzeh (Kuddûs), selamet veren (Selâm), güven bahşeden (Mü'min), gözetip koruyan (Müheymin), mutlak galip (Azîz), dilediğini zorla yaptıran (Cebbâr), büyüklükte eşi olmayan (Mütekebbir)'dir. Allah, onların koştukları ortaklardan münezzehtir.\n(24) O, yaratan (Hâlık), yoktan var eden (Bâri'), şekil veren (Musavvir) Allah'tır. En güzel isimler O'nundur. Göklerde ve yerde olanların hepsi O'nu tesbih eder. O, mutlak galip, tam hüküm ve hikmet sahibidir (Azîz, Hakîm).",
                    noteOrVirtue = "\"Kim akşamleyin Haşr sûresinin sonunu (20-24) okursa, yetmiş bin melek sabaha kadar ona dua ve istiğfar eder; o gece vefat ederse şehid olarak vefat eder.\" (Tirmizî)"
                ),
                TasbihatStep(
                    stepOrder = 12,
                    title = "Fâtiha-i Şerîfe ile Hatim",
                    subtitle = "Tesbihatın sonunda Fâtiha-i Şerife okunarak tamamlanır",
                    timingBadge = "Hatim & Kapanış",
                    countTarget = 1,
                    arabicText = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّح۪يمِ ﴿١﴾ اَلْحَمْدُ لِلّٰهِ رَبِّ الْعَالَم۪ينَۙ ﴿٢﴾ اَلرَّحْمٰنِ الرَّح۪يمِۙ ﴿٣﴾ مَالِكِ يَوْمِ الدّ۪ينِۜ ﴿٤﴾ اِيَّاكَ نَعْبُدُ وَاِيَّاكَ نَسْتَع۪ينُۜ ﴿٥﴾ اِهْدِنَا الصِّرَاطَ الْمُسْتَق۪يمَۙ ﴿٦﴾ صِرَاطَ الَّذ۪ينَ اَنْعَمْتَ عَلَيْهِمْۙ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّٓالّ۪ينَ ﴿٧﴾",
                    turkishReading = "Bismillâhir-Rahmânir-Rahîm. (1) Elhamdü lillâhi rabbi'l-'âlemîn. (2) Er-Rahmâni'r-Rahîm. (3) Mâliki yevmi'd-dîn. (4) İyyâke na'büdü ve iyyâke neste'în. (5) İhdine's-sırâta'l-mustakîm. (6) Sırâtallezîne en'amte 'aleyhim, gayri'l-mağdûbi 'aleyhim veled-dāllîn. Âmîn. (7)",
                    turkishMeaning = "Rahmân ve Rahîm olan Allah'ın adıyla. Hamd, âlemlerin Rabbi olan Allah'a mahsustur. O, Rahmândır, Rahîmdir. Din gününün tek mâlikidir. Yalnız Sana kulluk eder ve yalnız Senden yardım dileriz. Bizi dosdoğru yola ilet. Nimet verdiğin kimselerin yoluna; gazaba uğramışların ve sapmışların yoluna değil. (Âmin)"
                )
            )
        ),

        // =========================================================================
        // 5. YATSI NAMAZI TESBİHATI
        // =========================================================================
        PrayerTasbihatData(
            prayerKey = "ISHA",
            prayerName = "Yatsı Namazı Tesbihatı",
            tabName = "Yatsı",
            asrSharifTitle = "Bakara Sûresi: Âmene'r-Rasûlü (285-286)",
            steps = listOf(
                TasbihatStep(
                    stepOrder = 1,
                    title = "Farz Selâmı Sonrası Selâm Duası",
                    subtitle = "Yatsı namazının farzını kılıp selâm verdikten hemen sonra okunur",
                    timingBadge = "Farzdan Hemen Sonra Okunur",
                    countTarget = 1,
                    arabicText = "اَللّٰهُمَّ اَنْتَ السَّلاَمُ وَ مِنْكَ السَّلاَمُ تَبَارَكْتَ يَا ذَا الْجَلاَلِ وَ اْلاِكْرَامِ",
                    turkishReading = "Allāhümme ente's-selâmü ve minke's-selâm, tebârekte yâ ze'l-celâli ve'l-ikrâm.",
                    turkishMeaning = "Allah'ım! Sen selâmsın ve selâmet ancak Sendendir. Ey Celâl ve İkrâm sahibi Rabbimiz! Sen pek yücesin, çok mübareksin."
                ),
                TasbihatStep(
                    stepOrder = 2,
                    title = "Salâten Tüncînâ (Salât-ı Münciye)",
                    subtitle = "Eller yukarı kaldırılıp açılarak okunur",
                    timingBadge = "Farzdan Sonra Okunur",
                    countTarget = 1,
                    arabicText = "اَللّٰهُمَّ صَلِّ عَلٰى سَيِّدِنَا مُحَمَّدٍ وَ عَلَٓى اٰلِ سَيِّدِنَا مُحَمَّدٍ صَلاَةً تُنْج۪ينَا بِهَا مِنْ جَم۪يعِ اْلاَهْوَالِ وَ اْلاٰفَاتِ وَ تَقْض۪ى لَنَا بِهَا جَم۪يعَ الْحَاجَاتِ وَ تُطَهِّرُنَا بِهَا مِنْ جَم۪يعِ السَّيِّئَاتِ وَ تَرْفَعُنَا بِهَا عِنْدَكَ اَعْلَى الدَّرَجَاتِ وَ تُبَلِّغُنَا بِهَٓا اَقْصَى الْغَايَاتِ مِنْ جَم۪يعِ الْخَيْرَاتِ فِى الْحَيَاةِ وَ بَعْدَ الْمَمَاتِ اٰم۪ينَ يَا مُج۪يبَ الدَّعَوَاتِ وَالْحَمْدُ لِلّٰهِ رَبِّ الْعَالَم۪ينَ",
                    turkishReading = "Allāhümme salli 'alâ seyyidinâ Muhammedin ve 'alâ âli seyyidinâ Muhammedin salâten tüncînâ bihâ min cemî'i'l-ehvâli ve'l-âfât, ve takdî lenâ bihâ cemî'a'l-hâcât, ve tutahhirunâ bihâ min cemî'i's-seyyi'ât, ve terfe'unâ bihâ 'ındeke a'le'd-derecât, ve tübelliğunâ bihâ aksa'l-gāyât, min cemî'i'l-hayrâti fi'l-hayâti ve ba'de'l-memât. Âmîn yâ mücîbe'd-da'avât, ve'l-hamdü lillâhi rabbi'l-'âlemîn.",
                    turkishMeaning = "Allah'ım! Efendimiz Muhammed'e ve âline öyle bir salât eyle ki; o salât hürmetine bizi bütün korkulardan, felaketlerden ve afetlerden kurtarasın. Bütün ihtiyaçlarımızı gideresin. Bizi bütün günahlardan arındırasın. Bizi katındaki en yüce derecelere yükseltesin. Hayatta ve vefattan sonra bütün hayırların en son gayelerine ulaştırasın. Âmin ey dualara icabet eden Rabbimiz! Hamd âlemlerin Rabbi olan Allah'a mahsustur.",
                    noteOrVirtue = "Akabinde Yatsı namazının 2 rekat son sünneti ve Vitir namazı kılınır."
                ),
                TasbihatStep(
                    stepOrder = 3,
                    title = "Tesbih Öncesi Salavat ve Tenzih Duası",
                    subtitle = "Son sünnet ve Vitir namazı kılındıktan sonra Salâvat getirilip okunur",
                    timingBadge = "Vitir Namazından Sonra Okunur",
                    countTarget = 1,
                    arabicText = "سُبْحَانَ اللَّهِ وَ الْحَمْدُ لِلَّهِ وَ لَا إِلَهَ إِلَّا اللَّهُ وَاللَّهُ أَكْبَرُ وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ الْعَلِيِّ الْعَظِيمِ",
                    turkishReading = "Sübhânallâhi ve'l-hamdü lillâhi ve lâ ilâhe illallāhu vallāhu ekber, ve lâ havle ve lâ kuvvete illâ billâhi'l-'Aliyyi'l-'Azîm.",
                    turkishMeaning = "Allah bütün eksikliklerden münezzehtir; hamd Allah'a mahsustur; Allah'tan başka hiçbir ilah yoktur ve Allah en büyüktür. Güç ve kuvvet ancak pek yüce ve pek azametli olan Allah'tandır."
                ),
                TasbihatStep(
                    stepOrder = 4,
                    title = "Âyetü'l-Kürsî (Bakara Sûresi 255)",
                    subtitle = "Kur'an-ı Kerim'in en faziletli ve azametli âyeti",
                    timingBadge = "Vitir Namazından Sonra Okunur",
                    countTarget = 1,
                    arabicText = "اَللّٰهُ لَٓا اِلٰهَ اِلاَّ هُوَۚ اَلْحَيُّ الْقَيُّومُۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌۜ لَهُ مَا فِي السَّمٰوَاتِ وَمَا فِي الْاَرْضِۜ مَنْ ذَا الَّذ۪ي يَشْفَعُ عِنْدَهُٓ اِلَّا بِاِذْنِه۪ۜ يَعْلَمُ مَا بَيْنَ اَيْد۪يهِمْ وَمَا خَلْفَهُمْۚ وَلَا يُح۪يطُونَ بِشَيْءٍ مِنْ عِلْمِه۪ٓ اِلَّا بِمَا شَٓاءَۚ وَسِعَ كُرْسِيُّهُ السَّمٰوَاتِ وَالْاَرْضِۚ وَلَا يَؤُ۫دُهُ حِفْظُهُمَاۚ وَهُوَ الْعَلِيُّ الْعَظ۪يمُ",
                    turkishReading = "Allāhü lâ ilâhe illâ hüve'l-Hayyü'l-Kayyûm, lâ te'huzühû sinetüv-velâ nevm, lehû mâ fi's-semâvâti ve mâ fi'l-ard, men zellezî yeşfe'u 'ındehû illâ bi-iznih, ya'lemü mâ beyne eydîhim ve mâ halfehüm, ve lâ yuhîtûne bi-şey'im-min 'ılmihî illâ bimâ şâ', vesi'a kürsiyyühü's-semâvâti ve'l-ard, ve lâ yeûdühû hıfzuhümâ, ve hüve'l-'Aliyyü'l-'Azîm.",
                    turkishMeaning = "Allah, Kendisinden başka hiçbir ilah olmayandır; Hayy'dır (ebedî diridir), Kayyûm'dur (bütün varlığı ayakta tutandır). O'nu ne bir uyuklama tutabilir ne de bir uyku. Göklerde ve yerde ne varsa hepsi O'nundur. İzni olmadan O'nun katında şefaat edebilecek kimdir? O, kulların önlerindekini de arkalarındakini de bilir. Onlar O'nun ilminden, dilediği kadarından başka hiçbir şeyi kavrayamazlar. O'nun kürsüsü gökleri ve yeri kuşatmıştır. Onları koruyup gözetmek O'na asla ağır gelmez. O, çok yücedir, çok büyüktür.",
                    noteOrVirtue = "\"Kim farz namazın ardından Âyetü'l-Kürsî'yi okursa cennete girmesine sadece ölüm mani olur.\" (Nesâî)"
                ),
                TasbihatStep(
                    stepOrder = 5,
                    title = "33'er Tesbihat (Sübhânallâh, Elhamdülillâh, Allâhu Ekber)",
                    subtitle = "33 Sübhânallâh + 33 Elhamdülillâh + 33 Allâhu Ekber & Tevhid",
                    timingBadge = "Tesbih ve Zikir",
                    countTarget = 99,
                    arabicText = "سُبْحَانَ اللّٰهِ (٣٣)\n\nاَلْحَمْدُ لِلّٰهِ (٣٣)\n\nاَللّٰهُ اَكْبَرُ (٣٣)\n\nلاۤ اِلٰهَ اِلاَّ اللّٰهُ وَحْدَهُ لاَ شَرِيكَ لَهُ لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ يُحْيِى وَيُمِيتُ وَهُوَ حَىٌّ لاَ يَمُوتُ بِيَدِهِ الْخَيْرُ وَهُوَ عَلٰى كُلِّ شَىْءٍ قَدِيرٌ وَاِلَيْهِ الْمَصِيرُ",
                    turkishReading = "33 defa: Sübhânallâh\n33 defa: Elhamdülillâh\n33 defa: Allāhu Ekber\n\n100'e tamamlama:\nLâ ilâhe illallāhu vahdehû lâ şerîke leh, lehü'l-mülkü ve lehü'l-hamdü yuhyî ve yumît ve hüve hayyun lâ yemût bi-yedihi'l-hayr ve hüve 'alâ külli şey'in kadîr ve ileyhi'l-masîr.",
                    turkishMeaning = "Allah her türlü noksanlıktan münezzehtir (33 defa).\nHamd yalnız Allah'a mahsustur (33 defa).\nAllah en büyüktür (33 defa).\n\n100. Kelime: Allah'tan başka ilah yoktur; O tektir, ortağı yoktur. Mülk O'nundur, hamd O'na aittir. O diriltir ve öldürür. O hiç ölmeyen ebedî Hayy'dır. Bütün hayır O'nun kudret elindedir ve O her şeye hakkıyla kâdirdir. Dönüş O'nadır.",
                    noteOrVirtue = "Denildikten sonra dua edilir."
                ),
                TasbihatStep(
                    stepOrder = 6,
                    title = "33 Kelime-i Tevhid",
                    subtitle = "Duadan sonra 1 defa 'Fâ'lem ennehû' denilerek 33 defa zikredilir",
                    timingBadge = "Duadan Sonra Okunur",
                    countTarget = 33,
                    arabicText = "فَاعْلَمْ اَنَّهُ\n\nلاۤ اِلٰهَ اِلاَّ اللّٰهُ (٣٣)\n\nمُحَمَّدٌ رَسُولُ اللّٰهِ صَلَّى اللّٰهُ تَعَالٰى عَلَيْهِ وَ سَلَّمَ",
                    turkishReading = "Fâ'lem ennehû:\n33 defa: Lâ ilâhe illallāh\n\nTamamlama:\nMuhammedü'r-Rasûlüllāhi sallallāhu te'âlâ 'aleyhi ve sellem.",
                    turkishMeaning = "İyi bil ki:\n33 defa: Allah'tan başka hiçbir ilah yoktur.\n\nTamamlama: Muhammed (s.a.v.) Allah'ın elçisidir.",
                    noteOrVirtue = "Zikirlerin en efdali ve faziletlisi 'Lâ ilâhe illallâh'tır."
                ),
                TasbihatStep(
                    stepOrder = 7,
                    title = "Salâvat-ı Şerîfeler ve Şefaat Niyazı",
                    subtitle = "Ahzab 56 ile başlanıp salavatlar ve şefaat duaları okunur",
                    timingBadge = "Duadan Sonra Okunur",
                    countTarget = 1,
                    arabicText = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّح۪يمِ\n\nاِنَّ اللّٰهَ وَ مَلَٓئِكَتَهُ يُصَلُّونَ عَلَى النَّبِىِّ يَٓا اَيُّهَا الَّذ۪ينَ اٰمَنُوا صَلُّوا عَلَيْهِ وَ سَلِّمُوا تَسْل۪يمًا ٭ لَبَّيْكَ\n\nاَللّٰهُمَّ صَلِّ عَلٰى سَيِّدِنَا مُحَمَّدٍ وَعَلَٓى اٰلِ سَيِّدِنَا مُحَمَّدٍ بِعَدَدِ كُلِّ دَٓاءٍ وَدَوَٓاءٍ وَبَارِكْ وَسَلِّمْ عَلَيْهِ وَعَلَيْهِمْ كَث۪يرًا\n\nاَللّٰهُمَّ صَلِّ عَلٰى سَيِّدِنَا مُحَمَّدٍ وَعَلَٓى اٰلِ سَيِّدِنَا مُحَمَّدٍ بِعَدَدِ كُلِّ دَٓاءٍ وَدَوَٓاءٍ وَبَارِكْ وَسَلِّمْ عَلَيْهِ وَعَلَيْهِمْ كَث۪يرًا\n\nاَللّٰهُمَّ صَلِّ عَلٰى سَيِّدِنَا مُحَمَّدٍ وَعَلَٓى اٰلِ سَيِّدِنَا مُحَمَّدٍ بِعَدَدِ كُلِّ دَٓاءٍ وَدَوَٓاءٍ وَبَارِكْ وَسَلِّمْ عَلَيْهِ وَعَلَيْهِمْ كَث۪يرًا كَث۪يرًا\n\nصَلِّ وَ سَلِّمْ يَا رَبِّ عَلٰى حَب۪يبِكَ مُحَمَّدٍ وَ عَلٰى جَم۪يعِ اْلاَنْبِيَٓاءِ وَ الْمُرْسَل۪ينَ وَ عَلَٓى اٰلِ كُلٍّ وَ صَحْبِ كُلٍّ اَجْمَع۪ينَ اٰم۪ينَ وَالْحَمْدُ لِلّٰهِ رَبِّ الْعَالَم۪ينَ\n\nاَلْفُ اَلْفِ صَلاَةٍ وَ اَلْفُ اَلْفِ سَلاَمٍ عَلَيْكَ يَا رَسُولَ اللّٰهِ\nاَلْفُ اَلْفِ صَلاَةٍ وَ اَلْفُ اَلْفِ سَلاَمٍ عَلَيْكَ يَا حَب۪يبَ اللّٰهِ\nاَلْفُ اَلْفِ صَلاَةٍ وَ اَلْفُ اَلْفِ سَلاَمٍ عَلَيْكَ يَٓا اَم۪ينَ وَحْىِ اللّٰهِ\n\nاَللّٰهُمَّ صَلِّ وَ سَلِّمْ وَ بَارِكْ عَلٰى سَيِّدِنَا مُحَمَّدٍ وَعَلَٓى اٰلِه۪ وَ أَصْحَابِهِ بِعَدَدِ اَوْرَاقِ اْلاَشْجَارِ وَ اَمْوَاجِ الْبِحَارِ وَ قَطَرَاتِ اْلاَمْطَارِ وَ اغْفِرْلَنَا وَ ارْحَمْنَا وَ الْطُفْ بِنَا وَ بِاُسْتَادِنَا سَع۪يدِ النُّورْس۪ى رَضِىَ اللّٰهُ عَنْهُ وَ وَالِدَيْنَا وَ بِطَلَبَةِ رَسَٓائِلِ النُّورِ الصَّدِق۪ينَ يَٓا اِلٰهَنَا بِكُلِّ صَلاَةٍ مِنْهَٓا اَشْهَدُ اَنْ لآَ اِلٰهَ اِلاَّ اللّٰهُ وَ اَشْهَدُ اَنَّ مُحَمَّدًا رَسُولُ اللّٰهِ صَلَّى اللّٰهُ تَعَالٰى عَلَيْهِ وَ سَلَّمْ",
                    turkishReading = "Bismillâhi'r-Rahmâni'r-Rahîm.\nİnnallāhe ve melâiketehû yusallûne 'ale'n-nebiyyi yâ eyyühellezîne âmenû sallû 'aleyhi ve sellimû teslîmâ. Lebbeyk!\n\nAllāhümme salli 'alâ seyyidinâ Muhammedin ve 'alâ âli seyyidinâ Muhammedin bi-'adedi külli dâin ve devâin ve bârik ve sellim 'aleyhi ve 'aleyhim kesîrâ. (3 defa)\n\nSalli ve sellim yâ Rabbi 'alâ habîbike Muhammedin ve 'alâ cemî'i'l-enbiyâi ve'l-mürselîne ve 'alâ âli küllin ve sahbi küllin ecma'în. Âmîn ve'l-hamdü lillâhi rabbi'l-'âlemîn.\n\nElfü elfi salâtin ve elfü elfi selâmin 'aleyke yâ Rasûlallâh.\nElfü elfi salâtin ve elfü elfi selâmin 'aleyke yâ Habîballâh.\nElfü elfi salâtin ve elfü elfi selâmin 'aleyke yâ emîne vahyillâh.\n\nAllāhümme salli ve sellim ve bârik 'alâ seyyidinâ Muhammedin ve 'alâ âlihî ve ashâbihî bi-'adedi evrâkı'l-eşcâr, ve emvâci'l-bihâr, ve katarâti'l-emtâr. Vagfir lenâ verhamnâ veltuf binâ ve bi-üstâdinâ Sa'îdi'n-Nûrsî radiyallāhu 'anhu ve vâlideynâ ve bi-talebeti Rasâili'n-Nûri's-sâdıkîne yâ ilâhenâ bi-külli salâtin minhâ. Eşhedü en lâ ilâhe illallāh ve eşhedü enne Muhammeden Rasûlüllāhi sallallāhu te'âlâ 'aleyhi ve sellem.",
                    turkishMeaning = "Rahmân ve Rahîm olan Allah'ın adıyla.\nŞüphesiz Allah ve melekleri Peygamber'e salât ederler. Ey iman edenler! Siz de O'na salât edin ve tam bir teslimiyetle selâm verin. Emret Allah'ım!\n\nAllah'ım! Efendimiz Muhammed'e ve âline, bütün dertlerin ve devâların sayısınca salât eyle, bereket ihsan eyle ve pek çok selâm eyle!\n\nEy Rabbimiz! Sevgilin Muhammed'e, bütün peygamberlere ve elçilere, hepsinin âl ve ashabına salât ve selâm eyle. Âmin, hamd âlemlerin Rabbi Allah'a mahsustur.\n\nSana milyonlarca salât ve milyonlarca selâm olsun ey Allah'ın Elçisi! Sana milyonlarca salât ve milyonlarca selâm olsun ey Allah'ın Sevgilisi! Sana milyonlarca salât ve milyonlarca selâm olsun ey Allah'ın vahyinin güvenilir emîni!\n\nAllah'ım! Ağaçların yaprakları, denizlerin dalgaları ve yağmurların damlaları adedince Efendimiz Muhammed'e, âline ve ashabına salât, selâm ve bereket ihsan eyle. Bu salavatların her biri hürmetine bizi bağışla, bize merhamet et, bize, Üstadımız Said Nursî'ye (r.a.), anne ve babalarımıza ve Risale-i Nur'un sadık talebelerine lütfunla muamele eyle. Şahadet ederim ki Allah'tan başka ilah yoktur ve şahadet ederim ki Muhammed (s.a.v.) Allah'ın elçisidir."
                ),
                TasbihatStep(
                    stepOrder = 8,
                    title = "İsm-i A'zâm Duası (44 Esmâ)",
                    subtitle = "Cenâb-ı Hakk'ın 44 mübarek ismiyle münâcat",
                    timingBadge = "Duadan Sonra Okunur",
                    countTarget = 1,
                    arabicText = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّح۪يمِ\n\nيَا جَم۪يلُ يَٓا اَللّٰهُ ٭ يَا قَر۪يبُ يَٓا اَللّٰهُ\nيَا مُج۪يبُ يَٓا اَللّٰهُ ٭ يَا حَب۪يبُ يَٓا اَللّٰهُ\nيَا رَؤُفُ يَٓا اَللّٰهُ ٭ يَا عَطُوفُ يَٓا اَللّٰهُ\nيَا مَعْرُوفُ يَٓا اَللّٰهُ ٭ يَا لَط۪يفُ يَٓا اَللّٰهُ\nيَا عَظ۪يمُ يَٓا اَللّٰهُ ٭ يَا حَنَّانُ يَٓا اَللّٰهُ\nيَا مَنَّانُ يَٓا اَللّٰهُ ٭ يَا دَيَّانُ يَٓا اَللّٰهُ\nيَا سُبْحَانُ يَٓا اَللّٰهُ ٭ يَٓا اَمَانُ يَٓا اَللّٰهُ\nيَا بُرْهَانُ يَٓا اَللّٰهُ ٭ يَا سُلْطَانُ يَٓا اَللّٰهُ\nيَا مُسْتَعَانُ يَٓا اَللّٰهُ ٭ يَا مُحْسِنُ يَٓا اَللّٰهُ\nيَا مُتَعَالُ يَٓا اَللّٰهُ ٭ يَا رَحْمٰنُ يَٓا اَللّٰهُ\nيَا رَح۪يمُ يَٓا اَللّٰهُ ٭ يَا كَر۪يمُ يَٓا اَللّٰهُ\nيَا مَج۪يدُ يَٓا اَللّٰهُ ٭ يَا فَرْدُ يَٓا اَللّٰهُ\nيَا وِتْرُ يَٓا اَللّٰهُ ٭ يَٓا اَحَدُ يَٓا اَللّٰهُ\nيَا صَمَدُ يَٓا اَللّٰهُ ٭ يَا مَحْمُودُ يَٓا اَللّٰهُ\nيَا صَادِقَ الْوَعْدِ يَٓا اَللّٰهُ ٭ يَا عَلِىُّ يَٓا اَللّٰهُ\nيَا غَنِىُّ يَٓا اَللّٰهُ ٭ يَا شَاف۪ى يَٓا اَللّٰهُ\nيَا كَاف۪ى يَٓا اَللّٰهُ ٭ يَا مُعَاف۪ى يَٓا اَللّٰهُ\nيَا بَاق۪ى يَٓا اَللّٰهُ ٭ يَا هَاد۪ى يَٓا اَللّٰهُ\nيَا قَادِرُ يَٓا اَللّٰهُ ٭ يَا سَاتِرُ يَٓا اَللّٰهُ\nيَا قَهَّارُ يَٓا اَللّٰهُ ٭ يَا جَبَّارُ يَٓا اَللّٰهُ\nيَا غَفَّارُ يَٓا اَللّٰهُ ٭ يَا فَتَّاحُ يَٓا اَللّٰهُ\n\n(Avuçlar yukarı gelecek şekilde eller açılır:)\nيَا رَبَّ السَّمٰوَاتِ وَ اْلاَرْضِ يَا ذَا الْجَلاَلِ وَ اْلاِكْرَامِ\nاَسْئَلُكَ بِحَقِّ هٰذِهِ اْلاَسْمَٓاءِ كُلِّهَٓا اَنْ تُصَلِّىَ عَلٰى سَيِّدِنَا مُحَمَّدٍ وَ عَلٰٓى اٰلِ مُحَمَّدٍ وَ ارْحَمْ مُحَمَّدًا كَمَا صَلَّيْتَ وَ سَلَّمْتَ وَ بَارَكْتَ وَ رَحِمْتَ وَ تَرَحَّمْتَ عَلٰٓى اِبرَاه۪يمَ وَ عَلٰٓى اٰلِ اِبْرَاه۪يمَ فِى الْعَالَم۪ينَ رَبَّنَٓا اِنَّكَ حَم۪يدٌ مَج۪يدٌ بِرَحْمَتِكَ يَٓا اَرْحَمَ الرَّاحِم۪ينَ وَ الْحَمْدُ لِلّٰهِ رَبِّ الْعَالَم۪ينَ",
                    turkishReading = "Bismillâhi'r-Rahmâni'r-Rahîm.\nYâ Cemîlü Yâ Allāh, Yâ Karîbü Yâ Allāh, Yâ Mücîbü Yâ Allāh, Yâ Habîbü Yâ Allāh, Yâ Raûfü Yâ Allāh, Yâ 'Atûfü Yâ Allāh, Yâ Ma'rûfü Yâ Allāh, Yâ Latîfü Yâ Allāh, Yâ 'Azîmü Yâ Allāh, Yâ Hannânü Yâ Allāh, Yâ Mennânü Yâ Allāh, Yâ Deyyânü Yâ Allāh, Yâ Sübhânü Yâ Allāh, Yâ Emânü Yâ Allāh, Yâ Bürhânü Yâ Allāh, Yâ Sultânü Yâ Allāh, Yâ Müste'ânü Yâ Allāh, Yâ Muhsinü Yâ Allāh, Yâ Müte'âlü Yâ Allāh, Yâ Rahmânü Yâ Allāh, Yâ Rahîmü Yâ Allāh, Yâ Kerîmü Yâ Allāh, Yâ Mecîdü Yâ Allāh, Yâ Ferdü Yâ Allāh, Yâ Vitrü Yâ Allāh, Yâ Ehadü Yâ Allāh, Yâ Samedü Yâ Allāh, Yâ Mahmûdü Yâ Allāh, Yâ Sâdıka'l-Va'di Yâ Allāh, Yâ 'Aliyyü Yâ Allāh, Yâ Ganiyyü Yâ Allāh, Yâ Şâfî Yâ Allāh, Yâ Kâfî Yâ Allāh, Yâ Mu'âfî Yâ Allāh, Yâ Bâkī Yâ Allāh, Yâ Hâdî Yâ Allāh, Yâ Kādiru Yâ Allāh, Yâ Sâtiru Yâ Allāh, Yâ Kahhâru Yâ Allāh, Yâ Cebbâru Yâ Allāh, Yâ Gaffâru Yâ Allāh, Yâ Fettâhu Yâ Allāh.\n\n(Avuçlar yukarı:)\nYâ Rabbe's-semâvâti ve'l-ardı Yâ Ze'l-celâli ve'l-ikrâm! Es'elüke bi-hakkı hâzihi'l-esmâi küllihâ en tusalliye 'alâ seyyidinâ Muhammedin ve 'alâ âli Muhammed, verham Muhammeden kemâ salleyte ve sellemte ve bârekte ve rahimte ve terahhamte 'alâ İbrâhîme ve 'alâ âli İbrâhîme fi'l-'âlemîn, rabbenâ inneke hamîdün mecîd, bi-rahmetike yâ erhame'r-râhimîn, ve'l-hamdü lillâhi rabbi'l-'âlemîn.",
                    turkishMeaning = "Rahmân ve Rahîm olan Allah'ın adıyla.\nEy Cemîl, Karîb, Mücîb, Habîb, Raûf, Atûf, Ma'rûf, Latîf, Azîm, Hannân, Mennân, Deyyân, Sübhân, Emân, Bürhân, Sultân, Müste'ân, Muhsin, Müteâl, Rahmân, Rahîm, Kerîm, Mecîd, Ferd, Vitr, Ehad, Samed, Mahmûd, Sâdıku'l-Va'd, Aliyy, Ganiyy, Şâfî, Kâfî, Muâfî, Bâkî, Hâdî, Kâdir, Sâtir, Kahhâr, Cebbâr, Gaffâr, Fettâh olan Allâh!\n\n(Avuçlar yukarı:) Ey göklerin ve yerin Rabbi, ey Celâl ve İkrâm sahibi Rabbimiz! Bu mübarek isimlerinin tamamının hakkı için Efendimiz Muhammed'e ve âline salât eylemeni, Hz. İbrahim'e ve âline salât ettiğin ve merhamet buyurduğun gibi Efendimiz Muhammed'e merhamet eylemeni niyaz ederiz. Şüphesiz Sen Hamîd ve Mecîd'sin. Rahmetinle muamele eyle ey merhametlilerin en merhametlisi! Hamd âlemlerin Rabbi Allah'a mahsustur."
                ),
                TasbihatStep(
                    stepOrder = 9,
                    title = "Yatsı Aşr-ı Şerifi: Âmene'r-Rasûlü (Bakara 285-286)",
                    subtitle = "Gecenin zırhı, şifası ve manevî hazinesi olan iki mübarek âyet",
                    timingBadge = "Aşr-ı Şerif & Tilavet",
                    countTarget = 1,
                    arabicText = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّح۪يمِ\n\nاٰمَنَ الرَّسُولُ بِمَٓا اُنْزِلَ اِلَيْهِ مِنْ رَبِّه۪ وَالْمُؤْمِنُونَۜ كُلٌّ اٰمَنَ بِاللّٰهِ وَمَلٰٓئِكَتِه۪ وَكُتُبِه۪ وَرُسُلِه۪ۜ لَا نُفَرِّقُ بَيْنَ اَحَدٍ مِنْ رُسُلِه۪۠ وَقَالُوا سَمِعْنَا وَاَطَعْنَا غُفْرَانَكَ رَبَّنَا وَاِلَيْكَ الْمَص۪يرُ ﴿٢٨٥﴾\n\nلَا يُكَلِّفُ اللّٰهُ نَفْسًا اِلَّا وُسْعَهَاۜ لَهَا مَا كَسَبَتْ وَعَلَيْهَا مَا اكْتَسَبَتْۜ رَبَّنَا لَا تُؤَاخِذْنَٓا اِنْ نَس۪ينَٓا اَوْ اَخْطَأْنَاۚ رَبَّنَا وَلَا تَحْمِلْ عَلَيْنَٓا اِصْرًا كَمَا حَمَلْتَهُ عَلَى الَّذ۪ينَ مِنْ قَبْلِنَاۚ رَبَّنَا وَلَا تُحَمِّلْنَا مَا لَا طَاقَةَ لَنَا بِه۪ۚ وَاعْفُ عَنَّا۠ وَاغْفِرْ لَنَا۠ وَارْحَمْنَا۠ اَنْتَ مَوْلٰينَا فَانْصُرْنَا عَلَى الْقَوْمِ الْكَافِر۪ينَ ﴿٢٨٦﴾",
                    turkishReading = "Bismillâhir-Rahmânir-Rahîm.\nÂmene'r-Rasûlü bimâ ünzile ileyhi mir-Rabbihî ve'l-mü'minûn, küllün âmene billâhi ve melâiketihî ve kütübihî ve rusülih, lâ nüferriku beyne ehadim-mir-rusülih, ve kâlû semi'nâ ve ata'nâ gufrâneke Rabbenâ ve ileyke'l-masîr. (285)\n\nLâ yükellifullāhu nefsen illâ vüs'ahâ, lehâ mâ kesebet ve 'aleyhâ mektesebet, Rabbenâ lâ tüâhiznâ in nesînâ ev ahta'nâ, Rabbenâ velâ tahmil 'aleynâ ısran kemâ hameltehû 'alellezîne min kablinâ, Rabbenâ velâ tühammilnâ mâ lâ tâkate lenâ bih, va'fü 'annâ, vağfir lenâ, verhamnâ, ente Mevlânâ fansurnâ 'ale'l-kavmi'l-kâfirîn. Âmîn. (286)",
                    turkishMeaning = "Rahmân ve Rahîm olan Allah'ın adıyla.\n(285) Peygamber, Rabbinden kendisine indirilene iman etti, müminler de iman ettiler. Her biri Allah'a, meleklerine, kitaplarına ve peygamberlerine inandı: \"Biz O'nun peygamberleri arasından hiçbirini ayırt etmeyiz\" dediler. Ve şöyle dediler: \"İşittik ve itaat ettik! Bağışlamanı dileriz ey Rabbimiz, dönüş ancak Sanadır!\"\n\n(286) Allah hiçbir kimseye gücünün yettiğinden fazlasını yüklemez. Herkesin kazandığı iyilik kendi lehine, işlediği fenalık da kendi aleyhinedir. \"Ey Rabbimiz! Unutur veya yanılırsak bizi sorumlu tutma! Ey Rabbimiz! Bize, bizden öncekilere yüklediğin gibi ağır yük yükleme! Ey Rabbimiz! Bize gücümüzün yetmeyeceği şeyleri taşıtma! Bizi affet, bizi bağışla, bize merhamet et! Sen bizim Mevlâmızsın, kâfirler topluluğuna karşı bize yardım et!\" (Âmin)",
                    noteOrVirtue = "\"Kim geceleyin Bakara sûresinin son iki âyetini (Âmene'r-Rasûlü) okursa, bunlar ona her türlü kötülük ve şerden korunmak için kâfidir.\" (Buhârî, Müslim)"
                ),
                TasbihatStep(
                    stepOrder = 10,
                    title = "Fâtiha-i Şerîfe ile Hatim",
                    subtitle = "Tesbihatın sonunda Fâtiha-i Şerife okunarak tamamlanır",
                    timingBadge = "Hatim & Kapanış",
                    countTarget = 1,
                    arabicText = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّح۪يمِ ﴿١﴾ اَلْحَمْدُ لِلّٰهِ رَبِّ الْعَالَم۪ينَۙ ﴿٢﴾ اَلرَّحْمٰنِ الرَّح۪يمِۙ ﴿٣﴾ مَالِكِ يَوْمِ الدّ۪ينِۜ ﴿٤﴾ اِيَّاكَ نَعْبُدُ وَاِيَّاكَ نَسْتَع۪ينُۜ ﴿٥﴾ اِهْدِنَا الصِّرَاطَ الْمُسْتَق۪يمَۙ ﴿٦﴾ صِرَاطَ الَّذ۪ينَ اَنْعَمْتَ عَلَيْهِمْۙ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّٓالّ۪ينَ ﴿٧﴾",
                    turkishReading = "Bismillâhir-Rahmânir-Rahîm. (1) Elhamdü lillâhi rabbi'l-'âlemîn. (2) Er-Rahmâni'r-Rahîm. (3) Mâliki yevmi'd-dîn. (4) İyyâke na'büdü ve iyyâke neste'în. (5) İhdine's-sırâta'l-mustakîm. (6) Sırâtallezîne en'amte 'aleyhim, gayri'l-mağdûbi 'aleyhim veled-dāllîn. Âmîn. (7)",
                    turkishMeaning = "Rahmân ve Rahîm olan Allah'ın adıyla. Hamd, âlemlerin Rabbi olan Allah'a mahsustur. O, Rahmândır, Rahîmdir. Din gününün tek mâlikidir. Yalnız Sana kulluk eder ve yalnız Senden yardım dileriz. Bizi dosdoğru yola ilet. Nimet verdiğin kimselerin yoluna; gazaba uğramışların ve sapmışların yoluna değil. (Âmin)"
                )
            )
        )
    )

    fun getLocalizedTasbihats(strings: AppStrings): List<PrayerTasbihatData> {
        return allPrayerTasbihats.map { prayerData ->
            val headerTrans = strings.tasbihatHeaderTranslations[prayerData.prayerKey]
            val localizedName = headerTrans?.prayerName ?: prayerData.prayerName
            val localizedTab = headerTrans?.tabName ?: prayerData.tabName
            val localizedAsr = headerTrans?.asrSharifTitle ?: prayerData.asrSharifTitle
            val localizedSteps = prayerData.steps.map { step ->
                val stepKey = "${prayerData.prayerKey}_${step.stepOrder}"
                val stepTrans = strings.tasbihatTranslations[stepKey]
                if (stepTrans != null) {
                    step.copy(
                        title = stepTrans.title,
                        subtitle = stepTrans.subtitle,
                        timingBadge = stepTrans.timingBadge,
                        turkishReading = stepTrans.reading,
                        turkishMeaning = stepTrans.meaning,
                        noteOrVirtue = stepTrans.noteOrVirtue
                    )
                } else {
                    step
                }
            }
            prayerData.copy(
                prayerName = localizedName,
                tabName = localizedTab,
                asrSharifTitle = localizedAsr,
                steps = localizedSteps
            )
        }
    }

    fun getLocalizedTasbihatForPrayer(key: String, strings: AppStrings): PrayerTasbihatData {
        val list = getLocalizedTasbihats(strings)
        val upper = key.uppercase().trim()
        return list.find {
            it.prayerKey == upper ||
                    (upper.contains("FAJR") && it.prayerKey == "FAJR") ||
                    (upper.contains("SABAH") && it.prayerKey == "FAJR") ||
                    (upper.contains("DHUHR") && it.prayerKey == "DHUHR") ||
                    (upper.contains("OGLE") && it.prayerKey == "DHUHR") ||
                    (upper.contains("ÖĞLE") && it.prayerKey == "DHUHR") ||
                    (upper.contains("ASR") && it.prayerKey == "ASR") ||
                    (upper.contains("IKINDI") && it.prayerKey == "ASR") ||
                    (upper.contains("İKİNDİ") && it.prayerKey == "ASR") ||
                    (upper.contains("MAGHRIB") && it.prayerKey == "MAGHRIB") ||
                    (upper.contains("AKSAM") && it.prayerKey == "MAGHRIB") ||
                    (upper.contains("AKŞAM") && it.prayerKey == "MAGHRIB") ||
                    (upper.contains("ISHA") && it.prayerKey == "ISHA") ||
                    (upper.contains("YATSI") && it.prayerKey == "ISHA")
        } ?: list[0]
    }

    fun getTasbihatForPrayer(key: String): PrayerTasbihatData {
        val upper = key.uppercase().trim()
        return allPrayerTasbihats.find {
            it.prayerKey == upper ||
                    (upper.contains("FAJR") && it.prayerKey == "FAJR") ||
                    (upper.contains("SABAH") && it.prayerKey == "FAJR") ||
                    (upper.contains("DHUHR") && it.prayerKey == "DHUHR") ||
                    (upper.contains("OGLE") && it.prayerKey == "DHUHR") ||
                    (upper.contains("ÖĞLE") && it.prayerKey == "DHUHR") ||
                    (upper.contains("ASR") && it.prayerKey == "ASR") ||
                    (upper.contains("IKINDI") && it.prayerKey == "ASR") ||
                    (upper.contains("İKİNDİ") && it.prayerKey == "ASR") ||
                    (upper.contains("MAGHRIB") && it.prayerKey == "MAGHRIB") ||
                    (upper.contains("AKSAM") && it.prayerKey == "MAGHRIB") ||
                    (upper.contains("AKŞAM") && it.prayerKey == "MAGHRIB") ||
                    (upper.contains("ISHA") && it.prayerKey == "ISHA") ||
                    (upper.contains("YATSI") && it.prayerKey == "ISHA")
        } ?: allPrayerTasbihats[0]
    }
}
