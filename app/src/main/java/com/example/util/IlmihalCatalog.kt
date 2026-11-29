package com.example.util

data class IlmihalItem(
    val id: String,
    val category: String,
    val title: String,
    val summary: String,
    val details: List<String>,
    val evidences: String? = null
)

object IlmihalCatalog {

    fun getCategories(lang: String): List<String> = when (lang) {
        "en" -> listOf("All", "Faith & Belief", "Wudu & Ghusl", "Prayer Guide", "Fasting & Ramadan", "Zakat & Charity", "Hajj & Qurban", "Halal & Commerce", "Family & Marriage", "Ethics & Adab", "Oaths & Expiations")
        "ar" -> listOf("الكل", "الإيمان والعقيدة", "الوضوء والغسل", "دليل الصلاة", "الصيام ورمضان", "الزكاة والصدقة", "الحج والأضحية", "الحلال والتجارة", "الأسرة والنكاح", "الأخلاق والآداب", "الأيمان والكفارات")
        "id" -> listOf("Semua", "Iman & Aqidah", "Wudhu & Mandi", "Panduan Shalat", "Puasa & Ramadhan", "Zakat & Sedekah", "Haji & Qurban", "Halal & Muamalah", "Keluarga & Nikah", "Akhlak & Adab", "Sumpah & Kafarat")
        "ur" -> listOf("سب", "ایمان اور عقیدہ", "وضو اور غسل", "نماز گائیڈ", "روزہ اور رمضان", "زکوٰۃ اور صدقہ", "حج اور قربانی", "حلال اور تجارت", "خاندان اور نکاح", "اخلاق اور آداب", "قسم اور کفارات")
        else -> listOf("Tümü", "İman & İtikat", "Abdest & Gusül", "Namaz Rehberi", "Oruç & Ramazan", "Zekât & Sadaka", "Hac & Kurban", "Helal, Haram & Ticaret", "Aile & Nikah", "Ahlak & Adab", "Yemin & Keffaret")
    }

    fun getAllCategoryName(lang: String): String = when (lang) {
        "en" -> "All"
        "ar" -> "الكل"
        "id" -> "Semua"
        "ur" -> "سب"
        else -> "Tümü"
    }

    fun getTopics(lang: String): List<IlmihalItem> = when (lang) {
        "en" -> englishTopics
        "ar" -> arabicTopics
        "id" -> indonesianTopics
        "ur" -> urduTopics
        else -> turkishTopics
    }

