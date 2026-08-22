package com.example.util

import com.example.data.model.DaySpecificType
import com.example.data.model.TimePeriod
import com.example.data.model.WorshipCategory
import com.example.data.model.WorshipDefinition

object IslamicDataCatalog {

    val allDefaultWorships: List<WorshipDefinition> = listOf(
        // ==========================================
        // 1. TEHECCÜD & SEHER VAKTİ
        // ==========================================
        WorshipDefinition(
            id = "tahajjud_prayer",
            title = "Teheccüd Namazı",
            period = TimePeriod.TEHECCUD_SEHER,
            category = WorshipCategory.NAFILE,
            description = "Gecenin son üçte birinde uykudan kalkılarak kılınan en faziletli nafile namaz.",
            virtueOrHadith = "\"Farzlardan sonra en faziletli namaz, geceleyin kılınan namazdır.\" (Müslim, Sıyâm 202)",
            rakahsOrCount = "2 - 8 Rekat"
        ),
        WorshipDefinition(
            id = "night_waking_dua",
            title = "Gece Uyanma Duası",
            period = TimePeriod.TEHECCUD_SEHER,
            category = WorshipCategory.DUA,
            description = "Gece uykudan uyanınca veya yatakta dönerken okunacak faziletli zikir.",
            virtueOrHadith = "\"Kim gece uyanıp bu zikri söyler sonra dua ederse duası kabul olunur.\" (Buhârî, Teheccüd 21)",
            arabicDua = "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ ، سُبْحَانَ اللَّهِ وَالْحَمْدُ لِلَّهِ وَلَا إِلَهَ إِلَّا اللَّهُ وَاللَّهُ أَكْبَرُ",
            turkishDua = "Lâ ilâhe illallâhü vahdehû lâ şerîke leh, lehü'l-mülkü ve lehü'l-hamdü ve hüve alâ külli şey'in kadîr. Sübhânallâhi ve'l-hamdü lillâhi ve lâ ilâhe illallâhü vallâhu ekber.",
            meaning = "Allah'tan başka ilah yoktur, O tektir, ortağı yoktur. Mülk O'nundur, hamd O'nadır ve O her şeye kadirdir. Allah noksanlıklardan münezzehtir, hamd Allah'adır."
        ),
        WorshipDefinition(
            id = "seher_istighfar",
            title = "Seyyidü'l İstiğfâr",
            period = TimePeriod.TEHECCUD_SEHER,
            category = WorshipCategory.DUA,
            description = "Seher vaktinde samimiyetle tevbe edip istiğfar getirmek.",
            virtueOrHadith = "\"Rabbimiz her gece gecenin son üçte biri kalınca dünya semasına tecelli buyurur ve: 'Bana dua eden yok mu, kabul edeyim!' buyurur.\" (Buhârî)",
            arabicDua = "اللَّهُمَّ أَنْتَ رَبِّي لاَ إِلَهَ إِلاَّ أَنْتَ ، خَلَقْتَنِي وَأَنَا عَبْدُكَ ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ",
            turkishDua = "Allâhümme ente Rabbî lâ ilâhe illâ ente halaktenî ve ene abdüke ve ene alâ ahdike ve va'dike mesteta't...",
            meaning = "Allah'ım! Sen benim Rabbimsin, Senden başka ilah yoktur. Beni Sen yarattın ve ben Senin kulunum..."
        ),
        WorshipDefinition(
            id = "seher_sahur",
            title = "Sahur & Niyet",
            period = TimePeriod.TEHECCUD_SEHER,
            category = WorshipCategory.RAMAZAN,
            description = "Ramazan veya Pazartesi/Perşembe/Eyyam-ı Biz sünnet oruçları için sahura kalkmak.",
            virtueOrHadith = "\"Sahur yapınız, zira sahurda bereket vardır.\" (Buhârî, Savm 20)",
            rakahsOrCount = "Sahur & Oruç Niyeti",
            isSpecialFastDay = true
        ),

        // ==========================================
        // 2. SABAH & İMSAK VAKTİ
        // ==========================================
        WorshipDefinition(
            id = "wake_up_dua",
            title = "Uyanma Duası",
            period = TimePeriod.SABAH_IMSAK,
            category = WorshipCategory.DUA,
            description = "Uykudan uyanınca Allah'ın bahşettiği yeni güne şükürle başlamak.",
            virtueOrHadith = "\"Sizden biriniz uyandığı vakit şöyle desin...\" (Buhârî, Deavât 7; Müslim)",
            arabicDua = "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ",
            turkishDua = "Elhamdü lillâhillezî ahyânâ ba'de mâ emâtenâ ve ileyhi'n-nüşûr.",
            meaning = "Bizi öldükten (uyuduktan) sonra dirilten Allah'a hamdolsun. Yeniden diriliş ve dönüş ancak O'nadır."
        ),
        WorshipDefinition(
            id = "toilet_dua",
            title = "Helaya Giriş-Çıkış",
            period = TimePeriod.SABAH_IMSAK,
            category = WorshipCategory.DUA,
            description = "Tuvalete girerken şerlerden sığınma ve çıkarken afiyet isteme duası.",
            virtueOrHadith = "Peygamberimiz (s.a.v.) helaya girerken sol ayakla girip bu duayı okur, çıkarken sağ ayakla çıkıp 'Ğufrânek' derdi. (Buhârî, Vudû 9)",
            arabicDua = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْخُبْثِ وَالْخَبَائِثِ ۞ غُفْرَانَكَ",
            turkishDua = "Girişte: Allâhümme innî eûzü bike mine'l-hubsi ve'l-habâis. Çıkışta: Ğufrânek.",
            meaning = "Girişte: Allah'ım! Pislikten ve her türlü zararlı şerden Sana sığınırım. Çıkışta: (Rabbim!) Senin bağışlamanı dilerim."
        ),
        WorshipDefinition(
            id = "wudu_before_dua",
            title = "Abdest Öncesi Dua",
            period = TimePeriod.SABAH_IMSAK,
            category = WorshipCategory.DUA,
            description = "Abdeste başlarken besmele çekip İslam nimeti için hamd etmek.",
            virtueOrHadith = "\"Allah'ın adını anmadan abdest alanın abdesti (kemal manada) tam olmaz.\" (Ebû Dâvûd, Tahâret 48)",
            arabicDua = "بِسْمِ اللَّهِ الرَّحْمَنِ الرَّحِيمِ ، الْحَمْدُ لِلَّهِ عَلَى الْإِسْلَامِ وَنِعْمَتِهِ",
            turkishDua = "Bismillâhi'r-Rahmâni'r-Rahîm. Elhamdü lillâhi ale'l-İslâmi ve ni'metih.",
            meaning = "Rahmân ve Rahîm olan Allah'ın adıyla. Bize İslam'ı ve nimetini bahşeden Allah'a hamdolsun."
        ),
        WorshipDefinition(
            id = "wudu_after_dua",
            title = "Abdest Sonrası Dua",
            period = TimePeriod.SABAH_IMSAK,
            category = WorshipCategory.DUA,
            description = "Abdest tamamlandıktan sonra kelime-i şehadet getirip tevbe duası yapmak.",
            virtueOrHadith = "\"Kim güzelce abdest alır da bu duayı okursa ona cennetin sekiz kapısı açılır, dilediğinden girer.\" (Müslim, Tahâret 17)",
            arabicDua = "أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ ، وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ ، اللَّهُمَّ اجْعَلْنِي مِنَ التَّوَّابِينَ وَاجْعَلْنِي مِنَ الْمُتَطَهِّرِينَ",
            turkishDua = "Eşhedü enlâ ilâhe illallâhü vahdehû lâ şerîke leh, ve eşhedü enne Muhammeden abdühû ve rasûlüh. Allâhümmec'alnî minet-tevvâbîne vec'alnî minel-mütetahhirîn.",
            meaning = "Şahitlik ederim ki Allah'tan başka ilah yoktur, tektir ve ortağı yoktur. Ve şahitlik ederim ki Muhammed O'nun kulu ve elçisidir. Allah'ım! Beni çokça tevbe edenlerden ve arınanlardan eyle."
        ),
        WorshipDefinition(
            id = "dressing_dua",
            title = "Elbise Giyme Duası",
            period = TimePeriod.SABAH_IMSAK,
            category = WorshipCategory.DUA,
            description = "Sabah giyinirken örtünme ve nimet için Allah'a şükretmek.",
            virtueOrHadith = "\"Kim bir elbise giyer de bu duayı okursa geçmiş günahları bağışlanır.\" (Ebû Dâvûd, Libâs 1)",
            arabicDua = "الْحَمْدُ لِلَّهِ الَّذِي كَسَانِي هَذَا الثَّوْبَ وَرَزَقَنِيهِ مِنْ غَيْرِ حَوْلٍ مِنِّي وَلَا قُوَّةٍ",
            turkishDua = "Elhamdü lillâhillezî kesânî hâze's-sevbe ve rezakanîhi min gayri havlin minnî velâ kuvveh.",
            meaning = "Benim hiçbir gücüm ve kuvvetim olmaksızın bu elbiseyi bana giydiren ve beni bununla rızıklandıran Allah'a hamdolsun."
        ),
        WorshipDefinition(
            id = "mirror_dua",
            title = "Aynaya Bakma Duası",
            period = TimePeriod.SABAH_IMSAK,
            category = WorshipCategory.DUA,
            description = "Aynaya bakarken hem beden hem ahlak güzelliği için dua etmek.",
            virtueOrHadith = "Peygamberimiz (s.a.v.) aynaya baktığı vakit bu duayı okurdu. (İbn Hibbân; Beyhakî)",
            arabicDua = "اللَّهُمَّ كَمَا حَسَّنْتَ خَلْقِي فَحَسِّنْ خُلُقِي",
            turkishDua = "Allâhümme kemâ hassente halkî fe hassin hulukî.",
            meaning = "Allah'ım! Yaratılışımı (suretimi) güzel kıldığın gibi ahlakımı da güzelleştir."
        ),
        WorshipDefinition(
            id = "fajr_sunnah",
            title = "Sabah Namazı Sünneti",
            period = TimePeriod.SABAH_IMSAK,
            category = WorshipCategory.SUNNET,
            description = "Günün ilk sünneti. Müekked sünnetlerin en kuvvetlisidir.",
            virtueOrHadith = "\"Sabah namazının iki rekat sünneti, dünyadan ve dünyadaki her şeyden daha hayırlıdır.\" (Müslim, Müsâfirîn 96)",
            rakahsOrCount = "2 Rekat"
        ),
        WorshipDefinition(
            id = "fajr_fard",
            title = "Sabah Namazı Farzı",
            period = TimePeriod.SABAH_IMSAK,
            category = WorshipCategory.FARZ,
            description = "İslam'ın beş şartından biri olan sabah namazının farzı.",
            virtueOrHadith = "\"Kim sabah namazını kılarsa, o Allah'ın himayesi ve güvencesindedir.\" (Müslim, Mesâcid 262)",
            rakahsOrCount = "2 Rekat"
        ),
        WorshipDefinition(
            id = "fajr_tasbihat",
            title = "Sabah Namazı Tesbihatı",
            period = TimePeriod.SABAH_IMSAK,
            category = WorshipCategory.ZIKIR,
            description = "10 Tehlilât, 7 İstimdâd (Ecirnâ), Salât-ı Münciye, Âyetü'l-Kürsî, 33'lük tesbihler ve Haşr Suresi Aşr-ı Şerifi.",
            virtueOrHadith = "\"Kim sabah namazından sonra konuşmadan 10 defa tehlilât getirir ve Haşr suresinin sonunu okursa yetmiş bin melek ona akşama kadar dua eder.\" (Tirmizî)",
            rakahsOrCount = "Tesbihat",
            arabicDua = "لَا إِلٰهَ إِلَّا اللّٰهُ وَحْدَهُ لاَ شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ يُحْيِي وَيُمِيتُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ (١٠)\n\nاَللّٰهُمَّ أَجِرْنَا مِنَ النَّارِ (٧)\n\nسُبْحَانَ اللّٰهِ (٣٣) • اَلْحَمْدُ لِلّٰهِ (٣٣) • اَللّٰهُ أَكْبَرُ (٣٣)",
            turkishDua = "10x Lâ ilâhe illallāhu vahdehû lâ şerîke leh... 7x Allāhümme ecirnâ mine'n-nâr. Salât-ı Münciye, Âyetü'l-Kürsî, 33'er tesbih, İsm-i A'zam ve Haşr Suresi (21-24).",
            meaning = "Sabah namazının feyizli tam tesbihatı, tehlilatı, istiğfarı ve aşr-ı şerifi."
        ),
        WorshipDefinition(
            id = "fajr_ezan_dua",
            title = "Sabah Ezanı Duası",
            period = TimePeriod.SABAH_IMSAK,
            category = WorshipCategory.DUA,
            description = "Ezanı dinleyip tekrar ettikten sonra Efendimiz'e (s.a.v.) vesile duası yapmak.",
            virtueOrHadith = "\"Ezanı işitince bu duayı okuyana kıyamet günü şefaatim helal olur.\" (Buhârî, Ezân 8)",
            arabicDua = "اللَّهُمَّ رَبَّ هَذِهِ الدَّعْوَةِ التَّامَّةِ ، وَالصَّلاَةِ الْقَائِمَةِ ، آتِ مُحَمَّدًا الْوَسِيلَةَ وَالْفَضِيلَةَ ، وَابْعَثْهُ مَقَامًا مَحْمُودًا الَّذِي وَعَدْتَهُ",
            turkishDua = "Allâhümme Rabbe hâzihi'd-da'veti't-tâmmeh, ve's-salâti'l-kâimeh, âti Muhammedenil-vesîlete ve'l-fadîlete veb'ashü makâmen mahmûdenillezî ve'adteh.",
            meaning = "Ey bu eksiksiz davetin ve kılınacak namazın Rabbi olan Allah'ım! Hz. Muhammed'e vesileyi ve yüksek dereceyi ver. O'nu vadettiğin Makâm-ı Mahmûd'a ulaştır."
        ),
        WorshipDefinition(
            id = "morning_adhkar",
            title = "Sabah Korunma Duası",
            period = TimePeriod.SABAH_IMSAK,
            category = WorshipCategory.DUA,
            description = "Sabah vakti şerlerden Allah'a sığınma ve afiyet duaları (3 İhlas, Felak, Nas, Ayetel Kürsi).",
            virtueOrHadith = "\"Kim sabahleyin 'Bismillahillezî lâ yedurru mea'smihî...' duasını 3 defa okursa ona hiçbir şey zarar veremez.\" (Ebû Dâvûd)",
            arabicDua = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            turkishDua = "Bismillâhillezî lâ yedurru mea'smihî şey'ün fi'l-ardı velâ fi's-semâi ve hüve's-Semîu'l-Alîm.",
            meaning = "İsmi sayesinde yerde ve gökte hiçbir şeyin zarar veremeyeceği Allah'ın adıyla. O, hakkıyla işiten ve bilendir."
        ),
        WorshipDefinition(
            id = "leave_home_dua",
            title = "Evden Çıkış Duası",
            period = TimePeriod.SABAH_IMSAK,
            category = WorshipCategory.DUA,
            description = "Evden çıkarken Allah'a tevekkül etmek ve korunma istemek.",
            virtueOrHadith = "\"Bu duayı okuyana melekler: 'Doğru yola iletildin, korundun ve şeytandan muhafaza edildin' derler.\" (Ebû Dâvûd, Edeb 103; Tirmizî)",
            arabicDua = "بِسْمِ اللَّهِ تَوَكَّلْتُ عَلَى اللَّهِ ، لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
            turkishDua = "Bismillâhi tevekkeltü alallâh, lâ havle velâ kuvvete illâ billâh.",
            meaning = "Allah'ın adıyla! Ben Allah'a tevekkül edip güvendim. Güç ve kuvvet ancak Yüce Allah'tandır."
        ),
        WorshipDefinition(
            id = "morning_quran",
            title = "Sabah Kur'an & Yasin",
            period = TimePeriod.SABAH_IMSAK,
            category = WorshipCategory.KURAN,
            description = "Güne Allah'ın kelamıyla başlamak. Günlük en az 1 sayfa veya Yâsîn-i Şerif tilaveti.",
            virtueOrHadith = "\"Sabah Kur'an okuyuşu şahitlidir (melekler ona şahitlik eder).\" (İsrâ Suresi, 78)",
            rakahsOrCount = "1 Sayfa veya Yâsîn Suresi"
        ),

        // ==========================================
        // 3. İŞRAK & KUŞLUK VAKTİ
        // ==========================================
        WorshipDefinition(
            id = "ishraq_prayer",
            title = "İşrak Namazı",
            period = TimePeriod.ISRAK_DUSLUK,
            category = WorshipCategory.NAFILE,
            description = "Güneş doğduktan 40-45 dakika sonra kerahat vakti çıkınca kılınan şükür namazı.",
            virtueOrHadith = "\"Kim sabah namazını cemaatle kılar, güneş doğana kadar Allah'ı zikreder, sonra iki rekat namaz kılarsa tam bir hac ve umre sevabı alır.\" (Tirmizî)",
            rakahsOrCount = "2 Rekat"
        ),
        WorshipDefinition(
            id = "duha_prayer",
            title = "Kuşluk (Duhâ) Namazı",
            period = TimePeriod.ISRAK_DUSLUK,
            category = WorshipCategory.NAFILE,
            description = "Güneşin yükselip sıcaklığının hissedildiği kuşluk vaktinde kılınan nafile namaz.",
            virtueOrHadith = "\"İnsanın her bir eklemi için her gün bir sadaka vermesi gerekir... Kuşluk vaktinde kılınan iki rekat namaz bunların hepsinin yerine geçer.\" (Müslim)",
            rakahsOrCount = "2 - 8 Rekat"
        ),
        WorshipDefinition(
            id = "vehicle_dua",
            title = "Binek / Vasıta Duası",
            period = TimePeriod.ISRAK_DUSLUK,
            category = WorshipCategory.DUA,
            description = "Arabaya, otobüse veya herhangi bir vasıtaya binerken yol selameti için dua etmek.",
            virtueOrHadith = "Peygamberimiz (s.a.v.) bineğe bindiğinde 3 tekbir getirir ve bu ayet-i kerime ile dua ederdi. (Müslim, Hac 425)",
            arabicDua = "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ وَإِنَّا إِلَى رَبِّنَا لَمُنْقَلِبُونَ",
            turkishDua = "Sübhânellezî sahhara lenâ hâzâ ve mâ künnâ lehû mukrinîn. Ve innâ ilâ Rabbinâ le-münkalibûn.",
            meaning = "Bunu bizim hizmetimize veren Allah'ın şanı ne yücedir! Yoksa bizim buna gücümüz yetmezdi. Şüphesiz biz Rabbimize döneceğiz."
        ),
        WorshipDefinition(
            id = "market_work_dua",
            title = "İşe & Çarşıya Giriş",
            period = TimePeriod.ISRAK_DUSLUK,
            category = WorshipCategory.DUA,
            description = "Çarşıya, pazara veya iş yerine girerken tevhid zikri getirmek.",
            virtueOrHadith = "\"Kim çarşıya girince bu duayı okursa Allah ona bir milyon sevap yazar, bir milyon günahını siler...\" (Tirmizî, Deavât 36)",
            arabicDua = "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ يُحْيِي وَيُمِيتُ وَهُوَ حَيٌّ لَا يَمُوتُ بِيَدِهِ الْخَيْرُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
            turkishDua = "Lâ ilâhe illallâhü vahdehû lâ şerîke leh, lehü'l-mülkü ve lehü'l-hamdü yuhyî ve yumît ve hüve hayyün lâ yemût bi-yedihi'l-hayr ve hüve alâ külli şey'in kadîr.",
            meaning = "Allah'tan başka ilah yoktur, O tektir, ortağı yoktur. Mülk O'nundur, hamd O'nadır. Yaşatır ve öldürür. O hiç ölmeyen Hayy'dır. Bütün hayır O'nun elindedir ve O her şeye kadirdir."
        ),
        WorshipDefinition(
            id = "mosque_enter_dua",
            title = "Camiye Giriş Duası",
            period = TimePeriod.ISRAK_DUSLUK,
            category = WorshipCategory.DUA,
            description = "Mescid ve camiye sağ ayakla girerken rahmet kapılarının açılması için dua etmek.",
            virtueOrHadith = "Peygamberimiz (s.a.v.): 'Biriniz mescide girdiğinde Peygamber'e salat ve selam getirsin, sonra bu duayı okusun' buyurdu. (Müslim, Salât 68)",
            arabicDua = "اللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ",
            turkishDua = "Allâhümmeftah lî ebvâbe rahmetik.",
            meaning = "Allah'ım! Bana rahmetinin kapılarını aç."
        ),
        WorshipDefinition(
            id = "mosque_exit_dua",
            title = "Camiden Çıkış Duası",
            period = TimePeriod.ISRAK_DUSLUK,
            category = WorshipCategory.DUA,
            description = "Camiden sol ayakla çıkarken Allah'ın lütuf ve ihsanını talep etmek.",
            virtueOrHadith = "Peygamberimiz (s.a.v.) mescidden çıkarken sol ayakla çıkar ve bu duayı okurdu. (Müslim, Müsâfirîn 68)",
            arabicDua = "اللَّهُمَّ إِنِّي أَسْأَلُكَ مِنْ فَضْلِكَ",
            turkishDua = "Allâhümme innî es'elüke min fadlik.",
            meaning = "Allah'ım! Senden lütuf, fazilet ve ikramını istiyorum."
        ),
        WorshipDefinition(
            id = "rizk_dua",
            title = "Rızık & Bereket Duası",
            period = TimePeriod.ISRAK_DUSLUK,
            category = WorshipCategory.DUA,
            description = "Faydalı ilim, helal ve temiz rızık, makbul ameller için dua etmek.",
            virtueOrHadith = "Peygamber Efendimiz (s.a.v.) sabah namazından sonra bu dua ile niyaz ederdi. (İbn Mâce, İkâme 32)",
            arabicDua = "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا ، وَرِزْقًا طَيِّبًا ، وَعَمَلًا مُتَقَبَّلًا",
            turkishDua = "Allâhümme innî es'elüke ılmen nâfian, ve rızkan tayyiben, ve amelen mütekabbelâ.",
            meaning = "Allah'ım! Senden faydalı ilim, helal ve temiz rızık ve katında kabul olunmuş amel istiyorum."
        ),
        WorshipDefinition(
            id = "daily_charity",
            title = "Günün Sadakası",
            period = TimePeriod.ISRAK_DUSLUK,
            category = WorshipCategory.SUNNET,
            description = "Maddi sadaka, bir muhtaca yardım veya bir kardeşine tebessüm edip güzel söz söylemek.",
            virtueOrHadith = "\"Kardeşinin yüzüne tebessüm etmen bir sadakadır.\" (Tirmizî, Birr 36)"
        ),

        // ==========================================
        // 4. ÖĞLE VAKTİ
        // ==========================================
        WorshipDefinition(
            id = "dhuhr_ezan_dua",
            title = "Öğle Ezanı Duası",
            period = TimePeriod.OGLE,
            category = WorshipCategory.DUA,
            description = "Öğle ezanını huşuyla dinleyip ardından vesile duasını okumak.",
            virtueOrHadith = "\"Ezan okunduğu vakit sema kapıları açılır ve yapılan dua kabul olunur.\" (Taberânî)",
            arabicDua = "اللَّهُمَّ رَبَّ هَذِهِ الدَّعْوَةِ التَّامَّةِ وَالصَّلاَةِ الْقَائِمَةِ آتِ مُحَمَّدًا الْوَسِيلَةَ وَالْفَضِيلَةَ وَابْعَثْهُ مَقَامًا مَحْمُودًا الَّذِي وَعَدْتَهُ",
            turkishDua = "Allâhümme Rabbe hâzihi'd-da'veti't-tâmmeh ve's-salâti'l-kâimeh, âti Muhammedenil-vesîlete ve'l-fadîleh veb'ashü makâmen mahmûdenillezî ve'adteh.",
            meaning = "Ey bu eksiksiz davetin ve kılınacak namazın Rabbi olan Allah'ım! Hz. Muhammed'e vesileyi ve yüksek makamı ver."
        ),
        WorshipDefinition(
            id = "dhuhr_first_sunnah",
            title = "Öğle İlk Sünneti",
            period = TimePeriod.OGLE,
            category = WorshipCategory.SUNNET,
            description = "Öğle ezanından sonra farzdan önce kılınan müekked sünnet.",
            virtueOrHadith = "\"Kim öğleden önce dört, öğleden sonra iki rekat sünnete devam ederse Allah onu cehenneme haram kılar.\" (Ebû Dâvûd)",
            rakahsOrCount = "4 Rekat"
        ),
        WorshipDefinition(
            id = "dhuhr_fard",
            title = "Öğle Namazı Farzı",
            period = TimePeriod.OGLE,
            category = WorshipCategory.FARZ,
            description = "Günün ortasındaki 4 rekatlık farz namaz.",
            virtueOrHadith = "\"Büyük günahlardan kaçınıldığı takdirde, beş vakit namaz aralarındaki günahlara kefarettir.\" (Müslim)",
            rakahsOrCount = "4 Rekat"
        ),
        WorshipDefinition(
            id = "dhuhr_last_sunnah",
            title = "Öğle Son Sünneti",
            period = TimePeriod.OGLE,
            category = WorshipCategory.SUNNET,
            description = "Öğle farzından hemen sonra kılınan 2 rekatlık müekked sünnet.",
            rakahsOrCount = "2 Rekat"
        ),
        WorshipDefinition(
            id = "dhuhr_tasbihat",
            title = "Öğle Namazı Tesbihatı",
            period = TimePeriod.OGLE,
            category = WorshipCategory.ZIKIR,
            description = "Farz sonrası istiğfar, salavatlar, Âyetü'l-Kürsî, 33'lük tesbihler ve Fetih Suresi Aşr-ı Şerifi.",
            virtueOrHadith = "\"Kim her namazın peşinden 33 Sübhanallah, 33 Elhamdülillah, 33 Allahu Ekber deyip 100'e tamamlarsa günahları bağışlanır.\" (Müslim)",
            rakahsOrCount = "Tesbihat",
            arabicDua = "سُبْحَانَ اللّٰهِ (٣٣) • اَلْحَمْدُ لِلّٰهِ (٣٣) • اَللّٰهُ أَكْبَرُ (٣٣)\n\nلَا إِلٰهَ إِلَّا اللّٰهُ وَحْدَهُ لاَ شَرِيكَ لَهُ...",
            turkishDua = "İstiğfar, Selam Duası, Salavât, Âyetü'l-Kürsî, 33-33-33 Tesbihler ve Fetih Suresi (27-29).",
            meaning = "Öğle namazı sünnet ve farzlarının ardından yapılan faziletli tesbihat."
        ),
        WorshipDefinition(
            id = "eating_before_dua",
            title = "Yemek Öncesi Dua",
            period = TimePeriod.OGLE,
            category = WorshipCategory.DUA,
            description = "Yemeğe başlarken besmele çekip sofraya bereket istemek.",
            virtueOrHadith = "\"Biriniz yemek yerken 'Bismillâh' desin. Unutursa 'Bismillâhi evvelehû ve âhirahû' desin.\" (Ebû Dâvûd, Et'ime 15)",
            arabicDua = "بِسْمِ اللَّهِ وَعَلَى بَرَكَةِ اللَّهِ",
            turkishDua = "Bismillâhi ve alâ berekâtillâh.",
            meaning = "Allah'ın ismiyle ve Allah'ın bereketi üzerine (yemeğe başlıyorum)."
        ),
        WorshipDefinition(
            id = "eating_after_dua",
            title = "Yemek Sonrası Dua",
            period = TimePeriod.OGLE,
            category = WorshipCategory.DUA,
            description = "Yemekten kalkarken yediren ve içiren Allah'a hamd etmek.",
            virtueOrHadith = "\"Yemekten sonra bu duayı okuyan kimseden Allah Teâlâ razı olur.\" (Tirmizî, Deavât 55)",
            arabicDua = "الْحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنَا وَسَقَانَا وَجَعَلَنَا مُسْلِمِينَ",
            turkishDua = "Elhamdü lillâhillezî et'amenâ ve sekânâ ve cealenâ müslimîn.",
            meaning = "Bizi doyuran, içiren ve bizi Müslüman kılan Allah'a hamdolsun."
        ),
        WorshipDefinition(
            id = "dhuhr_kaylule",
            title = "Kaylûle İstirahati",
            period = TimePeriod.OGLE,
            category = WorshipCategory.SUNNET,
            description = "Öğle vaktinde kısa bir süre (15-30 dk) dinlenmek. Gece ibadetine güç kazandırır.",
            virtueOrHadith = "\"Gündüz uykusuyla (kaylûle) gece ibadetine yardımcı olunuz.\" (İbn Mâce, Sıyâm 22)"
        ),

        // ==========================================
        // 5. İKİNDİ VAKTİ
        // ==========================================
        WorshipDefinition(
            id = "asr_ezan_dua",
            title = "İkindi Ezanı Duası",
            period = TimePeriod.IKINDI,
            category = WorshipCategory.DUA,
            description = "İkindi ezanını dinledikten sonra okunan dua.",
            virtueOrHadith = "\"Ezan ile kamet arasında yapılan dua geri çevrilmez.\" (Tirmizî, Salât 44)",
            arabicDua = "اللَّهُمَّ رَبَّ هَذِهِ الدَّعْوَةِ التَّامَّةِ وَالصَّلاَةِ الْقَائِمَةِ آتِ مُحَمَّدًا الْوَسِيلَةَ وَالْفَضِيلَةَ وَابْعَثْهُ مَقَامًا مَحْمُودًا الَّذِي وَعَدْتَهُ",
            turkishDua = "Allâhümme Rabbe hâzihi'd-da'veti't-tâmmeh ve's-salâti'l-kâimeh...",
            meaning = "Ey bu eksiksiz davetin ve kılınacak namazın Rabbi olan Allah'ım! Hz. Muhammed'e vesileyi ver."
        ),
        WorshipDefinition(
            id = "asr_sunnah",
            title = "İkindi Namazı Sünneti",
            period = TimePeriod.IKINDI,
            category = WorshipCategory.SUNNET,
            description = "İkindi farzından önce kılınan gayr-i müekked sünnet.",
            virtueOrHadith = "\"İkindi namazından önce dört rekat namaz kılan kimseye Allah rahmet etsin.\" (Tirmizî, Salât 301)",
            rakahsOrCount = "4 Rekat"
        ),
        WorshipDefinition(
            id = "asr_fard",
            title = "İkindi Namazı Farzı",
            period = TimePeriod.IKINDI,
            category = WorshipCategory.FARZ,
            description = "Kur'an'da özellikle vurgulanan 'orta namaz' (Salât-ı Vustâ).",
            virtueOrHadith = "\"İkindi namazını kaçıran kimse, sanki ailesini ve malını yitirmiş gibidir.\" (Buhârî, Mevâkît 14)",
            rakahsOrCount = "4 Rekat"
        ),
        WorshipDefinition(
            id = "asr_tasbihat",
            title = "İkindi Namazı Tesbihatı",
            period = TimePeriod.IKINDI,
            category = WorshipCategory.ZIKIR,
            description = "10 Tehlilât, 7 İstimdâd (Ecirnâ), Salât-ı Münciye, Âyetü'l-Kürsî, 33'lük tesbihler ve Nebe' Suresi Aşr-ı Şerifi.",
            virtueOrHadith = "\"İkindi namazının tesbihatı ve Nebe suresi tilaveti kulun günün nihayetinde manevi kalkanıdır.\"",
            rakahsOrCount = "Tesbihat",
            arabicDua = "لَا إِلٰهَ إِلَّا اللّٰهُ وَحْدَهُ لاَ شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ يُحْيِي وَيُمِيتُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ (١٠)\n\nاَللّٰهُمَّ أَجِرْنَا مِنَ النَّارِ (٧)\n\nسُبْحَانَ اللّٰهِ (٣٣) • اَلْحَمْدُ لِلّٰهِ (٣٣) • اَللّٰهُ أَكْبَرُ (٣٣)",
            turkishDua = "10x Lâ ilâhe illallāhu... 7x Allāhümme ecirnâ... Salât-ı Münciye, Âyetü'l-Kürsî, 33-33-33 Tesbihler ve Nebe Suresi (31-40).",
            meaning = "İkindi namazının tesbihatı, münacatı ve aşr-ı şerifi."
        ),
        WorshipDefinition(
            id = "distress_dua",
            title = "Sıkıntı & Keder Duası",
            period = TimePeriod.IKINDI,
            category = WorshipCategory.DUA,
            description = "Günün yorgunluğunda hüzün, keder ve bunalımdan kurtulma duası.",
            virtueOrHadith = "\"Bir Müslüman darlık anında Hz. Yunus'un duasıyla niyaz ederse Allah kabul buyurur.\" (Tirmizî, Deavât 81)",
            arabicDua = "لَا إِلَهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ ۞ اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْهَمِّ وَالْحَزَنِ",
            turkishDua = "Lâ ilâhe illâ ente sübhâneke innî küntü mine'z-zâlimîn. Allâhümme innî eûzü bike mine'l-hemmi ve'l-hazen.",
            meaning = "Senden başka ilah yoktur. Sen noksanlıklardan münezzehsin. Ben nefsime zulmedenlerden oldum. Allah'ım! Keder ve hüzünden Sana sığınırım."
        ),
        WorshipDefinition(
            id = "anger_whisper_dua",
            title = "Öfke & Vesvese Duası",
            period = TimePeriod.IKINDI,
            category = WorshipCategory.DUA,
            description = "Öfkelenince, vesvese veya kalbe daraltı gelince okunacak sığınma duası.",
            virtueOrHadith = "\"Öfkelenen kimse 'Eûzü billâhi mineşşeytânirracîm' derse öfkesi diner.\" (Buhârî, Edeb 76)",
            arabicDua = "أَعُوذُ بِاللَّهِ مِنَ الشَّيْطَانِ الرَّجِيمِ ، آمَنْتُ بِاللَّهِ وَرُسُلِهِ",
            turkishDua = "Eûzü billâhi mine'ş-şeytâni'r-racîm. Âmentü billâhi ve rusulih.",
            meaning = "Kovulmuş şeytanın şerrinden Allah'a sığınırım. Allah'a ve O'nun peygamberlerine iman ettim."
        ),
        WorshipDefinition(
            id = "evening_istighfar_adhkar",
            title = "İstiğfar & Nebe",
            period = TimePeriod.IKINDI,
            category = WorshipCategory.KURAN,
            description = "İkindi namazı sonrası Nebe (Amme) suresi tilaveti ve 100 defa Estağfirullah çekmek.",
            virtueOrHadith = "\"Günde yüz defa estağfirullah ve etûbü ileyh diyenin günahları affolunur.\" (Buhârî)",
            rakahsOrCount = "Nebe Suresi & 100 İstiğfar"
        ),

        // ==========================================
        // 6. AKŞAM VAKTİ
        // ==========================================
        WorshipDefinition(
            id = "maghrib_ezan_dua",
            title = "Akşam Ezanı Duası",
            period = TimePeriod.AKSAM,
            category = WorshipCategory.DUA,
            description = "Akşam ezanı okunurken geceyi karşılama ve bağışlanma duası.",
            virtueOrHadith = "Peygamberimiz (s.a.v.) akşam ezanı okunduğunda bu duayı yapmayı öğretmiştir. (Ebû Dâvûd, Salât 38)",
            arabicDua = "اللَّهُمَّ هَذَا إِقْبَالُ لَيْلِكَ ، وَإِدْبَارُ نَهَارِكَ ، وَأَصْوَاتُ دُعَاتِكَ ، فَاغْفِرْ لِي",
            turkishDua = "Allâhümme hâzâ ikbâlü leylike, ve idbâru nehârike, ve asvâtü duâtike, fağfir lî.",
            meaning = "Allah'ım! İşte bu Senin gecenin gelişi, gündüzünün gidişi ve davetçilerinin sesleridir. Beni bağışla."
        ),
        WorshipDefinition(
            id = "maghrib_fard",
            title = "Akşam Namazı Farzı",
            period = TimePeriod.AKSAM,
            category = WorshipCategory.FARZ,
            description = "Güneşin batışıyla başlayan akşam namazının farzı.",
            virtueOrHadith = "\"Ümmetim, akşam namazını kılmakta acele ettikleri sürece hayır üzeredirler.\" (Ebû Dâvûd)",
            rakahsOrCount = "3 Rekat"
        ),
        WorshipDefinition(
            id = "maghrib_sunnah",
            title = "Akşam Namazı Sünneti",
            period = TimePeriod.AKSAM,
            category = WorshipCategory.SUNNET,
            description = "Akşam farzının ardından kılınan 2 rekatlık müekked sünnet.",
            rakahsOrCount = "2 Rekat"
        ),
        WorshipDefinition(
            id = "maghrib_tasbihat",
            title = "Akşam Namazı Tesbihatı",
            period = TimePeriod.AKSAM,
            category = WorshipCategory.ZIKIR,
            description = "10 Tehlilât, 7 İstimdâd (Ecirnâ), Salât-ı Münciye, Âyetü'l-Kürsî, 33'lük tesbihler ve Haşr Suresi Aşr-ı Şerifi.",
            virtueOrHadith = "\"Kim akşam namazından sonra konuşmadan 7 defa 'Allahümme ecirnâ minen-nâr' derse o gece cehennemden korunur.\" (Ebû Dâvûd)",
            rakahsOrCount = "Tesbihat",
            arabicDua = "لَا إِلٰهَ إِلَّا اللّٰهُ وَحْدَهُ لاَ شَرِيكَ لَهُ... (١٠)\n\nاَللّٰهُمَّ أَجِرْنَا مِنَ النَّارِ (٧)\n\nسُبْحَانَ اللّٰهِ (٣٣)...",
            turkishDua = "İstiğfar, 10x Tehlilat, 7x Ecirnâ, Salât-ı Münciye, Âyetü'l-Kürsî, 33-33-33 Tesbihler ve Haşr Suresi (21-24).",
            meaning = "Akşam namazı farz ve sünnetinden sonra geceye girerken yapılan feyizli tesbihat."
        ),
        WorshipDefinition(
            id = "awwabin_prayer",
            title = "Evvâbîn Namazı",
            period = TimePeriod.AKSAM,
            category = WorshipCategory.NAFILE,
            description = "Akşam namazının sünnetinden sonra kılınan, Allah'a çokça yönelenlerin namazı.",
            virtueOrHadith = "\"Kim akşam namazından sonra altı rekat namaz kılarsa bu onun için on iki yıllık ibadete denk tutulur.\" (Tirmizî)",
            rakahsOrCount = "2 - 6 Rekat"
        ),
        WorshipDefinition(
            id = "evening_iftar_dua",
            title = "İftar & Oruç Açma",
            period = TimePeriod.AKSAM,
            category = WorshipCategory.DUA,
            description = "Ramazan veya nafile oruç açarken Hz. Peygamber'in (s.a.v.) okuduğu dua.",
            virtueOrHadith = "\"Oruçlunun iftar anındaki duası reddolunmaz.\" (İbn Mâce)",
            arabicDua = "اللَّهُمَّ لَكَ صُمْتُ وَبِكَ آمَنْتُ وَعَلَيْكَ تَوَكَّلْتُ وَعَلَى رِزْقِكَ أَفْطَرْتُ",
            turkishDua = "Allâhümme leke sumtü ve bike âmentü ve aleyke tevekkeltü ve alâ rızkıke eftartü.",
            meaning = "Allah'ım! Senin rızan için oruç tuttum, Sana inandım, Sana güvendim ve Senin rızkınla orucumu açtım."
        ),
        WorshipDefinition(
            id = "enter_home_dua",
            title = "Eve Giriş Duası",
            period = TimePeriod.AKSAM,
            category = WorshipCategory.DUA,
            description = "Eve girerken selam vermek ve bereket için dua etmek.",
            virtueOrHadith = "\"Kişi evine girerken ve yemek yerken Allah'ın adını anarsa şeytan: 'Burada size gecelemek de yok, yemek de yok' der.\" (Müslim, Eşribe 103)",
            arabicDua = "بِسْمِ اللَّهِ وَلَجْنَا ، وَبِسْمِ اللَّهِ خَرَجْنَا ، وَعَلَى اللَّهِ رَبِّنَا تَوَكَّلْنَا",
            turkishDua = "Bismillâhi velebnâ ve bismillâhi haracnâ ve alallâhi Rabbinâ tevekkelnâ.",
            meaning = "Allah'ın adıyla girdik, Allah'ın adıyla çıktık ve Rabbimiz olan Allah'a tevekkül ettik."
        ),
        WorshipDefinition(
            id = "evening_protection_dua",
            title = "Akşam Korunma Zikri",
            period = TimePeriod.AKSAM,
            category = WorshipCategory.DUA,
            description = "Akşam vaktinde geceyi selametle geçirmek için yapılan zikir.",
            virtueOrHadith = "Peygamberimiz (s.a.v.) akşam olunca bu zikri söylerdi. (Müslim, Zikir 74)",
            arabicDua = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ ، وَالْحَمْدُ لِلَّهِ لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ",
            turkishDua = "Emsaynâ ve emse'l-mülkü lillâh, ve'l-hamdü lillâh, lâ ilâhe illallâhü vahdehû lâ şerîke leh.",
            meaning = "Akşama erdik, mülk de Allah'ın olarak akşama erdi. Hamd Allah'a mahsustur. Allah'tan başka hiçbir ilah yoktur."
        ),
        WorshipDefinition(
            id = "silai_rahim",
            title = "Sıla-i Rahim & Aile",
            period = TimePeriod.AKSAM,
            category = WorshipCategory.SUNNET,
            description = "Anne-baba, eş-çocuk ve akrabaları aramak, hal hatır sormak, gönül almak.",
            virtueOrHadith = "\"Rızkının genişletilmesini ve ömrünün uzatılmasını isteyen kimse akrabasını kollayıp gözetsin.\" (Buhârî, Edeb 12)"
        ),

        // ==========================================
        // 7. YATSI & GECE VAKTİ
        // ==========================================
        WorshipDefinition(
            id = "isha_ezan_dua",
            title = "Yatsı Ezanı Duası",
            period = TimePeriod.YATSI_GECE,
            category = WorshipCategory.DUA,
            description = "Yatsı ezanını dinleyip ardından vesile duasını okumak.",
            virtueOrHadith = "\"Ezanı işittiğiniz zaman müezzinin dediğini aynen söyleyiniz...\" (Müslim, Salât 11)",
            arabicDua = "اللَّهُمَّ رَبَّ هَذِهِ الدَّعْوَةِ التَّامَّةِ وَالصَّلاَةِ الْقَائِمَةِ آتِ مُحَمَّدًا الْوَسِيلَةَ وَالْفَضِيلَةَ وَابْعَثْهُ مَقَامًا مَحْمُودًا الَّذِي وَعَدْتَهُ",
            turkishDua = "Allâhümme Rabbe hâzihi'd-da'veti't-tâmmeh ve's-salâti'l-kâimeh, âti Muhammedenil-vesîlete ve'l-fadîleh...",
            meaning = "Ey bu eksiksiz davetin ve kılınacak namazın Rabbi olan Allah'ım! Hz. Muhammed'e vesileyi ver."
        ),
        WorshipDefinition(
            id = "isha_first_sunnah",
            title = "Yatsı İlk Sünneti",
            period = TimePeriod.YATSI_GECE,
            category = WorshipCategory.SUNNET,
            description = "Yatsı namazı farzından önce kılınan gayr-i müekked sünnet.",
            rakahsOrCount = "4 Rekat"
        ),
        WorshipDefinition(
            id = "isha_fard",
            title = "Yatsı Namazı Farzı",
            period = TimePeriod.YATSI_GECE,
            category = WorshipCategory.FARZ,
            description = "Günün son farz namazı.",
            virtueOrHadith = "\"Yatsı namazını cemaatle kılan kimse, gecenin yarısını namazla geçirmiş gibi olur.\" (Müslim, Mesâcid 260)",
            rakahsOrCount = "4 Rekat"
        ),
        WorshipDefinition(
            id = "isha_last_sunnah",
            title = "Yatsı Son Sünneti",
            period = TimePeriod.YATSI_GECE,
            category = WorshipCategory.SUNNET,
            description = "Yatsı farzından sonra kılınan 2 rekat müekked sünnet.",
            rakahsOrCount = "2 Rekat"
        ),
        WorshipDefinition(
            id = "isha_tasbihat",
            title = "Yatsı Namazı Tesbihatı",
            period = TimePeriod.YATSI_GECE,
            category = WorshipCategory.ZIKIR,
            description = "Farz sonrası istiğfar, salavatlar, Âyetü'l-Kürsî, 33'lük tesbihler ve Âmenerresûlü Aşr-ı Şerifi.",
            virtueOrHadith = "\"Kim geceleyin Bakara suresinin son iki ayetini okursa bu ona kâfi gelir.\" (Buhârî)",
            rakahsOrCount = "Tesbihat",
            arabicDua = "سُبْحَانَ اللّٰهِ (٣٣) • اَلْحَمْدُ لِلّٰهِ (٣٣) • اَللّٰهُ أَكْبَرُ (٣٣)\n\nاٰمَنَ الرَّسُولُ بِمَا أُنْزِلَ إِلَيْهِ مِنْ رَبِّهِ...",
            turkishDua = "İstiğfar, Selam, Salavât, Âyetü'l-Kürsî, 33-33-33 Tesbihler ve Âmenerresûlü Aşr-ı Şerifi.",
            meaning = "Yatsı namazının ardından geceyi nurlarla ve meleklerin korumasıyla kapatan tesbihat."
        ),
        WorshipDefinition(
            id = "tarawih_prayer",
            title = "Teravih Namazı",
            period = TimePeriod.YATSI_GECE,
            category = WorshipCategory.RAMAZAN,
            description = "Ramazan gecelerinde yatsıdan sonra vitirden önce cemaatle veya tek başına kılınan 20 rekat sünnet.",
            virtueOrHadith = "\"Kim inanarak ve sevabını Allah'tan umarak Ramazan gecelerini ihya ederse geçmiş günahları bağışlanır.\" (Buhârî, Terâvîh 1)",
            rakahsOrCount = "20 Rekat",
            isRamadanOnly = true
        ),
        WorshipDefinition(
            id = "witr_prayer",
            title = "Vitir Vacip Namazı",
            period = TimePeriod.YATSI_GECE,
            category = WorshipCategory.FARZ,
            description = "3. rekatında Kunut duaları okunan vacip namaz.",
            virtueOrHadith = "\"Allah tektir, teki sever. Ey Kur'an ehli! Siz de vitir namazını kılınız!\" (Ebû Dâvûd, Vitir 1)",
            rakahsOrCount = "3 Rekat (Kunut duaları ile)"
        ),
        WorshipDefinition(
            id = "mulk_surah",
            title = "Mülk Suresi Tilaveti",
            period = TimePeriod.YATSI_GECE,
            category = WorshipCategory.KURAN,
            description = "Uyumadan önce Mülk suresini okumak kabir azabından koruyucudur.",
            virtueOrHadith = "\"Kur'an'da otuz ayetlik bir sure vardır ki, okuyan kimseye bağışlanıncaya kadar şefaat eder. O 'Tebârekellezî biyedihil-mülk' suresidir.\" (Tirmizî)",
            rakahsOrCount = "Mülk Suresi (30 Ayet)"
        ),
        WorshipDefinition(
            id = "sleep_dua_muhasebe",
            title = "Uyku Öncesi Dua",
            period = TimePeriod.YATSI_GECE,
            category = WorshipCategory.DUA,
            description = "Günün muhasebesini yapmak, abdestli yatmak, sağ tarafa dönüp 3 İhlas, Felak, Nas okuyup uyku duası etmek.",
            virtueOrHadith = "\"Kim yatağına girdiğinde bu duayı okur da o gece vefat ederse İslam fıtratı üzere vefat etmiş olur.\" (Buhârî, Deavât 7; Müslim)",
            arabicDua = "بِاسْمِكَ رَبِّي وَضَعْتُ جَنْبِي وَبِكَ أَرْفَعُهُ ، فَإِنْ أَمْسَكْتَ نَفْسِي فَارْحَمْهَا ، وَإِنْ أَرْسَلْتَهَا فَاحْفَظْهَا بِمَا تَحْفَظُ بِهِ عِبَادَكَ الصَّالِحِينَ",
            turkishDua = "Bismike Rabbî vada'tü cenbî ve bike erfeuh, fe in emsekte nefsî ferhamhâ, ve in erseltehâ fahfazhâ bimâ tahfezu bihî ibâdeke's-sâlihîn.",
            meaning = "Rabbim! Senin isminle yanımı yere koydum ve Senin yardımınla kaldırırım. Eğer canımı alırsan ona merhamet et; tekrar yaşatırsan salih kullarını koruduğun gibi onu da muhafaza eyle."
        ),

        // ==========================================
        // 8. GÜN BOYU VE GENEL DUALAR
        // ==========================================
        WorshipDefinition(
            id = "parents_dua",
            title = "Anne-Baba Duası",
            period = TimePeriod.GUN_BOYU,
            category = WorshipCategory.DUA,
            description = "Anne-baba ve tüm inananların affı ve rahmeti için Kur'an duası.",
            virtueOrHadith = "\"Rabbim! Onlar beni küçükken nasıl sevgi ve şefkatle büyüttülerse, Sen de onlara öyle merhamet eyle.\" (İsrâ Suresi, 24)",
            arabicDua = "رَبَّنَا اغْفِرْ لِي وَلِوَالِدَيَّ وَلِلْمُؤْمِنِينَ يَوْمَ يَقُومُ الْحِسَابُ ۞ رَبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا",
            turkishDua = "Rabbenâğfir lî ve li-vâlideyye ve lil-mü'minîne yevme yekûmü'l-hisâb. Rabbi'rhamhümâ kemâ rabbeyânî sagîrâ.",
            meaning = "Rabbimiz! Hesabın görüleceği günde beni, anne-babamı ve bütün inananları bağışla. Rabbim! Onlar beni küçükken nasıl terbiye edip büyüttülerse Sen de onlara merhamet eyle."
        ),
        WorshipDefinition(
            id = "debt_relief_dua",
            title = "Borçtan Kurtulma Duası",
            period = TimePeriod.GUN_BOYU,
            category = WorshipCategory.DUA,
            description = "Maddi darlık, geçim kaygısı ve borçlardan kurtulmak için dua.",
            virtueOrHadith = "\"Üzerinde dağ kadar borç olsa dahi bu duaya devam edersen Allah borcunu ödetir.\" (Tirmizî, Deavât 111)",
            arabicDua = "اللَّهُمَّ اكْفِنِي بِحَلَالِكَ عَنْ حَرَامِكَ ، وَأَغْنِنِي بِفَضْلِكَ عَمَّنْ سِوَاكَ",
            turkishDua = "Allâhümmekfinî bi-helâlike an harâmik, ve ağninî bi-fadlike ammen sivâk.",
            meaning = "Allah'ım! Helal rızıklarınla beni haramlardan koru, yetindir; ve lütfunla beni Senden başkasına muhtaç etme."
        ),
        WorshipDefinition(
            id = "evil_eye_dua",
            title = "Nazar & Şifa Duası",
            period = TimePeriod.GUN_BOYU,
            category = WorshipCategory.DUA,
            description = "Kem gözlerden, nazardan ve her türlü zararlı şerden korunma duası.",
            virtueOrHadith = "Peygamber Efendimiz (s.a.v.) torunları Hz. Hasan ve Hz. Hüseyin'i nazardan korumak için bu dua ile okurdu. (Buhârî, Enbiyâ 10)",
            arabicDua = "أُعِيذُكُمْ بِكَلِمَاتِ اللَّهِ التَّامَّةِ مِنْ كُلِّ شَيْطَانٍ وَهَامَّةٍ وَمِنْ كُلِّ عَيْنٍ لَامَّةٍ",
            turkishDua = "Uîzüküm bi-kelimâtillâhi't-tâmmeti min külli şeytânin ve hâmmetin ve min külli aynin lâmmeh.",
            meaning = "Sizi her türlü şeytandan, zararlı haşerattan ve kem gözlerden Allah'ın eksiksiz kelimelerine emanet eder, O'na sığındırırım."
        ),
        WorshipDefinition(
            id = "good_manners_dua",
            title = "Güzel Ahlak Duası",
            period = TimePeriod.GUN_BOYU,
            category = WorshipCategory.DUA,
            description = "Kalp temizliği, sabır ve ahlak güzelliği için dua.",
            virtueOrHadith = "\"Müminin mizanında en ağır basacak amel güzel ahlaktır.\" (Tirmizî, Birr 61)",
            arabicDua = "اللَّهُمَّ اهْدِنِي لِأَحْسَنِ الْأَخْلَاقِ لَا يَهْدِي لِأَحْسَنِهَا إِلَّا أَنْتَ",
            turkishDua = "Allâhümmehdinî li-ahseni'l-ahlâk, lâ yehdî li-ahsenihâ illâ ente.",
            meaning = "Allah'ım! Beni ahlakın en güzeline ilet; zira en güzeline ancak Sen iletirsin."
        ),
        WorshipDefinition(
            id = "faith_steadfast_dua",
            title = "Hidayet & Sebat Duası",
            period = TimePeriod.GUN_BOYU,
            category = WorshipCategory.DUA,
            description = "Kalbin hak yolda sabit kalması ve son nefeste iman selameti için dua.",
            virtueOrHadith = "Peygamber Efendimiz'in (s.a.v.) en çok yaptığı dualardan biri buydu. (Tirmizî, Deavât 89)",
            arabicDua = "يَا مُقَلِّبَ الْقُلُوبِ ثَبِّتْ قَلْبِي عَلَى دِينِكَ",
            turkishDua = "Yâ mukallibe'l-kulûb! Sebbit kalbî alâ dînik.",
            meaning = "Ey kalpleri halden hale çeviren Allah'ım! Kalbimi dinin ve rızan üzere sabit kıl."
        ),
        WorshipDefinition(
            id = "daily_gratitude_dua",
            title = "Günün Şükür Duası",
            period = TimePeriod.GUN_BOYU,
            category = WorshipCategory.DUA,
            description = "Günün bütün nimetlerine karşı şükür borcunu eda etme duası.",
            virtueOrHadith = "\"Kim sabahleyin veya akşamleyin bu duayı okursa o günün/gecenin şükrünü eda etmiş olur.\" (Ebû Dâvûd, Edeb 101)",
            arabicDua = "اللَّهُمَّ مَا أَصْبَحَ بِي مِنْ نِعْمَةٍ أَوْ بِأَحَدٍ مِنْ خَلْقِكَ فَمِنْكَ وَحْدَكَ لَا شَرِيكَ لَكَ فَلَكَ الْحَمْدُ وَلَكَ الشُّكْرُ",
            turkishDua = "Allâhümme mâ esbaha bî min ni'metin ev bi-ehadin min halkıke fe-minke vahdeke lâ şerîke lek, fe-leke'l-hamdü ve leke'ş-şükr.",
            meaning = "Allah'ım! Bana veya yarattıklarından herhangi birine ulaşan her nimet yalnızca Sendedir. Senin ortağın yoktur. Hamd Sana mahsustur, şükür Sana'dır."
        ),
        WorshipDefinition(
            id = "exam_mind_dua",
            title = "Zihin Açıklığı Duası",
            period = TimePeriod.GUN_BOYU,
            category = WorshipCategory.DUA,
            description = "İşlerde kolaylık, zihin berraklığı ve işlerin rast gitmesi için dua.",
            virtueOrHadith = "\"Rabbim! Göğsüme ferahlık ver, işimi bana kolaylaştır...\" (Tâhâ Suresi, 25-28)",
            arabicDua = "رَبِّ اشْرَحْ لِي صَدْرِي وَيَسِّرْ لِي أَمْرِي ۞ اللَّهُمَّ لَا سَهْلَ إِلَّا مَا جَعَلْتَهُ سَهْلًا",
            turkishDua = "Rabbişrah lî sadrî ve yessir lî emrî. Allâhümme lâ sehle illâ mâ cealtehû sehlâ.",
            meaning = "Rabbim! Göğsüme ferahlık ver, işimi kolaylaştır. Allah'ım! Senin kolay kıldığından başka hiçbir kolaylık yoktur."
        ),

        // ==========================================
        // 9. RAMAZAN AYI ÖZEL İBADETLERİ
        // ==========================================
        WorshipDefinition(
            id = "ramadan_mukabele",
            title = "Günlük Mukabele",
            period = TimePeriod.GUN_BOYU,
            category = WorshipCategory.RAMAZAN,
            description = "Cebrail (a.s.) ile Peygamber Efendimiz'in Kuran'ı karşılıklı okuma sünneti.",
            virtueOrHadith = "\"Kur'an okuyunuz; çünkü o kıyamet gününde ehline şefaatçi olarak gelecektir.\" (Müslim)",
            rakahsOrCount = "Günde 1 Cüz (20 Sayfa)",
            isRamadanOnly = true
        ),
        WorshipDefinition(
            id = "ramadan_fitre_zakat",
            title = "Sadaka-i Fıtr & Zekat",
            period = TimePeriod.GUN_BOYU,
            category = WorshipCategory.RAMAZAN,
            description = "Bayramdan önce fakir ve muhtaçlara fıtır sadakasını ulaştırmak.",
            virtueOrHadith = "\"Resulullah (s.a.v.) fıtır sadakasını oruçluyu lüzumsuz sözlerden temizleyici ve fakirlere yiyecek olarak farz kıldı.\" (Ebû Dâvûd)",
            isRamadanOnly = true
        ),
        WorshipDefinition(
            id = "ramadan_qadr_dua",
            title = "Kadir Gecesi Duası",
            period = TimePeriod.TEHECCUD_SEHER,
            category = WorshipCategory.RAMAZAN,
            description = "Bin aydan daha hayırlı Kadir gecesini arama ve affolunma duası.",
            virtueOrHadith = "Hz. Aişe validemiz sordu: 'Kadir gecesine rastlarsam ne diyeyim?' Efendimiz: 'Allahümme inneke afuvvün tühibbül afve fa'fu annî' de buyurdu.",
            arabicDua = "اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي",
            turkishDua = "Allâhümme inneke afüvvün tuhibbü'l-afve fa'fü annî.",
            meaning = "Allah'ım! Sen çok affedicisin, affetmeyi seversin, beni de bağışla.",
            isRamadanOnly = true
        ),

        // ==========================================
        // 10. CUMA GÜNÜ ÖZEL İBADETLERİ (Yeşil Temalı)
        // ==========================================
        WorshipDefinition(
            id = "friday_salawat_100",
            title = "Cuma Salavat & Selam",
            period = TimePeriod.GUN_BOYU,
            category = WorshipCategory.OZEL_GUN,
            description = "Cuma gününün bereketi ve nuru için Peygamber Efendimiz'e (s.a.v.) bolca salat ve selam getirmek.",
            virtueOrHadith = "\"Günlerinizin en faziletlisi Cuma günüdür... O günde bana çok salavat getirin; zira salavatınız bana arz olunur.\" (Ebû Dâvûd)",
            arabicDua = "اللَّهُمَّ صَلِّ عَلَى سَيِّدِنَا مُحَمَّدٍ وَعَلَى آلِ سَيِّدِنَا مُحَمَّدٍ",
            turkishDua = "Allâhümme salli alâ seyyidinâ Muhammedin ve alâ âli seyyidinâ Muhammed.",
            rakahsOrCount = "En az 100 Salavat",
            isFridayOnly = true,
            daySpecificType = DaySpecificType.FRIDAY,
            dayBadge = "Cuma Gününe Özel"
        ),
        WorshipDefinition(
            id = "friday_prayer",
            title = "Cuma Namazı & Gusül",
            period = TimePeriod.OGLE,
            category = WorshipCategory.FARZ,
            description = "Müminlerin haftalık bayramı olan Cuma namazı, boy abdesti, güzel koku sürünmek ve cemaatle buluşmak.",
            virtueOrHadith = "\"Üzerine güneşin doğduğu en hayırlı gün Cuma günüdür; Âdem o gün yaratıldı, o gün cennete konuldu ve o gün cennetten çıkarıldı.\" (Müslim)",
            rakahsOrCount = "2 Rekat Farz + Sünnetler",
            isFridayOnly = true,
            daySpecificType = DaySpecificType.FRIDAY,
            dayBadge = "Cuma Gününe Özel"
        ),
        WorshipDefinition(
            id = "friday_kahf_surah",
            title = "Kehf Suresi Tilaveti",
            period = TimePeriod.GUN_BOYU,
            category = WorshipCategory.KURAN,
            description = "Cuma gecesinden akşam ezanına kadar Kehf suresini baştan sona tilavet etmek.",
            virtueOrHadith = "\"Kim Cuma günü Kehf suresini okursa, iki Cuma arası onun için nurla aydınlatılır.\" (Hâkim)",
            rakahsOrCount = "Kehf Suresi (110 Ayet)",
            isFridayOnly = true,
            daySpecificType = DaySpecificType.FRIDAY,
            dayBadge = "Cuma Gününe Özel"
        ),
        WorshipDefinition(
            id = "friday_icabet_dua",
            title = "Cuma İcabet Duası",
            period = TimePeriod.IKINDI,
            category = WorshipCategory.DUA,
            description = "Cuma günü duaların mutlaka kabul edildiği 'İcabet Saati'ni ikindi ile akşam arası aramak ve yalvarmak.",
            virtueOrHadith = "\"Cuma gününde öyle bir vakit vardır ki, müslüman bir kul o vakte rastlayıp Allah'tan bir şey dilerse, Allah ona dilediğini mutlaka verir.\" (Buhârî, Cum'a 37)",
            arabicDua = "اللَّهُمَّ إِنِّي أَسْأَلُكَ مِنْ خَيْرِ مَا سَأَلَكَ مِنْهُ نَبِيُّكَ مُحَمَّدٌ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ",
            turkishDua = "Allâhümme innî es'elüke min hayri mâ seeleke minhü nebiyyüke Muhammedün sallallâhu aleyhi ve sellem.",
            meaning = "Allah'ım! Peygamberin Muhammed'in (s.a.v.) Senden istediği bütün hayırları ben de Senden istiyorum.",
            isFridayOnly = true,
            daySpecificType = DaySpecificType.FRIDAY,
            dayBadge = "Cuma Gününe Özel"
        ),

        // ==========================================
        // 11. PERŞEMBE GÜNÜ ÖZEL İBADETLERİ (Kehribar/Altın Temalı)
        // ==========================================
        WorshipDefinition(
            id = "thursday_fast",
            title = "Perşembe Sünnet Orucu",
            period = TimePeriod.TEHECCUD_SEHER,
            category = WorshipCategory.SUNNET,
            description = "Perşembe günleri ameller Allah Teâlâ'ya arz olunur. Sahur yapıp niyet ederek oruçlu olmak müstehaptır.",
            virtueOrHadith = "\"Ameller Pazartesi ve Perşembe günleri Allah'a arz olunur. Ben amelimin oruçlu iken arz olunmasını severim.\" (Tirmizî, Savm 44)",
            rakahsOrCount = "Sünnet Oruç",
            isThursdayOnly = true,
            daySpecificType = DaySpecificType.THURSDAY,
            dayBadge = "Perşembe Gününe Özel"
        ),
        WorshipDefinition(
            id = "thursday_cuma_gecesi",
            title = "Cuma Gecesi İhyası",
            period = TimePeriod.YATSI_GECE,
            category = WorshipCategory.DUA,
            description = "Güneşin batmasıyla Cuma gecesi başlar. Bu mübarek geceyi salavat, dua ve tevbe ile ihya etmek sünnettir.",
            virtueOrHadith = "\"Perşembe akşamı güneş batınca melekler ellerinde gümüş divitlerle yeryüzüne iner ve Cuma gecesi salavat getirenleri yazarlar.\" (Deylemî)",
            rakahsOrCount = "100 Salavat & Dua",
            isThursdayOnly = true,
            daySpecificType = DaySpecificType.THURSDAY,
            dayBadge = "Perşembe Akşamına Özel"
        ),
        WorshipDefinition(
            id = "thursday_yasin",
            title = "Perşembe Yasin Tilaveti",
            period = TimePeriod.AKSAM,
            category = WorshipCategory.KURAN,
            description = "Cuma gecesini karşılarken akşam veya yatsı namazından sonra Yasin suresi okumak geçmişlerin ruhuna hediyedir.",
            virtueOrHadith = "\"Kim Cuma gecesi Yâsîn suresini okursa, günahları bağışlanmış olarak sabahlar.\" (Beyhakî)",
            rakahsOrCount = "Yâsîn Suresi",
            isThursdayOnly = true,
            daySpecificType = DaySpecificType.THURSDAY,
            dayBadge = "Perşembe Akşamına Özel"
        ),

        // ==========================================
        // 12. PAZARTESİ GÜNÜ ÖZEL İBADETLERİ (Gök Mavisi / İndigo Temalı)
        // ==========================================
        WorshipDefinition(
            id = "monday_fast",
            title = "Pazartesi Sünnet Orucu",
            period = TimePeriod.TEHECCUD_SEHER,
            category = WorshipCategory.SUNNET,
            description = "Peygamber Efendimiz'in (s.a.v.) dünyaya teşrif ettiği ve vahiy aldığı kutlu günün sünnet orucu.",
            virtueOrHadith = "Resûlullah'a (s.a.v.) Pazartesi günü tutulan oruç sorulduğunda: 'O gün benim doğduğum ve bana vahyin indirildiği gündür' buyurdu. (Müslim, Sıyâm 197)",
            rakahsOrCount = "Sünnet Oruç",
            isMondayOnly = true,
            daySpecificType = DaySpecificType.MONDAY,
            dayBadge = "Pazartesi Gününe Özel"
        ),
        WorshipDefinition(
            id = "monday_amel_arz",
            title = "Pazartesi Amel Arzı",
            period = TimePeriod.GUN_BOYU,
            category = WorshipCategory.OZEL_GUN,
            description = "Pazartesi günü haftanın ilk amel arz günüdür. Gün boyu Efendimiz'e salavat getirmek ve hayırla meşgul olmak tavsiye edilir.",
            virtueOrHadith = "\"Cennet kapıları Pazartesi ve Perşembe günleri açılır ve Allah'a şirk koşmayan her kula mağfiret olunur.\" (Müslim, Birr 35)",
            rakahsOrCount = "100 Salavat",
            isMondayOnly = true,
            daySpecificType = DaySpecificType.MONDAY,
            dayBadge = "Pazartesi Gününe Özel"
        ),
        WorshipDefinition(
            id = "monday_duha_istighfar",
            title = "Pazartesi Şükür & İstiğfar",
            period = TimePeriod.ISRAK_DUSLUK,
            category = WorshipCategory.DUA,
            description = "Yeni bir hayır haftasına başlarken Allah'a hamd etmek, istiğfar getirmek ve bereket istemek.",
            virtueOrHadith = "\"Ey Rabbimiz! Bize dünyada da iyilik ver, ahirette de iyilik ver ve bizi cehennem azabından koru.\" (Bakara, 201)",
            arabicDua = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            turkishDua = "Rabbenâ âtinâ fi'd-dünyâ haseneten ve fi'l-âhirati haseneten ve kınâ azâbe'n-nâr.",
            isMondayOnly = true,
            daySpecificType = DaySpecificType.MONDAY,
            dayBadge = "Pazartesi Gününe Özel"
        ),

        // ==========================================
        // 13. EYYÂM-I BÎZ (HİCRİ 13, 14, 15) ÖZEL İBADETLERİ
        // ==========================================
        WorshipDefinition(
            id = "eyyam_biz_fast",
            title = "Eyyâm-ı Bîz Orucu",
            period = TimePeriod.TEHECCUD_SEHER,
            category = WorshipCategory.SUNNET,
            description = "Her Hicri ayın 13, 14 ve 15. dolunay günlerinde tutulan ve bütün yılı oruçlu geçirmiş gibi sevap kazandıran sünnet oruç.",
            virtueOrHadith = "\"Her aydan üç gün (13, 14, 15) oruç tutmak, bütün seneyi oruçlu geçirmek gibidir.\" (Buhârî, Savm 56)",
            rakahsOrCount = "Aydınlık Gün Orucu",
            isWhiteDaysOnly = true,
            daySpecificType = DaySpecificType.SPECIAL_DAY,
            dayBadge = "Aydınlık Gün (Eyyâm-ı Bîz)"
        )
    )

