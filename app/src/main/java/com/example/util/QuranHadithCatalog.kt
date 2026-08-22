package com.example.util

data class SurahItem(
    val id: Int,
    val title: String,
    val titleArabic: String,
    val place: String, // Mekke / Medine
    val verseCount: Int,
    val virtue: String,
    val arabicText: String,
    val turkishReading: String,
    val turkishMeaning: String
)

data class HadithItem(
    val id: Int,
    val title: String,
    val source: String, // e.g. "Buhârî, Îmân, 1; Müslim, İmâret, 155"
    val narrator: String, // e.g. "Hz. Ömer (r.a.)"
    val category: String, // e.g. "Niyet ve Samimiyet", "Ahlak", "İbadet"
    val arabicText: String,
    val turkishMeaning: String,
    val lesson: String
)

object QuranHadithCatalog {

    val selectedSurahs: List<SurahItem> = listOf(
        SurahItem(
            id = 1,
            title = "Fâtiha Sûresi",
            titleArabic = "سُورَةُ الْفَاتِحَةِ",
            place = "Mekke-i Mükerreme",
            verseCount = 7,
            virtue = "Kur'an'ın anası (Ümmü'l-Kitâb) ve her namazın rüknüdür. Şifa niyetiyle de okunur.",
            arabicText = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ﴿١﴾ الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ ﴿٢﴾ الرَّحْمَٰنِ الرَّحِيمِ ﴿٣﴾ مَالِكِ يَوْمِ الدِّينِ ﴿٤﴾ إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ ﴿٥﴾ اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ ﴿٦﴾ صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ ﴿٧﴾",
            turkishReading = "Bismillâhir-Rahmânir-Rahîm. (1) El-Hamdü lillâhi Rabbil-'âlemîn. (2) Er-Rahmânir-Rahîm. (3) Mâliki yevmid-dîn. (4) İyyâke na'büdü ve iyyâke neste'în. (5) İhdinas-sırâtal-müstakîm. (6) Sırâtallezîne en'amte 'aleyhim, ğayril-mağdûbi 'aleyhim veled-dâllîn. (7)",
            turkishMeaning = "1. Rahmân ve Rahîm olan Allah'ın adıyla.\n2. Hamd, Âlemlerin Rabbi olan Allah'a mahsustur.\n3. O, Rahmândır, Rahîmdir.\n4. Din (hesap ve ceza) gününün mâlikidir.\n5. (Rabbimiz!) Ancak Sana kulluk eder ve yalnız Senden yardım dileriz.\n6. Bizi dosdoğru yola ilet;\n7. Nimet verdiğin kimselerin yoluna; gazaba uğramışların ve sapmışların yoluna değil. (Âmin)"
        ),
        SurahItem(
            id = 255,
            title = "Âyetü'l-Kürsî (Bakara 255)",
            titleArabic = "آيَةُ الْكُرْسِيِّ",
            place = "Medine-i Münevvere",
            verseCount = 1,
            virtue = "Kur'an'ın en büyük ve faziletli âyetidir. Farz namazların ardından okuyanın cennete girmesine ancak ölüm mani olur (Hadis).",
            arabicText = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَنْ ذَا الَّذِي يَشْفَعُ عِنْدَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ",
            turkishReading = "Allâhü lâ ilâhe illâ hüvel-Hayyül-Kayyûm. Lâ te'huzühû sinetün ve lâ nevm. Lehû mâ fis-semâvâti ve mâ fil-ard. Men zellezî yeşfe'u 'indehû illâ bi-iznih. Ya'lemü mâ beyne eydîhim ve mâ halfehüm, ve lâ yühîtûne bi-şey'in min 'ilmihî illâ bimâ şâ'. Vesi'a kürsiyyühüs-semâvâti vel-ard, ve lâ ye'ûdühû hıfzuhümâ ve hüvel-'Aliyyül-'Azîm.",
            turkishMeaning = "Allah... O'ndan başka hiçbir ilah yoktur. O, diridir (Hayy), bütün varlığı ayakta tutandır (Kayyûm). O'nu ne bir uyuklama tutabilir, ne de bir uyku. Göklerde ve yerde ne varsa hepsi O'nundur. İzni olmaksızın O'nun katında kim şefaat edebilir? O, kulların önlerindekini de arkalarındakini de (yaptıklarını ve yapacaklarını) bilir. O'nun ilminden, bizzat Kendisinin dilediğinden başka hiçbir şeyi kavrayamazlar. O'nun kürsüsü gökleri ve yeri kuşatmıştır. Onları koruyup gözetmek O'na asla ağır gelmez. O, çok yücedir, çok büyüktür."
        ),
        SurahItem(
            id = 285,
            title = "Âmene'r-Rasûlü (Bakara 285-286)",
            titleArabic = "آمَنَ الرَّسُولُ",
            place = "Medine-i Münevvere",
            verseCount = 2,
            virtue = "Peygamberimiz (s.a.v): «Her kim geceleyin Bakara suresinin son iki ayetini okursa, bu ona kâfi gelir.» buyurmuştur.",
            arabicText = "آمَنَ الرَّسُولُ بِمَا أُنْزِلَ إِلَيْهِ مِنْ رَبِّهِ وَالْمُؤْمِنُونَ ۚ كُلٌّ آمَنَ بِاللَّهِ وَمَلَائِكَتِهِ وَكُتُبِهِ وَرُسُلِهِ لَا نُفَرِّقُ بَيْنَ أَحَدٍ مِنْ رُسُلِهِ ۚ وَقَالُوا سَمِعْنَا وَأَطَعْنَا ۖ غُفْرَانَكَ رَبَّنَا وَإِلَيْكَ الْمَصِيرُ ﴿٢٨٥﴾ لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا ۚ لَهَا مَا كَسَبَتْ وَعَلَيْهَا مَا اكْتَسَبَتْ ۗ رَبَّنَا لَا تُؤَاخِذْنَا إِنْ نَسِينَا أَوْ أَخْطَأْنَا ۚ رَبَّنَا وَلَا تَحْمِلْ عَلَيْنَا إِصْرًا كَمَا حَمَلْتَهُ عَلَى الَّذِينَ مِنْ قَبْلِنَا ۚ رَبَّنَا وَلَا تُحَمِّلْنَا مَا لَا طَاقَةَ لَنَا بِهِ ۖ وَاعْفُ عَنَّا وَاغْفِرْ لَنَا وَارْحَمْنَا ۚ أَنْتَ مَوْلَانَا فَانْصُرْنَا عَلَى الْقَوْمِ الْكَافِرِينَ ﴿٢٨٦﴾",
            turkishReading = "Âmener-Rasûlü bimâ ünzile ileyhi mir-Rabbihî vel-mü'minûn. Küllün âmene billâhi ve melâiketihî ve kütübihî ve rusülih, lâ nüferriku beyne ehadin mir-rusülih. Ve kâlû: Semi'nâ ve ata'nâ ğufrâneke Rabbenâ ve ileykel-masîr. (285) Lâ yükellifullâhu nefsen illâ vüs'ahâ, lehâ mâ kesebet ve 'aleyhâ mektesebet. Rabbenâ lâ tü'âhıznâ in nesînâ ev ahta'nâ. Rabbenâ ve lâ tahmil 'aleynâ ısran kemâ hameltehû 'alellezîne min kablinâ. Rabbenâ ve lâ tühammilnâ mâ lâ tâkate lenâ bih. Va'fü 'annâ vağfir lenâ verhamnâ, Ente Mevlânâ fensurnâ 'alel-kavmil-kâfirîn. (286)",
            turkishMeaning = "285. Peygamber, Rabbi tarafından kendisine indirilene iman etti, müminler de iman ettiler. Hepsi Allah'a, meleklerine, kitaplarına ve peygamberlerine inandılar: «O'nun elçileri arasında hiçbir ayrım yapmayız.» dediler ve eklediler: «İşittik ve itaat ettik! Bağışlamanı dileriz ey Rabbimiz, dönüş ancak Sana'dır!»\n286. Allah hiçbir nefse gücünün yettiğinden fazlasını yüklemez. Kazandığı hayır lehine, işlediği kötülük ise aleyhinedir. «Ey Rabbimiz! Unutur veya yanılırsak bizi sorumlu tutma! Ey Rabbimiz! Bizden öncekilere yüklediğin gibi bize de ağır yük yükleme! Ey Rabbimiz! Gücümüzün yetmeyeceği şeyleri bize taşıtma! Bizi affet, bizi bağışla, bize merhamet et! Sen bizim Mevlâmızsın; inkârcı topluluğa karşı bize yardım eyle!»"
        ),
        SurahItem(
            id = 67,
            title = "Mülk (Tebâreke) Sûresi",
            titleArabic = "سُورَةُ الْمُلْكِ",
            place = "Mekke-i Mükerreme",
            verseCount = 30,
            virtue = "Peygamberimiz (s.a.v): «Kur'an'da 30 ayetlik bir sure vardır ki, okuyan kimse bağışlanıncaya kadar ona şefaat eder. O Mülk suresidir.» (Tirmizî) Her gece okunması sünnettir.",
            arabicText = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ﴿١﴾ تَبَارَكَ الَّذِي بِيَدِهِ الْمُلْكُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ ﴿١﴾ الَّذِي خَلَقَ الْمَوْتَ وَالْحَيَاةَ لِيَبْلُوَكُمْ أَيُّكُمْ أَحْسَنُ عَمَلًا ۚ وَهُوَ الْعَزِيزُ الْغَفُورُ ﴿٢﴾ الَّذِي خَلَقَ سَبْعَ سَمَاوَاتٍ طِبَاقًا ۖ مَا تَرَىٰ فِي خَلْقِ الرَّحْمَٰنِ مِنْ تَفَاوُتٍ ۖ فَارْجِعِ الْبَصَرَ هَلْ تَرَىٰ مِنْ فُطُورٍ ﴿٣﴾",
            turkishReading = "Bismillâhir-Rahmânir-Rahîm. Tebârekellezî biyedihil-mülkü ve hüve 'alâ külli şey'in Kadîr. (1) Ellezî halakal-mevte vel-hayâte liyeblüveküm eyyüküm ahsenü 'amelâ, ve hüvel-'Azîzül-Gafûr. (2) Ellezî halaka seb'a semâvâtin tıbâkâ, mâ terâ fî halkır-Rahmâni min tefâvüt, ferci'ıl-basara hel terâ min fütûr. (3)...",
            turkishMeaning = "1. Mülk ve egemenlik elinde bulunan Allah pek yücedir. O'nun her şeye gücü yeter.\n2. Hanginizin daha güzel amel yapacağını sınamak için ölümü ve hayatı yaratan O'dur. O mutlak güç sahibidir, çok bağışlayandır.\n3. Yedi göğü birbiriyle tam bir uyum içinde yaratan O'dur. Rahmân'ın yaratışında hiçbir düzensizlik göremezsin. Gözünü çevir de bir bak, hiçbir çatlak görebilir misin?"
        ),
        SurahItem(
            id = 36,
            title = "Yâsîn Sûresi (Özet & Giriş)",
            titleArabic = "سُورَةُ يس",
            place = "Mekke-i Mükerreme",
            verseCount = 83,
            virtue = "«Her şeyin bir kalbi vardır; Kur'an'ın kalbi de Yâsîn'dir.» (Tirmizî). Ölülerinizin üzerine ve mübarek gecelerde okuyunuz.",
            arabicText = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ﴿١﴾ يس ﴿١﴾ وَالْقُرْآنِ الْحَكِيمِ ﴿٢﴾ إِنَّكَ لَمِنَ الْمُرْسَلِينَ ﴿٣﴾ عَلَىٰ صِرَاطٍ مُسْتَقِيمٍ ﴿٤﴾ تَنْزِيلَ الْعَزِيزِ الرَّحِيمِ ﴿٥﴾ لِتُنْذِرَ قَوْمًا مَا أُنْذِرَ آبَاؤُهُمْ فَهُمْ غَافِلُونَ ﴿٦﴾",
            turkishReading = "Bismillâhir-Rahmânir-Rahîm. Yâ-Sîn. (1) Vel-Kur'ânil-Hakîm. (2) İnneke leminel-mürselîn. (3) 'Alâ sırâtım-müstakîm. (4) Tenzîlel-'Azîzir-Rahîm. (5) Li-tünzira kavmem-mâ ünzira âbâ'ühüm fehüm ğâfilûn. (6)...",
            turkishMeaning = "1. Yâ-Sîn.\n2. Hikmet dolu Kur'an'a andolsun ki,\n3. Şüphesiz sen peygamberlerdensin.\n4. Dosdoğru bir yol üzerindesin.\n5. Bu Kur'an, çok güçlü ve çok merhametli olan Allah'ın indirdiği bir kitaptır.\n6. Ataları uyarılmamış, bu yüzden kendileri de gaflet içinde olan bir toplumu uyarman için indirilmiştir."
        ),
        SurahItem(
            id = 78,
            title = "Nebe' (Amme) Sûresi",
            titleArabic = "سُورَةُ النَّبَإِ",
            place = "Mekke-i Mükerreme",
            verseCount = 40,
            virtue = "İkindi namazından sonra okunması tavsiye edilir. Kıyamet ahvalini ve ahiret bilincini canlı tutar.",
            arabicText = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ﴿١﴾ عَمَّ يَتَسَاءَلُونَ ﴿١﴾ عَنِ النَّبَإِ الْعَظِيمِ ﴿٢﴾ الَّذِي هُمْ فِيهِ مُخْتَلِفُونَ ﴿٣﴾ كَلَّا سَيَعْلَمُونَ ﴿٤﴾ ثُمَّ كَلَّا سَيَعْلَمُونَ ﴿٥﴾ أَلَمْ نَجْعَلِ الْأَرْضَ مِهَادًا ﴿٦﴾ وَالْجِبَالَ أَوْتَادًا ﴿٧﴾",
            turkishReading = "Bismillâhir-Rahmânir-Rahîm. 'Amme yetesâ'elûn. (1) 'Anin-nebe'il-'azîm. (2) Ellezî hüm fîhi muhtelifûn. (3) Kellâ seya'lemûn. (4) Sümme kellâ seya'lemûn. (5) Elem nec'alil-arda mihâdâ. (6) Vel-cibâle evtâdâ. (7)...",
            turkishMeaning = "1. Birbirlerine neyi sorup duruyorlar?\n2. O büyük haberi mi (kıyamet ve dirilişi)?\n3. Ki onlar bu konuda derin bir anlaşmazlık içindedirler.\n4. Hayır! Yakında bilecekler.\n5. Yine hayır! Kesinlikle yakında gerçeği anlayacaklar.\n6. Biz yeryüzünü bir beşik (döşek) yapmadık mı?\n7. Dağları da birer kazık kılmadık mı?"
        ),
        SurahItem(
            id = 94,
            title = "İnşirâh Sûresi",
            titleArabic = "سُورَةُ الشَّرْحِ",
            place = "Mekke-i Mükerreme",
            verseCount = 8,
            virtue = "Gönül darlıklarını ve sıkıntıları giderir: «Şüphesiz zorlukla beraber bir kolaylık vardır.» müjdesini taşır.",
            arabicText = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ﴿١﴾ أَلَمْ نَشْرَحْ لَكَ صَدْرَكَ ﴿١﴾ وَوَضَعْنَا عَنْكَ وِزْرَكَ ﴿٢﴾ الَّذِي أَنْقَضَ ظَهْرَكَ ﴿٣﴾ وَرَفَعْنَا لَكَ ذِكْرَكَ ﴿٤﴾ فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ﴿٥﴾ إِنَّ مَعَ الْعُسْرِ يُسْرًا ﴿٦﴾ فَإِذَا فَرَغْتَ فَانْصَبْ ﴿٧﴾ وَإِلَىٰ رَبِّكَ فَارْغَبْ ﴿٨﴾",
            turkishReading = "Bismillâhir-Rahmânir-Rahîm. Elem neşrah leke sadrak. (1) Ve veda'nâ 'anke vizrak. (2) Ellezî enkada zahrak. (3) Ve refa'nâ leke zikrak. (4) Fe-inne me'al-'usri yusrâ. (5) İnne me'al-'usri yusrâ. (6) Fe-izâ ferağte fensab. (7) Ve ilâ Rabbike ferğab. (8)",
            turkishMeaning = "1. Biz senin göğsünü yarıp genişletmedik mi (ferahlatmadık mı)?\n2. Belini büken ağır yükünü üzerinden indirmedik mi?\n3. O yük ki senin sırtını çatırdatmıştı.\n4. Ve senin şanını, zikrini yüceltmedik mi?\n5. Elbette zorlukla beraber bir kolaylık vardır.\n6. Gerçekten zorlukla beraber bir kolaylık vardır!\n7. Öyleyse bir işi bitirince hemen diğerine koyul (ibadetle yorul);\n8. Ve yalnızca Rabbine yönel, O'na rağbet et!"
        ),
        SurahItem(
            id = 97,
            title = "Kadir Sûresi",
            titleArabic = "سُورَةُ الْقَدْرِ",
            place = "Mekke-i Mükerreme",
            verseCount = 5,
            virtue = "Kadir Gecesinin bin aydan daha hayırlı olduğunu ve Kur'an'ın indirilişini anlatır.",
            arabicText = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ﴿١﴾ إِنَّا أَنْزَلْنَاهُ فِي لَيْلَةِ الْقَدْرِ ﴿١﴾ وَمَا أَدْرَاكَ مَا لَيْلَةُ الْقَدْرِ ﴿٢﴾ لَيْلَةُ الْقَدْرِ خَيْرٌ مِنْ أَلْفِ شَهْرٍ ﴿٣﴾ تَنَزَّلُ الْمَلَائِكَةُ وَالرُّوحُ فِيهَا بِإِذْنِ رَبِّهِمْ مِنْ كُلِّ أَمْرٍ ﴿٤﴾ سَلَامٌ هِيَ حَتَّىٰ مَطْلَعِ الْفَجْرِ ﴿٥﴾",
            turkishReading = "Bismillâhir-Rahmânir-Rahîm. İnnâ enzelnâhü fî leyletil-kadr. (1) Ve mâ edrâke mâ leyletül-kadr. (2) Leyletül-kadri hayrum-min elfi şehr. (3) Tenezzelül-melâiketü ver-rûhu fîhâ bi-izni Rabbihim min külli emr. (4) Selâmün hiye hattâ matla'ıl-fecr. (5)",
            turkishMeaning = "1. Şüphesiz Biz onu (Kur'an'ı) Kadir Gecesi'nde indirdik.\n2. Kadir Gecesi'nin ne olduğunu sen nereden bileceksin?\n3. Kadir Gecesi bin aydan daha hayırlıdır.\n4. Melekler ve Ruh (Cebrail), o gecede Rablerinin izniyle her türlü iş için iner dururlar.\n5. O gece, tan yeri ağarıncaya kadar bir esenlik ve selamettir."
        ),
        SurahItem(
            id = 103,
            title = "Asr Sûresi",
            titleArabic = "سُورَةُ الْعَصْرِ",
            place = "Mekke-i Mükerreme",
            verseCount = 3,
            virtue = "İmam Şâfiî: «Eğer Kur'an'dan başka hiçbir sure inmeyip sadece Asr inseydi, insanlara kâfi gelirdi.»",
            arabicText = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ﴿١﴾ وَالْعَصْرِ ﴿١﴾ إِنَّ الْإِنْسَانَ لَفِي خُسْرٍ ﴿٢﴾ إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ وَتَوَاصَوْا بِالْحَقِّ وَتَوَاصَوْا بِالصَّبْرِ ﴿٣﴾",
            turkishReading = "Bismillâhir-Rahmânir-Rahîm. Vel-'asr. (1) İnnel-insâne lefî husr. (2) İllellezîne âmenû ve 'amilus-sâlihâti ve tevâsav bil-hakkı ve tevâsav bis-sabr. (3)",
            turkishMeaning = "1. Asra (zamana) andolsun ki,\n2. İnsan kesinlikle derin bir hüsran ve ziyan içindedir.\n3. Ancak iman edip salih ameller işleyenler, birbirlerine hakkı tavsiye edenler ve sabrı tavsiye edenler müstesnadır."
        ),
        SurahItem(
            id = 112,
            title = "İhlâs Sûresi",
            titleArabic = "سُورَةُ الْإِخْلَاصِ",
            place = "Mekke-i Mükerreme",
            verseCount = 4,
            virtue = "Tevhidin özüdür. Peygamberimiz (s.a.v): «İhlas suresi Kur'an'ın üçte birine denktir.» buyurmuştur.",
            arabicText = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ﴿١﴾ قُلْ هُوَ اللَّهُ أَحَدٌ ﴿١﴾ اللَّهُ الصَّمَدُ ﴿٢﴾ لَمْ يَلِدْ وَلَمْ يُولَدْ ﴿٣﴾ وَلَمْ يَكُنْ لَهُ كُفُوًا أَحَدٌ ﴿٤﴾",
            turkishReading = "Bismillâhir-Rahmânir-Rahîm. Kul hüvallâhü ehad. (1) Allâhüs-samed. (2) Lem yelid ve lem yûled. (3) Ve lem yekün lehû küfüven ehad. (4)",
            turkishMeaning = "1. De ki: O, Allah'tır, tektir.\n2. Allah Samed'dir (her şey O'na muhtaç, O hiçbir şeye muhtaç değildir).\n3. O doğurmamış ve doğmamıştır.\n4. Hiçbir şey O'nun dengi ve benzeri olmamıştır."
        ),
        SurahItem(
            id = 113,
            title = "Felak Sûresi",
            titleArabic = "سُورَةُ الْفَلَقِ",
            place = "Medine-i Münevvere",
            verseCount = 5,
            virtue = "Sığınma ve muhafaza surelerindendir. Hasetçilerin, büyücülerin ve karanlığın şerrinden Allah'a sığınmayı öğretir.",
            arabicText = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ﴿١﴾ قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ ﴿١﴾ مِنْ شَرِّ مَا خَلَقَ ﴿٢﴾ وَمِنْ شَرِّ غَاسِقٍ إِذَا وَقَبَ ﴿٣﴾ وَمِنْ شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ ﴿٤﴾ وَمِنْ شَرِّ حَاسِدٍ إِذَا حَسَدَ ﴿٥﴾",
            turkishReading = "Bismillâhir-Rahmânir-Rahîm. Kul e'ûzü bi-Rabbil-felak. (1) Min şerri mâ halak. (2) Ve min şerri ğâsikın izâ vekab. (3) Ve min şerrin-neffâsâti fil-'ukad. (4) Ve min şerri hâsidin izâ hased. (5)",
            turkishMeaning = "1. De ki: Sabahın Rabbine sığınırım,\n2. Yarattığı şeylerin şerrinden,\n3. Karanlığı çöktüğü zaman gecenin şerrinden,\n4. Düğümlere üfleyen büyücülerin şerrinden,\n5. Ve haset ettiği zaman hasetçinin şerrinden!"
        ),
        SurahItem(
            id = 114,
            title = "Nâs Sûresi",
            titleArabic = "سُورَةُ النَّاسِ",
            place = "Medine-i Münevvere",
            verseCount = 6,
            virtue = "Cin ve insan vesvesecilerinin şerrinden insanların Rabbine, Melikine ve İlahına sığınma suresidir.",
            arabicText = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ﴿١﴾ قُلْ أَعُوذُ بِرَبِّ النَّاسِ ﴿١﴾ مَلِكِ النَّاسِ ﴿٢﴾ إِلَٰهِ النَّاسِ ﴿٣﴾ مِنْ شَرِّ الْوَسْوَاسِ الْخَنَّاسِ ﴿٤﴾ الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ ﴿٥﴾ مِنَ الْجِنَّةِ وَالنَّاسِ ﴿٦﴾",
            turkishReading = "Bismillâhir-Rahmânir-Rahîm. Kul e'ûzü bi-Rabbin-nâs. (1) Melikin-nâs. (2) İlâhin-nâs. (3) Min şerril-vesvâsil-hânnâs. (4) Ellezî yüvesvisü fî sudûrin-nâs. (5) Minel-cinneti ven-nâs. (6)",
            turkishMeaning = "1. De ki: İnsanların Rabbine sığınırım,\n2. İnsanların Melikine (hükümranına),\n3. İnsanların İlahına,\n4. O sinsi vesvesecinin (şeytanın) şerrinden;\n5. Ki o, insanların göğüslerine sürekli vesvese fısıldar;\n6. Gerek cinlerden, gerekse insanlardan!"
        )
    )