    // ==========================================
    // TURKISH (TR) - KAPSAMLI İLMİHAL KONULARI
    // ==========================================
    private val turkishTopics = listOf(
        // --- İMAN & İTİKAT ---
        IlmihalItem(
            id = "tr_iman_1",
            category = "İman & İtikat",
            title = "İmanın Şartları ve Anlamları (Amentü Esasları)",
            summary = "Kalp ile tasdik ve dil ile ikrar edilmesi farz olan 6 iman esası",
            details = listOf(
                "1. Allah'a İman: Allah'ın varlığına, birliğine (Tevhid), eşi ve benzeri olmadığına, tüm kemal sıfatlarla muttasıf olduğuna inanmak.",
                "2. Meleklere İman: Nurdan yaratılmış, günahsız, yemeyen, içmeyen ve Allah'ın emirlerini eksiksiz yerine getiren meleklere (Cebrail, Mikail, İsrafil, Azrail vb.) inanmak.",
                "3. Kitaplara İman: Allah tarafından peygamberlere vahyedilen Tevrat, Zebur, İncil ve son ilahi rehber olan Kur'an-ı Kerim'e inanmak.",
                "4. Peygamberlere İman: Hz. Âdem'den son peygamber Hz. Muhammed Mustafa'ya (s.a.v) kadar gönderilen bütün nebilere inanmak.",
                "5. Ahiret Gününe İman: Kıyametin kopacağına, ba's (yeniden diriliş), mizan, hesap, sırat, cennet ve cehenneme kesin olarak inanmak.",
                "6. Kader ve Kazaya İman: Hayır ve şerrin Allah'ın takdiri, ilmi ve yaratmasıyla meydana geldiğine inanmak."
            ),
            evidences = "«Peygamber, Rabbinden kendisine indirilene iman etti, müminler de. Hepsi Allah'a, meleklerine, kitaplarına ve peygamberlerine iman ettiler...» (Bakara Suresi, 285)"
        ),
        IlmihalItem(
            id = "tr_iman_2",
            category = "İman & İtikat",
            title = "İslam'ın 5 Şartı ve Kelime-i Şehadet",
            summary = "Müslümanın hayatının temelini oluşturan beş ana rükün",
            details = listOf(
                "1. Kelime-i Şehadet Getirmek: 'Eşhedü en lâ ilâhe illallah ve eşhedü enne Muhammeden abdühû ve rasûlüh' diyerek Allah'ın birliğine ve Hz. Muhammed'in (s.a.v) O'nun kulu ve elçisi olduğuna inanıp diliyle ikrar etmek.",
                "2. Namaz Kılmak: Akıl baliğ olan her Müslümana günde beş vakit namaz kılmak farz-ı ayındır.",
                "3. Zekât Vermek: Nisap miktarı zenginliğe ulaşan Müslümanın malının kırkta birini (%2.5) ihtiyaç sahiplerine vermesidir.",
                "4. Oruç Tutmak: Ramazan ayında imsak vaktinden iftara kadar yeme, içme ve nefsi arzulardan ibadet niyetiyle uzak durmaktır.",
                "5. Hacca Gitmek: Maddi ve bedeni gücü yetenlerin ömründe bir defa Kâbe-i Muazzama'yı ziyaret edip hac ibadetini ifa etmesidir."
            ),
            evidences = "Resûlullah (s.a.v) buyurdu: «İslam beş temel esas üzerine bina edilmiştir: Allah'tan başka ilah olmadığına ve Muhammed'in O'nun kulu ve elçisi olduğuna şehadet etmek, namazı dosdoğru kılmak, zekâtı vermek, Kâbe'yi haccetmek ve Ramazan orucunu tutmak.» (Buhârî, Îmân 1)"
        ),
        IlmihalItem(
            id = "tr_iman_3",
            category = "İman & İtikat",
            title = "Büyük Günahlar (Kebâir) ve Tevbe-i Nasûh",
            summary = "İslam'da büyük günahlardan sakınma ve samimi tevbe usulü",
            details = listOf(
                "1. Büyük Günahlar: Allah'a şirk koşmak, haksız yere cana kıymak, sihir/büyü yapmak, yetim malı yemek, faiz yemek, savaştan kaçmak ve namuslu mümine iftira atmak en tehlikeli büyük günahlardandır (Mûbikât).",
                "2. Anne-Babaya İsyân, yalan yere şahitlik, zina, içki ve kul hakkı çiğnemek de büyük günahlardandır.",
                "3. Tevbe-i Nasûh (Samimi Tevbe): Günahı derhal terk etmek, işlediğine kalpten pişman olmak, bir daha dönmemeye kesin azmetmek ve varsa kul haklarını ödeyip helalleşmektir."
            ),
            evidences = "«Ey iman edenler! Allah'a samimi bir tevbe (tevbe-i nasûh) ile tevbe edin. Umulur ki Rabbiniz kötülüklerinizi örter ve sizi altından ırmaklar akan cennetlere koyar.» (Tahrîm Suresi, 8)"
        ),

        // --- ABDEST & GUSÜL & TAHARET ---
        IlmihalItem(
            id = "tr_abdest_1",
            category = "Abdest & Gusül",
            title = "Abdestin Farzları, Sünnetleri ve Edepleri",
            summary = "Abdestin 4 farzı ve eksiksiz nurlu abdest alma adımları",
            details = listOf(
                "1. Farzlar (4 Farz): Yüzü saç bitiminden çene altına kadar yıkamak, elleri dirseklerle beraber yıkamak, başın en az dörtte birini ıslak elle meshetmek, ayakları topuklarla beraber yıkamak.",
                "2. Sünnetler: Niyet etmek, euzü-besmele ile başlamak, elleri bileklere kadar 3 defa yıkamak, misvak veya fırça kullanmak, ağza ve burna üçer defa bolca su vermek (mazmaza ve istinşak), kulakları ve boynu meshetmek.",
                "3. Müstehablar (Edepler): Kıbleye yönelmek, suyu israf etmemek, organları sırasıyla (tertib) ve peş peşe ara vermeden yıkamak, sağ uzuvlardan başlamak ve sonunda Kelime-i Şehadet getirmek."
            ),
            evidences = "«Ey iman edenler! Namaza kalkacağınız zaman yüzlerinizi ve dirseklere kadar ellerinizi yıkayın; başlarınızı meshedip topuklara kadar ayaklarınızı yıkayın.» (Mâide Suresi, 6)"
        ),
        IlmihalItem(
            id = "tr_abdest_2",
            category = "Abdest & Gusül",
            title = "Abdesti Bozan ve Bozmayan Durumlar",
            summary = "Hangi haller abdesti bozar, hangileri abdesti yenilemeyi gerektirmez?",
            details = listOf(
                "Abdesti Bozanlar:",
                "• Ön veya arkadan herhangi bir şeyin (idrar, dışkı, gaz, mezi, vedî vb.) çıkması.",
                "• Vücuttan kan, irin gibi akıcı bir maddenin çıkıp yara kenarından taşması.",
                "• Ağız dolusu kusmak (safra, yemek veya su).",
                "• Uzanarak, yan yatarak veya bir yere dayanarak uyumak.",
                "• Rükûlu ve secdeli namaz kılarken yanındakinin işitebileceği sesle gülmek.",
                "• Bayılmak, sarhoş olmak, cinnet veya aklın muvakkat zail olması.",
                "Abdesti Bozmayanlar:",
                "• Ağlamak, gözyaşı, terlemek, tırnak kesmek, saç/bıyık traşı olmak.",
                "• Oturarak uyuklamak (makat yere tam yerleşik iken).",
                "• Yaradan çıkan kanın yara mahallinde kalıp yayılmaması (Hanefi mezhebine göre)."
            ),
            evidences = "Resûlullah (s.a.v): «Abdesti bozulan kimse yeniden abdest almadıkça namazı kabul olunmaz.» buyurmuştur. (Buhârî, Vudû 2)"
        ),
        IlmihalItem(
            id = "tr_gusul_1",
            category = "Abdest & Gusül",
            title = "Gusül (Boy Abdesti) ve Farzları",
            summary = "Guslün 3 farzı, sünneti ve boy abdestini gerektiren haller",
            details = listOf(
                "1. Guslün 3 Farzı: 1. Ağza bol su alıp boğaza kadar çalkalamak (Mazmaza), 2. Burna su çekip genze kadar yıkamak (İstinşak), 3. Bütün vücudu kuru bir kıl dibi dahi kalmayacak şekilde tepeden tırnağa yıkamak.",
                "2. Guslü Farz Kılan Haller: Cünüplük (ihtilam veya cinsel beraberlik), kadınların hayız (âdet) ve nifas (lohusalık) kanamalarının sona ermesi.",
                "3. Sünnete Uygun Gusül: Besmele ve niyet ile başlamak, avret yerlerini yıkayıp necaseti gidermek, tam bir namaz abdesti almak, sonra başa 3, sağ omuza 3, sol omuza 3 defa su döküp tüm bedeni ovalamaktır."
            ),
            evidences = "«Eğer cünüp iseniz iyice temizlenin (boy abdesti alın)...» (Mâide Suresi, 6)"
        ),
        IlmihalItem(
            id = "tr_kadin_1",
            category = "Abdest & Gusül",
            title = "Kadınlara Mahsus Haller: Hayız, Nifas ve İstihaze",
            summary = "Âdet, lohusalık ve özür kanamalarına dair fıkhi hükümler",
            details = listOf(
                "1. Hayız (Âdet): En az 3 gün (72 saat), en fazla 10 gündür. Bu sürede namaz kılınmaz ve oruç tutulmaz. Namazlar kaza edilmez, oruçlar daha sonra gününe gün kaza edilir.",
                "2. Nifas (Lohusalık): Doğumdan sonraki kanamadır. Azami süresi 40 gündür. Kan kesildiği an gusledilip ibadetlere başlanır.",
                "3. İstihaze (Özür Kanı): Hayız ve nifas müddetleri dışındaki damar kanamasıdır. İbadetlere engel değildir; her namaz vakti için yeni bir abdest alınarak namaz kılınır ve oruç tutulur.",
                "4. Hayız ve nifas halinde Kur'an'a el sürülmez ve Kâbe tavaf edilmez."
            ),
            evidences = "Hz. Âişe (r.a) naklediyor: «Biz Resûlullah döneminde hayız olurduk; bize tutamadığımız oruçları kaza etmemiz emredilir, kılamadığımız namazları kaza etmemiz emredilmezdi.» (Müslim, Hayz 69)"
        ),
        IlmihalItem(
            id = "tr_teyemmum_1",
            category = "Abdest & Gusül",
            title = "Teyemmüm: Su Bulunmadığında Toprakla Temizlik",
            summary = "Teyemmümün 2 farzı, şartları ve uygulanış usulü",
            details = listOf(
                "1. Meşru Sebepler: Temiz suyun bulunamaması (yaklaşık 2 km civarında su yoksa) veya hastalık, soğuk, tehlike sebebiyle suyu kullanmanın sağlık açısından zararlı olması.",
                "2. Teyemmümün 2 Farzı: 1. Niyet etmek, 2. İki darp (elleri temiz toprak veya toprak cinsinden bir taşa vurup birincisinde yüzü, ikincisinde kolları dirseklere kadar meshetmek).",
                "3. Yapılışı: Euzü-besmele çekilir, eller parmaklar açık olarak temiz toprağa vurulup silkelenir ve yüz meshedilir. Tekrar vurulup sol elle sağ kol, sağ elle sol kol dirseklere kadar meshedilir.",
                "4. Suyu bulmak veya kullanma engeli kalktığında teyemmüm bozulur."
            ),
            evidences = "«...Su bulamazsanız temiz bir toprakla teyemmüm edin; yüzlerinizi ve ellerinizi onunla meshedin. Allah size güçlük çıkarmak istemez...» (Mâide Suresi, 6)"
        ),
        IlmihalItem(
            id = "tr_mest_1",
            category = "Abdest & Gusül",
            title = "Mestler ve Sargı Üzerine Mesh Hükümleri",
            summary = "Mest giyme şartları, mesh süreleri ve sargı üzerine mesh",
            details = listOf(
                "1. Mest Şartları: Mestlerin abdestli olarak giyilmiş olması, topukları örtmesi, su geçirmemesi ve kendi kendine ayakta durabilecek kalınlıkta olması gerekir.",
                "2. Mesh Süresi: Mukim (evinde/şehrinde olan) kimse için 24 saat (1 gün 1 gece); Seferî (yolcu) kimse için 72 saat (3 gün 3 gece) geçerlidir. Süre, mest giyildikten sonra abdestin ilk bozulduğu andan itibaren başlar.",
                "3. Yapılışı: El ıslatılarak mestin üst kısmına parmaklar açık şekilde parmak uçlarından yukarıya doğru çekilir.",
                "4. Sargı/Alçı Üzerine Mesh: Kırık veya yaradaki sargının çoğu ıslak elle meshedilir; süresi yoktur, yara iyileşene kadar devam eder."
            ),
            evidences = "Hz. Ali (r.a): «Eğer din re'y (şahsi akıl) ile olsaydı, mestlerin altını meshetmek üstünü meshetmekten daha evlâ olurdu. Oysa ben Resûlullah'ın mestlerin üstünü meshettiğini gördüm.» demiştir. (Ebû Dâvûd, Tahâret 63)"
        ),
        IlmihalItem(
            id = "tr_necaset_1",
            category = "Abdest & Gusül",
            title = "Necaset Türleri (Galîza & Hafîfe) ve Temizleme",
            summary = "Ağır ve hafif pislikler, namaza engel olan miktarlar",
            details = listOf(
                "1. Necaset-i Galîza (Ağır Pislik): İnsan idrarı, dışkısı, meni, şarap, domuz eti/yağı, kan, leş ve eti yenmeyen hayvanların idrar ve pislikleri. Katı ise yaklaşık 1 dirhem (3 gr), sıvı ise el ayası kadarından fazlası namaza engeldir.",
                "2. Necaset-i Hafîfe (Hafif Pislik): Eti yenen ehlî hayvanların idrar ve pislikleri, yırtıcı kuşların pislikleri. Bulaştığı uzvun veya elbisenin dörtte birinden fazlası namaza engeldir.",
                "3. Temizleme Usulü: Gözle görünen pislikler rengi ve kokusu gidene kadar yıkanır; görünmeyenler 3 defa yıkanıp her defasında iyice sıkılarak temizlenir."
            ),
            evidences = "«Elbiseni temiz tut ve her türlü pislikten sakın.» (Müddessir Suresi, 4-5)"
        ),

        // --- NAMAZ REHBERİ ---
        IlmihalItem(
            id = "tr_namaz_1",
            category = "Namaz Rehberi",
            title = "Namazın 12 Farzı (6 Şart, 6 Rükün)",
            summary = "Namazın dışındaki 6 şart ve içindeki 6 ana rükün",
            details = listOf(
                "Namazın Dışındaki Şartları (6 Farz):",
                "• Hadesten Taharet: Abdestsiz ise abdest almak, cünüp ise gusletmek.",
                "• Necasetten Taharet: Beden, elbise ve namaz kılınacak yeri pisliklerden temizlemek.",
                "• Setr-i Avret: Avret yerlerini örtmek (Erkeklerde göbekle diz kapağı arası; kadınlarda yüz, el ve ayaklar hariç bütün beden).",
                "• İstikbal-i Kıble: Kâbe cihetine yönelmek.",
                "• Vakit: Kılınacak namazın vaktinin girmiş olması.",
                "• Niyet: Hangi namazı kılacağına kalben azmetmek.",
                "Namazın İçindeki Rükünleri (6 Farz):",
                "• İftitah Tekbiri: 'Allahu Ekber' diyerek namaza başlamak.",
                "• Kıyam: Gücü yetenin ayakta durması.",
                "• Kıraat: Kur'an'dan en az bir kısa sure veya üç kısa ayet okumak.",
                "• Rükû: Elleri dizlere dayayarak eğilmek.",
                "• Secde: Alın, burun, eller, dizler ve ayak parmaklarını yere koymak.",
                "• Ka'de-i Ahîre: Namaz sonunda Tahiyyat okuyacak kadar oturmak."
            ),
            evidences = "«Namazı dosdoğru kılın; çünkü namaz müminler üzerine vakitleri belirlenmiş bir farzdır.» (Nisâ Suresi, 103)"
        ),
        IlmihalItem(
            id = "tr_namaz_2",
            category = "Namaz Rehberi",
            title = "Namazın Vacipleri ve Terk Edilme Hükmü",
            summary = "Namazı tamamlayan vacipler ve sehiv secdesi gerektiren haller",
            details = listOf(
                "1. Fatiha Suresini okumak ve farzların ilk iki rekatında Fatiha'dan sonra zamm-ı sure eklemek.",
                "2. Farz namazlarda ilk iki rekatta kıraati önce yapmak, Fatiha'yı sureden önce okumak.",
                "3. Rükûdan doğrulmak (Kavme) ve iki secde arasında bir kere 'Sübhânallâh' diyecek kadar oturmak (Celse) ve Ta'dîl-i Erkân'a uymak.",
                "4. Üç veya dört rekatlı namazlarda birinci oturuşu (Ka'de-i Ûlâ) yapmak ve sadece Tahiyyat okumak.",
                "5. Namazın sonunda iki tarafa 'Esselâmü aleyküm ve rahmetullâh' diyerek selam vermek.",
                "6. Vitir namazında Kunut tekbiri almak ve Kunut dualarını okumak.",
                "7. Bayram namazı zevâid tekbirlerini almak.",
                "Hükmü: Vacip kasten terk edilirse namazı yeniden kılmak vaciptir; unutularak terk edilirse sehiv secdesi ile telafi edilir."
            ),
            evidences = "Resûlullah (s.a.v): «Beni namazı nasıl kılarken gördüyseniz, siz de öyle kılın.» buyurmuştur. (Buhârî, Ezân 18)"
        ),
        IlmihalItem(
            id = "tr_namaz_3",
            category = "Namaz Rehberi",
            title = "Namazı Bozan ve Mekruh Kılan Durumlar",
            summary = "Namazın sıhhatine zarar veren ve sevabını azaltan haller",
            details = listOf(
                "Namazı Bozan Haller (Müfsidât):",
                "• Konuşmak, inlemek veya 'ah, of' demek (dünyalık bir dertten dolayı).",
                "• Bir şey yiyip içmek (ağızdaki susam tanesinden büyük şeyi yutmak).",
                "• Göğsü kıbleden çevirmek.",
                "• Amel-i kesîr: Dışarıdan bakanın namazda olmadığını zannedeceği kadar çok hareket etmek.",
                "• Yanındakinin işiteceği kadar sesli gülmek (abdesti de bozar).",
                "• Avret yerinin dörtte birinin bir rükün süresince açık kalması.",
                "Namazın Mekruhları:",
                "• Elbiseyle veya bedenle lüzumsuz oynamak, parmak çıtlatmak.",
                "• Gözleri yummak veya yukarı dikmek.",
                "• Sıkışık abdestle veya yemek hazır iken namaza durmak."
            ),
            evidences = "«Müminler gerçekten kurtuluşa ermişlerdir; onlar ki namazlarında derin bir saygı (huşû) içindedirler.» (Mü'minûn Suresi, 1-2)"
        ),
        IlmihalItem(
            id = "tr_namaz_4",
            category = "Namaz Rehberi",
            title = "Beş Vakit Namazın Rekatları ve Kılınış Sırası",
            summary = "Günlük 40 rekat namazın sünnet, farz ve vacip dağılımı",
            details = listOf(
                "1. Sabah Namazı (4 Rekat): 2 rekat Sünnet-i Müekkede, 2 rekat Farz.",
                "2. Öğle Namazı (10 Rekat): 4 rekat İlk Sünnet, 4 rekat Farz, 2 rekat Son Sünnet.",
                "3. İkindi Namazı (8 Rekat): 4 rekat Gayr-i Müekkede Sünnet, 4 rekat Farz.",
                "4. Akşam Namazı (5 Rekat): 3 rekat Farz, 2 rekat Sünnet.",
                "5. Yatsı Namazı (13 Rekat): 4 rekat İlk Sünnet, 4 rekat Farz, 2 rekat Son Sünnet, 3 rekat Vitir Vacip.",
                "Toplam: Günde 17 rekat farz, 3 rekat vacip, 20 rekat sünnet olmak üzere toplam 40 rekat kılınır."
            ),
            evidences = "«Gündüzün iki tarafında ve gecenin gündüze yakın vakitlerinde namaz kıl. Şüphesiz iyilikler kötülükleri giderir.» (Hûd Suresi, 114)"
        ),
        IlmihalItem(
            id = "tr_namaz_5",
            category = "Namaz Rehberi",
            title = "Cemaatle Namaz ve İmama Uyma (İktida & Mesbûk)",
            summary = "Cemaatin fazileti, safların intizamı ve namaza geç yetişenin durumu",
            details = listOf(
                "1. Cemaatin Fazileti: Cemaatle kılınan namaz, tek başına kılınan namazdan 27 derece daha faziletlidir.",
                "2. İmama Uyma (İktida): Niyet ederken 'Uydum hazır olan imama' denilir. İmam kıraat yaparken cemaat susup dinler (Hanefi mezhebinde arkasında Fatiha okunmaz). Rükû ve secdelere imamdan önce gidilmez ve önce kalkılmaz.",
                "3. Mesbûk (Geç Kalan): İmama hangi rekatta yetişirse tekbir alıp uyar. İmam sağa sola selam verince kalkar, kılamadığı rekatları sırasıyla sanki tek başına kılıyormuş gibi Fatiha ve zamm-ı sure ile tamamlar.",
                "4. İmam rükûdayken yetişip rükûya dahil olan kimse, o rekata yetişmiş sayılır."
            ),
            evidences = "Resûlullah (s.a.v): «Cemaatle kılınan namaz, tek başına kılınan namazdan yirmi yedi derece daha faziletlidir.» buyurmuştur. (Buhârî, Ezân 30)"
        ),
        IlmihalItem(
            id = "tr_sehiv_1",
            category = "Namaz Rehberi",
            title = "Sehiv Secdesi (Yanılma Secdesi) Halleri ve Yapılışı",
            summary = "Namazda sehiv secdesi ne zaman vacip olur ve nasıl yapılır?",
            details = listOf(
                "1. Sebebi: Namazın vaciplerinden birinin unutularak terk edilmesi veya geciktirilmesi; yahut farzlardan birinin tehir edilmesi halinde vacip olur.",
                "2. Yapılış Usulü: Son oturuşta yalnız 'Tahiyyat' duası okunur. Ardından sadece sağ tarafa selam verilir. 'Allahu Ekber' denilerek peş peşe iki defa secdeye varılır ve üçer defa tesbih çekilir.",
                "3. Secdelerden sonra tekrar oturulup Tahiyyat, Salli-Barik ve Rabbena duaları okunarak her iki tarafa selam verilip namaz ikmal edilir.",
                "4. İmama uyan kimse (muktedî) yanılırsa sehiv secdesi yapmaz; imam yanılırsa cemaat de onunla birlikte sehiv secdesi yapar."
            ),
            evidences = "Resûlullah (s.a.v): «Biriniz namazında şüpheye düşerse doğruyu araştırsın ve namazını tamamlasın; sonra selam verip iki secde yapsın.» buyurmuştur. (Buhârî, Salât 31)"
        ),
        IlmihalItem(
            id = "tr_cuma_1",
            category = "Namaz Rehberi",
            title = "Cuma Namazının Farziyeti, Şartları ve Kılınışı",
            summary = "Cuma namazının kime farz olduğu, hutbe adabı ve rekatları",
            details = listOf(
                "1. Kimlere Farzdır: Hür, ergen, akıllı, mukim (yolcu olmayan), sağlıklı ve camiye gidebilecek mazereti olmayan her erkek Müslümana farz-ı ayındır.",
                "2. Şartları: Vaktin öğle vakti olması, cemaat bulunması, hutbe okunması ve devletin/iznin bulunması.",
                "3. Kılınışı: 4 rekat Cuma'nın İlk Sünneti kılınır. Minbere çıkılıp iç ezan okunur ve hutbe dinlenir (hutbe esnasında konuşmak harama yakındır). Ardından kamet getirilerek 2 rekat Cuma Farzı cemaatle kılınır. Sonra 4 rekat Cuma'nın Son Sünneti, 4 rekat Zühr-i Âhir ve 2 rekat Vaktin Sünneti kılınır.",
                "4. Cuma namazı kılan kimseden o günkü öğle namazı sakıt olur."
            ),
            evidences = "«Ey iman edenler! Cuma günü namaza çağrıldığınız zaman hemen Allah'ı anmaya koşun ve alışverişi bırakın. Eğer bilirseniz bu sizin için daha hayırlıdır.» (Cum'a Suresi, 9)"
        ),
        IlmihalItem(
            id = "tr_bayram_1",
            category = "Namaz Rehberi",
            title = "Bayram Namazları ve Teşrik Tekbirleri",
            summary = "Ramazan ve Kurban bayram namazlarının ilave tekbirlerle kılınışı",
            details = listOf(
                "1. Hükmü: Cuma namazı farz olan kimselere Ramazan ve Kurban bayramı namazlarını kılmak vaciptir. İkişer rekattır ve cemaatle kılınır. Ezan ve kamet okunmaz.",
                "2. 1. Rekat: Sübhaneke okunur, eller kulaklara kaldırılarak 3 ilave tekbir alınır (3.'de eller bağlanır). İmam Fatiha ve sure okuyup rükû ve secdeye gider.",
                "3. 2. Rekat: İmam önce Fatiha ve sure okur, ardından 3 ilave tekbir alınır. 4. tekbirle rükûya varılır ve namaz tamamlanır. Namazdan sonra hutbe okunur.",
                "4. Teşrik Tekbirleri: Kurban bayramı arefe günü sabah namazından bayramın 4. günü ikindi namazına kadar (toplam 23 vakit) her farz namazın ardından vacip olarak tekbir getirilir: 'Allâhü ekber Allâhü ekber, lâ ilâhe illallâhü vallâhü ekber, Allâhü ekber ve lillâhi'l-hamd'."
            ),
            evidences = "«Rabbini hamd ile tesbih et ve O'na tekbir getir.» (İsrâ Suresi, 111)"
        ),
        IlmihalItem(
            id = "tr_cenaze_1",
            category = "Namaz Rehberi",
            title = "Cenaze Namazının Farzları ve Kılınışı",
            summary = "Farz-ı kifâye olan cenaze namazının 4 tekbiri ve duaları",
            details = listOf(
                "1. Hükmü: Müslüman olarak vefat eden bir kimsenin cenaze namazını kılmak yaşayan Müslümanlar üzerine Farz-ı Kifâyedir.",
                "2. 2 Farzı: 1. Dört defa tekbir almak, 2. Ayakta kılmak (Kıyam). Rükû ve secdesi yoktur.",
                "3. Kılınışı:",
                "• 1. Tekbir: 'Allahu Ekber' denilip eller bağlanır ve 've celle senâük' ilavesiyle Sübhâneke okunur.",
                "• 2. Tekbir: El kaldırılmadan tekbir alınır, Salli ve Bârik duaları okunur.",
                "• 3. Tekbir: Tekbir alınır ve Cenaze Duası (bilmeyenler Rabbena dualarını veya Fatiha'yı dua niyetiyle) okur.",
                "• 4. Tekbir: Tekbir alınıp sağa ve sola selam verilerek namaz tamamlanır."
            ),
            evidences = "Resûlullah (s.a.v): «Kim bir cenazenin namazını kılıncaya kadar hazır bulunursa ona bir kırat (Uhud dağı kadar) ecir vardır...» buyurmuştur. (Buhârî, Cenâiz 59)"
        ),
        IlmihalItem(
            id = "tr_tilavet_1",
            category = "Namaz Rehberi",
            title = "Tilavet Secdesi ve Secde Ayetleri",
            summary = "Kur'an-ı Kerim'deki 14 secde ayetinin okunması ve yapılışı",
            details = listOf(
                "1. Hükmü: Kur'an-ı Kerim'de geçen 14 secde ayetinden birini okuyan veya işiten kimsenin tilavet secdesi yapması vaciptir.",
                "2. Yapılışı: Abdestli olarak kıbleye yönelinir. Niyet edilir, el kaldırmadan 'Allahu Ekber' diyerek doğrudan secdeye varılır.",
                "3. Secdede 3 defa 'Sübhâne Rabbiye'l-a'lâ' denildikten sonra 'Allahu Ekber' denilerek ayağa kalkılır ve 'Semi'nâ ve eta'nâ gufrâneke Rabbenâ ve ileyke'l-masîr' denir.",
                "4. Namaz içinde secde ayeti okunursa; hemen ardından secdeye varılıp kalkılarak kıraate devam edilir."
            ),
            evidences = "«Onlara Rahman'ın ayetleri okunduğu zaman ağlayarak secdeye kapanırlardı.» (Meryem Suresi, 58)"
        ),
        IlmihalItem(
            id = "tr_sefer_1",
            category = "Namaz Rehberi",
            title = "Yolcu (Seferî) Namazı ve Kasr Hükümleri",
            summary = "Seferilik mesafesi, namazların kısaltılması ve oruç ruhsatı",
            details = listOf(
                "1. Seferîlik Ölçüsü: En az yaklaşık 90 km (18 saatlik yaya yolu) mesafeye gitmek üzere yola çıkan ve gideceği yerde 15 günden az kalmaya niyet eden kimse seferîdir.",
                "2. Dört Rekatların Kısaltılması (Kasr): 4 rekatlık farz namazlar (Öğle, İkindi, Yatsı) ikişer rekat kılınır. Bu kısaltma Hanefi mezhebinde ruhsat değil, azimettir (vaciptir).",
                "3. Sabah, Akşam ve Vitir namazları asla kısaltılmaz aynen kılınır.",
                "4. Seferî kimse mukim imama uyarsa namazını 4 rekat olarak tamamlar; seferî imam olursa cemaate 'Ben seferiyim, siz tamamlayın' der ve selam verir.",
                "5. Seferî kimse dilerse Ramazan orucunu erteleyip daha sonra kaza edebilir."
            ),
            evidences = "«Yeryüzünde sefere çıktığınız zaman kâfirlerin size fenalık yapmasından endişe ederseniz, namazı kısaltmanızda size bir günah yoktur.» (Nisâ Suresi, 101)"
        ),
        IlmihalItem(
            id = "tr_kaza_1",
            category = "Namaz Rehberi",
            title = "Kaza Namazları ve Tertip Sahibi Olma",
            summary = "Vaktinde kılınamayan namazların borcu ve tertip hükümleri",
            details = listOf(
                "1. Farziyeti: Meşru bir mazeretle veya gafletle vaktinde kılınamayan farz ve vitir namazlarını ilk fırsatta kaza etmek farzdır.",
                "2. Kılınış Şekli: Kazaya kalan sabah 2, öğle 4, ikindi 4, akşam 3, yatsı 4 ve vitir 3 rekat olarak aynen vaktindeki gibi kaza edilir.",
                "3. Tertip Sahibi: Kazaya kalmış namazlarının toplamı 6 vakti aşmayan kimse 'Sahib-i Tertip'tir; kaza namazını kılmadan vakit namazını kılamaz.",
                "4. Kerahet Vakitleri: Güneş doğarken (ilk 45 dk), zeval vaktinde (öğleye 45 dk kala) ve güneş batarken (akşama 45 dk kala) kaza namazı kılınmaz."
            ),
            evidences = "Resûlullah (s.a.v): «Kim uyuyakalır veya unutarak bir namazı kaçırırsa, hatırladığı zaman onu hemen kılsın. Onun bundan başka kefareti yoktur.» buyurmuştur. (Buhârî, Mevâkît 37)"
        ),
        IlmihalItem(
            id = "tr_nafile_1",
            category = "Namaz Rehberi",
            title = "Sünnet ve Nafile Namazlar (Teheccüd, Kuşluk, Evvabin, Tesbih)",
            summary = "Kulun Allah'a yakınlaşmasını sağlayan faziletli nafile namazlar",
            details = listOf(
                "1. Teheccüd Namazı: Yatsıdan sonra bir miktar uyuyup gecenin son üçte birinde kılınan 2 ila 8 rekatlık çok faziletli gece namazıdır.",
                "2. Duhâ (Kuşluk) Namazı: Güneş doğduktan yaklaşık 45-50 dakika sonra zeval vaktine kadar kılınan 2, 4 veya 8 rekatlık namazdır.",
                "3. Evvâbîn Namazı: Akşam namazının sünnetinden sonra kılınan 6 rekatlık tövbe edenlerin namazıdır.",
                "4. Tahiyyetü'l-Mescid: Camiye girildiğinde oturmadan önce mescidi selamlama niyetiyle kılınan 2 rekatlık namazdır.",
                "5. Tesbih Namazı: 4 rekatta toplam 300 defa 'Sübhânallâhi ve'l-hamdü lillâhi ve lâ ilâhe illallâhü vallâhü ekber' tesbihi okunan af ve mağfiret namazıdır.",
                "6. İstihâre ve Hâcet Namazı: Bir işin hayırlı olup olmadığını anlamak veya meşru bir ihtiyacın karşılanması için kılınan 2 rekatlık namazlardır."
            ),
            evidences = "«Gecenin bir kısmında da sana mahsus bir nafile olmak üzere teheccüd namazı kıl. Umulur ki Rabbin seni Makam-ı Mahmud'a ulaştırır.» (İsrâ Suresi, 79)"
        ),

        // --- ORUÇ & RAMAZAN ---
        IlmihalItem(
            id = "tr_oruc_1",
            category = "Oruç & Ramazan",
            title = "Orucun Çeşitleri ve Niyet Vakitleri",
            summary = "Farz, vacip, sünnet oruçlar ve geçerli niyet ölçüleri",
            details = listOf(
                "1. Oruç Çeşitleri: Farz (Ramazan ve kazası), Vacip (Adak ve bozulan nafilenin kazası), Sünnet (Pazartesi-Perşembe, Aşure, Arefe, Şevval 6 gün), Mekruh (Yalnız Cuma günü veya bayram günlerinde tutulan oruç).",
                "2. Niyet Vakti: Ramazan orucu ve nafile oruçlarda niyet, akşamdan ertesi gün kaba kuşluk vaktine (öğleden önceki 1 saat) kadar yapılabilir.",
                "3. Kaza, keffaret ve adak oruçlarında ise mutlaka imsak vaktinden önce niyet edilmesi ve orucun tayin edilmesi şarttır.",
                "4. Niyet Kalbendir; 'Niyet ettim Allah rızası için bugünkü Ramazan orucunu tutmaya' demek müstehabdır."
            ),
            evidences = "«Ey iman edenler! Allah'a karşı gelmekten sakınmanız için oruç, sizden öncekilere farz kılındığı gibi size de farz kılındı.» (Bakara Suresi, 183)"
        ),
        IlmihalItem(
            id = "tr_oruc_2",
            category = "Oruç & Ramazan",
            title = "Orucu Bozan ve Sadece Kazayı Gerektiren Haller",
            summary = "Hangi durumlarda sadece gününe gün kaza orucu tutulur?",
            details = listOf(
                "1. Unutarak yiyip içtikten sonra orucun bozulduğunu zannederek bilerek yiyip içmek.",
                "2. Abdest alırken boğaza veya burna elde olmadan su kaçması.",
                "3. Besin değeri olmayan veya yenmesi adet olmayan bir şeyi (toprak, kağıt, pamuk vb.) yutmak.",
                "4. Zorlama (ikrah) altında kalarak orucunu açmak.",
                "5. İmsak vaktinin girmediğini veya iftar vaktinin girdiğini zannederek yanılıp yemek.",
                "6. Ağır hastalık, seferilik, gebelik veya emzirme sebebiyle orucu açmak.",
                "7. İlaçlı burun damlası veya kulağa damlatılan ilacın boğaza ulaşması."
            ),
            evidences = "«...Kim hasta veya yolculukta olursa, tutamadığı günler sayısınca başka günlerde kaza etsin...» (Bakara Suresi, 185)"
        ),
        IlmihalItem(
            id = "tr_oruc_3",
            category = "Oruç & Ramazan",
            title = "Orucu Bozan ve Keffaret (60+1 Gün) Gerektiren Durumlar",
            summary = "Ramazan hürmetini bilerek çiğnemenin ağır cezası",
            details = listOf(
                "1. Keffaret Nedir? Ramazan ayında niyet edilmiş bir farz orucu hiçbir meşru mazeret (hastalık, seferilik vb.) olmaksızın bilerek, isteyerek gıda veya keyif verici bir şeyi yemek, içmek ya da cinsel ilişkide bulunmaktır.",
                "2. Cezası: Peş peşe ara vermeksizin 60 gün oruç tutmaktır (artı bozulan gün için 1 gün kaza).",
                "3. Gücü yetmeyen (yaşlılık veya kronik hastalık sebebiyle) kimse 60 fakiri sabah-akşam doyurur veya bedelini verir.",
                "4. Kaza ve nafile oruçların bozulmasında keffaret gerekmez, sadece 1 gün kaza gerekir."
            ),
            evidences = "Ebû Hüreyre (r.a) naklediyor: Bir adam Peygamber Efendimize gelerek 'Helak oldum!' dedi. Efendimiz (s.a.v) ona sırasıyla köle azat etmeyi, güç yetiremezse iki ay peş peşe oruç tutmayı, buna da gücü yetmezse altmış fakiri doyurmayı emretti. (Buhârî, Savm 30)"
        ),
        IlmihalItem(
            id = "tr_oruc_4",
            category = "Oruç & Ramazan",
            title = "Orucu Bozmayan Durumlar ve Güncel Tıbbi Konular",
            summary = "Aşı, kan aldırma, göz damlası, banyo ve diş fırçalama hükümleri",
            details = listOf(
                "Orucu Asla Bozmayan Haller:",
                "• Unutarak yemek-içmek (hatırlandığı an hemen ağızdakini çıkarmak şartıyla).",
                "• Göze damla damlatmak, kulak zarı delik olmayan kulağa damla damlatmak.",
                "• Tedavi amaçlı aşı ve besleyici/vitamin içermeyen enjeksiyonlar (Din İşleri Yüksek Kurulu fetvası).",
                "• Kan aldırmak, hacamat yaptırmak, kan vermek.",
                "• Banyo yapmak, serinlemek için duş almak veya yüzmek (su yutmamak kaydıyla).",
                "• Misvak veya diş fırçası kullanmak (macun boğaza kaçmamak şartıyla).",
                "• Parfüm koklamak, esans sürmek, tırnak kesmek veya traş olmak."
            ),
            evidences = "Resûlullah (s.a.v): «Kim oruçlu olduğunu unutup da yer veya içerse orucunu tamamlasın. Çünkü ona Allah yedirmiş ve içirmiştir.» buyurmuştur. (Buhârî, Savm 26)"
        ),
        IlmihalItem(
            id = "tr_oruc_5",
            category = "Oruç & Ramazan",
            title = "Oruç Tutmamayı Mübah Kılan Haller, Fidye ve İskat",
            summary = "Şer'i mazeretler, oruç tutamayan yaşlıların fidye hesabı",
            details = listOf(
                "1. Şer'i Mazeretler: Şiddetli hastalık, yolculuk (seferîlik), hamilelik, emzirme, aşırı açlık/susuzluk tehlikesi ve ileri yaşta güç yetirememe.",
                "2. Fidye: İyileşme ümidi olmayan kronik hastalar ve oruca takat getiremeyen pir-i fâniler (yaşlılar), tutamadıkları her gün için bir fidye (bir fitre miktarı / fakirin bir günlük doyumu) verirler.",
                "3. İyileşen hasta daha sonra orucunu kaza ederse önceden verdiği fidyeler nafile sadakaya dönüşür.",
                "4. Vefat edip üzerinde oruç borcu kalan kimsenin bıraktığı mirastan vasiyeti üzerine iskat-ı savm (fidye) ödenir."
            ),
            evidences = "«...Oruç tutmaya güçleri yetmeyenlere bir yoksulu doyuracak fidye gerekir. Kim gönülden bir hayır yaparsa bu kendisi için daha hayırlıdır...» (Bakara Suresi, 184)"
        ),
        IlmihalItem(
            id = "tr_fitre_1",
            category = "Oruç & Ramazan",
            title = "Fıtır Sadakası (Fitre) ve İtikâf Sünneti",
            summary = "Fitrenin vacip oluşu, miktarı, verileceği yerler ve itikaf",
            details = listOf(
                "1. Fıtır Sadakası (Fitre): Ramazan ayına kavuşan ve temel ihtiyaçlarının üzerinde nisap miktarı mala sahip olan her Müslümanın bayram namazından önce vermesi vacip olan sadakadır.",
                "2. Miktarı: Bir fakirin bir günlük iki öğünlük asgari gıda ihtiyacı karşılığıdır. Kişi kendisi ve bakmakla yükümlü olduğu küçük çocukları adına verir.",
                "3. Kimlere Verilir: Zekât verilebilecek yoksullara verilir; anne-baba, büyükanne/dede ve çocuklara/torunlara verilmez.",
                "4. İtikâf Sünneti: Ramazan'ın son 10 gününde dünya kelamından ve işlerinden uzaklaşıp camide ibadet ve tefekküre çekilmektir. Sünnet-i müekkededir."
            ),
            evidences = "İbn Ömer (r.a): «Resûlullah (s.a.v), fıtır sadakasını hür-köle, kadın-erkek her Müslüman üzerine bir sâ' hurma veya arpa olarak farz kıldı ve bayram namazından önce verilmesini emretti.» demiştir. (Buhârî, Zekât 70)"
        ),

        // --- ZEKÂT, SADAKA & İNFAK ---
        IlmihalItem(
            id = "tr_zekat_1",
            category = "Zekât & Sadaka",
            title = "Zekâtın Farziyeti, Nisap Miktarı (80.18 gr) ve Şartları",
            summary = "Kimler zekâtla mükelleftir ve zekâtın farz olma kriterleri nelerdir?",
            details = listOf(
                "1. Farziyet Şartları: Müslüman, hür, akıl baliğ olmak ve tam mülkiyete sahip olmak.",
                "2. Nisap Şartı: Aslî ihtiyaçlar (ev, binek, ev eşyası, meslek aletleri) ve borçlar çıktıktan sonra en az 80.18 gram altın (veya buna denk nakit para, gümüş, döviz, ticaret malı) değerine sahip olmak.",
                "3. Hâvelân-ı Havl: Nisap miktarı malın üzerinden 1 tam kamerî yılın (354 gün) geçmiş olması şarttır.",
                "4. Nâmî (Artıcı) Olma: Malın kendiliğinden çoğalma veya ticaret yoluyla artma potansiyeline sahip olması gerekir."
            ),
            evidences = "«Namazı dosdoğru kılın, zekâtı verin ve rükû edenlerle birlikte siz de rükû edin.» (Bakara Suresi, 43)"
        ),
        IlmihalItem(
            id = "tr_zekat_2",
            category = "Zekât & Sadaka",
            title = "Zekât Oranları (Nakit %2.5, Öşür 1/10 ve 1/20)",
            summary = "Altın, nakit, ticaret malları, tarım ürünleri ve hayvanların zekâtı",
            details = listOf(
                "1. Altın, Gümüş, Nakit Para ve Ticaret Malları: Kırkta bir (%2.5 / 1/40) oranında zekât verilir.",
                "2. Toprak Mahsulleri (Öşür): Yağmur veya nehir suyuyla masrafsız sulanan arazilerde onda bir (1/10); motor, kuyu ve masraflı sulama ile yetiştirilenlerde yirmide bir (1/20) oranında hasat günü verilir.",
                "3. Küçükbaş Hayvanlar (Koyun/Keçi): 40'tan 120'ye kadar 1 koyun; 121'den 200'e kadar 2 koyun verilir.",
                "4. Büyükbaş Hayvanlar (Sığır/Manda): 30 sığırda 2 yaşına basmış 1 buzağı; 40 sığırda 3 yaşına basmış 1 dana verilir.",
                "5. Madenler ve Defineler: Beşte bir (1/5 / %20) oranında devlete/fakirlere verilir."
            ),
            evidences = "«Hasat günü onun hakkını (öşür ve zekâtını) verin; israf etmeyin...» (En'âm Suresi, 141)"
        ),
        IlmihalItem(
            id = "tr_zekat_3",
            category = "Zekât & Sadaka",
            title = "Zekât Kimlere Verilir, Kimlere Verilmez?",
            summary = "Tevbe Suresi 60. ayete göre zekâtın 8 sarf yeri ve yasak kimseler",
            details = listOf(
                "Zekât Verilecek Kimseler (Tevbe 60):",
                "1. Fakirler (Nisap miktarı malı olmayanlar).",
                "2. Miskinler (Hiçbir şeyi olmayan çaresizler).",
                "3. Borçlular (Borcunu ödeyemeyecek durumda olanlar).",
                "4. Yolda kalmışlar (Memleketinde zengin olsa bile seferde parasız kalanlar).",
                "5. Allah yolunda olanlar (İlim talebeleri, cihat edenler).",
                "6. Zekât memurları ve kalpleri İslam'a ısındırılacak olanlar (Müellefe-i Kulûb).",
                "Zekât Verilemeyecek Kimseler:",
                "• Usûl (Anne, baba, dede, nine) ve Fürû' (Çocuklar ve torunlar).",
                "• Karı-koca birbirine veremez.",
                "• Zengin kimselere ve gayrimüslimlere zekât verilmez (ancak nafile sadaka verilebilir)."
            ),
            evidences = "«Sadakalar (zekâtlar) Allah'tan bir farz olarak ancak yoksullara, düşkünlere, zekât toplayan memurlara, kalpleri İslam'a ısındırılacak olanlara, esirlere, borçlulara, Allah yolundakilere ve yolda kalmışlara aittir.» (Tevbe Suresi, 60)"
        ),
        IlmihalItem(
            id = "tr_zekat_4",
            category = "Zekât & Sadaka",
            title = "Sadaka-i Câriye, Karz-ı Hasen ve İnfak Şuuru",
            summary = "Öldükten sonra da sevabı devam eden hayırlar ve güzel borç",
            details = listOf(
                "1. Sadaka-i Câriye: İnsanların faydalanacağı cami, okul, çeşme, köprü, hastane yaptırmak, ağaç dikmek veya faydalı ilmi eser bırakmaktır. Kişi vefat etse de amel defteri kapanmaz.",
                "2. Karz-ı Hasen (Güzel Borç): İhtiyaç sahibi bir Müslümana faizsiz ve karşılıksız sırf Allah rızası için borç para vermektir; sadakadan daha faziletli sayılmıştır.",
                "3. Sadakanın Edebi: Sağ elin verdiğini sol el bilmeyecek şekilde gizli vermek, başa kakmamak ve malın en temizinden harcamaktır."
            ),
            evidences = "Resûlullah (s.a.v): «İnsan ölünce üç şey hariç ameli kesilir: Sadaka-i câriye, faydalanılan ilim ve kendisine dua eden hayırlı evlat.» buyurmuştur. (Müslim, Vasiyyet 14)"
        ),

        // --- HAC & KURBAN ---
        IlmihalItem(
            id = "tr_hac_1",
            category = "Hac & Kurban",
            title = "Haccın 3 Farzı, Vacipleri ve Çeşitleri",
            summary = "Haccın şartları, Arafat vakfesi, ziyaret tavafı ve hac türleri",
            details = listOf(
                "1. Haccın 3 Farzı: 1. İhrama girmek (şart), 2. Arafat'ta vakfe yapmak (rükün - Arefe günü zevalden bayram sabahına kadar), 3. Ziyaret Tavafı yapmak (rükün).",
                "2. Haccın Vacipleri: Safa ve Merve arasında Sa'y yapmak, Müzdelife vakfesi, Şeytan taşlamak (Cemerât), saç tıraşı olup ihramdan çıkmak ve Veda Tavafı.",
                "3. Hac Çeşitleri:",
                "• İfrad Haccı: Sadece hac için ihrama girilip umresiz yapılan hac.",
                "• Temettü Haccı: Önce umre yapıp ihramdan çıkmak, ardından hac günlerinde tekrar ihrama girerek hac yapmak (Şükür kurbanı vaciptir).",
                "• Kıran Haccı: Hem umre hem hac için aynı ihramla niyet edilip yapılan en faziletli hac (Şükür kurbanı vaciptir)."
            ),
            evidences = "«Yoluna gücü yetenlerin o evi (Kâbe'yi) haccetmesi, Allah'ın insanlar üzerindeki bir hakkıdır.» (Âl-i İmrân Suresi, 97)"
        ),
        IlmihalItem(
            id = "tr_umre_1",
            category = "Hac & Kurban",
            title = "Umre İbadeti, İhram Yasakları ve Cezaları",
            summary = "Umrenin adımları, dikişli elbise, koku ve tıraş yasakları",
            details = listOf(
                "1. Umrenin 2 Farzı: İhram ve Kâbe'yi tavaf etmek. Vacipleri ise Sa'y yapmak ve saçları tıraş ettirip ihramdan çıkmaktır.",
                "2. İhram Yasakları: Erkekler için dikişli elbise giymek, başı örtmek; koku/parfüm sürünmek, tırnak kesmek, saç/sakal traşı olmak, av hayvanı avlamak ve cinsel münasebet veya buna zemin hazırlamak.",
                "3. Yasak İhlalinin Cezaları: Ağır ihlallerde (büyük cinayet) deve/sığır kesmek (Bedene); orta ihlallerde koyun/keçi kesmek (Dem); hafif ihlallerde ise sadaka vermek gerekir."
            ),
            evidences = "«Haccı da umreyi de Allah için tamamlayın...» (Bakara Suresi, 196)"
        ),
        IlmihalItem(
            id = "tr_kurban_1",
            category = "Hac & Kurban",
            title = "Kurban İbadetinin Hükmü, Nisabı ve Kesim Şartları",
            summary = "Udhiyye kurbanının vacip oluşu, kesilecek hayvanların yaş ve vasıfları",
            details = listOf(
                "1. Hükmü ve Nisabı: Kurban bayramı günlerinde mukim olan ve temel ihtiyaçları dışında nisap miktarı (80.18 gr altın) mala sahip her Müslümana kurban kesmek vaciptir.",
                "2. Kurban Edilecek Hayvanlar:",
                "• Koyun ve Keçi: 1 yaşını doldurmuş olmalıdır (koyun 6 aylık olup 1 yaşındakiler gibi gösterişli ise yeterlidir). 1 kişi adına kesilir.",
                "• Sığır ve Manda: 2 yaşını doldurmuş olmalıdır. 1 kişiden 7 kişiye kadar ortaklaşa kesilebilir (her ortağın niyeti ibadet olmalıdır).",
                "• Deve: 5 yaşını doldurmuş olmalıdır (1 ila 7 kişi ortak olabilir).",
                "3. Hayvanda Bulunmaması Gereken Kusurlar: Bir veya iki gözü kör, yürüyemeyecek kadar topal, dişlerinin çoğu dökülmüş, kulağı/kuyruğu kökünden kesilmiş veya aşırı zayıf hayvan kurban olmaz.",
                "4. Kesim Vakti: Bayram namazı kılındıktan sonra başlar, bayramın 3. günü güneş batana kadar devam eder."
            ),
            evidences = "«Rabbin için namaz kıl ve kurban kes.» (Kevser Suresi, 2)"
        ),
        IlmihalItem(
            id = "tr_kurban_2",
            category = "Hac & Kurban",
            title = "Akîka, Adak ve Nafile Kurbanlar",
            summary = "Yeni doğan bebek için akika kurbanı ve adak etinin hükümleri",
            details = listOf(
                "1. Akîka Kurbanı: Yeni doğan çocuk için Allah'a şükür niyetiyle kesilen kurbandır; müstehab/sünnettir. Eti ailesi ve yakınları tarafından yenebilir.",
                "2. Adak (Nezir) Kurbanı: Bir şartın gerçekleşmesine bağlanan veya mutlak olarak adanan kurbandır; kesilmesi vaciptir. ÖNEMLİ: Adak kurbanının etinden adağı adayan kişi, eşi, anne-babası, dedeleri, çocukları ve torunları ASLA yiyemez; tamamı fakirlere dağıtılmalıdır. Eğer yerlerse yedikleri miktarın bedelini fakirlere sadaka verirler.",
                "3. Şükür ve Nafile Kurban: Herhangi bir vesileyle Allah'a şükretmek amacıyla kesilen nafile kurbanlardır; etinden sahibi yiyebilir."
            ),
            evidences = "Resûlullah (s.a.v): «Her çocuk akîkası ile rehindir; doğumunun yedinci gününde onun adına kurban kesilir, ismi konur ve başı tıraş edilir.» buyurmuştur. (Ebû Dâvûd, Dahâyâ 21)"
        ),

        // --- HELAL, HARAM & TİCARET ---
        IlmihalItem(
            id = "tr_ticaret_1",
            category = "Helal, Haram & Ticaret",
            title = "Helal Kazanç, Ticaret Ahlakı ve Hile Yasağı",
            summary = "İslam'da dürüst ticaret, emanet şuuru ve ölçü-tartı hassasiyeti",
            details = listOf(
                "1. Ticaret Ahlakı: Doğru sözlü olmak, yalan yere yemin etmemek, malın ayıbını ve kusurunu alıcıya açıkça söylemek farzdır.",
                "2. Ölçü ve Tartıda Adalet: Tartıda hile yapmak, gramajdan çalmak veya hileli ambalaj kullanmak en büyük haramlardandır.",
                "3. Karaborsacılık (İhtikâr): İnsanların temel gıda ve ihtiyaç maddelerini fiyatlar artsın diye stoklayıp piyasaya sürmemek haramdır.",
                "4. Şüpheli Kazanç: Helal ve haram sınırları bellidir; takva sahibi tüccar şüpheli olan kazanç kapılarından uzak durur."
            ),
            evidences = "Resûlullah (s.a.v): «Güvenilir ve dürüst Müslüman tüccar, kıyamet gününde peygamberler, sıddîklar ve şehitlerle beraberdir.» buyurmuştur. (Tirmizî, Büyû' 4)"
        ),
        IlmihalItem(
            id = "tr_ticaret_2",
            category = "Helal, Haram & Ticaret",
            title = "Faiz (Ribâ), Tefecilik ve Enflasyon Farkı Hükmü",
            summary = "Her türlü faizin kesin haram oluşu ve güncel finansal meseleler",
            details = listOf(
                "1. Faizin Hükmü: Borç veya vadeli alışverişte anapara üzerine şart koşulan her türlü fazlalık faizdir (ribâ) ve Kur'an'da kesin olarak haram kılınmıştır.",
                "2. Katılım Bankacılığı: Faizsiz fon kullandırma, kâr-zarar ortaklığı (Murabaha/Mudaraba) esasına dayalı helal ticaret modelleri meşrudur.",
                "3. Borçta Enflasyon: Ödünç verilen paranın değer kaybı konusunda borç alırken altın, döviz veya endeks üzerinden anlaşmak caizdir.",
                "4. Faiz Geliri: Zarureten bankada biriken faiz geliri sevap beklemeksizin yoksullara veya hayır kurumlarına verilmelidir."
            ),
            evidences = "«Allah alışverişi helal, faizi ise haram kıldı...» (Bakara Suresi, 275)"
        ),
        IlmihalItem(
            id = "tr_kulhakki_1",
            category = "Helal, Haram & Ticaret",
            title = "Kul Hakkının Ağırlığı ve Helalleşme Usulü",
            summary = "Kul hakkının çeşitleri, affedilme şartı ve ahiretteki iflas tehlikesi",
            details = listOf(
                "1. Kul Hakkı Çeşitleri: Mala yönelik (hırsızlık, dolandırıcılık, gasp), cana yönelik (yaralama, darp), haysiyete yönelik (gıybet, iftira, alay, rencide etme) ve kamu hakkı (kamu malını zimmetine geçirme, kaçak elektrik/su kullanma).",
                "2. Affedilme Şartı: Allah Teâlâ, hak sahibi kul hakkını helal etmedikçe veya hakkı ödenmedikçe kul hakkını affetmez.",
                "3. Helalleşme: Hayatta iken borç ödenmeli, maddi zarar tazmin edilmeli ve bizzat helallik istenmelidir. Vefat etmişse mirasçılarına ödenir veya adına sadaka verilip dua edilir."
            ),
            evidences = "Resûlullah (s.a.v) Müflis'i şöyle tarif etti: «Kıyamet günü namaz, oruç ve zekâtla gelir; fakat şuna sövmüş, buna iftira atmış, şunun malını yemiş... Sevapları onlara dağıtılır; sevapları tükenince onların günahları buna yüklenir ve cehenneme atılır.» (Müslim, Birr 59)"
        ),
        IlmihalItem(
            id = "tr_gida_1",
            category = "Helal, Haram & Ticaret",
            title = "Helal Gıda, Kesim Usulleri ve Şüpheli Katkı Maddeleri",
            summary = "Helal et şartları, İslami kesim usulü, alkol ve domuz katkıları",
            details = listOf(
                "1. Helal Kesim Şartları: Kesimi yapanın Müslüman veya Ehl-i Kitap olması, kesim anında 'Bismillahi Allahu Ekber' denmesi, yemek-nefes boruları ile şah damarlarının kesilmesi.",
                "2. Haram Gıdalar: Kendiliğinden ölen leş, akıtılmış kan, domuz eti ve ürünleri, Allah'tan başkası adına kesilenler, sarhoş edici içkiler ve uyuşturucular.",
                "3. Katkı Maddeleri: Domuz jelatini, helal kesilmemiş hayvan iç yağı veya haram alkol ihtiva eden katkı maddelerinden kaçınmak farzdır.",
                "4. Deniz Ürünleri: Hanefi mezhebinde balık suretinde olan deniz ürünleri helaldir; midye, karides, kalamar gibi kabuklular diğer mezheplerde helal kabul edilirken Hanefi'de tenzihen mekruh sayılmıştır."
            ),
            evidences = "«Ey insanlar! Yeryüzündeki şeylerin helal ve temiz olanlarından yiyin...» (Bakara Suresi, 168)"
        ),

        // --- AİLE & NİKAH ---
        IlmihalItem(
            id = "tr_aile_1",
            category = "Aile & Nikah",
            title = "Nikahın Şartları, Rükünleri ve Mehir Hükümleri",
            summary = "İcâb-kabul, veli izni, şahitler ve kadının hakkı olan mehir",
            details = listOf(
                "1. Nikahın Rükünleri: Evlenecek tarafların icâb ve kabulleri (karşılıklı rıza beyanı).",
                "2. Nikahın Şartları: Evlenmeye engel bir durumun bulunmaması (süt kardeşliği, hısımlık vb.) ve en az iki adil erkek veya bir erkek iki kadın Müslüman şahidin huzurunda akdedilmesi.",
                "3. Mehir: Erkeğin evlenirken kadına vermeyi taahhüt ettiği mal veya nakittir. Kadının şahsi mülküdür, kimse elinden alamaz.",
                "4. Mehir-i Muaccel (peşin) ve Mehir-i Müeccel (sonraya bırakılan) olarak ikiye ayrılır."
            ),
            evidences = "«Kadınlara mehirlerini gönül rızasıyla (bir hak ve hediye olarak) verin...» (Nisâ Suresi, 4)"
        ),
        IlmihalItem(
            id = "tr_aile_2",
            category = "Aile & Nikah",
            title = "Eşlerin Karşılıklı Hak ve Sorumlulukları",
            summary = "Ailede sevgi, saygı, nafaka yükümlülüğü ve istişare",
            details = listOf(
                "1. Erkeğin Görevleri: Ailenin helal nafakasını (barınma, giyim, yiyecek) sağlamak, eşine şefkat ve nezaketle davranmak, dini vecibelerinde destek olmak.",
                "2. Kadının Görevleri: Eşine hürmet ve sadakat göstermek, aile mahremiyetini ve evinin düzenini korumak, meşru konularda aile birliğine riayet etmek.",
                "3. Karşılıklı Haklar: Sırları ifşa etmemek, ailevi kararlarda istişare etmek ve çocukları İslam ahlakı üzere yetiştirmektir."
            ),
            evidences = "«Onlarla güzelce ve hakkaniyetle geçinin. Eğer onlardan hoşlanmazsanız, biliniz ki, sizin hoşunuza gitmeyen bir şeyde Allah çok hayır takdir etmiş olabilir.» (Nisâ Suresi, 19)"
        ),
        IlmihalItem(
            id = "tr_aile_3",
            category = "Aile & Nikah",
            title = "Çocuk Hakları, Sünnet ve İslami Terbiye",
            summary = "Güzel isim koyma, akika, namaza alıştırma ve adil muamele",
            details = listOf(
                "1. Doğumdaki Haklar: Kulağına ezan ve kamet okumak, güzel ve anlamlı bir İslami isim koymak, 7. gününde akîka kurbanı kesmek.",
                "2. Terbiye ve Eğitim: Çocuğa Kur'an, iman esasları ve helal-haramı öğretmek. 7 yaşında namaza alıştırmak.",
                "3. Evlatlar Arasında Adalet: Kız-erkek ayrımı yapmaksızın sevgi, ilgi ve maddi hediyelerde evlatlar arasında tam bir adalet gözetmek farzdır.",
                "4. Erkek çocukları sünnet ettirmek sünnet-i şeâirdendir."
            ),
            evidences = "Resûlullah (s.a.v): «Hiçbir baba, çocuğuna güzel ahlaktan daha üstün bir miras bırakmamıştır.» buyurmuştur. (Tirmizî, Birr 33)"
        ),

        // --- AHLAK & ADAB ---
        IlmihalItem(
            id = "tr_ahlak_1",
            category = "Ahlak & Adab",
            title = "Anne-Babaya İyilik (Birr-i Vâlideyn) ve Sıla-i Rahim",
            summary = "Ana-baba rızası, onlara öf bile dememek ve akraba hukuku",
            details = listOf(
                "1. Anne-Babanın Hakkı: Allah'a kulluktan sonra en büyük vazife anne-babaya itaattir. Onlara 'öf' bile dememek, şefkat kanatlarını germek cennetin kapısıdır.",
                "2. Günah Olmayan Konularda İtaat: Allah'a isyan olmayan her meşru hususta anne-babanın rızasını almak gerekir.",
                "3. Sıla-i Rahim: Akrabalarla bağı koparmamak, onları ziyaret etmek, bayramlaşmak, darda olanlara yardım etmek ömrü ve rızkı bereketlendirir.",
                "4. Akrabayla bağını koparan kimsenin amelleri kabul görmez."
            ),
            evidences = "«Rabbin, sadece kendisine kulluk etmenizi ve anne-babanıza iyi davranmanızı emretti. Onlardan biri veya her ikisi senin yanında yaşlanırsa onlara 'öf' bile deme, onları azarlama; onlara tatlı ve güzel söz söyle.» (İsrâ Suresi, 23)"
        ),
        IlmihalItem(
            id = "tr_ahlak_2",
            category = "Ahlak & Adab",
            title = "Komşuluk Hakkı ve Toplumsal Dayanışma",
            summary = "Komşuyu rahatsız etmeme, ikramda bulunma ve selamı yayma",
            details = listOf(
                "1. Komşu Çeşitleri: Akraba olan Müslüman komşu (3 hakkı vardır), Müslüman komşu (2 hakkı vardır), gayrimüslim komşu (1 hakkı vardır).",
                "2. Eziyetten Kaçınmak: Gürültü yapmak, çöp atmak veya komşunun huzurunu bozmak büyük günahtır.",
                "3. Yardımlaşma: Komşusu aç iken tok yatan kâmil mümin olamaz. Pişen yemekten komşuya ikram etmek sünnettir.",
                "4. Selamı Yaymak: Tanıdığına ve tanımadığına selam vermek kalpleri birbirine ısındırır."
            ),
            evidences = "Resûlullah (s.a.v): «Cebrail bana komşu hakkını o kadar çok tavsiye etti ki, neredeyse komşuyu komşuya mirasçı kılacak zannettim.» buyurmuştur. (Buhârî, Edeb 28)"
        ),
        IlmihalItem(
            id = "tr_ahlak_3",
            category = "Ahlak & Adab",
            title = "Gıybet, İftira, Yalan ve Dilin Afetleri",
            summary = "Ölü kardeşinin etini yemek gibi olan gıybet ve dille işlenen haramlar",
            details = listOf(
                "1. Gıybet (Dedikodu): Bir kimsenin arkasından duyduğunda hoşlanmayacağı bir özelliğini doğru dahi olsa konuşmaktır; haramdır.",
                "2. İftira (Bühtan): Olmayan bir kusur veya suçu bir kimseye isnat etmektir; gıybetten çok daha ağır bir günahtır.",
                "3. Nemîme (Koğuculuk): İnsanların arasını bozmak için laf taşımaktır. Koğuculuk yapan cennete giremez.",
                "4. Tecessüs: İnsanların gizli kusurlarını ve mahremlerini araştırmak haramdır.",
                "5. Sûizan: Müslüman kardeşine kötü zanda bulunmak yasaktır; hüsn-i zan esastır."
            ),
            evidences = "«...Birbirinizin kusurunu araştırmayın; birbirinizin gıybetini yapmayın. Hiç sizden biri ölmüş kardeşinin etini yemekten hoşlanır mı? İşte bundan tiksindiniz...» (Hucurât Suresi, 12)"
        ),
        IlmihalItem(
            id = "tr_ahlak_4",
            category = "Ahlak & Adab",
            title = "Selamlaşma, İzin İsteme (İsti'zan) ve Meclis Adabı",
            summary = "Girişte selam, izin isteme, aksırma ve sofra adabı",
            details = listOf(
                "1. Selam Vermek: Selam vermek sünnet, verilen selamı almak farzdır. 'Es-Selâmü aleyküm ve rahmetullâhi ve berekâtüh' demek en kâmil selamdır.",
                "2. İsti'zan (İzin İsteme): Başkasının evine girmeden önce en fazla 3 defa kapı çalınır ve izin istenir; izin verilmezse geri dönülür.",
                "3. Sofra Adabı: Yemeğe besmele ile başlamak, sağ elle yemek, önünden yemek, tabağı sünnetlemek ve sonunda 'Elhamdülillah' demek sünnettir.",
                "4. Aksırma Adabı: Aksıran 'Elhamdülillah' der, duyan 'Yerhamükellâh' der, aksıran da 'Yehdîkümü'llâh ve yuslih bâleküm' diyerek mukabele eder."
            ),
            evidences = "«Bir selam ile selamlandığınız zaman, siz de ondan daha güzeliyle karşılık verin veya aynısını iade edin.» (Nisâ Suresi, 86)"
        ),

        // --- YEMİN & KEFFARET ---
        IlmihalItem(
            id = "tr_yemin_1",
            category = "Yemin & Keffaret",
            title = "Yemin Çeşitleri (Gamûs, Lağv, Mün'akid) ve Yemin Keffareti",
            summary = "Hangi yeminler keffaret gerektirir ve yemin keffareti nasıl ödenir?",
            details = listOf(
                "1. Yemin-i Gamûs: Geçmişe dair bilerek kasten yalan yere edilen yemindir. Büyük günahtır; keffareti yoktur, samimi tevbe ve helalleşme gerekir.",
                "2. Yemin-i Lağv: Yanılarak veya dil alışkanlığıyla ('Vallahi, Billahi' gibi) gayr-i ihtiyari edilen yemindir; günahı ve keffareti yoktur.",
                "3. Yemin-i Mün'akid: Geleceğe dair bir şeyi yapmak veya yapmamak üzere edilen yemindir. Bozulursa keffaret vacip olur.",
                "4. Yemin Keffareti: 10 yoksulu bir gün sabah-akşam doyurmak veya 10 yoksula birer takım elbise giydirmektir. Buna gücü yetmeyen kimse peş peşe ara vermeden 3 gün oruç tutar."
            ),
            evidences = "«Allah sizi kasıtsız yeminlerinizden sorumlu tutmaz; lakin kasıtlı yaptığınız yeminlerden sorumlu tutar. Bunun keffareti, ailenize yedirdiğinizin ortalamasından on yoksulu doyurmak veya onları giydirmektir... Gücü yetmeyen ise üç gün oruç tutmalıdır.» (Mâide Suresi, 89)"
        ),
        IlmihalItem(
            id = "tr_adak_1",
            category = "Yemin & Keffaret",
            title = "Adak (Nezir) Hükümleri, Şartları ve Yerine Getirilmesi",
            summary = "Adak adamanın geçerlilik şartları ve adak etinin sarf yeri",
            details = listOf(
                "1. Adak Nedir? Dinen farz veya vacip olmayan ibadet cinsinden bir ameli (namaz, oruç, kurban, sadaka) yapmayı Allah için kendine vacip kılmaktır.",
                "2. Geçerlilik Şartı: Adanan şeyin Allah'a isyan veya günah içermemesi; farz veya vacip olan ibadet cinsinden olması gerekir (örn: 'şu işim olursa 3 gün oruç tutacağım').",
                "3. Şart Gerçekleştiğinde: Şart gerçekleştiği an adağı yerine getirmek farz/vacip hükmüne geçer, geciktirilmeden ifa edilmelidir.",
                "4. Adak Kurbanı Eti: Adak kurbanı etinden adak adayan, eşi, usûlü ve fürûu (anne, baba, evlat, torun) asla yiyemez; tamamı ihtiyaç sahibi fukaraya dağıtılır."
            ),
            evidences = "«Adaklarını yerine getirsinler ve Beyt-i Atîk'i (Kâbe'yi) tavaf etsinler.» (Hac Suresi, 29)"
        )
    )

