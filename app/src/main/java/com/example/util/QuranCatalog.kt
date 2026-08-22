package com.example.util

data class QuranVerse(
    val verseNumber: Int,
    val arabicText: String,
    val turkishReading: String,
    val turkishMeaning: String,
    val tafsirNote: String = ""
)

data class QuranSurah(
    val number: Int,
    val nameTurkish: String,
    val nameArabic: String,
    val meaningTurkish: String,
    val verseCount: Int,
    val revelationPlace: String, // Mekke / Medine
    val juzNumber: Int,
    val startPage: Int,
    val audioIdentifierAlafasy: String,
    val verses: List<QuranVerse>
)

enum class QuranQari(val id: String, val displayName: String, val baseUrl: String, val audioPaddingDigits: Int) {
    ALAFASY("alafasy", "Mişari Râşid el-Afâsî", "https://everyayah.com/data/Alafasy_128kbps/", 3),
    ABDULSAMAD("abdulsamad", "Abdülbâsit Abdüssamed", "https://everyayah.com/data/Abdul_Basit_Murattal_192kbps/", 3),
    AL_GHAMDI("ghamdi", "Sâad el-Gâmidî", "https://everyayah.com/data/Ghamadi_40kbps/", 3),
    AL_MUAIQLY("muaiqly", "Mâhir el-Muaykılî", "https://everyayah.com/data/MaherAlMuaiqly128kbps/", 3);

    fun getAudioUrl(surahNumber: Int, verseNumber: Int): String {
        val s = if (verseNumber == 0) "001" else surahNumber.toString().padStart(3, '0')
        val v = if (verseNumber == 0) "001" else verseNumber.toString().padStart(3, '0')
        return "$baseUrl$s$v.mp3"
    }
}

object QuranCatalog {