    val defaultDhikrs = listOf(
        DhikrDefinition(
            key = "subhanallah",
            title = "Sübhânallâh",
            category = "Temel Tesbihat",
            arabic = "سُبْحَانَ اللَّهِ",
            turkish = "Sübhânallâh",
            meaning = "Allah her türlü eksiklik ve noksanlıktan münezzehtir, pâktır.",
            virtue = "Farz namaz tesbihatlarının ilk rüknüdür. Günde 100 defa söyleyenin günahları deniz köpüğü kadar da olsa silinir.",
            target = 33
        ),
        DhikrDefinition(
            key = "alhamdulillah",
            title = "Elhamdülillâh",
            category = "Temel Tesbihat",
            arabic = "الْحَمْدُ لِلَّهِ",
            turkish = "Elhamdülillâh",
            meaning = "Bütün övgüler, şükürler ve hamdler yalnızca Allah'a mahsustur.",
            virtue = "\"Elhamdülillah mizanı doldurur.\" (Müslim). Nimetlerin artmasına ve şükrün ifasına vesiledir.",
            target = 33
        ),
        DhikrDefinition(
            key = "allahu_akbar",
            title = "Allâhu Ekber",
            category = "Temel Tesbihat",
            arabic = "اللَّهُ أَكْبَرُ",
            turkish = "Allâhu Ekber",
            meaning = "Allah her şeyden en büyüktür, yüceler yücesidir.",
            virtue = "Gökleri ve yeri aşan büyüklüğü ikrar etmektir. Namazların ve ibadetlerin tacıdır.",
            target = 33
        ),
        DhikrDefinition(
            key = "la_ilahe_illallah",
            title = "Lâ İlâhe İllallâh",
            category = "Tevhid & İman",
            arabic = "لَا إِلَهَ إِلَّا اللَّهُ",
            turkish = "Lâ ilâhe illallâh",
            meaning = "Allah'tan başka hiçbir ilah, sığınak ve mabut yoktur.",
            virtue = "\"Zikrin en faziletlisi 'Lâ ilâhe illallâh'tır.\" (Tirmizî). İmanı tazeleyen en yüce kelimedir.",
            target = 100
        ),
        DhikrDefinition(
            key = "salawat",
            title = "Salavât-ı Şerîfe",
            category = "Salavatlar",
            arabic = "اللَّهُمَّ صَلِّ عَلَى سَيِّدِنَا مُحَمَّدٍ وَعَلَى آلِ سَيِّدِنَا مُحَمَّدٍ",
            turkish = "Allâhümme salli alâ seyyidinâ Muhammedin ve alâ âli seyyidinâ Muhammed.",
            meaning = "Allah'ım! Efendimiz Hz. Muhammed'e ve onun âline rahmet, bereket ve selam eyle.",
            virtue = "\"Bana bir salavat getirene Allah on rahmet eder, on günahını siler, on derece yükseltir.\" (Nesâî)",
            target = 100
        ),
        DhikrDefinition(
            key = "istighfar",
            title = "Estağfirullâh el-Azîm",
            category = "İstiğfar & Tevbe",
            arabic = "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ وَأَتُوبُ إِلَيْهِ",
            turkish = "Estağfirullâhe'l-Azîme ve etûbü ileyh.",
            meaning = "Yüce ve Azim olan Allah'tan bağışlanma diler ve günahlarıma tevbe ederim.",
            virtue = "\"Kim istiğfara devam ederse Allah ona her darlıktan bir çıkış, her kederden bir ferahlık verir ve ummadığı yerden rızıklandırır.\" (Ebû Dâvûd)",
            target = 100
        ),
        DhikrDefinition(
            key = "seyyidul_istighfar",
            title = "Seyyidü'l İstiğfâr (İstiğfarın Efendisi)",
            category = "İstiğfar & Tevbe",
            arabic = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ ، خَلَقْتَنِي وَأَنَا عَبْدُكَ ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            turkish = "Allâhümme ente Rabbî lâ ilâhe illâ ente, halaktenî ve ene abdüke, ve ene alâ ahdike ve va'dike mesteta't, eûzü bike min şerri mâ sana't, ebûü leke bi-ni'metike aleyye ve ebûü bi-zenbî fağfir lî fe-innehû lâ yağfiru'z-zünûbe illâ ente.",
            meaning = "Allah'ım! Sen benim Rabbimsin, Senden başka ilah yoktur. Beni Sen yarattın ve ben Senin kulunum. Gücüm yettiğince Sana verdiğim ahde ve vaade bağlıyım...",
            virtue = "\"Kim bu duayı inanarak gündüz okur da akşamdan önce ölürse cennetlik olur. Gece okur da sabaha çıkmadan ölürse yine cennetlik olur.\" (Buhârî)",
            target = 1
        ),
        DhikrDefinition(
            key = "subhanallahi_ve_bihamdihi",
            title = "Sübhanallâhi ve bi-Hamdihî",
            category = "Temel Tesbihat",
            arabic = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
            turkish = "Sübhânallâhi ve bi-hamdihî, Sübhânallâhi'l-Azîm.",
            meaning = "Allah'ı hamdiyle tesbih ederim, Yüce ve Azim olan Allah her türlü noksanlıktan münezzehtir.",
            virtue = "\"Dile hafif, mizanda ağır, Rahmân'a çok sevgili iki kelimedir.\" (Buhârî, Müslim)",
            target = 100
        ),
        DhikrDefinition(
            key = "hasbunallah",
            title = "Hasbünallâhu ve Ni'mel Vekîl",
            category = "Tevekkül & Korunma",
            arabic = "حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ نِعْمَ الْمَوْلَى وَنِعْمَ النَّصِيرُ",
            turkish = "Hasbünallâhu ve ni'mel vekîl, ni'mel mevlâ ve ni'men-nasîr.",
            meaning = "Allah bize yeter. O ne güzel vekildir, ne güzel dost ve ne güzel yardımcıdır!",
            virtue = "Hz. İbrahim ateşe atılırken bu zikri söylemiştir. Korku, endişe ve düşman şerrine karşı en büyük kalkandır.",
            target = 100
        ),
        DhikrDefinition(
            key = "la_havle",
            title = "Lâ Havle Velâ Kuvvete İllâ Billâh",
            category = "Tevekkül & Korunma",
            arabic = "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ الْعَلِيِّ الْعَظِيمِ",
            turkish = "Lâ havle velâ kuvvete illâ billâhi'l-Aliyyi'l-Azîm.",
            meaning = "Güç ve kuvvet ancak pek yüce ve pek büyük olan Allah'ın lütfuyladır.",
            virtue = "\"Cennet hazinelerinden bir hazinedir. 99 derde devadır, en küçüğü gam ve kederdir.\" (Tirmizî, Hâkim)",
            target = 100
        ),
        DhikrDefinition(
            key = "hz_yunus_zikri",
            title = "Hz. Yûnus'un (a.s.) Kurtuluş Zikri",
            category = "Dua & İmdad",
            arabic = "لَا إِلَهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ",
            turkish = "Lâ ilâhe illâ ente sübhâneke innî küntü mine'z-zâlimîn.",
            meaning = "Senden başka hiçbir ilah yoktur. Sen bütün noksanlıklardan münezzehsin. Şüphesiz ben nefsime zulmedenlerden oldum.",
            virtue = "Darlık, sıkıntı ve çaresizlik anında bu zikirle dua eden Müslümanın duası mutlaka icabet görür. (Enbiyâ Suresi 87)",
            target = 41
        ),
        DhikrDefinition(
            key = "kelime_i_tevhid_tam",
            title = "Kelime-i Tevhid (Vahdehû Lâ Şerîke Leh)",
            category = "Tevhid & İman",
            arabic = "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
            turkish = "Lâ ilâhe illallâhü vahdehû lâ şerîke leh, lehü'l-mülkü ve lehü'l-hamdü ve hüve alâ külli şey'in kadîr.",
            meaning = "Allah'tan başka ilah yoktur; O tektir, ortağı yoktur. Mülk O'nundur, hamd O'na mahsustur ve O her şeye hakkıyla kadirdir.",
            virtue = "Günde 100 defa okuyan 10 köle azat etmiş gibi sevap kazanır, 100 sevap yazılır, 100 günahı silinir ve akşama kadar şeytandan korunur. (Buhârî)",
            target = 100
        ),
        DhikrDefinition(
            key = "subhanallahi_velhamdulillah",
            title = "Dört Büyük Zikir (Dört Kelime)",
            category = "Temel Tesbihat",
            arabic = "سُبْحَانَ اللَّهِ وَالْحَمْدُ لِلَّهِ وَلَا إِلَهَ إِلَّا اللَّهُ وَاللَّهُ أَكْبَرُ",
            turkish = "Sübhânallâhi ve'l-hamdü lillâhi ve lâ ilâhe illallâhü vallâhu ekber.",
            meaning = "Allah noksan sıfatlardan münezzehtir, hamd Allah'adır, Allah'tan başka ilah yoktur ve Allah en büyüktür.",
            virtue = "\"Güneşin üzerine doğduğu her şeyden bana daha sevimlidir.\" (Müslim)",
            target = 100
        ),
        DhikrDefinition(
            key = "ya_hayyu_ya_kayyum",
            title = "Yâ Hayyu Yâ Kayyûm Zikri",
            category = "Esma-i Hüsna",
            arabic = "يَا حَيُّ يَا قَيُّومُ بِرَحْمَتِكَ أَسْتَغِيثُ",
            turkish = "Yâ Hayyu yâ Kayyûm bi-rahmetike esteğîs.",
            meaning = "Ey ezeli ve ebedi diri olan Hayy ve her şeyi ayakta tutan Kayyûm! Rahmetinle yardımını niyaz ederim.",
            virtue = "İsm-i Âzam'ın bu iki esmada olduğu rivayet edilmiştir. Kalbi diriltir, sıkıntıları defeder.",
            target = 100
        ),
        DhikrDefinition(
            key = "ya_fettah",
            title = "Yâ Fettâh (Kapıları ve Hayırları Açan)",
            category = "Esma-i Hüsna",
            arabic = "يَا فَتَّاحُ يَا عَلِيمُ افْتَحْ لَنَا خَيْرَ الْبَابِ",
            turkish = "Yâ Fettâhu yâ Alîm, iftah lenâ hayra'l-bâb.",
            meaning = "Ey bütün kilitli kapıları açan Fettâh ve her şeyi hakkıyla bilen Alîm! Bize hayır kapılarını aç.",
            virtue = "İşlerin kolaylaşması, rızık, ilim ve hidayet kapılarının açılması için çekilir.",
            target = 100
        ),
        DhikrDefinition(
            key = "ya_shafi",
            title = "Yâ Şâfî (Maddi ve Manevi Şifa Veren)",
            category = "Esma-i Hüsna",
            arabic = "يَا شَافِي اشْفِنَا شِفَاءً لَا يُغَادِرُ سَقَمًا",
            turkish = "Yâ Şâfî, işfinâ şifâen lâ yüğâdiru sekamâ.",
            meaning = "Ey gerçek şifa sahibi Şâfî olan Allah'ım! Bize geride hiçbir hastalık bırakmayan şifalar ihsan eyle.",
            virtue = "Hastalıkların ve dertlerin şifası için niyet edilerek çekilir.",
            target = 100
        ),
        DhikrDefinition(
            key = "ya_vedud",
            title = "Yâ Vedûd (Çok Seven ve Sevilen)",
            category = "Esma-i Hüsna",
            arabic = "يَا وَدُودُ يَا ذَا الْعَرْشِ الْمَجِيدِ",
            turkish = "Yâ Vedûdü yâ ze'l-Arşi'l-Mecîd.",
            meaning = "Ey kullarını çok seven ve sevilmeye en layık olan, ey yüce Arş'ın sahibi Vedûd!",
            virtue = "Kalplerde muhabbet, aile huzuru ve Allah sevgisinin artması için okunur.",
            target = 100
        ),
        DhikrDefinition(
            key = "ya_rezzak",
            title = "Yâ Rezzâk (Bol Rızık ve Bereket Veren)",
            category = "Esma-i Hüsna",
            arabic = "يَا رَزَّاقُ ارْزُقْنَا وَأَنْتَ خَيْرُ الرَّازِقِينَ",
            turkish = "Yâ Rezzâku'rzuknâ ve ente hayru'r-râzikîn.",
            meaning = "Ey rızıkları yaratan ve veren Rezzâk! Bizi helalinden rızıklandır, Sen rızık verenlerin en hayırlısısın.",
            virtue = "Maddi ve manevi rızkın genişlemesi, borçlardan kurtuluş ve bereket niyetiyle çekilir.",
            target = 100
        ),
        DhikrDefinition(
            key = "salat_i_münciye",
            title = "Salât-ı Münciye (Tüncînâ)",
            category = "Salavatlar",
            arabic = "اللَّهُمَّ صَلِّ عَلَى سَيِّدِنَا مُحَمَّدٍ صَلَاةً تُنْجِينَا بِهَا مِنْ جَمِيعِ الْأَهْوَالِ وَالْآفَاتِ",
            turkish = "Allâhümme salli alâ seyyidinâ Muhammedin ve alâ âli seyyidinâ Muhammed, salâten tüncînâ bihâ min cemî'il-ehvâli ve'l-âfât...",
            meaning = "Allah'ım! Efendimiz Hz. Muhammed'e ve âline öyle bir salat eyle ki, onun vesilesiyle bizi bütün korkulardan ve afetlerden kurtarasın...",
            virtue = "Her türlü bela, musibet, tehlike ve sıkıntılardan muhafaza için okunur.",
            target = 11
        ),
        DhikrDefinition(
            key = "ihlas_zikri",
            title = "İhlâs-ı Şerîf Zikri (Tevhid Suresi)",
            category = "Kur'an Zikirleri",
            arabic = "قُلْ هُوَ اللَّهُ أَحَدٌ ۞ اللَّهُ الصَّمَدُ ۞ لَمْ يَلِدْ وَلَمْ يُولَدْ ۞ وَلَمْ يَكُنْ لَهُ كُفُوًا أَحَدٌ",
            turkish = "Kul hüvallâhü ehad. Allâhü's-samed. Lem yelid ve lem yûled. Ve lem yekün lehû küfüven ehad.",
            meaning = "De ki: O Allah tektir. Allah Samed'dir (her şey O'na muhtaçtır, O hiçbir şeye muhtaç değildir). Doğurmamış ve doğmamıştır. O'nun hiçbir dengi yoktur.",
            virtue = "\"İhlas suresini okumak Kur'an'ın üçte birini okumaya denktir. Günde 10 defa okuyana Allah cennette bir köşk bina eder.\" (Tirmizî, Ahmed)",
            target = 11
        ),
        DhikrDefinition(
            key = "hasbiyallahu",
            title = "Hasbiyallâhu Lâ İlâhe İllâ Hûve",
            category = "Tevekkül & Korunma",
            arabic = "حَسْبِيَ اللَّهُ لَا إِلَهَ إِلَّا هُوَ عَلَيْهِ تَوَكَّلْتُ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ",
            turkish = "Hasbiyallâhü lâ ilâhe illâ hûve aleyhi tevekkeltü ve hüve Rabbü'l-arşi'l-azîm.",
            meaning = "Bana Allah yeter. O'ndan başka ilah yoktur. Ben O'na tevekkül ettim ve O, yüce Arş'ın Rabbidir.",
            virtue = "\"Kim sabah ve akşam 7 defa bu ayeti okursa, dünya ve ahiret sıkıntılarına karşı Allah ona yeter.\" (Ebû Dâvûd)",
            target = 7
        )
    )
}

data class DhikrDefinition(
    val key: String,
    val title: String,
    val category: String = "Temel Tesbihat",
    val arabic: String,
    val turkish: String = "",
    val meaning: String,
    val virtue: String = "",
    val target: Int = 33
)