    // ==========================================
    // ENGLISH (EN) - COMPREHENSIVE FIQH TOPICS
    // ==========================================
    private val englishTopics = listOf(
        IlmihalItem(
            id = "en_1",
            category = "Faith & Belief",
            title = "The Six Pillars of Faith (Iman)",
            summary = "Belief in Allah, Angels, Books, Messengers, Day of Judgment, and Divine Decree",
            details = listOf(
                "1. Belief in Allah: His absolute Oneness (Tawhid), unique names and supreme attributes.",
                "2. Belief in Angels: Pure beings created of light who obey Allah unconditionally (Jibreel, Mikaeel, Israfeel, Azrael).",
                "3. Belief in Holy Books: Divine scriptures revealed to prophets (Torah, Psalms, Gospel, and Holy Quran).",
                "4. Belief in Messengers: From Prophet Adam to the final Messenger Muhammad (peace be upon him).",
                "5. Belief in the Last Day: Resurrection, the Scale (Mizan), the Bridge (Sirat), Paradise and Hellfire.",
                "6. Belief in Destiny (Qadar): Everything good or bad happens by the divine will and foreknowledge of Allah."
            ),
            evidences = "«The Messenger has believed in what was revealed to him from his Lord, and [so have] the believers...» (Surah Al-Baqarah 2:285)"
        ),
        IlmihalItem(
            id = "en_2",
            category = "Faith & Belief",
            title = "The Five Pillars of Islam & Shahadah",
            summary = "The essential foundations and declaration of faith",
            details = listOf(
                "1. Shahadah: Testifying that there is no god but Allah and Muhammad is His servant and messenger.",
                "2. Salah: Establishing the five obligatory daily prayers.",
                "3. Zakat: Paying 2.5% annual charity on wealth surpassing the Nisab threshold.",
                "4. Sawm: Fasting during the holy month of Ramadan from dawn to sunset.",
                "5. Hajj: Pilgrimage to Makkah once in a lifetime for those who are physically and financially able."
            ),
            evidences = "The Prophet (ﷺ) said: «Islam is built upon five: testifying that there is no deity worthy of worship except Allah...» (Sahih al-Bukhari 8)"
        ),
        IlmihalItem(
            id = "en_3",
            category = "Wudu & Ghusl",
            title = "Obligations, Sunnahs and Invalidation of Wudu",
            summary = "The 4 essential fard acts and nullifiers of ritual ablution",
            details = listOf(
                "1. 4 Obligatory Acts: Washing face completely, washing both arms up to elbows, wiping 1/4 of head, washing feet up to ankles.",
                "2. Sunnahs: Niyyah, reciting Bismillah, washing hands to wrists thrice, using Miswak, rinsing mouth and nose thrice, wiping ears and neck.",
                "3. Nullifiers: Excretions from private parts, bleeding/pus that flows, vomiting a mouthful, deep sleep while lying down, audible laughter during prayer."
            ),
            evidences = "«O you who have believed, when you rise to [perform] prayer, wash your faces and your forearms to the elbows...» (Surah Al-Ma'idah 5:6)"
        ),
        IlmihalItem(
            id = "en_4",
            category = "Wudu & Ghusl",
            title = "Ghusl (Full Ritual Bath) and Tayammum",
            summary = "Purification from major ritual impurity and dry ablution",
            details = listOf(
                "1. Ghusl Pillars: Rinsing mouth thoroughly, rinsing nasal passages, washing entire body leaving no dry spot.",
                "2. When Required: Post-intercourse, wet dreams (Janabah), and cessation of menses (Hayd) and post-natal bleeding (Nifas).",
                "3. Tayammum: When water is missing or harmful; striking clean earth and wiping face, then striking again and wiping arms to elbows."
            ),
            evidences = "«And if you are in a state of janabah, then purify yourselves...» (Surah Al-Ma'idah 5:6)"
        ),
        IlmihalItem(
            id = "en_5",
            category = "Prayer Guide",
            title = "Conditions and Pillars of Salah (12 Fard)",
            summary = "The 6 prerequisite conditions and 6 internal pillars of prayer",
            details = listOf(
                "Pre-conditions: Purity from impurities, clean body/clothes/place, covering Awrah, facing Qibla, proper prayer time, sincere intention.",
                "Internal Pillars: Takbirat al-Ihram, Qiyam (standing), Qira'ah (Quran recitation), Ruku' (bowing), Sujud (prostration), final sitting (Qa'dah Akhirah)."
            ),
            evidences = "«Indeed, prayer has been decreed upon the believers a decree of specified times.» (Surah An-Nisa 4:103)"
        ),
        IlmihalItem(
            id = "en_6",
            category = "Prayer Guide",
            title = "Prostration of Forgetfulness (Sujud as-Sahw)",
            summary = "Correcting unintentional omissions or delays in prayer",
            details = listOf(
                "1. Cause: Omission or delay of a Wajib act, or delay of an obligatory pillar in prayer.",
                "2. Method: In the final sitting, recite Tashahhud (Tahiyyat), turn head and give Salam to the right only.",
                "3. Perform two prostrations with their usual tasbeeh.",
                "4. Sit back up, recite Tahiyyat, Salawat, Rabbana, then give full Salam to both sides."
            ),
            evidences = "The Prophet (ﷺ) said: «If any of you has a doubt in his prayer, let him seek what is correct... then make two prostrations.» (Sahih al-Bukhari 401)"
        ),
        IlmihalItem(
            id = "en_7",
            category = "Prayer Guide",
            title = "Traveler's Prayer (Qasr) and Friday Prayer",
            summary = "Shortening 4-rak'ah prayers on journeys and Jumu'ah requirements",
            details = listOf(
                "1. Travel Distance: Traveling at least ~90 km (~56 miles) with intent to stay less than 15 days.",
                "2. Qasr: Dhuhr, Asr, and Isha are shortened to 2 rak'ahs. Fajr, Maghrib, and Witr are prayed in full.",
                "3. Friday Prayer (Jumu'ah): Obligatory upon resident healthy Muslim males. Includes a Khutbah and 2 rak'ah congregational prayer replacing Dhuhr."
            ),
            evidences = "«And when you travel throughout the land, there is no blame upon you for shortening the prayer...» (Surah An-Nisa 4:101)"
        ),
        IlmihalItem(
            id = "tr_oruc_en",
            category = "Fasting & Ramadan",
            title = "Fasting Invalidation, Kaffarah & Exemptions",
            summary = "Rulings on breaking the fast, 60-day expiation and medical exemptions",
            details = listOf(
                "1. Qada Only: Breaking fast due to illness, travel, accidental water swallowing during wudu, or un-nutritious objects.",
                "2. Kaffarah (60 Days): Deliberately eating, drinking, or intimacy during Ramadan without valid excuse requires 60 consecutive days of fasting plus 1 day Qada.",
                "3. Non-Nullifiers: Forgetting and eating, eye drops, injections/vaccines without nutrients, blood tests, brushing teeth without swallowing."
            ),
            evidences = "«Whoever forgets while fasting and eats or drinks, let him complete his fast, for it is Allah who fed him and gave him drink.» (Sahih al-Bukhari 1933)"
        ),
        IlmihalItem(
            id = "en_zekat_1",
            category = "Zakat & Charity",
            title = "Zakat Nisab, Rates and Eligible Recipients",
            summary = "Gold threshold (80.18g), 2.5% rate, and categories from Surah Tawbah 60",
            details = listOf(
                "1. Nisab: Value equivalent to 80.18 grams of pure gold after deducting living essentials and debts.",
                "2. Rate: 2.5% (1/40) on gold, silver, cash, and commercial trading assets held for one lunar year.",
                "3. Agricultural Produce (Ushr): 10% for naturally watered crops, 5% for artificially irrigated crops.",
                "4. Recipients: The poor, needy, debt-ridden, travelers, and causes in the way of Allah. Cannot be given to direct ascendants (parents) or descendants (children)."
            ),
            evidences = "«Zakah expenditures are only for the poor and for the needy and for those employed to collect [zakah]...» (Surah At-Tawbah 9:60)"
        ),
        IlmihalItem(
            id = "en_hajj_1",
            category = "Hajj & Qurban",
            title = "Pillars of Hajj, Umrah & Qurban Sacrifice",
            summary = "Ihram, Arafat, Tawaf, and Eid animal sacrifice rulings",
            details = listOf(
                "1. Hajj Pillars: Entering Ihram, standing at Arafat on 9th Dhul-Hijjah, and Tawaf al-Ziyarah.",
                "2. Umrah: Consists of Ihram, Tawaf around the Kaaba, Sa'y between Safa and Marwah, and shaving/trimming hair.",
                "3. Qurban (Udhiyyah): Sacrificing sheep/goat (1 person) or cow/camel (up to 7 people) on Eid al-Adha days."
            ),
            evidences = "«And [due] to Allah from the people is a pilgrimage to the House - for whoever is able to find thereto a way.» (Surah Ali 'Imran 3:97)"
        ),
        IlmihalItem(
            id = "en_trade_1",
            category = "Halal & Commerce",
            title = "Halal Earnings, Prohibition of Riba (Interest) & Rights",
            summary = "Business ethics, deceit prohibition and fulfilling rights of others",
            details = listOf(
                "1. Riba & Usury: All forms of interest on loans and investments are strictly forbidden in Islam.",
                "2. Honesty in Trade: Concealing defects, manipulating scales, and dishonest marketing are major sins.",
                "3. Huquq al-Ibad (Rights of Servants): Wrongs against humans are not forgiven by Allah until the wronged person forgives."
            ),
            evidences = "«Allah has permitted trade and has forbidden interest.» (Surah Al-Baqarah 2:275)"
        ),
        IlmihalItem(
            id = "en_ethics_1",
            category = "Ethics & Adab",
            title = "Islamic Manners, Parents' Rights & Guarding the Tongue",
            summary = "Honoring parents, kinship ties, and avoiding backbiting (Gheebah)",
            details = listOf(
                "1. Honoring Parents (Birr al-Walidayn): Utmost kindness, never saying 'uff' to them, and obeying them in non-sinful matters.",
                "2. Maintaining Kinship (Silat ar-Rahim): Visiting and supporting relatives blesses one's sustenance and lifespan.",
                "3. Sins of the Tongue: Backbiting (Gheebah), slander (Buhtan), talebearing (Nameemah), and lying are severely prohibited."
            ),
            evidences = "«And do not spy or backbite each other. Would one of you like to eat the flesh of his brother when dead?» (Surah Al-Hujurat 49:12)"
        )
    )

