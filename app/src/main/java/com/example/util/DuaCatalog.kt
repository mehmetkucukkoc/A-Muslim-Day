package com.example.util

enum class DuaTimeType(val displayName: String, val iconName: String) {
    ALL("Tümü", "all"),
    GUNLUK("Günlük", "wb_sunny"),
    AYLIK("Aylık & Periyodik", "calendar_month"),
    YILLIK("Yıllık & Kandiller", "event"),
    DURUMSAL("Özel Durumlar", "healing")
}

data class DetailedDuaItem(
    val id: String,
    val title: String,
    val timeType: DuaTimeType,
    val subCategory: String,
    val arabic: String,
    val turkish: String,
    val meaning: String,
    val source: String,
    val virtue: String? = null
)

object DuaCatalog {

    val baseDuas: List<DetailedDuaItem> = listOf(
        // ==========================================
        // 1. TEVBE VE İSTİĞFÂR DUALARI
        // ==========================================
        DetailedDuaItem(
            id = "g_seyyidul_istigfar",
            title = "Seyyidü'l-İstiğfâr (Büyük İstiğfar Duası)",
            timeType = DuaTimeType.GUNLUK,
            subCategory = "Tevbe & İstiğfar",
            arabic = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ ، خَلَقْتَنِي وَأَنَا عَبْدُكَ ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            turkish = "Allâhümme ente Rabbî lâ ilâhe illâ ente halaktenî ve ene abdüke ve ene alâ ahdike ve va'dike mesteta't. Eûzü bike min şerri mâ sana't, ebû'u leke bi-ni'metike aleyye ve ebû'u bi-zenbî fağfir lî fe-innehû lâ yağfiru'z-zünûbe illâ ente.",
            meaning = "Allah'ım! Sen benim Rabbimsin, Senden başka ilah yoktur. Beni Sen yarattın ve ben Senin kulunum. Gücüm yettiğince Sana verdiğim ahdime ve vaadime sadığım. İşlediğim kötülüklerin şerrinden Sana sığınırım. Bana lütfettiğin nimetlerini itiraf eder, günahımı da ikrar ederim. Beni bağışla; çünkü günahları ancak Sen bağışlarsın.",
            source = "Buhârî, Deavât 2, 16; Tirmizî, Deavât 15",
            virtue = "\"Kim bu seyyidü'l-istiğfarı inanarak sabah okur da o gün akşama kavuşmadan vefat ederse cennet ehlindendir; akşam okur da sabaha kavuşmadan vefat ederse yine cennet ehlindendir.\" (Buhârî)"
        ),
        DetailedDuaItem(
            id = "g_istigfar_genel",
            title = "Tevbe ve Günlük İstiğfar Duası",
            timeType = DuaTimeType.GUNLUK,
            subCategory = "Tevbe & İstiğfar",
            arabic = "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ الَّذِي لَا إِلَهَ إِلَّا هُوَ الْحَيَّ الْقَيُّومَ وَأَتُوبُ إِلَيْهِ",
            turkish = "Estağfirullâhe'l-Azîm ellezî lâ ilâhe illâ hüve'l-Hayye'l-Kayyûme ve etûbü ileyh.",
            meaning = "Kendisinden başka ilah bulunmayan, Hayy (ebedî diri) ve Kayyûm (her şeyin varlığını ayakta tutan) Yüce Allah'tan bağışlanma diler ve O'na tevbe ederim.",
            source = "Ebû Dâvûd, Vitir 26; Tirmizî, Deavât 118",
            virtue = "\"Kim bu istiğfarı günde 3 veya 100 defa okursa, savaştan kaçmış dahi olsa günahları bağışlanır.\" (Hadis-i Şerif)"
        ),
        DetailedDuaItem(
            id = "d_nuh_istigfar",
            title = "Maddi-Manevi Bereket İçin İstiğfar (Hz. Nûh)",
            timeType = DuaTimeType.DURUMSAL,
            subCategory = "Tevbe & İstiğfar",
            arabic = "فَقُلْتُ اسْتَغْفِرُوا رَبَّكُمْ إِنَّهُ كَانَ غَفَّارًا • يُرْسِلِ السَّمَاءَ عَلَيْكُمْ مِدْرَارًا • وَيُمْدِدْكُمْ بِأَمْوَالٍ وَبَنِينَ وَيَجْعَلْ لَكُمْ جَنَّاتٍ وَيَجْعَلْ لَكُمْ أَنْهَارًا",
            turkish = "Fekultüstağfirû Rabbeküm innehû kâne Ğaffârâ. Yursilis-semâe aleyküm midrârâ. Ve yümdidküm bi-emvâlin ve benîne ve yec'al leküm cennâtin ve yec'al leküm enhârâ.",
            meaning = "Dedim ki: 'Rabbinizden bağışlanma dileyin; çünkü O çok bağışlayıcıdır. (Bağışlanma dileyin ki) üzerinize gökten bol yağmur yağdırsın, mallar ve oğullar vererek size yardım etsin, sizin için bahçeler var etsin ve ırmaklar akıtsın.'",
            source = "Nûh Suresi, 10-12. Ayetler",
            virtue = "Hasan-ı Basrî Hazretleri; kuraklık, fakirlik, çocuksuzluk ve dertlerden yakınan herkese çokça istiğfar etmeyi bu ayetleri delil göstererek tavsiye etmiştir."
        ),

        // ==========================================
        // 2. GÜNLÜK DUALAR
        // ==========================================
        DetailedDuaItem(
            id = "g_uyanis",
            title = "Uykudan Uyanınca Şükür Duası",
            timeType = DuaTimeType.GUNLUK,
            subCategory = "Sabah & Uyanış",
            arabic = "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ",
            turkish = "Elhamdü lillâhillezî ahyânâ ba'de mâ emâtenâ ve ileyhi'n-nüşûr.",
            meaning = "Bizi öldükten (uyuduktan) sonra tekrar dirilten Allah'a hamdolsun. Yeniden diriliş ve dönüş ancak O'nadır.",
            source = "Buhârî, Deavât 7; Müslim, Zikir 59",
            virtue = "Güne uyanır uyanmaz Allah'ın bahşettiği yeni hayat nimetine şükürle başlamak sünnettir."
        ),
        DetailedDuaItem(
            id = "g_sabah_korunma",
            title = "Sabah Zararlardan Korunma Duası",
            timeType = DuaTimeType.GUNLUK,
            subCategory = "Sabah Zikirleri",
            arabic = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            turkish = "Bismillâhillezî lâ yedurru measmihî şey'ün fi'l-ardı velâ fis-semâi ve hüve's-Semîu'l-Alîm.",
            meaning = "İsmi sayesinde yerde ve gökte hiçbir şeyin zarar veremeyeceği Allah'ın adıyla! O, hakkıyla işiten ve her şeyi bilendir.",
            source = "Ebû Dâvûd, Edeb 101; Tirmizî, Deavât 13",
            virtue = "Sabah ve akşam 3'er defa okuyan kimseye o gün veya gece hiçbir ani bela ve musibet zarar veremez."
        ),
        DetailedDuaItem(
            id = "g_evden_cikis",
            title = "Evden Çıkarken Tevekkül Duası",
            timeType = DuaTimeType.GUNLUK,
            subCategory = "Günlük Yaşam",
            arabic = "بِسْمِ اللَّهِ تَوَكَّلْتُ عَلَى اللَّهِ ، لاَ حَوْلَ وَلاَ قُوَّةَ إِلاَّ بِاللَّهِ",
            turkish = "Bismillâhi tevekkeltü alallâh, lâ havle velâ kuvvete illâ billâh.",
            meaning = "Allah'ın adıyla! Ben Allah'a tevekkül edip güvendim. Güç ve kuvvet ancak Yüce Allah'tandır.",
            source = "Ebû Dâvûd, Edeb 103; Tirmizî, Deavât 34",
            virtue = "Bu duayı okuyarak evden çıkana melekler: 'Doğru yola iletildin, korundun ve şeytandan muhafaza edildin' diye seslenir."
        ),
        DetailedDuaItem(
            id = "g_eve_giris",
            title = "Eve Girerken Bereket ve Selam Duası",
            timeType = DuaTimeType.GUNLUK,
            subCategory = "Günlük Yaşam",
            arabic = "اللَّهُمَّ إِنِّي أَسْأَلُكَ خَيْرَ الْمَوْلِجِ وَخَيْرَ الْمَخْرَجِ ، بِسْمِ اللَّهِ وَلَجْنَا وَبِسْمِ اللَّهِ خَرَجْنَا وَعَلَى اللَّهِ رَبِّنَا تَوَكَّلْنَا",
            turkish = "Allâhümme innî es'elüke hayra'l-mevlici ve hayra'l-mahreci, bismillâhi velebnâ ve bismillâhi haracnâ ve alallâhi rabbinâ tevekkelnâ.",
            meaning = "Allah'ım! Senden girişin ve çıkışın en hayırlısını isterim. Allah'ın adıyla girdik, Allah'ın adıyla çıktık ve Rabbimiz olan Allah'a tevekkül ettik.",
            source = "Ebû Dâvûd, Edeb 103",
            virtue = "Eve girerken selam verip dua eden haneye şeytan giremez ve o eve bereket iner."
        ),
        DetailedDuaItem(
            id = "g_abdest_sonu",
            title = "Abdest Aldıktan Sonra Şahadet Duası",
            timeType = DuaTimeType.GUNLUK,
            subCategory = "İbadet & Temizlik",
            arabic = "أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ ، وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ ، اللَّهُمَّ اجْعَلْنِي مِنَ التَّوَّابِينَ وَاجْعَلْنِي مِنَ الْمُتَطَهِّرِينَ",
            turkish = "Eşhedü enlâ ilâhe illallâhü vahdehû lâ şerîke leh, ve eşhedü enne Muhammeden abdühû ve rasûlüh. Allâhümmec'alnî minet-tevvâbîne vec'alnî minel-mütetahhirîn.",
            meaning = "Şehadet ederim ki Allah'tan başka ilah yoktur, O tektir ve ortağı yoktur. Ve şehadet ederim ki Muhammed O'nun kulu ve elçisidir. Allah'ım! Beni çokça tevbe edenlerden ve tertemiz olanlardan eyle.",
            source = "Müslim, Tahâret 17; Tirmizî, Tahâret 41",
            virtue = "Kim güzelce abdest alıp bu duayı okursa ona Cennetin sekiz kapısı açılır, dilediğinden girer."
        ),
        DetailedDuaItem(
            id = "g_ezan_duasi",
            title = "Ezan Sonrası Vesile Duası",
            timeType = DuaTimeType.GUNLUK,
            subCategory = "Ezan & Namaz",
            arabic = "اللَّهُمَّ رَبَّ هَذِهِ الدَّعْوَةِ التَّامَّةِ ، وَالصَّلاَةِ الْقَائِمَةِ ، آتِ مُحَمَّدًا الْوَسِيلَةَ وَالْفَضِيلَةَ ، وَابْعَثْهُ مَقَامًا مَحْمُودًا الَّذِي وَعَدْتَهُ",
            turkish = "Allâhümme Rabbe hâzihi'd-da'veti't-tâmmeh, ve's-salâti'l-kâimeh, âti Muhammedenil-vesîlete ve'l-fadîlete veb'ashü makâmen mahmûdenillezî ve'adteh.",
            meaning = "Ey bu eksiksiz davetin ve kılınacak namazın Rabbi olan Allah'ım! Efendimiz Hz. Muhammed'e vesileyi ve yüksek fazileti ver. O'nu kendisine vadettiğin Makâm-ı Mahmûd'a ulaştır.",
            source = "Buhârî, Ezân 8",
            virtue = "Ezanı dinleyip ardından bu duayı okuyan kimseye Peygamber Efendimiz'in (s.a.v.) şefaati vacip olur."
        ),
        DetailedDuaItem(
            id = "g_camiye_giris",
            title = "Camiye Girerken Okunacak Dua",
            timeType = DuaTimeType.GUNLUK,
            subCategory = "Mescid & Cami",
            arabic = "اللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ",
            turkish = "Allâhümmeftah lî ebvâbe rahmetik.",
            meaning = "Allah'ım! Bana rahmetinin kapılarını aç.",
            source = "Müslim, Salâtü'l-Müsâfirîn 68",
            virtue = "Camiye sağ ayakla girerken bu dua okunur; çıkarken ise sol ayakla 'Allâhümme innî es'elüke min fadlik' denir."
        ),
        DetailedDuaItem(
            id = "g_yemek_basi_sonu",
            title = "Yemekten Sonra Şükür Duası",
            timeType = DuaTimeType.GUNLUK,
            subCategory = "Yemek & Şükür",
            arabic = "الْحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنَا وَسَقَانَا وَجَعَلَنَا مُسْلِمِينَ",
            turkish = "Elhamdü lillâhillezî et'amenâ ve sekânâ ve cealenâ müslimîn.",
            meaning = "Bizi yediren, içiren ve bizi Müslüman kılan Allah'a hamdolsun.",
            source = "Ebû Dâvûd, Et'ime 52; Tirmizî, Deavât 55",
            virtue = "Yemeğe Besmele ile başlanır, unutulursa 'Bismillâhi evvelehû ve âhirahû' denir; sonunda ise şükür duası okunur."
        ),
        DetailedDuaItem(
            id = "g_elbise_giyme",
            title = "Yeni Elbise Giyerken Yapılan Dua",
            timeType = DuaTimeType.GUNLUK,
            subCategory = "Günlük Yaşam",
            arabic = "الْحَمْدُ لِلَّهِ الَّذِي كَسَانِي هَذَا الثَّوْبَ وَرَزَقَنِيهِ مِنْ غَيْرِ حَوْلٍ مِنِّي وَلَا قُوَّةٍ",
            turkish = "Elhamdü lillâhillezî kesânî hâze's-sevbe ve rezakanîhi min gayri havlin minnî velâ kuvveh.",
            meaning = "Benim hiçbir gücüm ve kuvvetim olmaksızın bu elbiseyi bana giydiren ve beni bununla rızıklandıran Allah'a hamdolsun.",
            source = "Ebû Dâvûd, Libâs 1; Tirmizî, Deavât 107",
            virtue = "Bu duayı okuyanın geçmiş günahları bağışlanır."
        ),
        DetailedDuaItem(
            id = "g_uyku_oncesi",
            title = "Gece Uyumadan Önceki Dua",
            timeType = DuaTimeType.GUNLUK,
            subCategory = "Gece & Uyku",
            arabic = "بِاسْمِكَ رَبِّي وَضَعْتُ جَنْبِي وَبِكَ أَرْفَعُهُ ، فَإِنْ أَمْسَكْتَ نَفْسِي فَارْحَمْهَا ، وَإِنْ أَرْسَلْتَهَا فَاحْفَظْهَا بِمَا تَحْفَظُ بِهِ عِبَادَكَ الصَّالِحِينَ",
            turkish = "Bismike Rabbî vada'tü cenbî ve bike erfeuh, fe in emsekte nefsî ferhamhâ, ve in erseltehâ fahfazhâ bimâ tahfezu bihî ibâdeke's-sâlihîn.",
            meaning = "Rabbim! Senin isminle yanımı yatağa koydum ve ancak Senin izninle kaldırırım. Eğer canımı alırsan ona merhamet eyle; eğer tekrar yaşatırsan salih kullarını koruduğun şeylerle onu da muhafaza eyle.",
            source = "Buhârî, Deavât 13; Müslim, Zikir 64",
            virtue = "Abdestli olarak sağ tarafa yatıp bu duayı okumak ve 3 İhlas, Felak, Nas okuyup vücuda mesh etmek Peygamber sünnetidir."
        ),

        // ==========================================
        // 2. AYLIK VE PERİYODİK DUALAR
        // ==========================================
        DetailedDuaItem(
            id = "a_hilal_duasi",
            title = "Yeni Ay (Hilal) Görünce Okunacak Dua",
            timeType = DuaTimeType.AYLIK,
            subCategory = "Hicri Ay Başı",
            arabic = "اللَّهُمَّ أَهِلَّهُ عَلَيْنَا بِالْيُمْنِ وَالإِيمَانِ وَالسَّلاَمَةِ وَالإِسْلاَمِ ، رَبِّي وَرَبُّكَ اللَّهُ",
            turkish = "Allâhümme ehillehû aleynâ bi'l-yümni ve'l-îmâni ve's-selâmeti ve'l-İslâm, Rabbî ve Rabbükallâh.",
            meaning = "Allah'ım! Bu yeni ayı üzerimize bereket, iman, selamet ve İslam ile doğur! (Ey Hilal!) Benim de Rabbim, senin de Rabbin Allah'tır.",
            source = "Tirmizî, Deavât 51; Dârimî, Savm 10",
            virtue = "Her yeni Hicri ayın ilk günlerinde hilal görüldüğünde veya yeni aya girildiğinde okunur; o ayın huzur ve bereketle geçmesine vesiledir."
        ),
        DetailedDuaItem(
            id = "a_eyyam_biyz",
            title = "Eyyâm-ı Bîz (Dolunay Günleri) Duası",
            timeType = DuaTimeType.AYLIK,
            subCategory = "Aylık Nafile",
            arabic = "اللَّهُمَّ إِنِّي أَسْأَلُكَ الثَّبَاتَ فِي الْأَمْرِ ، وَالْعَزِيمَةَ عَلَى الرُّشْدِ ، وَأَسْأَلُكَ مُوجِبَاتِ رَحْمَتِكَ وَعَزَائِمَ مَغْفِرَتِكَ",
            turkish = "Allâhümme innî es'elüke's-sebâte fi'l-emr, ve'l-azîmete aler-ruşd, ve es'elüke mûcibâti rahmetike ve azâime mağfiratik.",
            meaning = "Allah'ım! Senden dinde sebatı ve hayırda azimli olmayı istiyorum. Rahmetini celbedecek amelleri ve mağfiretini kazandıracak vesileleri niyaz ediyorum.",
            source = "Tirmizî, Deavât 23; Nesâî, Sehv 61",
            virtue = "Her hicri ayın 13, 14 ve 15. günlerinde oruç tutulup bu dua ile manevi yenilenme sağlanır."
        ),
        DetailedDuaItem(
            id = "a_cuma_icabet",
            title = "Cuma Günü İcabet Saati Duası",
            timeType = DuaTimeType.AYLIK,
            subCategory = "Haftalık / Cuma",
            arabic = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ ، اللَّهُمَّ إِنِّي أَسْأَلُكَ مِنْ خَيْرِ مَا سَأَلَكَ مِنْهُ نَبِيُّكَ مُحَمَّدٌ ، وَأَعُوذُ بِكَ مِنْ شَرِّ مَا اسْتَعَاذَ مِنْهُ نَبِيُّكَ مُحَمَّدٌ",
            turkish = "Allâhümme salli alâ Muhammedin ve alâ âli Muhammed. Allâhümme innî es'elüke min hayri mâ seeleke minhü nebiyyüke Muhammed, ve eûzü bike min şerri mesteâze minhü nebiyyüke Muhammed.",
            meaning = "Allah'ım! Hz. Muhammed'e ve âline salat eyle. Peygamberin Muhammed'in Senden istediği bütün hayırları ben de istiyorum. Ve peygamberin Muhammed'in Sana sığındığı bütün şerlerden ben de Sana sığınıyorum.",
            source = "Buhârî, Cuma 37; Tirmizî, Deavât 89",
            virtue = "Cuma gününde duaların mutlaka kabul edildiği gizli bir an (İcabet saati) vardır; özellikle ikindi ile akşam ezanı arasında çokça dua edilir."
        ),
        DetailedDuaItem(
            id = "a_ay_basi_istighfar",
            title = "Ay Sonu & Yeni Ay Tevbe ve Muhasebe Duası",
            timeType = DuaTimeType.AYLIK,
            subCategory = "Aylık Muhasebe",
            arabic = "رَبَّنَا اغْفِرْ لَنَا ذُنُوبَنَا وَإِسْرَافَنَا فِي أَمْرِنَا وَثَبِّتْ أَقْدَامَنَا وَانْصُرْنَا عَلَى الْقَوْمِ الْكَافِرِينَ",
            turkish = "Rabbenâğfir lenâ zünûbenâ ve isrâfenâ fî emrinâ ve sebbit akdâmenâ vensurnâ alel-kavmil-kâfirîn.",
            meaning = "Rabbimiz! Günahlarımızı ve işlerimizdeki taşkınlıklarımızı bağışla; ayaklarımızı sabit kıl ve hakikati inkar eden topluluğa karşı bize yardım et.",
            source = "Âl-i İmrân Suresi, 147. Ayet",
            virtue = "Geçen ayın günahlarına tevbe etmek ve yeni aya arınmış olarak başlamak için okunur."
        ),

        // ==========================================
        // 3. YILLIK VE KANDİLLER DUALARI
        // ==========================================
        DetailedDuaItem(
            id = "y_kadir_gecesi",
            title = "Kadir Gecesi ve Af Duası",
            timeType = DuaTimeType.YILLIK,
            subCategory = "Ramazan & Kadir Gecesi",
            arabic = "اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي",
            turkish = "Allâhümme inneke afüvvün tuhibbü'l-afve fa'fü annî.",
            meaning = "Allah'ım! Şüphesiz Sen çok affedicisin, affetmeyi ve bağışlamayı seversin, beni de bağışla.",
            source = "Tirmizî, Deavât 84; İbn Mâce, Dua 5",
            virtue = "Hz. Âişe (r.a.) validemizin: 'Kadir gecesine rastlarsam ne dua edeyim?' sorusuna Efendimiz'in (s.a.v.) bizzat öğrettiği duadır."
        ),
        DetailedDuaItem(
            id = "y_berat_kandili",
            title = "Berat Kandili Rızık ve Af Duası",
            timeType = DuaTimeType.YILLIK,
            subCategory = "Şaban Ayı & Berat",
            arabic = "اللَّهُمَّ يَا ذَا الْمَنِّ وَلَا يُمَنُّ عَلَيْكَ ، يَا ذَا الْجَلَالِ وَالإِكْرَامِ ، إِنْ كُنْتَ كَتَبْتَنِي عِنْدَكَ فِي أُمِّ الْكِتَابِ شَقِيًّا أَوْ مَحْرُومًا فَامْحُ اللَّهُمَّ شَقَاوَتِي وَحِرْمَانِي وَاكْتُبْنِي عِنْدَكَ سَعِيدًا مَرْزُوقًا لِلْخَيْرَاتِ",
            turkish = "Allâhümme yâ ze'l-menni velâ yümennü aleyk, yâ ze'l-celâli ve'l-ikrâm. İn künte ketebtenî indeke fî ümmil-kitâbi şakıyyen ev mahrûmen femhullâhümme şekâvetî ve hırmânî vektübnî indeke saîden merzûkan li'l-hayrât.",
            meaning = "Ey sonsuz lütuf ve ihsan sahibi olan Allah'ım! Eğer beni katında mutsuz veya rızkı dar olarak yazdıysan, bunu sil; beni katında bahtiyar, rızkı bol ve hayırlara muvaffak kılınmış olarak yaz.",
            source = "İbn Ebî Şeybe, Musannef; Şaban ayının 15. gecesi rivayeti",
            virtue = "Kaderlerin takdir edildiği Berat gecesinde samimiyetle okunması tavsiye edilir."
        ),
        DetailedDuaItem(
            id = "y_regaib_ve_ucaylar",
            title = "Üç Aylar ve Regâib Kandili Duası",
            timeType = DuaTimeType.YILLIK,
            subCategory = "Recep Ayı & Regaib",
            arabic = "اللَّهُمَّ بَارِكْ لَنَا فِي رَجَبٍ وَشَعْبَانَ وَبَلِّغْنَا رَمَضَانَ",
            turkish = "Allâhümme bârik lenâ fî Recebe ve Şa'bân, ve belliğnâ Ramadân.",
            meaning = "Allah'ım! Recep ve Şaban aylarını bizim için bereketli kıl ve bizi sağlık, afiyet ve huzurla Ramazan'a ulaştır.",
            source = "Ahmed b. Hanbel, Müsned 1/259; Taberânî",
            virtue = "Üç aylar girdiğinde ve Regaib kandilinde manevi mevsime girerken okunacak en faziletli duadır."
        ),
        DetailedDuaItem(
            id = "y_mirac_kandili",
            title = "Mi'râc Kandili ve İhlas Duası",
            timeType = DuaTimeType.YILLIK,
            subCategory = "Recep Ayı & Miraç",
            arabic = "رَبَّنَا لَا تُؤَاخِذْنَا إِنْ نَسِينَا أَوْ أَخْطَأْنَا رَبَّنَا وَلَا تَحْمِلْ عَلَيْنَا إِصْرًا كَمَا حَمَلْتَهُ عَلَى الَّذِينَ مِنْ قَبْلِنَا رَبَّنَا وَلَا تُحَمِّلْنَا مَا لَا طَاقَةَ لَنَا بِهِ وَاعْفُ عَنَّا وَاغْفِرْ لَنَا وَارْحَمْنَا أَنْتَ مَوْلَانَا فَانْصُرْنَا عَلَى الْقَوْمِ الْكَافِرِينَ",
            turkish = "Rabbenâ lâ tüâhiznâ in nesînâ ev ahta'nâ. Rabbenâ velâ tahmil aleynâ ısran kemâ hameltehû alellezîne min kablinâ. Rabbenâ velâ tühammilnâ mâ lâ tâkate lenâ bih. Va'fü annâ vağfir lenâ verhamnâ ente mevlânâ fensurnâ alel-kavmil-kâfirîn.",
            meaning = "Rabbimiz! Unutur veya yanılırsak bizi sorumlu tutma! Rabbimiz! Bize gücümüzün yetmeyeceği ağır yükleri yükleme! Bizi affet, bizi bağışla, bize merhamet et! Sen bizim Mevlamızsın, inkarcılara karşı bize yardım et!",
            source = "Bakara Suresi 286 (Amenerrasulü son ayeti, Miraç hediyesi)",
            virtue = "Peygamber Efendimiz'e (s.a.v.) Miraç gecesinde vasıtasız olarak indirilen üç büyük hediyeden biridir."
        ),
        DetailedDuaItem(
            id = "y_mevlid_kandili",
            title = "Mevlid Kandili Salat ve Vefa Duası",
            timeType = DuaTimeType.YILLIK,
            subCategory = "Rebiülevvel & Mevlid",
            arabic = "اللَّهُمَّ صَلِّ عَلَى سَيِّدِنَا مُحَمَّدٍ طِبِّ الْقُلُوبِ وَدَوَائِهَا ، وَعَافِيَةِ الأَبْدَانِ وَشِفَائِهَا ، وَنُورِ الأَبْصَارِ وَضِيَائِهَا ، وَعَلَى آلِهِ وَصَحْبِهِ وَسَلِّمْ",
            turkish = "Allâhümme salli alâ seyyidinâ Muhammedin tıbbi'l-kulûbi ve devâihâ, ve âfiyeti'l-ebdâni ve şifâihâ, ve nûri'l-ebsâri ve dıyâihâ, ve alâ âlihî ve sahbihî ve sellim.",
            meaning = "Allah'ım! Kalplerin tabibi ve devası, bedenlerin afiyeti ve şifası, gözlerin nuru ve aydınlığı olan Efendimiz Hz. Muhammed'e, âline ve ashabına salat ve selam eyle.",
            source = "Salat-ı Tıbbi'l-Kulûb (Şifa Salavatı)",
            virtue = "Efendimiz'in (s.a.v.) dünyayı teşrif ettiği Mevlid gecesinde kalplerin ihyası ve O'na bağlılık için okunur."
        ),
        DetailedDuaItem(
            id = "y_hicri_yilbasi_asure",
            title = "Hicri Yılbaşı ve Âşûrâ Günü Duası",
            timeType = DuaTimeType.YILLIK,
            subCategory = "Muharrem Ayı",
            arabic = "اللَّهُمَّ أَنْتَ الأَبَدِيُّ القَدِيمُ الأَوَّلُ ، وَهَذَا عَامٌ جَدِيدٌ أَسْأَلُكَ فِيهِ العِصْمَةَ مِنَ الشَّيْطَانِ وَأَوْلِيَائِهِ ، وَالعَوْنَ عَلَى هَذِهِ النَّفْسِ الأَمَّارَةِ بِالسُّوءِ ، وَالاِشْتِغَالَ بِمَا يُقَرِّبُنِي إِلَيْكَ يَا ذَا الجَلاَلِ وَالإِكْرَامِ",
            turkish = "Allâhümme ente'l-Ebediyyü'l-Kadîmü'l-Evvel, ve hâzâ âmün cedîdün es'elüke fîhi'l-ısmete mine'ş-şeytâni ve evliyâih, ve'l-avne alâ hâzihi'n-nefsi'l-emmârati bi's-sû', ve'l-iştiğâle bimâ yükarribünî ileyke yâ ze'l-celâli ve'l-ikrâm.",
            meaning = "Allah'ım! Sen ezeli ve ebedi olan ilksin. İşte bu yeni bir yıldır. Bu yıl içinde şeytandan korunmayı, kötülüğü emreden nefsime karşı yardımını ve beni Sana yaklaştıracak amellerle meşgul olmayı niyaz ediyorum.",
            source = "Hicri Yılbaşı ve Muharrem Duası",
            virtue = "Muharrem ayının ilk günü ve Aşure gününde yeni yılın hayır getirmesi ve manevi muhafaza için okunur."
        ),
        DetailedDuaItem(
            id = "y_arefe_kurban",
            title = "Arefe ve Kurban Bayramı Günü Duası",
            timeType = DuaTimeType.YILLIK,
            subCategory = "Zilhicce & Arefe",
            arabic = "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
            turkish = "Lâ ilâhe illallâhü vahdehû lâ şerîke leh, lehü'l-mülkü ve lehü'l-hamdü ve hüve alâ külli şey'in kadîr.",
            meaning = "Tek olan ve ortağı bulunmayan Allah'tan başka ilah yoktur. Mülk O'nundur, hamd O'na mahsustur ve O her şeye kadirdir.",
            source = "\"Duaların en hayırlısı Arefe günü yapılan duadır...\" (Tirmizî, Deavât 122)",
            virtue = "Arefe gününde yüzlerce defa Kelime-i Tevhid ve İhlas suresi okumak günahların affına vesiledir."
        ),

        // ==========================================
        // 4. ÖZEL DURUMLARA GÖRE YAPILAN DUALAR
        // ==========================================
        DetailedDuaItem(
            id = "d_sikinti_keder",
            title = "Sıkıntı, Keder ve Bunalımdan Kurtulma Duası",
            timeType = DuaTimeType.DURUMSAL,
            subCategory = "Hüzün & Sıkıntı",
            arabic = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْهَمِّ وَالْحَزَنِ ، وَأَعُوذُ بِكَ مِنَ الْعَجْزِ وَالْكَسَلِ ، وَأَعُوذُ بِكَ مِنَ الْجُبْنِ وَالْبُخْلِ ، وَأَعُوذُ بِكَ مِنْ غَلَبَةِ الدَّيْنِ وَقَهْرِ الرِّجَالِ",
            turkish = "Allâhümme innî eûzü bike mine'l-hemmi ve'l-hazeni, ve eûzü bike mine'l-aczi ve'l-keseli, ve eûzü bike mine'l-cübni ve'l-buhli, ve eûzü bike min galebeti'd-deyni ve kahri'r-ricâl.",
            meaning = "Allah'ım! Kederden ve hüzünden Sana sığınırım. Acizlikten ve tembellikten Sana sığınırım. Korkaklıktan ve cimrilikten Sana sığınırım. Borcun ezmesinden ve insanların baskısından/kahrından Sana sığınırım.",
            source = "Buhârî, Deavât 36; Ebû Dâvûd, Salât 367",
            virtue = "Gönlü daralan, kederlenen veya geçim kaygısı çeken kimselerin sabah-akşam okuması öğütlenmiştir."
        ),
        DetailedDuaItem(
            id = "d_yunus_nebi",
            title = "Hz. Yûnus'un (a.s.) Balığın Karnındaki Kurtuluş Duası",
            timeType = DuaTimeType.DURUMSAL,
            subCategory = "Zor Durum & İmdad",
            arabic = "لَا إِلَهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ",
            turkish = "Lâ ilâhe illâ ente sübhâneke innî küntü mine'z-zâlimîn.",
            meaning = "Senden başka ilah yoktur. Sen her türlü eksiklik ve noksanlıktan münezzehsin. Şüphesiz ben kendi nefsime zulmedenlerden oldum.",
            source = "Enbiyâ Suresi, 87; Tirmizî, Deavât 81",
            virtue = "\"Bir Müslüman herhangi bir darlık ve hacetinde bu dua ile niyaz ederse Allah mutlaka duasını kabul buyurur.\" (Hadis-i Şerif)"
        ),
        DetailedDuaItem(
            id = "d_sifa_hastalik",
            title = "Şifa ve Hasta Ziyareti Duası",
            timeType = DuaTimeType.DURUMSAL,
            subCategory = "Hastalık & Şifa",
            arabic = "اللَّهُمَّ رَبَّ النَّاسِ أَذْهِبِ الْبَاسَ ، اشْفِ أَنْتَ الشَّافِي ، لَا شِفَاءَ إِلَّا شِفَاؤُكَ ، شِفَاءً لَا يُغَادِرُ سَقَمًا",
            turkish = "Allâhümme Rabbe'n-nâsi ezhibi'l-be's, işfi ente'ş-Şâfî, lâ şifâe illâ şifâüke, şifâen lâ yüğâdiru sekamâ.",
            meaning = "Ey insanların Rabbi olan Allah'ım! Bu hastalığı gider, şifa ver! Şifa veren ancak Sensin. Senin şifandan başka hiçbir şifa yoktur. Öyle bir şifa ver ki geride hiçbir hastalık ve iz bırakmasın.",
            source = "Buhârî, Tıb 38; Müslim, Selâm 46",
            virtue = "Hasta olan kimsenin üzerine sağ el konularak veya hasta kendisi için bu duayı 7 defa okur."
        ),
        DetailedDuaItem(
            id = "d_nazar_korunma",
            title = "Nazar ve Kem Gözlerden Korunma Duası",
            timeType = DuaTimeType.DURUMSAL,
            subCategory = "Nazar & Korunma",
            arabic = "أُعِيذُكُمْ بِكَلِمَاتِ اللَّهِ التَّامَّةِ مِنْ كُلِّ شَيْطَانٍ وَهَامَّةٍ وَمِنْ كُلِّ عَيْنٍ لَامَّةٍ",
            turkish = "Uîzüküm bi-kelimâtillâhi't-tâmmeti min külli şeytânin ve hâmmetin ve min külli aynin lâmmeh.",
            meaning = "Sizi her türlü şeytandan, zararlı haşerattan ve kem gözlerden (nazar değdiren gözden) Allah'ın eksiksiz kelimelerine emanet eder, O'na sığındırırım.",
            source = "Buhârî, Ehâdîsü'l-Enbiyâ 10",
            virtue = "Peygamber Efendimiz (s.a.v.) torunları Hz. Hasan ve Hz. Hüseyin'i nazardan korumak için bu dua ile okurdu."
        ),
        DetailedDuaItem(
            id = "d_borc_rizik",
            title = "Borçtan Kurtulma ve Rızık Genişliği Duası",
            timeType = DuaTimeType.DURUMSAL,
            subCategory = "Borç & Geçim",
            arabic = "اللَّهُمَّ اكْفِنِي بِحَلَالِكَ عَنْ حَرَامِكَ ، وَأَغْنِنِي بِفَضْلِكَ عَمَّنْ سِوَاكَ",
            turkish = "Allâhümmekfinî bi-halâlike an harâmik, ve ağninî bi-fadlike ammen sivâk.",
            meaning = "Allah'ım! Helal rızıklarınla beni haramlardan koru, yetindir; ve lütfunla beni Senden başkasına muhtaç etme.",
            source = "Tirmizî, Deavât 111",
            virtue = "Hz. Ali (r.a.) buyurdu ki: 'Üzerinde Sebir dağı kadar borç olsa dahi bu duaya devam edersen Allah borcunu ödetir.'"
        ),
        DetailedDuaItem(
            id = "d_yolculuk_sefer",
            title = "Yolculuk ve Sefer Duası",
            timeType = DuaTimeType.DURUMSAL,
            subCategory = "Yolculuk",
            arabic = "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ وَإِنَّا إِلَى رَبِّنَا لَمُنْقَلِبُونَ ، اللَّهُمَّ إِنَّا نَسْأَلُكَ فِي سَفَرِنَا هَذَا الْبِرَّ وَالتَّقْوَى",
            turkish = "Sübhânellezî sahhara lenâ hâzâ ve mâ künnâ lehû mukrinîn. Ve innâ ilâ Rabbinâ le-münkalibûn. Allâhümme innâ nes'elüke fî seferinâ hâzel-birra vet-takvâ.",
            meaning = "Bunu bizim hizmetimize veren Allah'ın şanı ne yücedir! Yoksa bizim buna gücümüz yetmezdi. Biz şüphesiz Rabbimize döneceğiz. Allah'ım! Bu yolculuğumuzda Senden iyilik ve takva dileriz.",
            source = "Zuhruf Suresi 13-14; Müslim, Hac 425",
            virtue = "Arabaya, uçağa veya herhangi bir vasıtaya binerken ve sefere çıkarken okunur."
        ),
        DetailedDuaItem(
            id = "d_zihin_imtihan",
            title = "İmtihan, Zihin Açıklığı ve Kolaylık Duası",
            timeType = DuaTimeType.DURUMSAL,
            subCategory = "İlim & Sınav",
            arabic = "رَبِّ اشْرَحْ لِي صَدْرِي وَيَسِّرْ لِي أَمْرِي وَاحْلُلْ عُقْدَةً مِنْ لِسَانِي يَفْقَهُوا قَوْلِي ، اللَّهُمَّ لَا سَهْلَ إِلَّا مَا جَعَلْتَهُ سَهْلًا وَأَنْتَ تَجْعَلُ الْحَزْنَ إِذَا شِئْتَ سَهْلًا",
            turkish = "Rabbişrah lî sadrî ve yessir lî emrî vahlül ukdeten min lisânî yefkahû kavlî. Allâhümme lâ sehle illâ mâ cealtehû sehlen ve ente tec'alü'l-hazne izâ şi'te sehlâ.",
            meaning = "Rabbim! Göğsüme ferahlık ver, işimi bana kolaylaştır, dilimdeki düğümü çöz ki sözümü iyi anlasınlar. Allah'ım! Senin kolay kıldığından başka kolay yoktur; Sen dilersen zoru da kolay yaparsın.",
            source = "Tâhâ Suresi 25-28; İbn Hibbân, Sahîh 972",
            virtue = "Sınava girmeden önce, bir ders çalışırken veya topluluk önünde konuşma yaparken okunur."
        ),
        DetailedDuaItem(
            id = "d_yagmur_ve_gok",
            title = "Yağmur Yağarken ve Gök Gürleyince Okunacak Dua",
            timeType = DuaTimeType.DURUMSAL,
            subCategory = "Tabiat Olayları",
            arabic = "اللَّهُمَّ صَيِّبًا نَافِعًا ، سُبْحَانَ الَّذِي يُسَبِّحُ الرَّعْدُ بِحَمْدِهِ وَالْمَلَائِكَةُ مِنْ خِيفَتِهِ",
            turkish = "Allâhümme sayyiben nâfian. Sübhânellezî yüsebbihu'r-ra'dü bi-hamdihî ve'l-melâiketü min hîfetih.",
            meaning = "Allah'ım! Bunu bereketli ve faydalı bir yağmur kıl. Gök gürültüsünün hamd ile, meleklerin de korkusundan tesbih ettiği Allah her türlü noksanlıktan münezzehdir.",
            source = "Buhârî, İstiskâ 22; Muvatta, Kelâm 4",
            virtue = "Yağmur anı duaların semaya yükselip kabul olduğu mübarek bir andır."
        ),
        DetailedDuaItem(
            id = "d_istihare",
            title = "İstihâre (Kararsızlık ve Hayır İsteme) Duası",
            timeType = DuaTimeType.DURUMSAL,
            subCategory = "Karar & Hayır",
            arabic = "اللَّهُمَّ إِنِّي أَسْتَخِيرُكَ بِعِلْمِكَ ، وَأَسْتَقْدِرُكَ بِقُدْرَتِكَ ، وَأَسْأَلُكَ مِنْ فَضْلِكَ الْعَظِيمِ ، فَإِنَّكَ تَقْدِرُ وَلَا أَقْدِرُ ، وَتَعْلَمُ وَلَا أَعْلَمُ ، وَأَنْتَ عَلَّامُ الْغُيُوبِ",
            turkish = "Allâhümme innî estehîrüke bi-ılmike ve estakdiruke bi-kudretike ve es'elüke min fadlike'l-azîm, feinneke takdiru velâ akdiru ve ta'lemü velâ a'lemü ve ente allâmü'l-ğuyûb.",
            meaning = "Allah'ım! İlminle Senden hayırlısını diliyorum, kudretinle bana güç vermeni istiyorum ve büyük lütfundan niyaz ediyorum. Çünkü Senin gücün yeter, benimki yetmez; Sen bilirsin, ben bilmem. Sen gaybları en iyi bilensin.",
            source = "Buhârî, Teheccüd 25",
            virtue = "Önemli bir evlilik, iş veya seyahat kararı vermeden önce iki rekat namaz kılındıktan sonra okunur."
        ),
        DetailedDuaItem(
            id = "d_ana_baba",
            title = "Anne-Baba ve Aile İçin Kur'an Duası",
            timeType = DuaTimeType.DURUMSAL,
            subCategory = "Aile & Anne Baba",
            arabic = "رَبَّنَا اغْفِرْ لِي وَلِوَالِدَيَّ وَلِلْمُؤْمِنِينَ يَوْمَ يَقُومُ الْحِسَابُ ، رَبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا",
            turkish = "Rabbenâğfir lî ve li-vâlideyye ve lil-mü'minîne yevme yekûmü'l-hisâb. Rabbirhamhümâ kemâ rabbeyânî sağîrâ.",
            meaning = "Rabbimiz! Hesabın görüleceği günde beni, anne-babamı ve bütün inananları bağışla. Rabbim! Onlar beni küçükken nasıl sevgi ve şefkatle büyüttülerse, Sen de onlara öyle merhamet eyle.",
            source = "İbrâhîm Suresi 41; İsrâ Suresi 24",
            virtue = "Her namazın son oturuşunda (Rabbenağfirli) ve günün her anında ebeveyn için okunması emredilen duadır."
        )
    )

    val allDuas: List<DetailedDuaItem> by lazy {
        val mappedFromCatalog = IslamicDataCatalog.allDefaultWorships
            .filter { it.category == com.example.data.model.WorshipCategory.DUA && !it.arabicDua.isNullOrBlank() }
            .map { def ->
                DetailedDuaItem(
                    id = "cat_" + def.id,
                    title = def.title,
                    timeType = DuaTimeType.DURUMSAL,
                    subCategory = "Bir Günüm Duaları",
                    arabic = def.arabicDua ?: "",
                    turkish = def.turkishDua ?: "",
                    meaning = def.meaning ?: def.description,
                    source = def.virtueOrHadith.takeIf { !it.isNullOrBlank() } ?: "İslami Kaynaklar",
                    virtue = def.virtueOrHadith
                )
            }

        val baseTitles = baseDuas.map { it.title.lowercase() }
        val uniqueMapped = mappedFromCatalog.filter { mapped ->
            !baseTitles.any { it.contains(mapped.title.lowercase()) || mapped.title.lowercase().contains(it) }
        }

        baseDuas + uniqueMapped
    }
}