    val fortyHadiths: List<HadithItem> = listOf(
        HadithItem(
            id = 1,
            title = "Ameller Niyetlere Göredir",
            source = "Buhârî, Bed'ü'l-Vahy 1; Müslim, İmâre 155",
            narrator = "Hz. Ömer b. el-Hattâb (r.a.)",
            category = "Niyet & İhlas",
            arabicText = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى",
            turkishMeaning = "«Ameller ancak niyetlere göredir. Herkes için niyet ettiği ne ise yalnızca o vardır.»",
            lesson = "Her ibadetin ve hayırlı işin temeli ihlaslı bir niyettir. Niyet düzeldikçe âdetler ibadete dönüşür."
        ),
        HadithItem(
            id = 2,
            title = "Kolaylaştırınız, Zorlaştırmayınız",
            source = "Buhârî, İlim 11; Müslim, Cihâd 6",
            narrator = "Hz. Enes b. Mâlik (r.a.)",
            category = "Tebliğ & Ahlak",
            arabicText = "يَسِّرُوا وَلاَ تُعَسِّرُوا، وَبَشِّرُوا وَلاَ تُنَفِّرُوا",
            turkishMeaning = "«Kolaylaştırınız, zorlaştırmayınız; müjdeleyiniz, nefret ettirmeyiniz.»",
            lesson = "İslam kolaylık dinidir. İbadetleri sevdirerek ve güzellikle anlatmak nebevî sünnettir."
        ),
        HadithItem(
            id = 3,
            title = "Din Samimiyettir (Nasihattir)",
            source = "Müslim, Îmân 95; Ebû Dâvûd, Edeb 59",
            narrator = "Hz. Temîm ed-Dârî (r.a.)",
            category = "Samimiyet & İman",
            arabicText = "الدِّينُ النَّصِيحَةُ : لِلَّهِ، وَلِكِتَابِهِ، وَلِرَسُولِهِ، وَلأَئِمَّةِ الْمُسْلِمِينَ، وَعَامَّتِهِمْ",
            turkishMeaning = "«Din nasihattir (samimiyettir).» Ashab: «Kime karşı ey Allah'ın Resûlü?» diye sordu. O da: «Allah'a, Kitabına, Resûlüne, Müslümanların yöneticilerine ve bütün Müslümanlara karşı.» buyurdu.",
            lesson = "İmanın özü gösterişten uzak içtenlik ve kardeşlerine karşı hayırhah olmaktır."
        ),
        HadithItem(
            id = 4,
            title = "Müslümanın Tanımı",
            source = "Buhârî, Îmân 4; Müslim, Îmân 64",
            narrator = "Hz. Abdullah b. Amr (r.a.)",
            category = "Toplumsal Ahlak",
            arabicText = "الْمُسْلِمُ مَنْ سَلِمَ الْمُسْلِمُونَ مِنْ لِسَانِهِ وَيَدِهِ",
            turkishMeaning = "«Müslüman, elinden ve dilinden diğer Müslümanların güvende olduğu (zarar görmediği) kimsedir.»",
            lesson = "Dilimizi gıybet, yalan ve kırıcı sözlerden; elimizi ise haksızlık ve zulümden korumak imanın gereğidir."
        ),
        HadithItem(
            id = 5,
            title = "Kendisi İçin İstediğini Kardeşi İçin İstemek",
            source = "Buhârî, Îmân 7; Müslim, Îmân 71",
            narrator = "Hz. Enes b. Mâlik (r.a.)",
            category = "Kardeşlik",
            arabicText = "لاَ يُؤْمِنُ أَحَدُكُمْ حَتَّى يُحِبَّ لأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ",
            turkishMeaning = "«Sizden biriniz, kendisi için istediği (hayır ve güzellikleri) din kardeşi için de istemedikçe gerçek manada iman etmiş olamaz.»",
            lesson = "Diğerkâmlık ve mümin kardeşinin iyiliğine sevinmek olgun imanın alametidir."
        ),
        HadithItem(
            id = 6,
            title = "Tebessüm Sadakadır",
            source = "Tirmizî, Birr 36",
            narrator = "Hz. Ebû Zer (r.a.)",
            category = "Ahlak & İyilik",
            arabicText = "تَبَسُّمُكَ فِي وَجْهِ أَخِيكَ لَكَ صَدَقَةٌ",
            turkishMeaning = "«Kardeşinin yüzüne tebessüm etmen senin için bir sadakadır.»",
            lesson = "Güler yüz, tatlı dil ve pozitif enerji sadaka sevabı kazandırır."
        ),
        HadithItem(
            id = 7,
            title = "Hayra Vesile Olan",
            source = "Tirmizî, İlim 14",
            narrator = "Hz. Ebû Mes'ûd el-Ensârî (r.a.)",
            category = "Hizmet & Tebliğ",
            arabicText = "مَنْ دَلَّ عَلَى خَيْرٍ فَلَهُ مِثْلُ أَجْرِ فَاعِلِهِ",
            turkishMeaning = "«Bir hayra vesile olan, o hayrı bizzat işlemiş gibi ecir kazanır.»",
            lesson = "İyilikleri teşvik etmek ve güzel çığırlara öncülük etmek tükenmez bir amel defteri açar."
        ),
        HadithItem(
            id = 8,
            title = "Temizlik İmanın Yarısıdır",
            source = "Müslim, Tahâret 1",
            narrator = "Hz. Ebû Mâlik el-Eş'arî (r.a.)",
            category = "Temizlik & İbadet",
            arabicText = "الطُّهُورُ شَطْرُ الإِيمَانِ، وَالْحَمْدُ لِلَّهِ تَمْلأُ الْمِيزَانَ",
            turkishMeaning = "«Temizlik imanın yarısıdır. 'Elhamdülillâh' demek mizânı doldurur...»",
            lesson = "Beden, elbise, mekan temizliği ile kalp ve niyet paklığı bir bütündür."
        ),
        HadithItem(
            id = 9,
            title = "Öfkelenme! (Hilm ve Sabır)",
            source = "Buhârî, Edeb 76",
            narrator = "Hz. Ebû Hüreyre (r.a.)",
            category = "Nefis Terbiyesi",
            arabicText = "لاَ تَغْضَبْ، فَرَدَّدَ مِرَارًا، قَالَ : لاَ تَغْضَبْ",
            turkishMeaning = "Bir adam Peygamberimize: «Bana bir tavsiyede bulun.» dedi. Efendimiz: «Öfkelenme!» buyurdu. Adam isteğini birkaç kez tekrarladı; Resûlullah her defasında: «Öfkelenme!» buyurdu.",
            lesson = "Öfke anında sakin kalabilmek, gerçek yiğitliğin ve iç disiplinin göstergesidir."
        ),
        HadithItem(
            id = 10,
            title = "İki Nimet: Sağlık ve Boş Vakit",
            source = "Buhârî, Rikâk 1",
            narrator = "Hz. İbn Abbâs (r.a.)",
            category = "Zaman & Şükür",
            arabicText = "نِعْمَتَانِ مَغْبُونٌ فِيهِمَا كَثِيرٌ مِنَ النَّاسِ : الصِّحَّةُ وَالْفَرَاغُ",
            turkishMeaning = "«İki nimet vardır ki insanların çoğu bunları değerlendirme hususunda aldanmıştır: Sağlık ve boş vakit.»",
            lesson = "Sıhhat ve zaman ömrün en kıymetli sermayesidir; ahiret azığı biriktirmek için değerlendirilmelidir."
        ),
        HadithItem(
            id = 11,
            title = "Komşu Hakkı",
            source = "Buhârî, Edeb 28; Müslim, Birr 140",
            narrator = "Hz. Âişe (r.anha)",
            category = "Komşuluk",
            arabicText = "مَا زَالَ جِبْرِيلُ يُوصِينِي بِالْجَارِ حَتَّى ظَنَنْتُ أَنَّهُ سَيُوَرِّثُهُ",
            turkishMeaning = "«Cebrail bana komşuya iyilik yapmayı o kadar çok tavsiye etti ki, neredeyse komşuyu komşuya mirasçı kılacak zannettim.»",
            lesson = "Yakın ve uzak komşunun hakkını gözetmek, ikramda bulunmak ve eziyet etmemek imanın şiarıdır."
        ),
        HadithItem(
            id = 12,
            title = "Kusurları Örtmek",
            source = "Müslim, Birr 58",
            narrator = "Hz. Ebû Hüreyre (r.a.)",
            category = "Ahlak & Merhamet",
            arabicText = "لاَ يَسْتُرُ عَبْدٌ عَبْدًا فِي الدُّنْيَا إِلاَّ سَتَرَهُ اللَّهُ يَوْمَ الْقِيَامَةِ",
            turkishMeaning = "«Bir kul bu dünyada bir kulun ayıbını örterse, Allah da kıyamet gününde onun ayıbını örter.»",
            lesson = "İnsanların kusurlarını araştırmak yerine kendi nefsimizi ıslah etmeye odaklanmalıyız."
        ),
        HadithItem(
            id = 13,
            title = "Namaz Dinin Direğidir",
            source = "Tirmizî, Îmân 8; İbn Mâce, Fiten 12",
            narrator = "Hz. Muâz b. Cebel (r.a.)",
            category = "İbadet & Namaz",
            arabicText = "رَأْسُ الأَمْرِ الإِسْلاَمُ، وَعَمُودُهُ الصَّلاَةُ، وَذِرْوَةُ سَنَامِهِ الْجِهَادُ",
            turkishMeaning = "«İşin başı İslam (teslimiyet), direği namaz, en yüksek zirvesi ise Allah yolunda gayrettir.»",
            lesson = "Günde 5 vakit namaz hayatın merkezidir; ruhun manevi nefes alış verişidir."
        ),
        HadithItem(
            id = 14,
            title = "En Hayırlınız Kur'an'ı Öğrenen ve Öğretendir",
            source = "Buhârî, Fedâilü'l-Kur'ân 21",
            narrator = "Hz. Osman b. Affân (r.a.)",
            category = "Kur'an & İlim",
            arabicText = "خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ",
            turkishMeaning = "«Sizin en hayırlınız, Kur'an'ı öğrenen ve başkalarına öğretendir.»",
            lesson = "Kelâmullah ile meşgul olmak, manasını anlamak ve yaşamak insanı iki cihanda yüceltir."
        ),
        HadithItem(
            id = 15,
            title = "Yumuşak Huyluluk (Rıfk)",
            source = "Müslim, Birr 78",
            narrator = "Hz. Âişe (r.anha)",
            category = "Ahlak",
            arabicText = "إِنَّ الرِّفْقَ لاَ يَكُونُ فِي شَيْءٍ إِلاَّ زَانَهُ، وَلاَ يُنْزَعُ مِنْ شَيْءٍ إِلاَّ شَانَهُ",
            turkishMeaning = "«Rıfk (nezaket ve yumuşak başlılık) bir şeye girdi mi mutlaka onu güzelleştirir; bir şeyden çıkarıldı mı mutlaka onu çirkinleştirir.»",
            lesson = "Muamelelerde nezaket, ailede ve toplumda huzurun ve muhabbetin anahtarıdır."
        )
    )
}