    // ==========================================
    // ARABIC (AR) - مواضيع الفقه الإسلامي الشاملة
    // ==========================================
    private val arabicTopics = listOf(
        IlmihalItem(
            id = "ar_1",
            category = "الإيمان والعقيدة",
            title = "أركان الإيمان الستة وأركان الإسلام الخمسة",
            summary = "أصول العقيدة الإسلامية الصحيحة وأركان الدين",
            details = listOf(
                "1. الإيمان بالله: توحيد الله في ربوبيته وألوهيته وأسمائه وصفاته الحسنى.",
                "2. الإيمان بالملائكة: خلقهم الله من نور لا يعصون الله ما أمرهم.",
                "3. الإيمان بالكتب: التوراة والإنجيل والزبور والقرآن الكريم خاتم الكتب.",
                "4. الإيمان بالرسل: من آدم إلى خاتم الأنبياء محمد ﷺ.",
                "5. الإيمان باليوم الآخر: البعث والحساب والميزان والصراط والجنة والنار.",
                "6. الإيمان بالقدر: خيره وشره بتقدير الله وعلمه ومشيئته."
            ),
            evidences = "«آمَنَ الرَّسُولُ بِمَا أُنزِلَ إِلَيْهِ مِن رَّبِّهِ وَالْمُؤْمِنُونَ ۚ كُلٌّ آمَنَ بِاللَّهِ وَمَلَائِكَتِهِ وَكُتُبِهِ وَرُسُلِهِ...» (سورة البقرة: 285)"
        ),
        IlmihalItem(
            id = "ar_2",
            category = "الوضوء والغسل",
            title = "فرائض الوضوء وسننه ونواقضه",
            summary = "شروط الطهارة الصحيحة للصلاة وما ينقضها",
            details = listOf(
                "1. الفرائض الأربعة: غسل الوجه كاملاً، غسل اليدين مع المرفقين، مسح الرأس، وغسل الرجلين مع الكعبين.",
                "2. السنن: النية، التسمية، السواك، غسل الكفين ثلاثاً، المضمضة والاستنشاق، ومسح الأذنين والرقبة.",
                "3. النواقض: كل ما يخرج من السبيلين، خروج الدم السائل، القيء ملء الفم، النوم المستغرق، والضحك بصوت عالٍ في الصلاة."
            ),
            evidences = "«يَا أَيُّهَا الَّذِينَ آمَنُوا إِذَا قُمْتُمْ إِلَى الصَّلَاةِ فَاغْسِلُوا وُجُوهَكُمْ وَأَيْدِيَكُمْ إِلَى الْمَرَافِقِ...» (سورة المائدة: 6)"
        ),
        IlmihalItem(
            id = "ar_3",
            category = "دليل الصلاة",
            title = "شروط الصلاة وأركانها وسجود السهو",
            summary = "فرائض الصلاة الـ 12 وأحكام سجود السهو وقصر الصلاة للمسافر",
            details = listOf(
                "1. شروط الصلاة: طهارة الحدث والخبث، ستر العورة، استقبال القبلة، دخول الوقت، والنية.",
                "2. أركان الصلاة: تكبيرة الإحرام، القيام، القراءة، الركوع، السجود، والقعود الأخير.",
                "3. سجود السهو: سجدتان بعد التشهد والسلام عن اليمين لترقيع واجب متروك أو متأخر سهواً.",
                "4. صلاة المسافر (القصر): قصر الصلاة الرباعية إلى ركعتين لمن سافر مسافة 90 كم تقريباً."
            ),
            evidences = "«إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَّوْقُوتًا» (سورة النساء: 103)"
        ),
        IlmihalItem(
            id = "ar_4",
            category = "الصيام ورمضان",
            title = "مفطرات الصيام والكفارة وزكاة الفطر",
            summary = "أحكام الصيام الصحيح وقضاء رمضان وكفارة الإفطار العمد",
            details = listOf(
                "1. ما يوجب القضاء فقط: الإفطار بعذر المرض أو السفر أو ابتلاع الماء خطأ في الوضوء.",
                "2. ما يوجب الكفارة (60 يوماً): الأكل أو الشرب أو الجماع عمداً في نهار رمضان بدون عذر.",
                "3. ما لا يفطر: الأكل والشرب نسياناً، قطرة العين، الإبر غير المغذية، والاحتلام.",
                "4. زكاة الفطر: صاع من طعام يخرجه المسلم قبل صلاة عيد الفطر عن نفسه ومن يعول."
            ),
            evidences = "قال رسول الله ﷺ: «مَنْ نَسِيَ وَهُوَ صَائِمٌ فَأَكَلَ أَوْ شَرِبَ فَلْيُتِمَّ صَوْمَهُ...» (صحيح البخاري: 1933)"
        ),
        IlmihalItem(
            id = "ar_5",
            category = "الزكاة والصدقة",
            title = "نصاب الزكاة (80.18 غرام ذهب) ومصارفها",
            summary = "مقادير الزكاة ومستحقوها الثمانية في سورة التوبة",
            details = listOf(
                "1. النصاب: ما يعادل 80.18 غراماً من الذهب الخالص بعد حوائج المعيشة وحولان الحول.",
                "2. النسبة: ربع العشر (2.5%) على الأموال النقدية والذهب والفضة وعروض التجارة.",
                "3. زكاة الزروع (العشر): 10% فيما سقي بماء المطر و 5% فيما سقي بالآلات والري المكلف.",
                "4. المصارف: الفقراء، المساكين، الغارمون، وابن السبيل وفي سبيل الله. لا تعطى للآباء ولا للأبناء."
            ),
            evidences = "«إِنَّمَا الصَّدَقَاتُ لِلْفُقَرَاءِ وَالْمَسَاكِينِ وَالْعَامِلِينَ عَلَيْهَا...» (سورة التوبة: 60)"
        ),
        IlmihalItem(
            id = "ar_6",
            category = "الحج والأضحية",
            title = "أركان الحج والعمرة وأحكام الأضحية",
            summary = "الإحرام وطواف الزيارة والوقوف بعرفة وسنة الأضحية",
            details = listOf(
                "1. أركان الحج: الإحرام، الوقوف بعرفة، وطواف الإفاضة (الزيارة).",
                "2. العمرة: الإحرام، الطواف حول الكعبة، السعي بين الصفا والمروة، والحلق أو التقصير.",
                "3. الأضحية: سنة مؤكدة أو واجبة على الموسر في أيام عيد الأضحى (شاة عن واحد أو سبع بدنة/بقرة)."
            ),
            evidences = "«وَلِلَّهِ عَلَى النَّاسِ حِجُّ الْبَيْتِ مَنِ اسْتَطَاعَ إِلَيْهِ سَبِيلًا...» (سورة آل عمران: 97)"
        ),
        IlmihalItem(
            id = "ar_7",
            category = "الحلال والتجارة",
            title = "الكسب الحلال وتحريم الربا وحقوق العباد",
            summary = "آداب التجارة الإسلامية وتحريم الغش وأهمية براءة الذمة",
            details = listOf(
                "1. الربا: كل زيادة مشروطة على القرض محرمة بنص القرآن الكريم.",
                "2. الأمانة في البيع: بيان العيوب، وتجنب الاحتكار وحلف الأيمان الكاذبة.",
                "3. حقوق العباد: مظالم الناس لا يغفرها الله حتى يعفو صاحب الحق أو يؤدى إليه حقه."
            ),
            evidences = "«وَأَحَلَّ اللَّهُ الْبَيْعَ وَحَرَّمَ الرِّبَا...» (سورة البقرة: 275)"
        ),
        IlmihalItem(
            id = "ar_8",
            category = "الأخلاق والآداب",
            title = "بر الوالدين وحفظ اللسان عن الغيبة والنميمة",
            summary = "الإحسان إلى الأبوين وصلة الرحم والتحذير من آفات اللسان",
            details = listOf(
                "1. بر الوالدين: طاعتهما والإحسان إليهما وعدم التأفف في وجههما باب إلى الجنة.",
                "2. صلة الرحم: تفقد الأقارب ومواساتهم تزيد في الرزق والعمر.",
                "3. حفظ اللسان: اجتناب الغيبة والنميمة والبهتان والكذب والتجسس."
            ),
            evidences = "«وَقَضَىٰ رَبُّكَ أَلَّا تَعْبُدُوا إِلَّا إِيَّاهُ وَبِالْوَالِدَيْنِ إِحْسَانًا...» (سورة الإسراء: 23)"
        )
    )