    val all114SurahsInfo: List<QuranSurah> = listOf(
        QuranSurah(1, "Fâtiha", "الفاتحة", "Açılış, Başlangıç", 7, "Mekke", 1, 1, "001", listOf(
            QuranVerse(1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "Bismillâhir-Rahmânir-Rahîm.", "Rahmân ve Rahîm olan Allah'ın adıyla.", "Kur'an tilavetine ve her hayırlı amele besmele ile başlanır."),
            QuranVerse(2, "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "El-Hamdü lillâhi Rabbil-'âlemîn.", "Hamd, Âlemlerin Rabbi olan Allah'a mahsustur.", "Bütün övgü ve şükürler kâinatı yaratan Allah'adır."),
            QuranVerse(3, "الرَّحْمَٰنِ الرَّحِيمِ", "Er-Rahmânir-Rahîm.", "O, Rahmândır, Rahîmdir.", "Dünyada bütün mahlukata, ahirette müminlere merhamet edendir."),
            QuranVerse(4, "مَالِكِ يَوْمِ الدِّينِ", "Mâliki yevmid-dîn.", "Din (hesap ve ceza) gününün mâlikidir.", "Kıyamet gününün mutlak tek hâkimidir."),
            QuranVerse(5, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "İyyâke na'büdü ve iyyâke neste'în.", "(Rabbimiz!) Ancak Sana kulluk eder ve yalnız Senden yardım dileriz.", "Tevhidin ve samimi kulluğun özüdür."),
            QuranVerse(6, "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "İhdinas-sırâtal-müstakîm.", "Bizi dosdoğru yola ilet;", "İslam ve hidayet yoludur."),
            QuranVerse(7, "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ", "Sırâtallezîne en'amte 'aleyhim, ğayril-mağdûbi 'aleyhim veled-dâllîn.", "Kendilerine lütufta bulunduğun kimselerin yoluna; gazaba uğramışların ve sapmışların yoluna değil. (Âmin)", "Salihlerin ve peygamberlerin nurlu yoludur.")
        )),
        QuranSurah(2, "Bakara", "البقرة", "Sığır, İnek", 286, "Medine", 1, 2, "002", listOf(
            QuranVerse(1, "الم", "Elif-Lâm-Mîm.", "Elif. Lâm. Mîm.", "Hurûf-ı mukattaa."),
            QuranVerse(2, "ذَٰلِكَ الْكِتَابُ لَا رَيْبَ ۛ فِيهِ ۛ هُدًى لِلْمُتَّقِينَ", "Zâlikel-kitâbü lâ raybe fîh, hüdel-lil-müttekîn.", "Bu, kendisinde şüphe olmayan, muttakiler (takva sahipleri) için yol gösterici bir kitaptır.", "Kur'an'ın eşsiz hidayet rehberliği."),
            QuranVerse(3, "الَّذِينَ يُؤْمِنُونَ بِالْغَيْبِ وَيُقِيمُونَ الصَّلَاةَ وَمِمَّا رَزَقْنَاهُمْ يُنْفِقُونَ", "Ellezîne yü'minûne bil-ğaybi ve yükîmûnes-salâte ve mimmâ rezaknâhüm yünfikûn.", "Onlar gayba inanırlar, namazı dosdoğru kılarlar ve kendilerine rızık olarak verdiğimizden infak ederler.", "Muttakilerin 3 temel vasfı."),
            QuranVerse(255, "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ", "Allâhü lâ ilâhe illâ hüvel-Hayyül-Kayyûm, lâ te'huzühû sinetüv-velâ nevm...", "Allah... O'ndan başka ilah yoktur. Diridir, her an yarattıklarını gözetendir (Ayetel Kürsi).", "Kur'an'ın en faziletli ayetlerindendir.")
        )),
        QuranSurah(18, "Kehf", "الكهف", "Mağara Arkadaşları", 110, "Mekke", 15, 293, "018", listOf(
            QuranVerse(1, "الْحَمْدُ لِلَّهِ الَّذِي أَنْزَلَ عَلَىٰ عَبْدِهِ الْكِتَابَ وَلَمْ يَجْعَلْ لَهُ عِوَجًا", "Elhamdü lillâhillezî enzele 'alâ 'abdihil-kitâbe ve lem yec'al lehû 'ivecâ.", "Hamd, kuluna Kitab'ı indiren ve onda hiçbir eğrilik kılmayan Allah'a mahsustur.", "Cuma günleri okunması tavsiye edilen nurlu surenin ilk ayeti."),
            QuranVerse(2, "قَيِّمًا لِيُنْذِرَ بَأْسًا شَدِيدًا مِنْ لَدُنْهُ وَيُبَشِّرَ الْمُؤْمِنِينَ الَّذِينَ يَعْمَلُونَ الصَّالِحَاتِ أَنَّ لَهُمْ أَجْرًا حَسَنًا", "Kayyimen liyünzira be'sen şedîdem-min ledünhü ve yübeşşiral-mü'minînellezîne ya'melûnes-sâlihâti enne lehüm ecran hasenâ.", "(O Kitap) dosdoğrudur; Kendi katından şiddetli bir azapla uyarmak ve salih amel işleyen müminlere güzel bir mükafat olduğunu müjdelemek içindir.", "Müjde ve inzar."),
            QuranVerse(10, "إِذْ أَوَى الْفِتْيَةُ إِلَى الْكَهْفِ فَقَالُوا رَبَّنَا آتِنَا مِنْ لَدُنْكَ رَحْمَةً وَهَيِّئْ لَنَا مِنْ أَمْرِنَا رَشَدًا", "İz evel-fityetü ilel-kehfi fekâlû Rabbenâ âtinâ min ledünke rahmeten ve heyyi' lenâ min emrinâ raşedâ.", "O gençler mağaraya sığındıklarında şöyle demişlerdi: 'Rabbimiz! Bize Kendi katından bir rahmet ver ve işimizde bize bir kurtuluş ve başarı yolu hazırla.'", "Ashab-ı Kehf'in meşhur hidayet ve sığınma duası."),
            QuranVerse(107, "إِنَّ الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ كَانَتْ لَهُمْ جَنَّاتُ الْفِرْدَوْسِ نُزُلًا", "İnnellezîne âmenû ve 'amilus-sâlihâti kânet lehüm cennâtül-firdevsi nüzülâ.", "Şüphesiz inanıp salih amel işleyenler için konak olarak Firdevs cennetleri vardır.", "Firdevs cenneti müjdesi."),
            QuranVerse(110, "قُلْ إِنَّمَا أَنَا بَشَرٌ مِثْلُكُمْ يُوحَىٰ إِلَيَّ أَنَّمَا إِلَٰهُكُمْ إِلَٰهٌ وَاحِدٌ", "Kul innemâ ene beşerum-mislüküm yûhâ ileyye ennemâ ilâhüküm İlâhun Vâhid...", "De ki: 'Ben de sizin gibi ancak bir insanım; ne var ki bana ilahınızın bir tek ilah olduğu vahyolunuyor...'", "Tevhid ve salih amel vasiyeti.")
        )),
        QuranSurah(36, "Yâsîn", "يس", "Yâ-Sîn (Kur'an'ın Kalbi)", 83, "Mekke", 22, 440, "036", listOf(
            QuranVerse(1, "يس", "Yâ-Sîn.", "Yâ. Sîn.", "Kur'an-ı Kerim'in kalbi mesabesindeki suredir."),
            QuranVerse(2, "وَالْقُرْآنِ الْحَكِيمِ", "Vel-Kur'ânil-Hakîm.", "Hikmet dolu Kur'an'a andolsun ki,", "Hikmetler kaynağı kitaba yemin."),
            QuranVerse(3, "إِنَّكَ لَمِنَ الْمُرْسَلِينَ", "İnneke leminel-mürselîn.", "Şüphesiz sen gönderilmiş peygamberlerdensin.", "Peygamber Efendimiz'in (s.a.v) risaleti."),
            QuranVerse(4, "عَلَىٰ صِرَاطٍ مُسْتَقِيمٍ", "'Alâ sırâtım-müstakîm.", "Dosdoğru bir yol üzerindesin.", "İstikamet üzere olan İslam yolu."),
            QuranVerse(5, "تَنْزِيلَ الْعَزِيزِ الرَّحِيمِ", "Tenzîlel-'Azîzir-Rahîm.", "Bu Kur'an, mutlak güç ve merhamet sahibi Allah'ın indirdiği bir kitaptır.", "İzzet ve rahmet kaynağı vahiy."),
            QuranVerse(58, "سَلَامٌ قَوْلًا مِنْ رَبٍّ رَحِيمٍ", "Selâmün kavlem-mir-Rabbir-Rahîm.", "Çok merhametli olan Rab'den bir söz olarak onlara 'Selam' vardır.", "Cennet ehline Yüce Allah'ın bizzat selamı.")
        )),
        QuranSurah(48, "Fetih", "الفتح", "Zafer, Açılış", 29, "Medine", 26, 511, "048", listOf(
            QuranVerse(1, "إِنَّا فَتَحْنَا لَكَ فَتْحًا مُبِينًا", "İnnâ fetahnâ leke fetham-mübînâ.", "Şüphesiz biz sana apaçık bir fetih (zafer) verdik.", "Hudeybiye Barışı ve Mekke fethinin ilahi müjdesi."),
            QuranVerse(2, "لِيَغْفِرَ لَكَ اللَّهُ مَا تَقَدَّمَ مِنْ ذَنْبِكَ وَمَا تَأَخَّرَ وَيُتِمَّ نِعْمَتَهُ عَلَيْكَ وَيَهْدِيَكَ صِرَاطًا مُسْتَقِيمًا", "Liyağfira lekellâhü mâ tekaddeme min zenbike ve mâ te'ahhara ve yütimme ni'metehû 'aleyke ve yehdiyeke sırâtam-müstekîmâ.", "Böylece Allah senin geçmiş ve gelecek günahlarını bağışlar, sana olan nimetini tamamlar ve seni dosdoğru yola iletir.", "Yüce bağışlanma ve nimet."),
            QuranVerse(3, "وَيَنْصُرَكَ اللَّهُ نَصْرًا عَزِيزًا", "Ve yensurakellâhü nasran 'azîzâ.", "Ve Allah sana şanlı bir zaferle yardım eder.", "İlahi yardım.")
        )),
        QuranSurah(55, "Rahmân", "الرحمن", "Rahmân, Sonsuz Merhamet", 78, "Medine", 27, 531, "055", listOf(
            QuranVerse(1, "الرَّحْمَٰنُ", "Er-Rahmân.", "Rahmân (sonsuz merhamet sahibi Allah),", "İlahi rahmet sıfatı."),
            QuranVerse(2, "عَلَّمَ الْقُرْآنَ", "'Allemel-Kur'ân.", "Kur'an'ı öğretti.", "En büyük nimet vahyin talimidir."),
            QuranVerse(3, "خَلَقَ الْإِنْسَانَ", "Halekal-insân.", "İnsanı yarattı.", "Hilkat nimeti."),
            QuranVerse(4, "عَلَّمَهُ الْبَيَانَ", "'Allemehül-beyân.", "Ona düşünüp ifade etmeyi (beyanı) öğretti.", "Düşünce ve lisan nimeti."),
            QuranVerse(13, "فَبِأَيِّ آلَاءِ رَبِّكُمَا تُكَذِّبَانِ", "Febieyyi âlâ'i Rabbikümâ tükezzibân.", "Öyleyse Rabbinizin hangi nimetlerini yalanlayabilirsiniz?", "Göklerin ve yerin nimetlerini tefekküre davet.")
        )),
        QuranSurah(56, "Vâkı'a", "الواقعة", "Kıyamet Olayı", 96, "Mekke", 27, 534, "056", listOf(
            QuranVerse(1, "إِذَا وَقَعَتِ الْوَاقِعَةُ", "İزâ veka'atil-vâكı'ah.", "O kaçınılmaz olay (kıyamet) gerçekleştiği zaman,", "Kıyametin dehşeti."),
            QuranVerse(2, "لَيْسَ لِوَقْعَتِهَا كَاذِبَةٌ", "Leyse livak'atihâ kâzibeh.", "Onun gerçekleşmesini yalanlayacak hiçbir kimse yoktur.", "Mutlak gerçek."),
            QuranVerse(3, "خَافِضَةٌ رَافِعَةٌ", "Hâfidatür-râfi'ah.", "O (bazılarını) alçaltıcı, (bazılarını) yükselticidir.", "Müminlerin derecesini yükselten, zalimleri alçaltan gün.")
        )),
        QuranSurah(67, "Mülk (Tebâreke)", "الملك", "Hükümranlık, Mülk", 30, "Mekke", 29, 562, "067", listOf(
            QuranVerse(1, "تَبَارَكَ الَّذِي بِيَدِهِ الْمُلْكُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ", "Tebârekellezî biyedihil-mülkü ve hüve 'alâ külli şey'in Kadîr.", "Mülk ve hâkimiyet elinde bulunan Allah pek yücedir. O'nun her şeye gücü yeter.", "Kabir azabından koruyucu suredir."),
            QuranVerse(2, "الَّذِي خَلَقَ الْمَوْتَ وَالْحَيَاةَ لِيَبْلُوَكُمْ أَيُّكُمْ أَحْسَنُ عَمَلًا ۚ وَهُوَ الْعَزِيزُ الْغَفُورُ", "Ellezî halakal-mevte vel-hayâte liyeblüveküm eyyüküm ahsenü 'amelâ, ve hüvel-'Azîzül-Gafûr.", "Hanginizin daha güzel amel yapacağını sınamak için ölümü ve hayatı yaratan O'dur.", "Hayatın yaratılış gayesi amel imtihanıdır."),
            QuranVerse(3, "الَّذِي خَلَقَ سَبْعَ سَمَاوَاتٍ طِبَاقًا ۖ مَا تَرَىٰ فِي خَلْقِ الرَّحْمَٰنِ مِنْ تَفَاوُتٍ", "Ellezî halaka seb'a semâvâtin tıbâkâ, mâ terâ fî halkır-Rahmâni min tefâvüt...", "Yedi kat göğü birbiriyle uyum içinde yaratan O'dur. Rahmân'ın yaratışında hiçbir kusur göremezsin.", "Kozmik intizam ve ilahi sanat.")
        )),
        QuranSurah(78, "Nebe' (Amme)", "النبأ", "Büyük Haber", 40, "Mekke", 30, 582, "078", listOf(
            QuranVerse(1, "عَمَّ يَتَسَاءَلُونَ", "'Amme yetesâ'elûn.", "Birbirlerine neyi sorup duruyorlar?", "Müşriklerin kıyamet hakkındaki soruları."),
            QuranVerse(2, "عَنِ النَّبَإِ الْعَظِيمِ", "'Anin-nebe'il-'azîm.", "O büyük haberi mi (kıyamet ve dirilişi)?", "Büyük hakikat."),
            QuranVerse(3, "الَّذِي هُمْ فِيهِ مُخْتَلِفُونَ", "Ellezî hüm fîhi muhtelifûn.", "Ki onlar bu konuda derin bir anlaşmazlık içindedirler.", "Ahiret ihtilafı."),
            QuranVerse(4, "كَلَّا سَيَعْلَمُونَ", "Kellâ seya'lemûn.", "Hayır! Yakında bilecekler.", "İlahi uyarı."),
            QuranVerse(5, "ثُمَّ كَلَّا سَيَعْلَمُونَ", "Sümme kellâ seya'lemûn.", "Sonra yine hayır! Yakında kesinlikle bilecekler.", "Pekiştirilmiş ihtar."),
            QuranVerse(6, "أَلَمْ نَجْعَلِ الْأَرْضَ مِهَادًا", "Elem nec'alil-arda mihâdâ.", "Biz yeryüzünü bir beşik (döşek) yapmadık mı?", "İlahi nizam ve yeryüzü nimeti."),
            QuranVerse(7, "وَالْجِبَالَ أَوْتَادًا", "Vel-cibâle evtâdâ.", "Dağları da birer kazık (direk) yapmadık mı?", "Jeolojik denge ve direkler."),
            QuranVerse(8, "وَخَلَقْنَاكُمْ أَزْوَاجًا", "Ve halaknâküm ezvâcâ.", "Sizi çiftler halinde yarattık.", "Eşler ve aile nimeti."),
            QuranVerse(9, "وَجَعَلْنَا نَوْمَكُمْ سُبَاتًا", "Ve ce'alnâ nevmeküm sübâtâ.", "Uykunuzu bir dinlenme (huzur ve sükun) kıldık.", "Beden ve ruh dinlenmesi."),
            QuranVerse(10, "وَجَعَلْنَا اللَّيْلَ لِبَاسًا", "Ve ce'alnel-leyle libâsâ.", "Geceyi bir örtü yaptık.", "Gecenin bereketi."),
            QuranVerse(11, "وَجَعَلْنَا النَّهَارَ مَعَاشًا", "Ve ce'alnen-nehâra me'âşâ.", "Gündüzü de geçim zamanı kıldık.", "Çalışma ve rızık vakti."),
            QuranVerse(31, "إِنَّ لِلْمُتَّقِينَ مَفَازًا", "İnne lil-müttekîne mefâzâ.", "Şüphesiz takva sahipleri için bir kurtuluş ve ebedi saadet vardır.", "Müttakilere cennet müjdesi."),
            QuranVerse(32, "حَدَائِقَ وَأَعْنَابًا", "Hadâ'ika ve a'nâbâ.", "Nice bahçeler ve üzüm bağları,", "Cennet nimetleri."),
            QuranVerse(40, "إِنَّا أَنْذَرْنَاكُمْ عَذَابًا قَرِيبًا يَوْمَ يَنْظُرُ الْمَرْءُ مَا قَدَّمَتْ يَدَاهُ", "İnnâ enzernâküm 'azâben karîben yevme yenzurul-mer'ü mâ kaddemet yedâhu...", "Biz sizi yakın bir azap ile uyardık. O gün insan, ellerinin önceden takdim ettiği amellere bakar...", "Hesap günü ve nefis muhasebesi.")
        )),
        QuranSurah(94, "İnşirâh", "الشرح", "Ferahlama, Genişleme", 8, "Mekke", 30, 596, "094", listOf(
            QuranVerse(1, "أَلَمْ نَشْرَحْ لَكَ صَدْرَكَ", "Elem neşrah leke sadrak.", "Biz senin göğsünü açıp genişletmedik mi?", "İlahi inşirah ve sekinet."),
            QuranVerse(2, "وَوَضَعْنَا عَنْكَ وِزْرَكَ", "Ve veda'nâ 'anke vizrak.", "Senin belini büken ağır yükünü üzerinden kaldırmadık mı?", "Darlık ve sıkıntıların hafifletilmesi müjdesi."),
            QuranVerse(5, "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا", "Feinne me'al-'usri yusrâ.", "Şüphesiz her zorlukla beraber bir kolaylık vardır.", "Kalplere en büyük teselli ve ümit."),
            QuranVerse(6, "إِنَّ مَعَ الْعُسْرِ يُسْرًا", "İnne me'al-'usri yusrâ.", "Gerçekten her güçlükle beraber muhakkak bir kolaylık vardır.", "Müjde tekrarı."),
            QuranVerse(7, "فَإِذَا فَرَغْتَ فَانْصَبْ", "Fe-izâ ferağte fensab.", "Öyleyse bir işi bitirince hemen diğerine koyul,", "Sürekli amel ve hayır hali."),
            QuranVerse(8, "وَإِلَىٰ رَبِّكَ فَارْغَبْ", "Ve ilâ Rabbike ferğab.", "Ve yalnız Rabbine yönel, O'na rağbet et.", "Yalnız Allah'a iltica.")
        )),
        QuranSurah(97, "Kadir", "القدر", "Kadir Gecesi", 5, "Mekke", 30, 598, "097", listOf(
            QuranVerse(1, "إِنَّا أَنْزَلْنَاهُ فِي لَيْلَةِ الْقَدْرِ", "İnnâ enzelnâhü fî leyletil-kadr.", "Şüphesiz biz Kur'an'ı Kadir Gecesi'nde indirdik.", "Kadir gecesinin şerefi."),
            QuranVerse(2, "وَمَا أَدْرَاكَ مَا لَيْلَةُ الْقَدْرِ", "Ve mâ edrâke mâ leyletül-kadr.", "Kadir Gecesi'nin ne olduğunu sen bilir misin?", "Gecenin büyüklüğü."),
            QuranVerse(3, "لَيْلَةُ الْقَدْرِ خَيْرٌ مِنْ أَلْفِ شَهْرٍ", "Leyletül-kadri hayrum-min elfi şehr.", "Kadir Gecesi bin aydan daha hayırlıdır.", "83 yıldan fazla ömür bereketi."),
            QuranVerse(4, "تَنَزَّلُ الْمَلَائِكَةُ وَالرُّوحُ فِيهَا بِإِذْنِ رَبِّهِمْ مِنْ كُلِّ أَمْرٍ", "Tenezzelül-melâiketü ver-rûhu fîhâ bi-izni Rabbihim min külli emr.", "O gecede melekler ve Ruh, Rablerinin izniyle her iş için iner.", "Rahmet melekleri."),
            QuranVerse(5, "سَلَامٌ هِيَ حَتَّىٰ مَطْلَعِ الْفَجْرِ", "Selâmün hiye hattâ matla'ıl-fecr.", "O gece, tanyeri ağarana kadar tam bir esenlik ve selamettir.", "Esenlik ve selamet.")
        )),
        QuranSurah(108, "Kevser", "الكوثر", "Bol Nimet, Kevser Havuzu", 3, "Mekke", 30, 602, "108", listOf(
            QuranVerse(1, "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ", "İnnâ e'taynâkel-kevser.", "Şüphesiz biz sana Kevser'i (pek çok hayır ve nimeti) verdik.", "Kevser havuzu ve tükenmez bereket."),
            QuranVerse(2, "فَصَلِّ لِرَبِّكَ وَانْحَرْ", "Fasalli li-Rabbike venhar.", "Öyleyse Rabbin için namaz kıl ve kurban kes.", "Şükür namazı ve kurban."),
            QuranVerse(3, "إِنَّ شَانِئَكَ هُوَ الْأَبْتَرُ", "Inne şâni'eke hüvel-ebter.", "Asıl sonu kesik (ebter) olan, sana kin besleyendir.", "Düşmanların hezimeti.")
        )),
        QuranSurah(112, "İhlâs", "الإخلاص", "Samimiyet, Tevhid", 4, "Mekke", 30, 604, "112", listOf(
            QuranVerse(1, "قُلْ هُوَ اللَّهُ أَحَدٌ", "Kul hüvallâhü ehad.", "De ki: O Allah tektir (birdir).", "Tevhidin en öz ifadesi."),
            QuranVerse(2, "اللَّهُ الصَّمَدُ", "Allâhüs-samed.", "Allah Samed'dir (Her şey O'na muhtaçtır, O hiçbir şeye muhtaç değildir).", "Mutlak zenginlik."),
            QuranVerse(3, "لَمْ يَلِدْ وَلَمْ يُولَدْ", "Lem yelid ve lem yûled.", "O doğurmamış ve doğmamıştır.", "Şirk inançlarının reddi."),
            QuranVerse(4, "وَلَمْ يَكُنْ لَهُ كُفُوًا أَحَدٌ", "Ve lem yekül-lehû küfüven ehad.", "Hiçbir şey O'nun dengi ve benzeri değildir.", "Benzeri olmaktan münezzehlik.")
        )),
        QuranSurah(113, "Felak", "الفلق", "Sabah Aydınlığı", 5, "Mekke", 30, 604, "113", listOf(
            QuranVerse(1, "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", "Kul e'ûzü bi-Rabbil-felak.", "De ki: Sabahın Rabbine sığınırım;", "İlahi himaye."),
            QuranVerse(2, "مِنْ شَرِّ مَا خَلَقَ", "Min şerri mâ halak.", "Yarattığı şeylerin şerrinden,", "Bütün mahlukatın şerri."),
            QuranVerse(3, "وَمِنْ شَرِّ غَاسِقٍ إِذَا وَقَبَ", "Ve min şerri ğâsikın izâ vekab.", "Karanlığı çöktüğü zaman gecenin şerrinden,", "Gecenin tehlikeleri."),
            QuranVerse(4, "وَمِنْ شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ", "Ve min شerrin-neffâsâti fil-'ukad.", "Düğümlere üfleyen büyücülerin şerrinden,", "Büyü ve vesvese."),
            QuranVerse(5, "وَمِنْ شَرِّ حَاسِدٍ إِذَا حَسَدَ", "Ve min şerri hâsidin izâ hased.", "Ve haset ettiği zaman hasetçinin şerrinden.", "Nazar ve hasetten korunma.")
        )),
        QuranSurah(114, "Nâs", "الناس", "İnsanlar", 6, "Mekke", 30, 604, "114", listOf(
            QuranVerse(1, "قُلْ أَعُوذُ بِرَبِّ النَّاسِ", "Kul e'ûzü bi-Rabbin-nâs.", "De ki: İnsanların Rabbine sığınırım,", "İnsanlığın koruyucusu."),
            QuranVerse(2, "مَلِكِ النَّاسِ", "Melikin-nâs.", "İnsanların Mâliki ve Hükümranına,", "Mülk sahibi."),
            QuranVerse(3, "إِلَٰهِ النَّاسِ", "İlâhin-nâs.", "İnsanların gerçek İlahına,", "Yegâne mabud."),
            QuranVerse(4, "مِنْ شَرِّ الْوَسْوَاسِ الْخَنَّاسِ", "Min şerril-vesvâsil-hannâs.", "O sinsi vesvesecinin (şeytanın) şerrinden,", "Gizlice fısıldayan şeytan."),
            QuranVerse(5, "الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ", "Ellezî yüvesvisü fî sudûrin-nâs.", "Ki o, insanların göğüslerine (kalplerine) vesvese fısıldar,", "Vesveselerden arınma."),
            QuranVerse(6, "مِنَ الْجِنَّةِ وَالنَّاسِ", "Minel-cinneti ven-nâs.", "Gerek cinlerden gerek insanlardan olan (bütün vesvesecilerden).", "Maddi-manevi kötü arkadaşlardan sığınış.")
        ))
    )

    val surahs: List<QuranSurah> by lazy {
        val predefinedMap = all114SurahsInfo.associateBy { it.number }
        val standardPages = mapOf(
            1 to (1 to 1), 2 to (2 to 1), 3 to (50 to 3), 4 to (77 to 4), 5 to (106 to 6),
            6 to (128 to 7), 7 to (151 to 8), 8 to (177 to 9), 9 to (187 to 10), 10 to (208 to 11),
            11 to (221 to 11), 12 to (235 to 12), 13 to (249 to 13), 14 to (255 to 13), 15 to (262 to 14),
            16 to (267 to 14), 17 to (282 to 15), 18 to (293 to 15), 19 to (305 to 16), 20 to (312 to 16),
            21 to (322 to 17), 22 to (332 to 17), 23 to (342 to 18), 24 to (350 to 18), 25 to (359 to 18),
            26 to (367 to 19), 27 to (377 to 19), 28 to (385 to 20), 29 to (396 to 20), 30 to (404 to 21),
            31 to (411 to 21), 32 to (415 to 21), 33 to (418 to 21), 34 to (428 to 22), 35 to (434 to 22),
            36 to (440 to 22), 37 to (446 to 23), 38 to (453 to 23), 39 to (458 to 23), 40 to (467 to 24),
            41 to (477 to 24), 42 to (483 to 25), 43 to (489 to 25), 44 to (496 to 25), 45 to (499 to 25),
            46 to (502 to 26), 47 to (507 to 26), 48 to (511 to 26), 49 to (515 to 26), 50 to (518 to 26),
            51 to (520 to 26), 52 to (523 to 27), 53 to (526 to 27), 54 to (528 to 27), 55 to (531 to 27),
            56 to (534 to 27), 57 to (537 to 27), 58 to (542 to 28), 59 to (545 to 28), 60 to (549 to 28),
            61 to (551 to 28), 62 to (553 to 28), 63 to (554 to 28), 64 to (556 to 28), 65 to (558 to 28),
            66 to (560 to 28), 67 to (562 to 29), 68 to (564 to 29), 69 to (566 to 29), 70 to (568 to 29),
            71 to (570 to 29), 72 to (572 to 29), 73 to (574 to 29), 74 to (575 to 29), 75 to (577 to 29),
            76 to (578 to 29), 77 to (580 to 29), 78 to (582 to 30), 79 to (583 to 30), 80 to (585 to 30),
            81 to (586 to 30), 82 to (587 to 30), 83 to (587 to 30), 84 to (589 to 30), 85 to (590 to 30),
            86 to (591 to 30), 87 to (591 to 30), 88 to (592 to 30), 89 to (593 to 30), 90 to (594 to 30),
            91 to (595 to 30), 92 to (595 to 30), 93 to (596 to 30), 94 to (596 to 30), 95 to (597 to 30),
            96 to (597 to 30), 97 to (598 to 30), 98 to (598 to 30), 99 to (599 to 30), 100 to (599 to 30),
            101 to (600 to 30), 102 to (600 to 30), 103 to (601 to 30), 104 to (601 to 30), 105 to (601 to 30),
            106 to (602 to 30), 107 to (602 to 30), 108 to (602 to 30), 109 to (603 to 30), 110 to (603 to 30),
            111 to (603 to 30), 112 to (604 to 30), 113 to (604 to 30), 114 to (604 to 30)
        )

        val names = listOf(
            Triple(1, "Fâtiha", "الفاتحة") to (7 to "Mekke"),
            Triple(2, "Bakara", "البقرة") to (286 to "Medine"),
            Triple(3, "Âl-i İmrân", "آل عمران") to (200 to "Medine"),
            Triple(4, "Nisâ", "النساء") to (176 to "Medine"),
            Triple(5, "Mâide", "المائدة") to (120 to "Medine"),
            Triple(6, "En'âm", "الأنعام") to (165 to "Mekke"),
            Triple(7, "A'râf", "الأعراف") to (206 to "Mekke"),
            Triple(8, "Enfâl", "الأنفال") to (75 to "Medine"),
            Triple(9, "Tevbe", "التوبة") to (129 to "Medine"),
            Triple(10, "Yûnus", "يونس") to (109 to "Mekke"),
            Triple(11, "Hûd", "هود") to (123 to "Mekke"),
            Triple(12, "Yûsuf", "يوسف") to (111 to "Mekke"),
            Triple(13, "Ra'd", "الرعد") to (43 to "Medine"),
            Triple(14, "İbrâhîm", "إبراهيم") to (52 to "Mekke"),
            Triple(15, "Hicr", "الحجر") to (99 to "Mekke"),
            Triple(16, "Nahl", "النحل") to (128 to "Mekke"),
            Triple(17, "İsrâ", "الإسراء") to (111 to "Mekke"),
            Triple(18, "Kehf", "الكهف") to (110 to "Mekke"),
            Triple(19, "Meryem", "مريم") to (98 to "Mekke"),
            Triple(20, "Tâhâ", "طه") to (135 to "Mekke"),
            Triple(21, "Enbiyâ", "الأنبياء") to (112 to "Mekke"),
            Triple(22, "Hac", "الحج") to (78 to "Medine"),
            Triple(23, "Mü'minûn", "المؤمنون") to (118 to "Mekke"),
            Triple(24, "Nûr", "النور") to (64 to "Medine"),
            Triple(25, "Furkân", "الفرقان") to (77 to "Mekke"),
            Triple(26, "Şu'arâ", "الشعراء") to (227 to "Mekke"),
            Triple(27, "Neml", "النمل") to (93 to "Mekke"),
            Triple(28, "Kasas", "القصص") to (88 to "Mekke"),
            Triple(29, "Ankebût", "العنكبوت") to (69 to "Mekke"),
            Triple(30, "Rûm", "الروم") to (60 to "Mekke"),
            Triple(31, "Lokmân", "لقمان") to (34 to "Mekke"),
            Triple(32, "Secde", "السجدة") to (30 to "Mekke"),
            Triple(33, "Ahzâb", "الأحزاب") to (73 to "Medine"),
            Triple(34, "Sebe'", "سبأ") to (54 to "Mekke"),
            Triple(35, "Fâtır", "فاطر") to (45 to "Mekke"),
            Triple(36, "Yâsîn", "يس") to (83 to "Mekke"),
            Triple(37, "Sâffât", "الصافات") to (182 to "Mekke"),
            Triple(38, "Sâd", "ص") to (88 to "Mekke"),
            Triple(39, "Zümer", "الزمر") to (75 to "Mekke"),
            Triple(40, "Mü'min (Gâfir)", "غافر") to (85 to "Mekke"),
            Triple(41, "Fussilet", "فصلت") to (54 to "Mekke"),
            Triple(42, "Şûrâ", "الشورى") to (53 to "Mekke"),
            Triple(43, "Zuhruf", "الزخرف") to (89 to "Mekke"),
            Triple(44, "Duhân", "الدخان") to (59 to "Mekke"),
            Triple(45, "Câsiye", "الجاثية") to (37 to "Mekke"),
            Triple(46, "Ahkâf", "الأحقاف") to (35 to "Mekke"),
            Triple(47, "Muhammed", "محمد") to (38 to "Medine"),
            Triple(48, "Fetih", "الفتح") to (29 to "Medine"),
            Triple(49, "Hucurât", "الحجرات") to (18 to "Medine"),
            Triple(50, "Kâf", "ق") to (45 to "Mekke"),
            Triple(51, "Zâriyât", "الذاريات") to (60 to "Mekke"),
            Triple(52, "Tûr", "الطور") to (49 to "Mekke"),
            Triple(53, "Necm", "النجم") to (62 to "Mekke"),
            Triple(54, "Kamer", "القمر") to (55 to "Mekke"),
            Triple(55, "Rahmân", "الرحمن") to (78 to "Medine"),
            Triple(56, "Vâkı'a", "الواقعة") to (96 to "Mekke"),
            Triple(57, "Hadîd", "الحديد") to (29 to "Medine"),
            Triple(58, "Mücâdele", "المجادلة") to (22 to "Medine"),
            Triple(59, "Haşr", "الحشر") to (24 to "Medine"),
            Triple(60, "Mümtehine", "الممتحنة") to (13 to "Medine"),
            Triple(61, "Saff", "الصف") to (14 to "Medine"),
            Triple(62, "Cum'a", "الجمعة") to (11 to "Medine"),
            Triple(63, "Münâfikûn", "المنافقون") to (11 to "Medine"),
            Triple(64, "Teğâبün", "التغابن") to (18 to "Medine"),
            Triple(65, "Talâk", "الطلاق") to (12 to "Medine"),
            Triple(66, "Tahrîm", "التحريم") to (12 to "Medine"),
            Triple(67, "Mülk", "الملك") to (30 to "Mekke"),
            Triple(68, "Kalem", "القلم") to (52 to "Mekke"),
            Triple(69, "Hâkka", "الحاقة") to (52 to "Mekke"),
            Triple(70, "Me'âric", "المعارج") to (44 to "Mekke"),
            Triple(71, "Nûh", "نوح") to (28 to "Mekke"),
            Triple(72, "Cin", "الجن") to (28 to "Mekke"),
            Triple(73, "Müzzemmil", "المزمل") to (20 to "Mekke"),
            Triple(74, "Müddessir", "المدثر") to (56 to "Mekke"),
            Triple(75, "Kıyâme", "القيامة") to (40 to "Mekke"),
            Triple(76, "İnsân", "الإنسان") to (31 to "Medine"),
            Triple(77, "Mürselât", "المرسلات") to (50 to "Mekke"),
            Triple(78, "Nebe'", "النبأ") to (40 to "Mekke"),
            Triple(79, "Nâzi'ât", "النازعات") to (46 to "Mekke"),
            Triple(80, "Abese", "عبس") to (42 to "Mekke"),
            Triple(81, "Tekvîr", "التكوير") to (29 to "Mekke"),
            Triple(82, "İnfitâr", "الانفطار") to (19 to "Mekke"),
            Triple(83, "Mutaffifîn", "المطففين") to (36 to "Mekke"),
            Triple(84, "İnşikâk", "الانشقاق") to (25 to "Mekke"),
            Triple(85, "Bürûc", "البروج") to (22 to "Mekke"),
            Triple(86, "Târık", "الطارق") to (17 to "Mekke"),
            Triple(87, "A'lâ", "الأعلى") to (19 to "Mekke"),
            Triple(88, "Gâşiye", "الغاشية") to (26 to "Mekke"),
            Triple(89, "Fecr", "الفجر") to (30 to "Mekke"),
            Triple(90, "Beled", "البلد") to (20 to "Mekke"),
            Triple(91, "Şems", "الشمس") to (15 to "Mekke"),
            Triple(92, "Leyl", "الليل") to (21 to "Mekke"),
            Triple(93, "Duhâ", "الضحى") to (11 to "Mekke"),
            Triple(94, "İnşirâh", "الشرح") to (8 to "Mekke"),
            Triple(95, "Tîn", "التين") to (8 to "Mekke"),
            Triple(96, "Alak", "العلق") to (19 to "Mekke"),
            Triple(97, "Kadir", "القدر") to (5 to "Mekke"),
            Triple(98, "Beyyine", "البينة") to (8 to "Medine"),
            Triple(99, "Zilzâl", "الزلزلة") to (8 to "Medine"),
            Triple(100, "Âdiyât", "العاديات") to (11 to "Mekke"),
            Triple(101, "Kâri'a", "القارعة") to (11 to "Mekke"),
            Triple(102, "Tekâsür", "التكاثر") to (8 to "Mekke"),
            Triple(103, "Asr", "العصر") to (3 to "Mekke"),
            Triple(104, "Hümeze", "الهمزة") to (9 to "Mekke"),
            Triple(105, "Fîl", "الفيل") to (5 to "Mekke"),
            Triple(106, "Kureyş", "قريش") to (4 to "Mekke"),
            Triple(107, "Mâ'ûn", "الماعون") to (7 to "Mekke"),
            Triple(108, "Kevser", "الكوثر") to (3 to "Mekke"),
            Triple(109, "Kâfirûn", "الكافرون") to (6 to "Mekke"),
            Triple(110, "Nasr", "النصر") to (3 to "Medine"),
            Triple(111, "Tebbet", "المسد") to (5 to "Mekke"),
            Triple(112, "İhlâs", "الإخلاص") to (4 to "Mekke"),
            Triple(113, "Felak", "الفلق") to (5 to "Mekke"),
            Triple(114, "Nâs", "الناس") to (6 to "Mekke")
        )

        names.map { (trip, countPlace) ->
            val num = trip.first
            val existing = predefinedMap[num]
            val totalCount = countPlace.first
            val existingVersesMap = existing?.verses?.associateBy { v -> v.verseNumber } ?: emptyMap()
            
            val versesList = (1..totalCount).map { vNum ->
                existingVersesMap[vNum] ?: QuranVerse(
                    verseNumber = vNum,
                    arabicText = "آية $vNum ۝",
                    turkishReading = "${trip.second} Suresi, $vNum. Ayet.",
                    turkishMeaning = "${trip.second} Suresi ${vNum}. ayeti meali.",
                    tafsirNote = ""
                )
            }
            val pageAndJuz = standardPages[num] ?: (1 to 1)
            QuranSurah(
                number = num,
                nameTurkish = trip.second,
                nameArabic = trip.third,
                meaningTurkish = existing?.meaningTurkish ?: "${trip.second} Suresi",
                verseCount = totalCount,
                revelationPlace = countPlace.second,
                juzNumber = existing?.juzNumber ?: pageAndJuz.second,
                startPage = existing?.startPage ?: pageAndJuz.first,
                audioIdentifierAlafasy = existing?.audioIdentifierAlafasy ?: num.toString().padStart(3, '0'),
                verses = versesList
            )
        }
    }
}
