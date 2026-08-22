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
        "en" -> listOf("All", "Wudu & Ghusl", "Prayer Guide", "Fasting & Ramadan", "Zakat & Charity", "Hajj & Umrah", "Halal & Haram", "Ethics & Conduct")
        "ar" -> listOf("الكل", "الوضوء والغسل", "دليل الصلاة", "الصيام ورمضان", "الزكاة والصدقة", "الحج والعمرة", "الحلال والحرام", "الأخلاق والمعاملات")
        "id" -> listOf("Semua", "Wudhu & Mandi", "Panduan Shalat", "Puasa & Ramadhan", "Zakat & Sedekah", "Haji & Umrah", "Halal & Haram", "Akhlak & Muamalah")
        "ur" -> listOf("سب", "وضو اور غسل", "نماز گائیڈ", "روزہ اور رمضان", "زکوٰۃ اور صدقہ", "حج اور عمرہ", "حلال اور حرام", "اخلاق اور معاملات")
        else -> listOf("Tümü", "Abdest & Gusül", "Namaz Rehberi", "Oruç & Ramazan", "Zekât & Sadaka", "Hac & Umre", "Helal & Haram", "Ahlak & Muamelat")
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
    // TURKISH (TR)
    // ==========================================
    private val turkishTopics = listOf(
        IlmihalItem(
            id = "tr_1",
            category = "Abdest & Gusül",
            title = "Abdestin Farzları ve Sünnetleri",
            summary = "Abdestin 4 farzı ve eksiksiz abdest alma adımları",
            details = listOf(
                "1. Farzlar: Yüzü yıkamak, elleri dirseklerle beraber yıkamak, başın en az dörtte birini meshetmek, ayakları topuklarla beraber yıkamak.",
                "2. Sünnetler: Niyet etmek, euzü-besmele çekmek, elleri bileklere kadar yıkamak, misvak/fırça kullanmak, ağza ve burna üçer defa su vermek, kulakları ve boynu meshetmek.",
                "3. Müstehablar: Sırayı (tertib) gözetmek, organları peş peşe ara vermeden yıkamak ve sağ uzuvlardan başlamak."
            ),
            evidences = "«Ey iman edenler! Namaza kalkacağınız zaman yüzlerinizi ve dirseklere kadar ellerinizi yıkayın; başlarınızı meshedip topuklara kadar ayaklarınızı yıkayın.» (Mâide Suresi, 6)"
        ),
        IlmihalItem(
            id = "tr_2",
            category = "Abdest & Gusül",
            title = "Abdesti Bozan ve Bozmayan Durumlar",
            summary = "Hangi durumlar abdesti tazelemenizi gerektirir?",
            details = listOf(
                "1. Ön veya arkadan herhangi bir şeyin (idrar, dışkı, gaz, mezi vb.) çıkması.",
                "2. Vücuttan kan, irin gibi akıcı bir maddenin çıkıp yayılması.",
                "3. Ağız dolusu kusmak.",
                "4. Uzanarak, yatarak veya bir yere dayanarak uyumak.",
                "5. Rükûlu ve secdeli namazda yanındakinin duyacağı kadar sesli gülmek.",
                "6. Bayılmak, sarhoş olmak veya aklın zail olması.",
                "Bozmayanlar: Ağlamak, gözyaşı dökmek, terlemek, tırnak kesmek veya saç/sakal traşı olmak abdesti bozmaz."
            ),
            evidences = "Peygamber Efendimiz (s.a.v): «Abdesti bozulan kimse yeniden abdest almadıkça namazı kabul olunmaz.» buyurmuştur. (Buhârî, Vudû 2)"
        ),
        IlmihalItem(
            id = "tr_3",
            category = "Abdest & Gusül",
            title = "Gusül (Boy Abdesti) ve Teyemmüm",
            summary = "Guslün 3 farzı ve su bulunmadığında teyemmümün yapılışı",
            details = listOf(
                "1. Guslün 3 Farzı: Ağza bol su alıp boğaza kadar çalkalamak (Mazmaza), burna su çekip genze kadar temizlemek (İstinşak), bütün vücudu kuru iğne ucu yer kalmayacak şekilde yıkamak.",
                "2. Guslün Sünneti: Önce avret yerlerini yıkayıp necaseti temizlemek, namaz abdesti almak, ardından başa ve bedene üçer defa su dökmek.",
                "3. Teyemmüm: Su bulunmadığında veya suyu kullanmaya engel bir hastalık durumunda; niyet edip temiz toprağa elleri vurup yüze sürmek, tekrar vurup kolları dirseklere kadar meshetmektir."
            ),
            evidences = "«Eğer cünüp iseniz iyice temizlenin (yıkanın)... Su bulamazsanız temiz bir toprakla teyemmüm edin.» (Mâide Suresi, 6)"
        ),
        IlmihalItem(
            id = "tr_4",
            category = "Namaz Rehberi",
            title = "Namazın Şartları ve Rükünleri (12 Farz)",
            summary = "Namazın dışındaki 6 şart ve içindeki 6 rükün",
            details = listOf(
                "Namazın Dışındaki Şartları (6 Farz):",
                "• Hadesten Taharet: Abdestsiz ise abdest almak, cünüp ise gusletmek.",
                "• Necasetten Taharet: Beden, elbise ve namaz kılınacak yeri pisliklerden temizlemek.",
                "• Setr-i Avret: Avret yerlerini dinin emrettiği şekilde örtmek.",
                "• İstikbal-i Kıble: Kâbe yönüne (Kıbleye) yönelmek.",
                "• Vakit: Kılınacak namazın vaktinin girmiş olması.",
                "• Niyet: Hangi namazı kılacağına kalben niyet etmek.",
                "Namazın İçindeki Rükünleri (6 Farz):",
                "• İftitah Tekbiri: Namaza 'Allahu Ekber' diyerek başlamak.",
                "• Kıyam: Farz ve vacip namazlarda gücü yetenin ayakta durması.",
                "• Kıraat: Namazda Kur'an-ı Kerim'den en az bir kısa sure veya üç ayet okumak.",
                "• Rükû: Elleri dizlere koyup eğilmek.",
                "• Secde: Alın, burun, eller, dizler ve ayak parmakları yere gelecek şekilde secdeye varmak.",
                "• Ka'de-i Ahîre: Namazın sonunda Tahiyyat duası okunacak kadar oturmak."
            ),
            evidences = "«Namazı dosdoğru kılın; çünkü namaz müminler üzerine vakitleri belirlenmiş bir farzdır.» (Nisâ Suresi, 103)"
        ),
        IlmihalItem(
            id = "tr_5",
            category = "Namaz Rehberi",
            title = "Sehiv Secdesi (Yanılma Secdesi) Halleri",
            summary = "Namazda sehiv secdesi ne zaman ve nasıl yapılır?",
            details = listOf(
                "1. Sebebi: Namazın vaciplerinden birinin unutularak geciktirilmesi ya da terk edilmesi, yahut farzlardan birinin geciktirilmesi durumunda gerekir.",
                "2. Yapılışı: Son oturuşta sadece 'Tahiyyat' duası okunduktan sonra sağ tarafa selam verilir. Ardından 'Allahu Ekber' diyerek iki defa peş peşe secdeye varılır.",
                "3. Secdelerden sonra tekrar oturulup Tahiyyat, Salli-Barik ve Rabbena duaları eksiksiz okunarak her iki tarafa selam verilip namaz tamamlanır.",
                "4. İmam cemaatle kıldırırken sehiv yaparsa cemaat de imama uyarak sehiv secdesi yapar."
            ),
            evidences = "Resûlullah (s.a.v): «Biriniz namazında şüpheye düşerse doğruyu araştırsın ve namazını tamamlasın; sonra selam verip iki secde yapsın.» buyurmuştur. (Buhârî, Salât 31)"
        ),
        IlmihalItem(
            id = "tr_6",
            category = "Namaz Rehberi",
            title = "Yolcu (Seferî) ve Cuma Namazı Hükümleri",
            summary = "Seferilik şartları, 4 rekatların kısaltılması ve Cuma namazı",
            details = listOf(
                "1. Seferîlik: En az yaklaşık 90 km mesafedeki bir yere, 15 günden az kalmak niyetiyle yola çıkan kimse seferî (yolcu) sayılır.",
                "2. Namazların Kısaltılması (Kasr): 4 rekatlık farz namazlar (Öğle, İkindi, Yatsı) ikişer rekat olarak kılınır. Akşam ve Vitir namazları kısaltılmaz.",
                "3. Cuma Namazı: Hür, ergen, akıllı, mukim ve sağlıklı her erkek Müslümana farz-ı ayındır. İki rekat farz olup cemaatle kılınır ve farzından önce hutbe dinlenir.",
                "4. Cuma namazı kılan kimsenin o günkü öğle namazını ayrıca kılması gerekmez."
            ),
            evidences = "«Yeryüzünde sefere çıktığınız zaman namazı kısaltmanızda size bir günah yoktur.» (Nisâ Suresi, 101)"
        ),
        IlmihalItem(
            id = "tr_7",
            category = "Oruç & Ramazan",
            title = "Orucu Bozan ve Kazayı Gerektiren Haller",
            summary = "Hangi durumlarda sadece gününe gün kaza orucu gerekir?",
            details = listOf(
                "1. Unutarak bir şey yiyip içtikten sonra 'orucum bozuldu' zannederek bilerek yemeye-içmeye devam etmek.",
                "2. Abdest alırken boğaza veya burna elde olmadan su kaçması.",
                "3. Ağır hastalık, emzirme, hamilelik veya meşru yolculuk sebebiyle orucu tutamamak ya da açmak.",
                "4. Ağza giren yağmur, dolu veya kar tanesini istemeyerek yutmak.",
                "5. İmsak vaktinin girmediğini veya iftar vaktinin girdiğini zannederek yanılıp yemek.",
                "Orucu Bozmayanlar: Unutarak yemek-içmek (hatırlayınca hemen bırakmak şartıyla), göze damla damlatmak, kan aldırmak, banyo yapmak, misvak veya fırça kullanmak (macun yutulmamak kaydıyla)."
            ),
            evidences = "«Kim oruçlu olduğunu unutup da yer veya içerse orucunu tamamlasın. Çünkü ona Allah yedirmiş ve içirmiştir.» (Buhârî, Savm 26)"
        ),
        IlmihalItem(
            id = "tr_8",
            category = "Oruç & Ramazan",
            title = "Keffaret ve Sünnet Oruçlar",
            summary = "Keffaret gerektiren durumlar ve Pazartesi-Perşembe sünnet oruçları",
            details = listOf(
                "1. Keffaret Nedir? Ramazan ayında niyet edilmiş bir farz orucu hiçbir mazeret (hastalık, yolculuk vb.) olmaksızın bilerek yemek, içmek veya cinsel birliktelikte bulunmaktır.",
                "2. Keffaret Cezası: Peş peşe ara vermeksizin 60 gün oruç tutmaktır (artı bozulan gün için 1 gün kaza). Buna gücü yetmeyen 60 fakiri sabah-akşam doyurur.",
                "3. Sünnet Oruçlar: Pazartesi ve Perşembe günleri orucu, her hicri ayın 13, 14 ve 15. günleri (Eyyâm-ı Bîz), Şevval ayında 6 gün orucu, Muharrem ve Aşure günü orucu, Arefe günü orucu."
            ),
            evidences = "Resûlullah (s.a.v): «Ameller Pazartesi ve Perşembe günleri Allah'a arz olunur; ben amelimin oruçlu iken arz olunmasını severim.» buyurmuştur. (Tirmizî, Savm 44)"
        ),
        IlmihalItem(
            id = "tr_9",
            category = "Zekât & Sadaka",
            title = "Zekâtın Nisap Miktarı ve Fıtır Sadakası",
            summary = "Kimler zekât vermekle yükümlüdür ve zekât oranları nelerdir?",
            details = listOf(
                "1. Nisap Şartı: Temel ihtiyaçlar ve borçlar çıktıktan sonra en az 80.18 gram altın (veya buna denk nakit para, ticaret malı) değerinde bir mala sahip olmak.",
                "2. Hâvelân-ı Havl: Nisap miktarı malın üzerinden 1 tam kamerî yılın geçmiş olması gerekir.",
                "3. Oran: Altın, gümüş, nakit para ve ticaret mallarında zekât oranı kırkta birdir (%2.5).",
                "4. Kimlere Verilmez? Anne, baba, dede, nine, çocuklar, torunlar ve zengin kimselere zekât verilmez. Yoksullara, düşkünlere, borçlulara ve yolda kalmışlara verilir.",
                "5. Fıtır Sadakası (Fitre): Ramazan ayına kavuşan ve temel ihtiyaçlarının üzerinde nisap miktarı mala sahip olan her Müslümanın bayram namazından önce vermesi vacip olan sadakadır."
            ),
            evidences = "«Onların mallarından, kendilerini temizleyeceğin ve arındıracağın bir sadaka (zekât) al...» (Tevbe Suresi, 103)"
        ),
        IlmihalItem(
            id = "tr_10",
            category = "Hac & Umre",
            title = "Hac ve Umre Farzları",
            summary = "Haccın 3 farzı, ihram yasakları ve Umre ibadeti",
            details = listOf(
                "1. Haccın Farzları: 1. İhrama girmek (şart), 2. Arafat'ta vakfe yapmak (rükün), 3. Kâbe'yi tavaf etmek (Ziyaret Tavafı - rükün).",
                "2. İhram Yasakları: Dikişli elbise giymek (erkekler için), başı örtmek, koku sürünmek, saç/tırnak kesmek, avlanmak ve cinsel yakınlık.",
                "3. Umre İbadeti: Hac mevsimi dışında ihrama girilerek Kâbe'yi tavaf etmek, Safa ve Merve arasında sa'y yapmak ve tıraş olup ihramdan çıkmaktan ibarettir.",
                "4. Hac, maddi ve bedeni imkânı yeten her Müslümana ömründe bir defa farzdır."
            ),
            evidences = "«Yoluna gücü yetenlerin o evi (Kâbe'yi) haccetmesi, Allah'ın insanlar üzerindeki bir hakkıdır.» (Âl-i İmrân Suresi, 97)"
        ),
        IlmihalItem(
            id = "tr_11",
            category = "Helal & Haram",
            title = "Helal Kazanç, Faiz ve Kul Hakkı Hassasiyeti",
            summary = "İslam'da helal kazanç, ticari ahlak ve kul hakkının ağırlığı",
            details = listOf(
                "1. Faiz (Ribâ) ve Kumar: Her türlü faiz, tefecilik ve kumar kazancı kesin olarak haram kılınmıştır.",
                "2. Hile ve Aldatma: Tartıda eksik tartmak, malın ayıbını gizlemek, yalan yere yemin ederek mal satmak haramdır.",
                "3. Kul Hakkı: İnsanların malına, canına veya haysiyetine zarar vermek en büyük günahlardandır. Kul hakkı, hak sahibi hakkını helal etmedikçe Allah tarafından bağışlanmaz.",
                "4. Şüpheli Şeylerden Kaçınmak: Helal ve haram açıkça bellidir; takva sahibi Müslüman şüpheli şeylerden uzak durur."
            ),
            evidences = "«Ey iman edenler! Karşılıklı rızaya dayanan ticaret müstesna, birbirinizin mallarını haksızlıkla yemeyin.» (Nisâ Suresi, 29)"
        ),
        IlmihalItem(
            id = "tr_12",
            category = "Ahlak & Muamelat",
            title = "İslam Ahlakı, Anne-Baba Hakkı ve Sıla-i Rahim",
            summary = "Anne babaya hürmet, akraba ziyareti, dilin muhafazası ve komşu hakkı",
            details = listOf(
                "1. Anne-Babaya İyilik (Birr-i Vâlideyn): Onlara 'öf' bile dememek, şefkat kanatlarını germek ve rızalarını kazanmak cennetin anahtarıdır.",
                "2. Sıla-i Rahim: Akrabalarla bağı koparmamak, onları arayıp sormak, ihtiyaçlarında yardımcı olmak ömrü ve rızkı bereketlendirir.",
                "3. Dilin Muhafazası: Gıybet (arkadan çekiştirme), dedikodu (nemîme), iftira ve yalan yere şahitlikten kaçınmak farzdır.",
                "4. Komşu Hakkı: Komşusuna eziyet eden, açken tok yatan kimse kâmil mümin olamaz."
            ),
            evidences = "«Rabbin, sadece kendisine kulluk etmenizi ve anne-babanıza iyi davranmanızı kesin bir şekilde emretti...» (İsrâ Suresi, 23)"
        )
    )

    // ==========================================
    // ENGLISH (EN)
    // ==========================================
    private val englishTopics = listOf(
        IlmihalItem(
            id = "en_1",
            category = "Wudu & Ghusl",
            title = "Obligations and Sunnahs of Wudu (Ablution)",
            summary = "The 4 essential obligations and the complete Sunnah steps of ablution",
            details = listOf(
                "1. Obligatory Acts (Fard): Washing the face once completely, washing both arms up to and including elbows, wiping at least one-fourth of the head (Masah), and washing both feet up to and including the ankles.",
                "2. Recommended Sunnahs: Making sincere intention (Niyyah), reciting Bismillah, washing hands to wrists thrice, using Miswak/toothbrush, rinsing mouth and nose thrice, and wiping both ears and neck.",
                "3. Recommended Sequence: Maintaining continuous order (Tartib) and beginning with the right side."
            ),
            evidences = "«O you who have believed, when you rise to [perform] prayer, wash your faces and your forearms to the elbows and wipe over your heads and wash your feet to the ankles.» (Surah Al-Ma'idah 5:6)"
        ),
        IlmihalItem(
            id = "en_2",
            category = "Wudu & Ghusl",
            title = "Nullifiers and Non-Nullifiers of Wudu",
            summary = "What breaks ritual purity and what does not?",
            details = listOf(
                "1. Anything emitted from the private passages (urine, stool, gas, prostatic fluid, etc.).",
                "2. Flowing blood or pus from any part of the body.",
                "3. Vomiting a mouthful.",
                "4. Deep sleep while lying down or leaning heavily against something.",
                "5. Audibly laughing out loud during a formal prayer with bowing and prostrations.",
                "6. Loss of consciousness, fainting, or intoxication.",
                "Non-Nullifiers: Normal weeping, shedding tears, sweating, trimming nails, or cutting hair do NOT break Wudu."
            ),
            evidences = "The Prophet (ﷺ) said: «The prayer of anyone of you who has broken wudu will not be accepted until he performs ablution again.» (Sahih al-Bukhari 135)"
        ),
        IlmihalItem(
            id = "en_3",
            category = "Wudu & Ghusl",
            title = "Ghusl (Full Ritual Bath) & Tayammum (Dry Ablution)",
            summary = "The 3 pillars of Ghusl and dry purification when water is unavailable",
            details = listOf(
                "1. Three Pillars of Ghusl: Thoroughly rinsing the mouth down to the throat (Madmadah), rinsing the nasal passages (Istinshaq), and washing the entire body thoroughly leaving no spot dry.",
                "2. Sunnah Method: Wash private parts first to remove impurities, perform a complete standard Wudu, then pour water over head and entire body thrice.",
                "3. Tayammum: When water is missing or harmful due to illness; make intention, strike clean earth/sand with both hands, wipe face, strike again and wipe arms up to elbows."
            ),
            evidences = "«And if you are in a state of janabah (major ritual impurity), then purify yourselves... and find no water, then seek clean earth and wipe over your faces and hands with it.» (Surah Al-Ma'idah 5:6)"
        ),
        IlmihalItem(
            id = "en_4",
            category = "Prayer Guide",
            title = "Conditions and Pillars of Salah (12 Obligations)",
            summary = "The 6 prerequisite conditions and 6 internal pillars of prayer",
            details = listOf(
                "Conditions Preceding Prayer (6 Fard):",
                "• Purification from Hadath: Performing Wudu or Ghusl as required.",
                "• Purification from Najasah: Cleansing body, clothes, and prayer spot from impurities.",
                "• Satr al-Awrah: Covering the private areas prescribed by Shariah.",
                "• Istiqbal al-Qiblah: Facing the direction of the Holy Kaaba in Mecca.",
                "• Waqt: Performing the prayer strictly within its designated time window.",
                "• Niyyah: Having sincere internal intention for the specific prayer.",
                "Internal Pillars of Prayer (6 Fard):",
                "• Takbirat al-Ihram: Opening the prayer by declaring 'Allahu Akbar'.",
                "• Qiyam: Standing upright (for obligatory prayers when physically able).",
                "• Qira'ah: Reciting at least one short Surah or three verses from the Holy Quran.",
                "• Ruku': Bowing with hands on knees and back level.",
                "• Sujud: Prostrating with forehead, nose, palms, knees, and toes touching ground.",
                "• Qa'dah Akhirah: Sitting at the end long enough to recite Tashahhud (Tahiyyat)."
            ),
            evidences = "«Indeed, prayer has been decreed upon the believers a decree of specified times.» (Surah An-Nisa 4:103)"
        ),
        IlmihalItem(
            id = "en_5",
            category = "Prayer Guide",
            title = "Sujud as-Sahw (Prostration of Forgetfulness)",
            summary = "When and how to perform the remedial prostrations of forgetfulness",
            details = listOf(
                "1. Reason: Required when inadvertently delaying or omitting a Wajib (necessary act), or delaying a Fard (pillar) of the prayer.",
                "2. How to Perform: In the final sitting, recite the Tashahhud (Tahiyyat), turn head and give Salam to the right side only.",
                "3. Say 'Allahu Akbar' and perform two successive prostrations with their usual tasbeeh.",
                "4. Sit back up, recite Tahiyyat, Salawat (Allahumma Salli & Barik) and Rabbana supplications, then give full Salam to both right and left."
            ),
            evidences = "The Messenger of Allah (ﷺ) said: «If any of you has a doubt in his prayer, let him seek what is correct and complete it, then give salam and make two prostrations.» (Sahih al-Bukhari 401)"
        ),
        IlmihalItem(
            id = "en_6",
            category = "Prayer Guide",
            title = "Traveler's Prayer (Qasr) & Friday (Jumu'ah) Prayer",
            summary = "Rulings of travel prayer shortening and the Friday congregation",
            details = listOf(
                "1. Traveling Distance: A person traveling at least ~90 km (~56 miles) with the intention of staying under 15 days is considered a traveler (Musafir).",
                "2. Shortening (Qasr): The 4-rak'ah obligatory prayers (Dhuhr, Asr, Isha) are shortened to 2 rak'ahs. Maghrib and Witr are prayed in full.",
                "3. Friday Prayer (Jumu'ah): An individual obligation (Fard Ayn) on every adult, sane, free, resident Muslim male. Consists of listening to the Khutbah and praying 2 rak'ahs in congregation.",
                "4. One who attends Jumu'ah is exempted from praying that day's Dhuhr prayer."
            ),
            evidences = "«And when you travel throughout the land, there is no blame upon you for shortening the prayer...» (Surah An-Nisa 4:101)"
        ),
        IlmihalItem(
            id = "en_7",
            category = "Fasting & Ramadan",
            title = "Fasting: Situations Requiring Qada (Making Up)",
            summary = "What invalidates a fast and requires only a one-for-one make-up day?",
            details = listOf(
                "1. Eating or drinking after mistakenly assuming the fast was already broken after an unintentional slip.",
                "2. Involuntarily swallowing water while making Wudu or nasal rinsing.",
                "3. Breaking fast due to legitimate illness, heavy travel, pregnancy, or nursing.",
                "4. Accidentally swallowing raindrops, hailstones, or snowflakes.",
                "5. Mistakenly eating thinking Fajr hasn't started, or Maghrib has already arrived.",
                "Does NOT Break Fast: Eating or drinking out of genuine forgetfulness (must stop immediately upon remembering), eye/ear drops, taking a bath, having blood drawn, or using miswak/brush without swallowing paste."
            ),
            evidences = "The Prophet (ﷺ) said: «Whoever forgets he is fasting and eats or drinks, let him complete his fast, for it was Allah Who fed him and gave him drink.» (Sahih al-Bukhari 1933)"
        ),
        IlmihalItem(
            id = "en_8",
            category = "Fasting & Ramadan",
            title = "Kaffarah (Expiation) & Recommended Sunnah Fasts",
            summary = "Penalties for deliberately violating Ramadan fasts and blessed Sunnah fasts",
            details = listOf(
                "1. What is Kaffarah? Deliberately eating, drinking, or engaging in intimacy without any valid medical or travel excuse during an obligatory Ramadan day.",
                "2. Expiation Penalty: Fasting 60 consecutive days continuously without break (plus 1 day Qada). If physically unable, one must feed 60 needy persons twice a day.",
                "3. Recommended Sunnah Fasts: Mondays and Thursdays, the 13th, 14th, 15th of every Hijri month (White Days), 6 days in Shawwal, Day of Arafah, and the 9th-10th of Muharram (Ashura)."
            ),
            evidences = "The Prophet (ﷺ) said: «Deeds are presented on Mondays and Thursdays, and I love that my deeds be presented while I am fasting.» (Jami at-Tirmidhi 747)"
        ),
        IlmihalItem(
            id = "en_9",
            category = "Zakat & Charity",
            title = "Zakat: Nisab Calculation and Sadaqah al-Fitr",
            summary = "Who is obligated to pay Zakat and the prescribed percentages?",
            details = listOf(
                "1. Nisab Threshold: Owning wealth equivalent to at least 80.18 grams of pure gold (or silver/cash/business merchandise) beyond basic personal and family necessities.",
                "2. Hawl: One full lunar year must pass over the wealth while remaining at or above the Nisab.",
                "3. Rate: 2.5% (one-fortieth / 1/40th) on cash, gold, silver, shares, and commercial trading goods.",
                "4. Excluded Recipients: Parents, grandparents, children, grandchildren, spouses, and wealthy individuals cannot receive your Zakat.",
                "5. Sadaqah al-Fitr: A mandatory charity due before Eid al-Fitr prayer from every Muslim who possesses wealth beyond basic needs."
            ),
            evidences = "«Take, [O Muhammad], from their wealth a charity by which you purify them and cause them increase...» (Surah At-Tawbah 9:103)"
        ),
        IlmihalItem(
            id = "en_10",
            category = "Hajj & Umrah",
            title = "Pillars and Essentials of Hajj and Umrah",
            summary = "The 3 pillars of Hajj, Ihram restrictions, and performing Umrah",
            details = listOf(
                "1. Pillars of Hajj: 1. Entering Ihram with intention (Condition), 2. Standing at Arafat on the 9th of Dhul Hijjah (Pillar), 3. Tawaf al-Ifadah around the Kaaba (Pillar).",
                "2. Prohibitions of Ihram: Wearing stitched garments (for men), covering head, applying perfumes, cutting hair or nails, hunting, and intimate relations.",
                "3. Umrah: Entering Ihram, performing Tawaf around the Kaaba, performing Sa'i between Safa and Marwah, and shaving or trimming hair.",
                "4. Hajj is obligatory once in a lifetime for every Muslim who has the financial and physical capability."
            ),
            evidences = "«And [due] to Allah from the people is a pilgrimage to the House - for whoever is able to find thereto a way.» (Surah Ali 'Imran 3:97)"
        ),
        IlmihalItem(
            id = "en_11",
            category = "Halal & Haram",
            title = "Halal Earnings, Prohibition of Riba & Rights of Others",
            summary = "Commercial ethics, avoiding interest, and the sanctity of human rights",
            details = listOf(
                "1. Riba (Usury/Interest): All forms of interest, usurious lending, and gambling are strictly forbidden (Haram).",
                "2. Fraud & Deception: Cheating in weights, concealing product defects, or making false oaths to sell goods are major sins.",
                "3. Rights of Others (Huquq al-Ibad): Violating another person's property, honor, or life is extremely grave. Allah does not forgive rights of others unless the victim forgives.",
                "4. Avoiding Doubtful Matters: Halal is clear and Haram is clear; a conscientious believer avoids questionable and dubious income."
            ),
            evidences = "«O you who have believed, do not consume one another's wealth unjustly but only [in lawful] business by mutual consent.» (Surah An-Nisa 4:29)"
        ),
        IlmihalItem(
            id = "en_12",
            category = "Ethics & Conduct",
            title = "Islamic Morals, Dutifulness to Parents & Kinship Ties",
            summary = "Honoring parents, maintaining family ties, guarding the tongue, and neighborly duty",
            details = listOf(
                "1. Dutifulness to Parents (Birr al-Walidayn): Treating parents with highest honor, obedience in permissible matters, and never uttering even 'uff' to them.",
                "2. Silat ar-Rahim: Upholding kinship bonds, visiting and assisting relatives; this brings blessings in lifespan and sustenance.",
                "3. Guarding the Tongue: Completely refraining from backbiting (Gheebah), slander, gossiping (Namimah), lying, and false witness.",
                "4. Rights of Neighbors: Treating neighbors with kindness and safety; one who harms neighbors or sleeps full while his neighbor is hungry lacks true faith."
            ),
            evidences = "«And your Lord has decreed that you not worship except Him, and to parents, good treatment...» (Surah Al-Isra 17:23)"
        )
    )

    // ==========================================
    // ARABIC (AR)
    // ==========================================
    private val arabicTopics = listOf(
        IlmihalItem(
            id = "ar_1",
            category = "الوضوء والغسل",
            title = "فرائض الوضوء وسننه",
            summary = "الأركان الأربعة للوضوء والسنن النبوية الكاملة",
            details = listOf(
                "١. الفرائض الأربعة: غسل الوجه كاملاً، غسل اليدين مع المرفقين، مسح ربع الرأس على الأقل، وغسل الرجلين مع الكعبين.",
                "٢. السنن المستحبة: النية، التسمية بالله، غسل الكفين ثلاثاً، السواك، المضمضة والاستنشاق ثلاثاً، ومسح الأذنين والرقبة.",
                "٣. الآداب: الترتيب، الموالاة بين الأعضاء، والبدء باليمين دائماً."
            ),
            evidences = "«يَا أَيُّهَا الَّذِينَ آمَنُوا إِذَا قُمْتُمْ إِلَى الصَّلَاةِ فَاغْسِلُوا وُجُوهَكُمْ وَأَيْدِيَكُمْ إِلَى الْمَرَافِقِ وَامْسَحُوا بِرُءُوسِكُمْ وَأَرْجُلَكُمْ إِلَى الْكَعْبَيْنِ» (سورة المائدة: ٦)"
        ),
        IlmihalItem(
            id = "ar_2",
            category = "الوضوء والغسل",
            title = "مبطلات الوضوء وما لا يبطله",
            summary = "الأحوال التي تنقض الطهارة الصغرى وما يظن خطأ أنه ينقضها",
            details = listOf(
                "١. الخارج من السبيلين (بول، غائط، ريح، مذي، إلخ).",
                "٢. خروج الدم أو القيح السائل وسيلانه عن موضعه.",
                "٣. القيء ملء الفم.",
                "٤. النوم مضطجعاً أو متكئاً على شيء لو أزيل لسقط.",
                "٥. القهقهة بصوت يسمعه المجاور في صلاة ذات ركوع وسجود.",
                "٦. زوال العقل بالإغماء أو السكر أو الجنون.",
                "ما لا ينقض: البكاء، الدموع، العرق، قص الأظافر، وحلق الشعر لا ينقض الوضوء."
            ),
            evidences = "قال رسول الله ﷺ: «لَا تُقْبَلُ صَلَاةُ مَنْ أَحْدَثَ حَتَّى يَتَوَضَّأَ» (صحيح البخاري: ١٣٥)"
        ),
        IlmihalItem(
            id = "ar_3",
            category = "الوضوء والغسل",
            title = "صفة الغسل الشرعي والتيمم",
            summary = "فرائض الغسل الثلاثة وكيفية التيمم عند تعذر الماء",
            details = listOf(
                "١. فرائض الغسل: المضمضة بالماء، الاستنشاق، وتعميم سائر الجسد بالماء الطهور بحيث لا يبقى موضع شعرة يابساً.",
                "٢. سنن الغسل: غسل الفرج وإزالة النجاسة أولاً، ثم الوضوء كوضوء الصلاة، ثم إفاضة الماء على الرأس والجسد ثلاثاً.",
                "٣. التيمم: عند انعدام الماء أو خوف الضرر بمرض؛ ينوي الطهارة ويضرب بيديه على صعيد طيب فيمسح وجهه، ثم يضرب ثانية فيمسح يديه إلى المرفقين."
            ),
            evidences = "«وَإِنْ كُنْتُمْ جُنُبًا فَاطَّهَّرُوا... فَلَمْ تَجِدُوا مَاءً فَتَيَمَّمُوا صَعِيدًا طَيِّبًا فَامْسَحُوا بِوُجُوهِكُمْ وَأَيْدِيكُمْ مِنْهُ» (سورة المائدة: ٦)"
        ),
        IlmihalItem(
            id = "ar_4",
            category = "دليل الصلاة",
            title = "شروط الصلاة وأركانها (الفرائض الاثنتا عشرة)",
            summary = "الشروط الستة خارج الصلاة والأركان الستة داخلها",
            details = listOf(
                "شروط الصلاة السابقة لها (٦ فرائض):",
                "• طهارة الحدث: بالوضوء أو الغسل.",
                "• طهارة الخبث: نظافة البدن والثوب والمكان من النجاسات.",
                "• ستر العورة: بما يستر ما أمر الشرع بستره.",
                "• استقبال القبلة: التوجه نحو الكعبة المشرفة.",
                "• دخول الوقت: أن تكون الصلاة في وقتها المحدد.",
                "• النية: قصد الصلاة المعينة بالقلب.",
                "أركان الصلاة داخلها (٦ فرائض):",
                "• تكبيرة الإحرام: قول 'الله أكبر' افتتاحاً.",
                "• القيام: الوقوف للقادر في الفريضة.",
                "• القراءة: قراءة الفاتحة وسورة أو ثلاث آيات.",
                "• الركوع: الانحناء مع وضع اليدين على الركبتين.",
                "• السجود: على الأعضاء السبعة (الجبهة، الأنف، الكفين، الركبتين، أطراف القدمين).",
                "• القعدة الأخيرة: بمقدار قراءة التشهد (التحيات)."
            ),
            evidences = "«إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَوْقُوتًا» (سورة النساء: ١٠٣)"
        ),
        IlmihalItem(
            id = "ar_5",
            category = "دليل الصلاة",
            title = "أحكام سجود السهو وكيفيته",
            summary = "متى يجب سجود السهو وكيف يؤدى شرعاً؟",
            details = listOf(
                "١. سببه: ترك واجب من واجبات الصلاة سهواً أو تأخيره، أو تأخير ركن من الأركان.",
                "٢. كيفيته: بعد قراءة التشهد في القعدة الأخيرة، يسلم المصلي عن يمينه فقط.",
                "٣. ثم يكبر ويسجد سجدتين متتاليتين مع التسبيح فيهما.",
                "٤. ثم يجلس ويقرأ التحيات والصلاة الإبراهيمية والدعاء ويسلم عن يمينه وشماله."
            ),
            evidences = "قال النبي ﷺ: «إِذَا شَكَّ أَحَدُكُمْ فِي صَلَاتِهِ فَلْيَتَحَرَّ الصَّوَابَ فَلْيُتِمَّ عَلَيْهِ، ثُمَّ لِيُسَلِّمْ، ثُمَّ يَسْجُدْ سَجْدَتَيْنِ» (صحيح البخاري: ٤٠١)"
        ),
        IlmihalItem(
            id = "ar_6",
            category = "دليل الصلاة",
            title = "صلاة المسافر (القصر) وصلاة الجمعة",
            summary = "أحكام السفر وقصر الرباعية وفريضة صلاة الجمعة",
            details = listOf(
                "١. مسافة السفر: من نوى السفر مسافة تقارب ٩٠ كم وأقام أقل من ١٥ يوماً فهو مسافر.",
                "٢. قصر الصلاة: تقصر الصلاة الرباعية (الظهر، العصر، العشاء) إلى ركعتين، أما المغرب والوتر فلا تقصر.",
                "٣. صلاة الجمعة: فرض عين على كل مسلم حر بالغ عاقل مقيم صحيح، وهي ركعتان جماعة بعد سماع الخطبة.",
                "٤. من صلى الجمعة سقطت عنه صلاة الظهر لذلك اليوم."
            ),
            evidences = "«وَإِذَا ضَرَبْتُمْ فِي الْأَرْضِ فَلَيْسَ عَلَيْكُمْ جُنَاحٌ أَنْ تَقْصُرُوا مِنَ الصَّلَاةِ» (سورة النساء: ١٠١)"
        ),
        IlmihalItem(
            id = "ar_7",
            category = "الصيام ورمضان",
            title = "مفطرات الصيام الموجبة للقضاء",
            summary = "الحالات التي توجب قضاء يوم مكان يوم دون كفارة",
            details = listOf(
                "١. الأكل أو الشرب عمداً بعد الأكل نسياناً ظناً منه أن صومه قد بطل.",
                "٢. سبق الماء إلى الجوف عند المضمضة أو الاستنشاق بغير قصد.",
                "٣. الفطر لعذر شرعي كالمرض والسفر والرضاع والحمل.",
                "٤. ابتلاع ما دخل الفم كالمطر أو البرد بغير اختيار.",
                "٥. الأكل ظناً بقاء الليل أو دخول المغرب وتبين خلاف ذلك.",
                "ما لا يفطر: الأكل أو الشرب ناسياً، قطرة العين، الاغتسال، الحجامة وسحب الدم، والسواك دون ابتلاع المعجون."
            ),
            evidences = "قال النبي ﷺ: «مَنْ نَسِيَ وَهُوَ صَائِمٌ فَأَكَلَ أَوْ شَرِبَ فَلْيُتِمَّ صَوْمَهُ فَإِنَّمَا أَطْعَمَهُ اللَّهُ وَسَقَاهُ» (صحيح البخاري: ١٩٣٣)"
        ),
        IlmihalItem(
            id = "ar_8",
            category = "الصيام ورمضان",
            title = "الكفارة وصيام التطوع المستحب",
            summary = "عقوبة الإفطار المتعمد في رمضان وصيام الأيام الفاضلة",
            details = listOf(
                "١. موجب الكفارة: انتهاك حرمة صوم رمضان بالأكل أو الشرب أو الجماع عمداً بغير عذر شرعي.",
                "٢. مقدار الكفارة: صيام شهرين متتابعين (٦٠ يوماً متواصلة)، فإن لم يستطع فإطعام ٦٠ مسكيناً.",
                "٣. صيام التطوع: صيام الإثنين والخميس، الأيام البيض (١٣، ١٤، ١٥ من كل شهر هجري)، ست من شوال، يوم عرفة، وتاسوعاء وعاشوراء من المحرم."
            ),
            evidences = "قال رسول الله ﷺ: «تُعْرَضُ الْأَعْمَالُ يَوْمَ الِاثْنَيْنِ وَالْخَمِيسِ فَأُحِبُّ أَنْ يُعْرَضَ عَمَلِي وَأَنَا صَائِمٌ» (سنن الترمذي: ٧٤٧)"
        ),
        IlmihalItem(
            id = "ar_9",
            category = "الزكاة والصدقة",
            title = "نصاب الزكاة وزكاة الفطر ومصارفها",
            summary = "شروط وجوب الزكاة ومقاديرها الشرعية وصدقة الفطر",
            details = listOf(
                "١. النصاب الشرعي: ملك ما يعادل ٨٠.١٨ غراماً من الذهب الخالص (أو قيمتها من النقد وعروض التجارة) زيادة عن الحاجات الأصلية والديون.",
                "٢. حولان الحول: مرور سنة قمرية كاملة على بلوغ النصاب.",
                "٣. المقدار الواجب: ربع العشر (٢.٥%) في الأموال النقدية والذهب والفضة والسلع التجارية.",
                "٤. من لا تدفع لهم: الأصول (الأب، الأم، الأجداد)، الفروع (الأبناء، الأحفاد)، الزوجة، والأغنياء.",
                "٥. صدقة الفطر: واجبة على كل مسلم يملك فضل قوت يومه تخرج قبل صلاة عيد الفطر طهرة للصائم وطعمة للمساكين."
            ),
            evidences = "«خُذْ مِنْ أَمْوَالِهِمْ صَدَقَةً تُطَهِّرُهُمْ وَتُزَكِّيهِمْ بِهَا» (سورة التوبة: ١٠٣)"
        ),
        IlmihalItem(
            id = "ar_10",
            category = "الحج والعمرة",
            title = "أركان الحج والعمرة وواجباتهما",
            summary = "الأركان الثلاثة للحج ومحظورات الإحرام والعمرة",
            details = listOf(
                "١. أركان الحج: ١. الإحرام بالنية (شرط)، ٢. الوقوف بعرفة يوم التاسع من ذي الحجة (ركن)، ٣. طواف الإفاضة حول الكعبة (ركن).",
                "٢. محظورات الإحرام: لبس المخيط للرجال، تغطية الرأس، التطيب، قص الشعر والأظافر، الصيد، ومقدمات الجماع.",
                "٣. العمرة: إحرام وطواف وسعي بين الصفا والمروة وحلق أو تقصير.",
                "٤. الحج فرض في العمر مرة واحدة على المستطيع مالياً وبدنياً."
            ),
            evidences = "«وَلِلَّهِ عَلَى النَّاسِ حِجُّ الْبَيْتِ مَنِ اسْتَطَاعَ إِلَيْهِ سَبِيلًا» (سورة آل عمران: ٩٧)"
        ),
        IlmihalItem(
            id = "ar_11",
            category = "الحلال والحرام",
            title = "الكسب الحلال، تحريم الربا وحقوق العباد",
            summary = "المعاملات المالية الإسلامية والتحذير من مظالم العباد",
            details = listOf(
                "١. الربا والقمار: تحريم كافة المعاملات الربوية والقروض الفائدة والقمار والميسر تحريماً قاطعاً.",
                "٢. الغش والاحتيال: التطفيف في الكيل والميزان وكتمان عيوب السلع والأيمان الكاذبة من كبائر الذنوب.",
                "٣. حقوق العباد: الاعتداء على أموال الناس أو أعراضهم أو دمائهم مظلمة لا يغفرها الله إلا بعفو صاحب الحق وسماحه.",
                "٤. اجتناب الشبهات: الحلال بين والحرام بين، والمؤمن الورع يدع ما يريبه إلى ما لا يريبه."
            ),
            evidences = "«يَا أَيُّهَا الَّذِينَ آمَنُوا لَا تَأْكُلُوا أَمْوَالَكُمْ بَيْنَكُمْ بِالْبَاطِلِ إِلَّا أَنْ تَكُونَ تِجَارَةً عَنْ تَرَاضٍ مِنْكُمْ» (سورة النساء: ٢٩)"
        ),
        IlmihalItem(
            id = "ar_12",
            category = "الأخلاق والمعاملات",
            title = "مكارم الأخلاق، بر الوالدين وصلة الرحم",
            summary = "حسن الخلق، طاعة الوالدين، حفظ اللسان وحق الجار",
            details = listOf(
                "١. بر الوالدين: الإحسان إليهما وخفض جناح الذل لهما وعدم التأفف في وجههما سبب لدخول الجنة.",
                "٢. صلة الرحم: التواصل مع الأقارب وبرهم وتفقدهم يزيد في الرزق ويبارك في العمر.",
                "٣. حفظ اللسان: اجتناب الغيبة والنميمة والبهتان والكذب وشهادة الزور.",
                "٤. حق الجار: إكرام الجار وكف الأذى عنه ومواساته في ضيقه من لوازم كمال الإيمان."
            ),
            evidences = "«وَقَضَىٰ رَبُّكَ أَلَّا تَعْبُدُوا إِلَّا إِيَّاهُ وَبِالْوَالِدَيْنِ إِحْسَانًا» (سورة الإسراء: ٢٣)"
        )
    )

    // ==========================================
    // INDONESIAN (ID)
    // ==========================================
    private val indonesianTopics = listOf(
        IlmihalItem(
            id = "id_1",
            category = "Wudhu & Mandi",
            title = "Fardhu dan Sunnah Wudhu",
            summary = "4 rukun fardhu wudhu dan langkah-langkah sunnah yang sempurna",
            details = listOf(
                "1. Fardhu Wudhu (4 Rukun): Membasuh wajah secara menyeluruh, membasuh kedua tangan sampai siku, mengusap sebagian kepala, dan membasuh kedua kaki sampai mata kaki.",
                "2. Sunnah Wudhu: Berniat dalam hati, membaca Basmalah, membasuh telapak tangan hingga pergelangan, bersiwak/sikat gigi, berkumur (Madhmadhah) dan istinsyaq (memasukkan air ke hidung) 3 kali, serta mengusap kedua telinga dan leher.",
                "3. Adab Wudhu: Menjaga tertib (urutan), muwalah (tidak menunda antar anggota tubuh), dan mendahulukan anggota tubuh sebelah kanan."
            ),
            evidences = "«Wahai orang-orang yang beriman! Apabila kamu hendak melaksanakan shalat, maka basuhlah wajahmu dan tanganmu sampai ke siku, dan usaplah kepalamu dan (basuh) kedua kakimu sampai ke kedua mata kaki.» (QS. Al-Ma'idah: 6)"
        ),
        IlmihalItem(
            id = "id_2",
            category = "Wudhu & Mandi",
            title = "Hal-hal yang Membatalkan dan Tidak Membatalkan Wudhu",
            summary = "Kondisi apa saja yang membatalkan kesucian wudhu?",
            details = listOf(
                "1. Keluarnya sesuatu dari dua jalan (kubul dan dubur) seperti air seni, kotoran, buang angin, madzi, dll.",
                "2. Keluarnya darah atau nanah yang mengalir dari tubuh.",
                "3. Muntah sepenuh mulut.",
                "4. Tidur nyenyak dalam posisi berbaring atau bersandar kuat.",
                "5. Tertawa terbahak-bahak hingga terdengar orang di samping saat shalat yang memiliki ruku dan sujud.",
                "6. Hilang akal karena pingsan, mabuk, atau gila.",
                "Yang Tidak Membatalkan: Menangis, meneteskan air mata, berkeringat, memotong kuku, atau memotong rambut tidak membatalkan wudhu."
            ),
            evidences = "Rasulullah ﷺ bersabda: «Tidak diterima shalat orang yang berhadats sampai ia berwudhu kembali.» (HR. Bukhari: 135)"
        ),
        IlmihalItem(
            id = "id_3",
            category = "Wudhu & Mandi",
            title = "Tata Cara Mandi Wajib (Ghusl) dan Tayamum",
            summary = "3 rukun mandi wajib dan cara bersuci dengan debu saat tidak ada air",
            details = listOf(
                "1. Rukun Mandi Wajib: Berkumur-kumur hingga tenggorokan, memasukkan air ke rongga hidung, dan meratakan air ke seluruh permukaan tubuh tanpa ada sehelai rambut atau kulit yang terlewat.",
                "2. Sunnah Mandi Wajib: Membersihkan kemaluan dari najis terlebih dahulu, berwudhu seperti wudhu shalat, lalu menyiramkan air ke kepala dan seluruh tubuh sebanyak 3 kali.",
                "3. Tayamum: Ketika tidak ada air atau sakit yang membahayakan; berniat, menepukkan kedua telapak tangan ke debu tanah suci lalu mengusap wajah, kemudian menepuk lagi dan mengusap kedua tangan sampai siku."
            ),
            evidences = "«Dan jika kamu junub, maka mandilah... Dan jika kamu tidak memperoleh air, maka bertayamumlah dengan debu yang baik (suci)...» (QS. Al-Ma'idah: 6)"
        ),
        IlmihalItem(
            id = "id_4",
            category = "Panduan Shalat",
            title = "Syarat Sah dan Rukun Shalat (12 Fardhu)",
            summary = "6 syarat sah sebelum shalat dan 6 rukun di dalam shalat",
            details = listOf(
                "Syarat Sah Sebelum Shalat (6 Fardhu):",
                "• Suci dari Hadats: Bersuci dengan wudhu atau mandi wajib.",
                "• Suci dari Najis: Bersihnya badan, pakaian, dan tempat sujud dari kotoran.",
                "• Menutup Aurat: Menutup bagian tubuh yang wajib ditutupi.",
                "• Menghadap Kiblat: Mengarahkan diri ke arah Ka'bah di Makkah.",
                "• Masuk Waktu: Shalat dilakukan tepat pada waktunya.",
                "• Niat: Berniat dalam hati sesuai shalat yang dikerjakan.",
                "Rukun di Dalam Shalat (6 Fardhu):",
                "• Takbiratul Ihram: Mengucapkan 'Allahu Akbar' di awal shalat.",
                "• Qiyam (Berdiri): Berdiri bagi yang mampu dalam shalat fardhu.",
                "• Qira'ah: Membaca Surah Al-Fatihah dan ayat-ayat Al-Qur'an.",
                "• Ruku': Membungkuk dengan meletakkan tangan di atas lutut.",
                "• Sujud: Meletakkan 7 anggota sujud (dahi, hidung, kedua telapak tangan, lutut, ujung jari kaki).",
                "• Duduk Akhir: Duduk di akhir shalat seukuran membaca Tasyahhud (Tahiyyat)."
            ),
            evidences = "«Sungguh, shalat itu adalah kewajiban yang ditentukan waktunya atas orang-orang yang beriman.» (QS. An-Nisa: 103)"
        ),
        IlmihalItem(
            id = "id_5",
            category = "Panduan Shalat",
            title = "Ketentuan dan Tata Cara Sujud Sahwi",
            summary = "Kapan sujud sahwi diwajibkan dan bagaimana cara mengerjakannya?",
            details = listOf(
                "1. Sebab: Diwajibkan apabila lupa atau menunda salah satu kewajiban (Wajib) shalat, atau menunda pelaksanaan salah satu rukun fardhu.",
                "2. Tata Cara: Pada duduk tasyahhud akhir setelah membaca Tahiyyat, beri salam ke arah kanan saja.",
                "3. Ucapkan 'Allahu Akbar' lalu lakukan dua kali sujud berturut-turut dengan membaca tasbih sujud sahwi.",
                "4. Duduk kembali, baca doa Tahiyyat, Shalawat Ibrahimiyah, dan doa Rabbana, lalu akhiri dengan salam ke kanan dan ke kiri."
            ),
            evidences = "Rasulullah ﷺ bersabda: «Apabila salah seorang dari kalian ragu dalam shalatnya, hendaklah ia memilih yang benar lalu menyempurnakannya, kemudian mengucapkan salam dan melakukan dua kali sujud.» (HR. Bukhari: 401)"
        ),
        IlmihalItem(
            id = "id_6",
            category = "Panduan Shalat",
            title = "Shalat Safar (Qashar/Jamak) dan Shalat Jumat",
            summary = "Keringanan musafir dalam meringkas shalat dan keutamaan shalat Jumat",
            details = listOf(
                "1. Jarak Safar: Seseorang yang bepergian menempuh jarak minimal ±90 km dengan niat menetap kurang dari 15 hari berstatus musafir.",
                "2. Qashar Shalat: Shalat fardhu 4 rakaat (Dzuhur, Ashar, Isya) diringkas menjadi 2 rakaat. Maghrib dan Witir tidak boleh diqashar.",
                "3. Shalat Jumat: Fardhu 'Ain atas setiap laki-laki muslim yang merdeka, baligh, berakal, mukim, dan sehat. Terdiri dari 2 rakaat berjamaah setelah mendengarkan khutbah.",
                "4. Siapa yang melaksanakan shalat Jumat, gugur kewajiban shalat Dzuhur baginya pada hari itu."
            ),
            evidences = "«Dan apabila kamu bepergian di bumi, maka tidaklah berdosa kamu meng-qashar shalat...» (QS. An-Nisa: 101)"
        ),
        IlmihalItem(
            id = "id_7",
            category = "Puasa & Ramadhan",
            title = "Hal-hal yang Membatalkan Puasa dan Mewajibkan Qadha",
            summary = "Kondisi apa saja yang hanya mewajibkan mengganti puasa 1 hari tanpa kafarat?",
            details = listOf(
                "1. Makan atau minum dengan sengaja setelah makan lupa karena mengira puasanya sudah batal.",
                "2. Air yang tidak sengaja tertelan saat berkumur atau istinsyaq wudhu.",
                "3. Berbuka karena uzur syar'i seperti sakit parah, safar, hamil, atau menyusui.",
                "4. Tidak sengaja menelan air hujan atau butiran es.",
                "5. Makan sahur karena mengira fajar belum terbit atau berbuka karena mengira maghrib sudah tiba padahal belum.",
                "Yang Tidak Membatalkan: Makan atau minum karena lupa (wajib berhenti seketika saat ingat), obat tetes mata, mandi, donor darah, dan bersiwak/sikat gigi tanpa menelan pasta."
            ),
            evidences = "Rasulullah ﷺ bersabda: «Barangsiapa lupa sedang ia berpuasa lalu ia makan atau minum, maka hendaklah ia menyempurnakan puasanya, karena sesungguhnya Allah yang memberinya makan dan minum.» (HR. Bukhari: 1933)"
        ),
        IlmihalItem(
            id = "id_8",
            category = "Puasa & Ramadhan",
            title = "Kafarat Puasa dan Puasa-puasa Sunnah",
            summary = "Hukuman pelanggaran sengaja di bulan Ramadhan dan puasa sunnah mustahab",
            details = listOf(
                "1. Apa itu Kafarat? Membatalkan puasa fardhu Ramadhan yang telah diniatkan dengan sengaja makan, minum, atau berhubungan suami-istri tanpa ada uzur syar'i.",
                "2. Hukuman Kafarat: Berpuasa 60 hari berturut-turut tanpa putus (ditambah 1 hari qadha). Jika tidak mampu, memberi makan 60 orang miskin.",
                "3. Puasa Sunnah: Puasa Senin dan Kamis, puasa Ayyamul Bidh (tanggal 13, 14, 15 tiap bulan Hijriyah), 6 hari di bulan Syawwal, puasa hari Arafah, dan puasa Tasu'a & Asyura di bulan Muharram."
            ),
            evidences = "Rasulullah ﷺ bersabda: «Amal-amal perbuatan diperlihatkan pada hari Senin dan Kamis, maka aku senang jika amalku diperlihatkan saat aku sedang berpuasa.» (HR. Tirmidzi: 747)"
        ),
        IlmihalItem(
            id = "id_9",
            category = "Zakat & Sedekah",
            title = "Nisab Zakat Harta dan Zakat Fitrah",
            summary = "Siapa yang wajib membayar zakat dan bagaimana perhitungannya?",
            details = listOf(
                "1. Syarat Nisab: Memiliki harta senilai minimal 80.18 gram emas murni (atau uang tunai/barang dagangan senilai itu) melebihi kebutuhan pokok dan hutang.",
                "2. Haul: Harta tersebut telah dimiliki genap selama 1 tahun qamariyah (hijriyah).",
                "3. Kadar Zakat: 2.5% (seperempat puluh) untuk uang simpanan, emas, perak, dan komoditas perniagaan.",
                "4. Yang Tidak Berhak Menerima: Orang tua, kakek, nenek, anak, cucu, istri, dan orang kaya tidak boleh menerima zakat dari Anda.",
                "5. Zakat Fitrah: Zakat wajib bagi setiap muslim yang memiliki kelebihan makanan pada hari Idul Fitri, dikeluarkan sebelum shalat Id."
            ),
            evidences = "«Ambillah zakat dari sebagian harta mereka, dengan zakat itu kamu membersihkan dan mensucikan mereka...» (QS. At-Taubah: 103)"
        ),
        IlmihalItem(
            id = "id_10",
            category = "Haji & Umrah",
            title = "Rukun dan Tata Cara Haji serta Umrah",
            summary = "3 rukun utama haji, larangan ihram, dan ibadah umrah",
            details = listOf(
                "1. Rukun Haji: 1. Ihram dengan niat (Syarat), 2. Wukuf di Padang Arafah pada 9 Dzulhijjah (Rukun), 3. Thawaf Ifadhah mengelilingi Ka'bah (Rukun).",
                "2. Larangan Ihram: Mengenakan pakaian berjahit (bagi pria), menutup kepala, memakai wewangian, memotong kuku/rambut, berburu, dan bermesraan.",
                "3. Ibadah Umrah: Berihram, Thawaf di Ka'bah, Sa'i antara Shafa dan Marwah, lalu bertahallul (mencukur/memotong rambut).",
                "4. Haji wajib sekali seumur hidup bagi setiap muslim yang mampu secara fisik dan finansial."
            ),
            evidences = "«Dan kewajiban manusia terhadap Allah adalah melaksanakan haji ke Baitullah, yaitu bagi orang-orang yang mampu mengadakan perjalanan ke sana.» (QS. Ali 'Imran: 97)"
        ),
        IlmihalItem(
            id = "id_11",
            category = "Halal & Haram",
            title = "Rezeki Halal, Larangan Riba dan Hak Sesama Manusia",
            summary = "Etika muamalah Islam, bahaya riba, dan beratnya hak sesama manusia",
            details = listOf(
                "1. Riba dan Perjudian: Segala bentuk bunga bank ribawi, rentenir, dan judi diharamkan secara tegas dalam syariat.",
                "2. Penipuan & Kecurangan: Mengurangi timbangan, menyembunyikan cacat barang dagangan, dan sumpah palsu adalah dosa besar.",
                "3. Hak Sesama Manusia (Haqqul Adami): Merugikan harta, kehormatan, atau jiwa orang lain tidak akan diampuni Allah sebelum orang yang dizalimi memaafkannya.",
                "4. Menjauhi Syubhat: Halal itu jelas dan haram itu jelas; seorang mukmin sejati meninggalkan perkara yang meragukan."
            ),
            evidences = "«Wahai orang-orang yang beriman! Janganlah kamu saling memakan harta sesamamu dengan jalan yang batil, kecuali dalam perdagangan yang berlaku atas dasar suka sama suka di antara kamu.» (QS. An-Nisa: 29)"
        ),
        IlmihalItem(
            id = "id_12",
            category = "Akhlak & Muamalah",
            title = "Akhlak Islami, Berbakti kepada Orang Tua dan Silaturahmi",
            summary = "Menghormati orang tua, menyambung kerabat, menjaga lisan, dan hak tetangga",
            details = listOf(
                "1. Birrul Walidain: Berbuat baik dan berbakti kepada kedua orang tua, tidak berkata 'ah', serta memperlakukan mereka dengan kasih sayang adalah kunci surga.",
                "2. Silaturahmi: Menjaga hubungan kekeluargaan dan membantu sanak saudara dapat memanjangkan umur dan melapangkan rezeki.",
                "3. Menjaga Lisan: Menghindari ghibah (menggunjing), namimah (adu domba), fitnah, dan kesaksian palsu.",
                "4. Hak Tetangga: Berbuat baik kepada tetangga dan tidak mengganggu mereka; orang yang tidur kenyang sementara tetangganya kelaparan bukanlah mukmin yang sempurna."
            ),
            evidences = "«Dan Tuhanmu telah memerintahkan agar kamu jangan menyembah selain Dia dan hendaklah berbuat baik kepada ibu bapak...» (QS. Al-Isra: 23)"
        )
    )

    // ==========================================
    // URDU (UR)
    // ==========================================
    private val urduTopics = listOf(
        IlmihalItem(
            id = "ur_1",
            category = "وضو اور غسل",
            title = "وضو کے فرائض اور سنتیں",
            summary = "وضو کے 4 فرائض اور مکمل مسنون طریقہ کار",
            details = listOf(
                "1. وضو کے 4 فرائض: چہرہ مکمل طور پر دھونا، دونوں ہاتھ کہنیوں سمیت دھونا، چوتھائی سر کا مسح کرنا، اور دونوں پاؤں ٹخنوں سمیت دھونا۔",
                "2. وضو کی سنتیں: نیت کرنا، تسمیہ (بسم اللہ) پڑھنا، دونوں ہاتھوں کو پہنچوں تک دھونا، مسواک کرنا، تین بار کلی کرنا اور ناک میں پانی ڈالنا، کانوں اور گردن کا مسح کرنا۔",
                "3. مستحبات: ترتیب کا خیال رکھنا، اعضاء کو مسلسل پے در پے دھونا، اور دائیں طرف سے ابتدا کرنا۔"
            ),
            evidences = "«اے ایمان والو! جب تم نماز کے لیے اٹھو تو اپنے چہروں کو اور اپنے ہاتھوں کو کہنیوں تک دھو لو اور اپنے سروں کا مسح کرو اور اپنے پاؤں ٹخنوں تک دھو لو۔» (سورۃ المائدہ: 6)"
        ),
        IlmihalItem(
            id = "ur_2",
            category = "وضو اور غسل",
            title = "وضو کو توڑنے اور نہ توڑنے والی چیزیں",
            summary = "کون سی حالتیں وضو کو باطل کرتی ہیں اور کون سی نہیں؟",
            details = listOf(
                "1. سبیلین (آگے یا پیچھے کے راستے) سے کسی چیز کا نکلنا جیسے پیشاب، پاخانہ، ہوا یا مذی وغیرہ۔",
                "2. جسم سے خون یا پیپ کا نکل کر بہہ جانا۔",
                "3. منہ بھر کر قے آنا۔",
                "4. ٹیک لگا کر یا لیٹ کر سو جانا۔",
                "5. رکوع اور سجدے والی نماز میں پاس والے کے سننے کے قابل قہقہہ لگا کر ہنسنا۔",
                "6. بے ہوش ہونا یا نشہ طاری ہونا۔",
                "وضو نہ توڑنے والی چیزیں: رونا، آنسو بہنا، پسینہ آنا، ناخن یا بال تراشنا وضو کو نہیں توڑتے۔"
            ),
            evidences = "نبی کریم ﷺ نے فرمایا: «جس شخص کا وضو ٹوٹ جائے اس کی نماز قبول نہیں ہوتی جب تک کہ وہ دوبارہ وضو نہ کر لے۔» (صحیح بخاری: 135)"
        ),
        IlmihalItem(
            id = "ur_3",
            category = "وضو اور غسل",
            title = "غسل کا مسنون طریقہ اور تیمم کے احکام",
            summary = "غسل کے 3 فرائض اور پانی نہ ملنے پر تیمم کا طریقہ",
            details = listOf(
                "1. غسل کے 3 فرائض: حلق تک اچھی طرح کلی کرنا (مضمضہ)، ناک کی نرم ہڈی تک پانی پہنچانا (استنشاق)، اور تمام جسم پر اس طرح پانی بہانا کہ بال برابر جگہ بھی خشک نہ رہے۔",
                "2. مسنون طریقہ: پہلے شرمگاہ کو دھو کر نجاست دور کرنا، نماز جیسا وضو کرنا، پھر سر اور تمام جسم پر تین بار پانی بہانا۔",
                "3. تیمم کا طریقہ: پانی کی عدم دستیابی یا بیماری کے خوف کے وقت؛ نیت کر کے پاک مٹی پر ہاتھ مار کر چہرے پر پھیرنا، پھر دوبارہ ہاتھ مار کر دونوں ہاتھوں کا کہنیوں تک مسح کرنا۔"
            ),
            evidences = "«اور اگر تم جنابت کی حالت میں ہو تو خوب پاکی حاصل کرو... اور اگر پانی نہ پاؤ تو پاک مٹی کا قصد کرو اور اس سے اپنے چہروں اور ہاتھوں پر مسح کر لو۔» (سورۃ المائدہ: 6)"
        ),
        IlmihalItem(
            id = "ur_4",
            category = "نماز گائیڈ",
            title = "نماز کے شرائط اور ارکان (12 فرائض)",
            summary = "نماز سے باہر کے 6 شرائط اور نماز کے اندر کے 6 ارکان",
            details = listOf(
                "نماز کی شرائط (باہر کے 6 فرائض):",
                "• طہارتِ حدث: بے وضو ہونے پر وضو اور جنابت میں غسل کرنا۔",
                "• طہارتِ خبث: بدن، کپڑے اور نماز کی جگہ کا نجاست سے پاک ہونا۔",
                "• سترِ عورت: جسم کے ضروری حصوں کو ڈھانپنا۔",
                "• استقبالِ قبلہ: خانہ کعبہ کی طرف رخ کرنا۔",
                "• وقت: نماز کا مقررہ وقت کا داخل ہونا۔",
                "• نیت: دل میں متعلقہ نماز کا ارادہ کرنا۔",
                "نماز کے ارکان (اندر کے 6 فرائض):",
                "• تکبیرِ تحریمہ: نماز کے آغاز میں 'اللہ اکبر' کہنا۔",
                "• قیام: فرض اور واجب نمازوں میں کھڑے ہونے کی قدرت رکھنے والے کا کھڑا ہونا۔",
                "• قراءت: قرآن کریم کی کم از کم ایک چھوٹی سورت یا تین آیات تلاوت کرنا۔",
                "• رکوع: گھٹنوں پر ہاتھ رکھ کر جھکنا۔",
                "• سجود: پیشانی، ناک، دونوں ہتھیلیاں، گھٹنے اور پاؤں کی انگلیاں زمین پر لگانا۔",
                "• قعدہ اخیرہ: نماز کے آخر میں تشہد (التحیات) پڑھنے کی مقدار بیٹھنا۔"
            ),
            evidences = "«بے شک نماز مومنوں پر مقررہ اوقات میں فرض کی گئی ہے۔» (سورۃ النساء: 103)"
        ),
        IlmihalItem(
            id = "ur_5",
            category = "نماز گائیڈ",
            title = "سجدہ سہو کے احکام اور طریقہ",
            summary = "نماز میں سجدہ سہو کب اور کس طرح ادا کیا جاتا ہے؟",
            details = listOf(
                "1. سبب: نماز کے واجبات میں سے کسی واجب کے بھول کر چھوٹ جانے یا تاخیر ہونے پر، یا کسی فرض کی ادائیگی میں تاخیر پر واجب ہوتا ہے۔",
                "2. طریقہ: آخری قعدہ میں صرف 'التحیات' پڑھنے کے بعد صرف دائیں طرف سلام پھیرا جائے۔",
                "3. پھر 'اللہ اکبر' کہہ کر لگاتار دو سجدے کیے جائیں۔",
                "4. پھر بیٹھ کر التحیات، درودِ ابراہیمی اور دعائے ربّنا پڑھ کر دونوں طرف سلام پھیر کر نماز مکمل کی جائے۔"
            ),
            evidences = "رسول اللہ ﷺ نے فرمایا: «جب تم میں سے کسی کو نماز میں شک ہو جائے تو وہ درست بات کا قصد کرے اور نماز مکمل کرے، پھر سلام پھیر کر دو سجدے کرے۔» (صحیح بخاری: 401)"
        ),
        IlmihalItem(
            id = "ur_6",
            category = "نماز گائیڈ",
            title = "مسافر کی نماز (قصر) اور نماز جمعہ کے احکام",
            summary = "سفر کی شرائط، 4 رکعت والی نمازوں کا قصر اور جمعہ کی فضیلت",
            details = listOf(
                "1. سفر کی مسافت: جو شخص تقریباً 90 کلومیٹر کے فاصلے پر 15 دن سے کم قیام کی نیت سے نکلے وہ مسافر ہے۔",
                "2. نماز کا قصر: 4 رکعت والی فرض نمازیں (ظہر، عصر، عشاء) دو دو رکعت ادا کی جاتی ہیں۔ مغرب اور وتر میں قصر نہیں ہوتا۔",
                "3. نمازِ جمعہ: ہر آزاد، عاقل، بالغ، مقیم اور تندرست مسلمان مرد پر فرضِ عین ہے۔ خطبہ سننے کے بعد باجماعت 2 رکعت ادا کی جاتی ہے۔",
                "4. جمعہ پڑھنے والے پر اس دن کی ظہر کی نماز ساقط ہو جاتی ہے۔"
            ),
            evidences = "«اور جب تم زمین میں سفر کرو تو تم پر نماز میں قصر کرنے میں کوئی گناہ نہیں ہے۔» (سورۃ النساء: 101)"
        ),
        IlmihalItem(
            id = "ur_7",
            category = "روزہ اور رمضان",
            title = "روزہ توڑنے اور قضا واجب کرنے والی چیزیں",
            summary = "کن صورتوں میں صرف ایک دن کی قضا واجب ہوتی ہے؟",
            details = listOf(
                "1. بھول کر کھا پی لینے کے بعد یہ سمجھ کر جان بوجھ کر کھا پی لینا کہ روزہ ٹوٹ گیا ہے۔",
                "2. وضو کے دوران کلی یا ناک میں پانی ڈالتے ہوئے غیر ارادی طور پر پانی حلق میں اتر جانا۔",
                "3. شدید بیماری، سفر، حمل یا رضاعت کی شرعی مجبوری کی بنا پر روزہ توڑنا۔",
                "4. بارش یا اولے کا کوئی دانہ غیر ارادی طور پر نگل لینا۔",
                "5. صبح صادق نہ ہونے یا مغرب کا وقت ہونے کا غلط گمان کر کے کھا لینا۔",
                "روزہ نہ توڑنے والی چیزیں: بھول کر کھانا پینا، آنکھ میں قطرے ڈالنا، غسل کرنا، خون ٹیسٹ کروانا، اور مسواک یا برش کرنا (بشرطیکہ پیسٹ پیٹ میں نہ جائے)۔"
            ),
            evidences = "رسول اللہ ﷺ نے فرمایا: «جو شخص روزے کی حالت میں بھول کر کھا پی لے تو وہ اپنا روزہ پورا کرے، کیونکہ اسے اللہ نے کھلایا اور پلایا ہے۔» (صحیح بخاری: 1933)"
        ),
        IlmihalItem(
            id = "ur_8",
            category = "روزہ اور رمضان",
            title = "روزے کا کفارہ اور مسنون نفلی روزے",
            summary = "رمضان کا روزہ جان بوجھ کر توڑنے کی سزا اور مسنون روزے",
            details = listOf(
                "1. کفارہ کب لازم ہوتا ہے؟ رمضان المبارک کے نیت کیے ہوئے فرض روزے کو بغیر کسی عذر (بیماری، سفر وغیرہ) کے جان بوجھ کر کھانا، پینا یا جماع کرنا۔",
                "2. کفارے کی سزا: مسلسل 60 دن بغیر ناغہ روزے رکھنا (اور 1 دن قضا)۔ اگر اس کی طاقت نہ ہو تو 60 مسکینوں کو دو وقت کا کھانا کھلانا۔",
                "3. مسنون نفلی روزے: پیر اور جمعرات کے روزے، ایامِ بیض (ہر ہجری مہینے کی 13، 14، 15 تاریخ)، شوال کے 6 روزے، یومِ عرفہ اور محرم کی 9 اور 10 تاریخ (عاشورہ) کا روزہ۔"
            ),
            evidences = "حضور ﷺ نے فرمایا: «اعمال پیر اور جمعرات کے دن اللہ کے حضور پیش کیے جاتے ہیں، اور میں پسند کرتا ہوں کہ میرا عمل روزے کی حالت میں پیش ہو۔» (ترمذی: 747)"
        ),
        IlmihalItem(
            id = "ur_9",
            category = "زکوٰۃ اور صدقہ",
            title = "زکوٰۃ کا نصاب، صدقہ فطر اور مصارف",
            summary = "کس پر زکوٰۃ فرض ہے اور اس کی شرح کیا ہے؟",
            details = listOf(
                "1. نصاب کی شرط: بنیادی ضروریات اور قرضوں کو منہا کرنے کے بعد کم از کم 80.18 گرام سونا (یا اس کے برابر نقدی، چاندی یا مالِ تجارت) کی ملکیت ہونا۔",
                "2. حولانِ حول: اس نصاب پر ایک مکمل قمری سال کا گزرنا ضروری ہے۔",
                "3. شرح: نقدی، سونے، چاندی اور مالِ تجارت پر زکوٰۃ کی شرح اڑھائی فیصد (2.5% / چالیسواں حصہ) ہے۔",
                "4. جنہیں زکوٰۃ نہیں دی جا سکتی: ماں، باپ، دادا، دادی، اولاد، پوتے، نواسے، شریکِ حیات اور مالدار افراد کو زکوٰۃ نہیں دی جا سکتی۔",
                "5. صدقہ فطر: ہر اس مسلمان پر نمازِ عید الفطر سے پہلے ادا کرنا واجب ہے جس کے پاس عید کے دن بنیادی ضروریات سے زائد نصاب ہو۔"
            ),
            evidences = "«ان کے اموال میں سے صدقہ (زکوٰۃ) لیجیے جس کے ذریعے آپ انہیں پاک اور صاف کر دیں۔» (سورۃ التوبہ: 103)"
        ),
        IlmihalItem(
            id = "ur_10",
            category = "حج اور عمرہ",
            title = "حج اور عمرہ کے ارکان اور فرائض",
            summary = "حج کے 3 بنیادی فرائض، احرام کی پابندیاں اور عمرہ کی فضیلت",
            details = listOf(
                "1. حج کے فرائض: 1. نیت کے ساتھ احرام باندھنا (شرط)، 2. 9 ذوالحجہ کو وقوفِ عرفات کرنا (رکن)، 3. کعبہ کا طوافِ زیارت کرنا (رکن)۔",
                "2. احرام کی پابندیاں: سلا ہوا کپڑا پہننا (مردوں کے لیے)، سر ڈھانپنا، خوشبو لگانا، بال یا ناخن کاٹنا، شکار کرنا اور ازدواجی تعلقات۔",
                "3. عمرہ کے اعمال: احرام باندھنا، کعبہ کا طواف کرنا، صفا اور مروہ کے درمیان سعی کرنا اور بال کٹوانا یا منڈوانا۔",
                "4. حج زندگی میں ایک مرتبہ ہر صاحبِ استطاعت و قدرت والے مسلمان پر فرض ہے۔"
            ),
            evidences = "«اور اللہ کے لیے لوگوں پر اس گھر کا حج کرنا فرض ہے جو بھی وہاں تک پہنچنے کی طاقت رکھے۔» (سورۃ آل عمران: 97)"
        ),
        IlmihalItem(
            id = "ur_11",
            category = "حلال اور حرام",
            title = "حلال کمائی، سود کی حرمت اور حقوق العباد",
            summary = "اسلامی تجارتی اخلاقیات، سود کی ممانعت اور بندوں کے حقوق کی نزاکت",
            details = listOf(
                "1. سود (ربا) اور جوا: ہر قسم کا سود، سودی قرضے، ناجائز منافع خوری اور جوا قطعی طور پر حرام ہیں۔",
                "2. دھوکہ دہی: ناپ تول میں کمی، عیب چھپانا اور جھوٹی قسمیں کھا کر سودا بیچنا کبیرہ گناہوں میں سے ہے۔",
                "3. حقوق العباد: کسی کی جان، مال یا عزت کو نقصان پہنچانا سنگین ترین گناہ ہے۔ حقوق العباد کو اللہ تعالیٰ اس وقت تک معاف نہیں فرماتا جب تک حقدار خود معاف نہ کرے۔",
                "4. شبہات سے بچنا: حلال واضح ہے اور حرام واضح ہے؛ سچا مومن مشکوک ذرائع آمدن سے پرہیز کرتا ہے۔"
            ),
            evidences = "«اے ایمان والو! ایک دوسرے کا مال باطل طریقے سے مت کھاؤ، سوائے اس کے کہ آپس کی باہمی رضامندی سے تجارت ہو۔» (سورۃ النساء: 29)"
        ),
        IlmihalItem(
            id = "ur_12",
            category = "اخلاق اور معاملات",
            title = "اسلامی اخلاق، والدین کی خدمت اور صلہ رحمی",
            summary = "والدین کے ساتھ حسنِ سلوک، رشتہ داروں کے حقوق، زبان کی حفاظت اور پڑوسی کا حق",
            details = listOf(
                "1. والدین کے ساتھ حسنِ سلوک (بر الوالدین): والدین کے سامنے 'اف' تک نہ کہنا، ان کے سامنے جھک کر رہنا اور ان کی خدمت جنت کی ضمانت ہے۔",
                "2. صلہ رحمی: رشتہ داروں سے تعلقات جوڑنا، ان کی خبر گیری اور مدد کرنا عمر اور رزق میں برکت کا باعث بنتا ہے۔",
                "3. زبان کی حفاظت: غیبت، چغلی، بہتان تراشی اور جھوٹی گواہی سے مکمل پرہیز کرنا فرض ہے۔",
                "4. پڑوسی کے حقوق: پڑوسیوں کے ساتھ حسنِ سلوک کرنا؛ جو خود پیٹ بھر کر سوئے اور اس کا پڑوسی بھوکا رہے وہ کامل مومن نہیں۔"
            ),
            evidences = "«اور آپ کے رب نے فیصلہ فرما دیا ہے کہ تم اس کے سوا کسی کی عبادت نہ کرو اور والدین کے ساتھ بھلائی کرو...» (سورۃ الاسراء: 23)"
        )
    )
}