    // ==========================================
    // INDONESIAN (ID) - PANDUAN FIKIH ISLAM LENGKAP
    // ==========================================
    private val indonesianTopics = listOf(
        IlmihalItem(
            id = "id_1",
            category = "Iman & Aqidah",
            title = "6 Rukun Iman dan 5 Rukun Islam",
            summary = "Fondasi utama aqidah dan pilar pokok ajaran Islam",
            details = listOf(
                "1. Rukun Iman: Iman kepada Allah, Malaikat-Malaikat-Nya, Kitab-Kitab-Nya, Rasul-Rasul-Nya, Hari Akhir, dan Qadha-Qadar.",
                "2. Rukun Islam: Mengucapkan dua kalimat Syahadat, menegakkan Shalat 5 waktu, membayar Zakat, berpuasa di bulan Ramadhan, dan menunaikan Ibadah Haji bagi yang mampu."
            ),
            evidences = "Rasulullah ﷺ bersabda: «Islam dibangun di atas lima perkara: bersaksi bahwa tiada tuhan selain Allah dan Muhammad adalah utusan Allah...» (HR. Bukhari no. 8)"
        ),
        IlmihalItem(
            id = "id_2",
            category = "Wudhu & Mandi",
            title = "Tata Cara Wudhu, Mandi Wajib & Tayammum",
            summary = "Syarat sah bersuci dari hadas kecil dan hadas besar",
            details = listOf(
                "1. Fardhu Wudhu: Membasuh muka, membasuh kedua tangan sampai siku, mengusap sebagian kepala, dan membasuh kedua kaki sampai mata kaki.",
                "2. Mandi Wajib (Ghusl): Berkumur, istinsyaq, dan membasuh seluruh tubuh tanpa ada yang terlewat setelah junub, haid, atau nifas.",
                "3. Tayammum: Mengusap wajah dan tangan dengan debu suci saat tidak ada air atau sakit."
            ),
            evidences = "«Hai orang-orang yang beriman, apabila kamu hendak mengerjakan shalat, maka basuhlah mukamu dan tanganmu sampai dengan siku...» (QS. Al-Ma'idah 5:6)"
        ),
        IlmihalItem(
            id = "id_3",
            category = "Panduan Shalat",
            title = "Rukun Shalat 5 Waktu dan Sujud Sahwi",
            summary = "12 syarat rukun shalat dan cara memperbaiki kekeliruan shalat",
            details = listOf(
                "1. Rukun Shalat: Niat, Takbiratul Ihram, Berdiri bagi yang mampu, membaca Al-Fatihah, Ruku', I'tidal, Sujud dua kali, Duduk di antara dua sujud, Tahiyyat akhir, dan Salam.",
                "2. Sujud Sahwi: Dua sujud sebelum atau sesudah salam karena lupa atau ragu bilangan rakaat/meninggalkan sunnah ab'adh.",
                "3. Shalat Musafir (Qashar & Jamak): Meringkas shalat 4 rakaat menjadi 2 rakaat dalam perjalanan melebihi 85-90 km."
            ),
            evidences = "«Sesungguhnya shalat itu adalah fardhu yang ditentukan waktunya atas orang-orang yang beriman.» (QS. An-Nisa 4:103)"
        ),
        IlmihalItem(
            id = "id_4",
            category = "Puasa & Ramadhan",
            title = "Pembatal Puasa, Kifarat dan Zakat Fitrah",
            summary = "Hukum puasa Ramadhan, kafarat 60 hari dan sedekah fitrah",
            details = listOf(
                "1. Batal Wajib Qadha: Makan/minum karena terpaksa, masuknya air saat wudhu, muntah disengaja, atau sakit dan safar.",
                "2. Kifarat (60 Hari Berturut-turut): Hubungan intim di siang hari Ramadhan dengan sengaja.",
                "3. Tidak Membatalkan: Lupa makan/minum, obat tetes mata, suntikan obat/vaksin, dan mandi.",
                "4. Zakat Fitrah: 1 sha' (sekitar 2.5 - 3 kg beras) dibayarkan sebelum shalat Idul Fitri."
            ),
            evidences = "«Barangsiapa lupa sedang ia berpuasa lalu makan atau minum, hendaklah ia menyempurnakan puasanya...» (HR. Bukhari no. 1933)"
        ),
        IlmihalItem(
            id = "id_5",
            category = "Zakat & Sedekah",
            title = "Nisab Zakat Emas (80.18 gr), Uang & Mustahik",
            summary = "Kewajiban zakat 2.5% dan 8 golongan penerima zakat",
            details = listOf(
                "1. Nisab Emas & Uang: Mencapai setara 80.18 gram emas murni dan telah berlalu 1 tahun hijriyah (haul).",
                "2. Kadar: 2.5% dari total harta simpanan dan perniagaan.",
                "3. Mustahik Zakat (QS. At-Taubah: 60): Fakir, miskin, amil, mualaf, riqab, gharim, fisabilillah, dan ibnu sabil."
            ),
            evidences = "«Sesungguhnya zakat itu hanyalah untuk orang-orang fakir, orang miskin, amil zakat...» (QS. At-Taubah 9:60)"
        ),
        IlmihalItem(
            id = "id_6",
            category = "Haji & Qurban",
            title = "Rukun Haji, Umrah dan Qurban Idul Adha",
            summary = "Manasik haji, umrah dan ketentuan hewan kurban",
            details = listOf(
                "1. Rukun Haji: Ihram, Wukuf di Arafah, Thawaf Ifadhah, Sa'i, Tahallul, dan Tertib.",
                "2. Umrah: Ihram, Thawaf, Sa'i, dan Tahallul.",
                "3. Ibadah Qurban: Menyembelih kambing (1 orang) atau sapi/unta (1-7 orang) pada hari tasyrik Idul Adha."
            ),
            evidences = "«Dan sempurnakanlah ibadah haji dan umrah karena Allah...» (QS. Al-Baqarah 2:196)"
        ),
        IlmihalItem(
            id = "id_7",
            category = "Halal & Muamalah",
            title = "Rezeki Halal, Larangan Riba dan Hak Sesama",
            summary = "Etika jual beli islami, bahaya riba dan memelihara hak orang lain",
            details = listOf(
                "1. Riba: Tambahan tanpa hak atas pinjaman uang adalah haram mutlak.",
                "2. Kejujuran: Menjelaskan cacat barang dan tidak menimbun barang (ihtikar).",
                "3. Hak Adami: Dosa terhadap sesama manusia tidak terhapus hingga orang tersebut memaafkannya."
            ),
            evidences = "«Allah telah menghalalkan jual beli dan mengharamkan riba...» (QS. Al-Baqarah 2:275)"
        ),
        IlmihalItem(
            id = "id_8",
            category = "Akhlak & Adab",
            title = "Berbakti kepada Orang Tua dan Menjaga Lisan",
            summary = "Birrul walidain, silaturahmi dan menjauhi ghibah (gunjing)",
            details = listOf(
                "1. Birrul Walidain: Berbakti kepada ibu-bapak, tidak berkata 'ah', dan mendoakan mereka.",
                "2. Menjaga Lisan: Menjauhi ghibah, fitnah, adu domba (namimah), dan dusta."
            ),
            evidences = "«Dan Tuhanmu telah memerintahkan supaya kamu jangan menyembah selain Dia dan hendaklah kamu berbuat baik pada ibu bapakmu...» (QS. Al-Isra 17:23)"
        )
    )

    // ==========================================
    // URDU (UR) - مکمل اسلامی فقہی رہنما
    // ==========================================
    private val urduTopics = listOf(
        IlmihalItem(
            id = "ur_1",
            category = "ایمان اور عقیدہ",
            title = "ایمان کے 6 ارکان اور اسلام کی 5 بنیادی بنیادیں",
            summary = "اسلامی عقائد کی اساس اور دین کے بنیادی ارکان",
            details = listOf(
                "1. اللہ پر ایمان: توحیدِ باری تعالیٰ، اس کی ذات اور صفات میں کسی کو شریک نہ ٹھہرانا۔",
                "2. فرشتوں پر ایمان: نوری مخلوق جو اللہ کے احکام کی نافرمانی نہیں کرتے۔",
                "3. آسمانی کتابوں پر ایمان: تورات، زبور، انجیل اور قرآنِ مجید پر ایمان۔",
                "4. انبیاء و رسل پر ایمان: حضرت آدم سے لے کر خاتم النبیین حضرت محمد ﷺ تک تمام انبیاء پر ایمان۔",
                "5. قیامت کے دن پر ایمان: حشر و نشر، میزان، صراط، جنت اور جہنم پر ایمان۔",
                "6. تقدیر پر ایمان: اچھائی اور برائی اللہ کے علم اور قدرت سے ہونے پر ایمان۔"
            ),
            evidences = "«رسول اس پر ایمان لائے جو ان کے رب کی طرف سے ان پر نازل کیا گیا اور مومن بھی...» (سورۃ البقرۃ: 285)"
        ),
        IlmihalItem(
            id = "ur_2",
            category = "وضو اور غسل",
            title = "وضو کے 4 فرائض، سنن، غسل اور تیمم کا طریقہ",
            summary = "طہارت و پاکیزگی کے تفصیلی مسائل اور طریقہ کار",
            details = listOf(
                "1. وضو کے 4 فرائض: چہرہ دھونا، کہنیوں سمیت دونوں ہاتھ دھونا، چوتھائی سر کا مسح کرنا، ٹخنوں سمیت پاؤں دھونا۔",
                "2. غسل کے فرائض: کلی کرنا، ناک میں نرم ہڈی تک پانی پہنچانا، پورے جسم پر اس طرح پانی بہانا کہ بال برابر جگہ خشک نہ رہے۔",
                "3. تیمم: پانی نہ ملنے یا بیماری کی صورت میں پاک مٹی پر ہاتھ مار کر چہرے اور کہنیوں کا مسح کرنا۔"
            ),
            evidences = "«اے ایمان والو! جب تم نماز کے لیے اٹھو تو اپنے چہرے اور کہنیوں تک ہاتھ دھو لو...» (سورۃ المائدۃ: 6)"
        ),
        IlmihalItem(
            id = "ur_3",
            category = "نماز گائیڈ",
            title = "نماز کے 12 فرائض، سجدہ سہو اور مسافر کی نماز",
            summary = "نماز کی صحت کی شرائط، ارکان، سجدہ سہو اور قصر نماز کے احکام",
            details = listOf(
                "1. نماز کے فرائض: طہارت، ستر، استقبالِ قبلہ، وقت، نیت، تکبیرِ تحریمہ، قیام، قرات، رکوع، سجدہ اور قعدہ اخیرہ۔",
                "2. سجدہ سہو: واجب کی تاخیر یا بھول جانے پر آخری قعدہ میں دائیں طرف سلام کے بعد 2 سجدے کرنا۔",
                "3. مسافر کی نماز (قصر): 90 کلومیٹر سفر پر 4 رکعت والی فرض نمازیں 2 رکعت ادا کرنا۔"
            ),
            evidences = "«بے شک نماز مومنوں پر مقررہ اوقات میں فرض کی گئی ہے۔» (سورۃ النساء: 103)"
        ),
        IlmihalItem(
            id = "ur_4",
            category = "روزہ اور رمضان",
            title = "روزے کے مسائل، قضا، کفارہ اور صدقہ فطر",
            summary = "رمضان المبارک کے روزے، 60 دن کا کفارہ اور فطرانہ",
            details = listOf(
                "1. قضا کب لازم ہے: بیماری، سفر، یا وضو میں غلطی سے پانی حلق میں اتر جانے پر۔",
                "2. کفارہ کب لازم ہے (60 دن مسلسل): جان بوجھ کر بغیر عذر کے رمضان کا روزہ توڑنے پر۔",
                "3. جن سے روزہ نہیں ٹوٹتا: بھول کر کھانا پینا، آنکھ میں قطرے ڈالنا، ٹیکہ اور غسل کرنا۔",
                "4. صدقہ فطر: عید کی نماز سے پہلے ہر صاحبِ استطاعت پر اپنے اور بچوں کی طرف سے ادا کرنا واجب ہے۔"
            ),
            evidences = "رسول اللہ ﷺ نے فرمایا: «جس نے بھول کر کھا پی لیا وہ اپنا روزہ پورا کرے...» (صحیح بخاری: 1933)"
        ),
        IlmihalItem(
            id = "ur_5",
            category = "زکوٰۃ اور صدقہ",
            title = "زکوٰۃ کا نصاب (80.18 گرام سونا)، شرح اور مصارف",
            summary = "ڈھائی فیصد (2.5%) زکوٰۃ اور مستحقین کے شرعی احکام",
            details = listOf(
                "1. نصاب: ضروریاتِ زندگی اور قرض کے بعد 80.18 گرام سونا یا اس کی قیمت کی رقم پر سال گزرنا۔",
                "2. شرح: نقدی، سونے، چاندی اور مالِ تجارت پر 2.5% (چالیسواں حصہ)۔",
                "3. عشر: بارش کے پانی سے پیدا ہونے والی فصل پر 10% اور مشینی ٹیوب ویل پر 5%۔",
                "4. مصارف: غریب، مسکین، قرض دار اور مسافر۔ والدین اور اولاد کو زکوٰۃ نہیں دی جا سکتی۔"
            ),
            evidences = "«ان کے اموال میں سے زکوٰۃ لیجیے جس کے ذریعے آپ انہیں پاک کریں...» (سورۃ التوبہ: 103)"
        ),
        IlmihalItem(
            id = "ur_6",
            category = "حج اور قربانی",
            title = "حج کے ارکان، عمرہ اور عید الاضحیٰ کی قربانی",
            summary = "احرام، طواف، وقوفِ عرفات اور قربانی کے مسائل",
            details = listOf(
                "1. حج کے فرائض: احرام، 9 ذوالحجہ کو وقوفِ عرفات، اور طوافِ زیارت۔",
                "2. عمرہ: احرام، طواف، صفا و مروہ کی سعی اور بال کٹوانا۔",
                "3. قربانی: بقر عید کے ایام میں بکرا (1 فرد) یا گائے/اونٹ (1 سے 7 افراد) ذبح کرنا واجب ہے۔"
            ),
            evidences = "«اور اللہ کے لیے لوگوں پر اس گھر کا حج کرنا فرض ہے...» (سورۃ آل عمران: 97)"
        ),
        IlmihalItem(
            id = "ur_7",
            category = "حلال اور تجارت",
            title = "حلال کمائی، سود کی حرمت اور حقوق العباد",
            summary = "سچی تجارت کی فضیلت، سود سے اجتناب اور بندوں کے حقوق",
            details = listOf(
                "1. سود (ربا): قرض یا کاروبار میں مشروط اضافی رقم قطعی حرام ہے۔",
                "2. دیانت داری: عیب چھپانا، ناپ تول میں کمی اور ذخیرہ اندوزی حرام ہے۔",
                "3. حقوق العباد: کسی کا حق مارنا جب تک وہ خود معاف نہ کرے اللہ معاف نہیں فرماتا۔"
            ),
            evidences = "«اور اللہ نے بیع کو حلال اور سود کو حرام قرار دیا ہے۔» (سورۃ البقرۃ: 275)"
        ),
        IlmihalItem(
            id = "ur_8",
            category = "اخلاق اور آداب",
            title = "والدین کی خدمت، صلہ رحمی اور غیبت سے پرہیز",
            summary = "ماں باپ کے حقوق، رشتہ داروں سے حسنِ سلوک اور زبان کی حفاظت",
            details = listOf(
                "1. والدین کا حق: ان کے آگے 'اف' تک نہ کہنا اور ان کی دل سے خدمت کرنا جنت کی ضمانت ہے۔",
                "2. صلہ رحمی: رشتہ داروں سے تعلق جوڑنا عمر اور رزق میں برکت لاتا ہے۔",
                "3. زبان کی حفاظت: غیبت، چغلی، بہتان اور جھوٹ سے مکمل پرہیز کرنا۔"
            ),
            evidences = "«اور ایک دوسرے کی غیبت نہ کرو، کیا تم میں سے کوئی اپنے مردہ بھائی کا گوشت کھانا پسند کرے گا؟» (سورۃ الحجرات: 12)"
        )
    )
}
