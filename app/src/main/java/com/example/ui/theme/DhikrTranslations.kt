package com.example.ui.theme

data class DhikrTranslation(
    val title: String,
    val category: String,
    val meaning: String,
    val virtue: String
)

val englishDhikrTranslations = mutableMapOf<String, DhikrTranslation>().apply {
    put("subhanallah", DhikrTranslation(
        title = "Subhanallah",
        category = "Basic Tasbihat",
        meaning = "Allah is free from all imperfections and flaws.",
        virtue = "The first pillar of post-prayer tasbihat. Whoever says it 100 times a day, their sins are forgiven even if they are like the foam of the sea."
    ))
    put("alhamdulillah", DhikrTranslation(
        title = "Alhamdulillah",
        category = "Basic Tasbihat",
        meaning = "All praise, gratitude, and thanks belong solely to Allah.",
        virtue = "\"Alhamdulillah fills the scales.\" (Muslim). It is a means of increasing blessings and expressing gratitude."
    ))
    put("allahu_akbar", DhikrTranslation(
        title = "Allahu Akbar",
        category = "Basic Tasbihat",
        meaning = "Allah is the Greatest of all, the Most Exalted.",
        virtue = "Affirming His greatness that transcends the heavens and the earth. The crown of prayers and worship."
    ))
    put("la_ilahe_illallah", DhikrTranslation(
        title = "La ilaha illallah",
        category = "Basic Tasbihat",
        meaning = "There is no deity worthy of worship except Allah.",
        virtue = "\"The best remembrance is La ilaha illallah.\" (Tirmidhi). The key to Paradise."
    ))
    put("salawat", DhikrTranslation(
        title = "Salawat (Darood)",
        category = "Salawat & Peace",
        meaning = "O Allah, send blessings upon our Prophet Muhammad and his family.",
        virtue = "\"Whoever sends blessings upon me once, Allah sends blessings upon them tenfold.\" (Muslim)"
    ))
    put("istighfar", DhikrTranslation(
        title = "Astaghfirullah",
        category = "Forgiveness",
        meaning = "I seek forgiveness from Allah, the Almighty.",
        virtue = "\"Whoever continually seeks forgiveness, Allah will appoint for them a way out of every distress and a provision from where they expect not.\" (Abu Dawud)"
    ))
    put("seyyidul_istighfar", DhikrTranslation(
        title = "Sayyidul Istighfar",
        category = "Forgiveness",
        meaning = "O Allah, You are my Lord, none has the right to be worshipped except You...",
        virtue = "\"Whoever recites it with firm conviction during the day/night and dies, will be from the people of Paradise.\" (Bukhari)"
    ))
    put("subhanallahi_ve_bihamdihi", DhikrTranslation(
        title = "Subhanallahi wa bihamdihi",
        category = "Daily Dhikr",
        meaning = "Glory be to Allah and His is the praise, glory be to Allah the Almighty.",
        virtue = "\"Whoever says it 100 times a day, their sins are forgiven even if like sea foam.\" (Bukhari)"
    ))
    put("hasbunallah", DhikrTranslation(
        title = "Hasbunallahu wa ni'mal wakeel",
        category = "Trust & Dua",
        meaning = "Sufficient for us is Allah, and He is the best Disposer of affairs.",
        virtue = "Recited by Prophet Ibrahim (as) when thrown into the fire. A shield against all difficulties."
    ))
    put("la_havle", DhikrTranslation(
        title = "La hawla wala quwwata illa billah",
        category = "Trust & Dua",
        meaning = "There is no might nor power except with Allah.",
        virtue = "\"It is a treasure from the treasures of Paradise.\" (Bukhari)"
    ))
    put("hz_yunus_zikri", DhikrTranslation(
        title = "Dua of Prophet Yunus (as)",
        category = "Trust & Dua",
        meaning = "There is no deity except You; exalted are You. Indeed, I have been of the wrongdoers.",
        virtue = "\"No Muslim supplicates with this except that Allah answers him.\" (Tirmidhi)"
    ))
    put("kelime_i_tevhid_tam", DhikrTranslation(
        title = "Complete Tawhid",
        category = "Basic Tasbihat",
        meaning = "There is no deity except Allah alone, with no partner...",
        virtue = "The supreme declaration of faith that purifies the heart."
    ))
    put("subhanallahi_velhamdulillah", DhikrTranslation(
        title = "Subhanallah walhamdulillah...",
        category = "Daily Dhikr",
        meaning = "Glory be to Allah, praise be to Allah, none is worthy of worship except Allah, and Allah is the Greatest.",
        virtue = "Among the most beloved words to Allah."
    ))
    put("ya_hayyu_ya_kayyum", DhikrTranslation(
        title = "Ya Hayyu Ya Qayyum",
        category = "Asmaul Husna",
        meaning = "O Ever-Living, O Self-Subsisting Sustainer, by Your mercy I seek assistance.",
        virtue = "A powerful invocation calling upon His eternal life and sustaining attributes."
    ))
    put("ya_fettah", DhikrTranslation(
        title = "Ya Fattah",
        category = "Asmaul Husna",
        meaning = "O Opener, O Granter of success, O Provider of solutions.",
        virtue = "Recited for opening closed doors and easing difficulties."
    ))
    put("ya_shafi", DhikrTranslation(
        title = "Ya Shafi",
        category = "Asmaul Husna",
        meaning = "O Healer, O Curer of illnesses.",
        virtue = "Invoked when seeking physical and spiritual healing."
    ))
    put("ya_vedud", DhikrTranslation(
        title = "Ya Wadud",
        category = "Asmaul Husna",
        meaning = "O Loving, O Affectionate.",
        virtue = "Recited for cultivating love, peace, and harmony in relationships."
    ))
    put("ya_rezzak", DhikrTranslation(
        title = "Ya Razzaq",
        category = "Asmaul Husna",
        meaning = "O Provider, O Bestower of sustenance.",
        virtue = "Recited for abundance and lawful provision."
    ))
    put("salat_i_münciye", DhikrTranslation(
        title = "Salat al-Munjiyah",
        category = "Salawat & Peace",
        meaning = "O Allah, bestow blessings upon Muhammad, such a blessing by which You save us from all horrors...",
        virtue = "A blessed prayer for deliverance from trials and calamities."
    ))
    put("ihlas_zikri", DhikrTranslation(
        title = "Surah Al-Ikhlas Vird",
        category = "Quranic Vird",
        meaning = "Recitation of Surah Al-Ikhlas as a daily spiritual practice.",
        virtue = "\"Qul huwallahu ahad\" is equivalent to one-third of the Quran. (Bukhari)"
    ))
    put("hasbiyallahu", DhikrTranslation(
        title = "Hasbiyallahu la ilaha illa hu",
        category = "Trust & Dua",
        meaning = "Sufficient for me is Allah; there is no deity except Him.",
        virtue = "\"Whoever recites this 7 times morning and evening, Allah will suffice them for what worries them.\" (Abu Dawud)"
    ))
}

val arabicDhikrTranslations = mutableMapOf<String, DhikrTranslation>().apply {
    put("subhanallah", DhikrTranslation(
        title = "سبحان الله",
        category = "التسبيحات الأساسية",
        meaning = "الله منزه عن كل نقص وعيب.",
        virtue = "الركن الأول لتسبيحات ما بعد الصلاة. من قالها مائة مرة غفرت خطيئته وإن كانت مثل زبد البحر."
    ))
    put("alhamdulillah", DhikrTranslation(
        title = "الحمد لله",
        category = "التسبيحات الأساسية",
        meaning = "كل الثناء والشكر والحمد لله وحده.",
        virtue = "\"الحمد لله تملأ الميزان\" (رواه مسلم). وسيلة لزيادة النعم وأدائها."
    ))
    put("allahu_akbar", DhikrTranslation(
        title = "الله أكبر",
        category = "التسبيحات الأساسية",
        meaning = "الله أعظم وأجل من كل شيء.",
        virtue = "إقرار بعظمته التي وسعت السماوات والأرض. تاج الصلوات والعبادات."
    ))
    put("la_ilahe_illallah", DhikrTranslation(
        title = "لا إله إلا الله",
        category = "التسبيحات الأساسية",
        meaning = "لا معبود بحق إلا الله.",
        virtue = "\"أفضل الذكر لا إله إلا الله\" (رواه الترمذي). مفتاح الجنة."
    ))
    put("salawat", DhikrTranslation(
        title = "الصلاة الإبراهيمية / الصلاة على النبي",
        category = "الصلوات والسلام",
        meaning = "اللهم صل على محمد وعلى آل محمد...",
        virtue = "\"من صلى علي صلاة صلى الله عليه بها عشراً\" (رواه مسلم)."
    ))
    put("istighfar", DhikrTranslation(
        title = "أستغفر الله",
        category = "الاستغفار",
        meaning = "أطلب المغفرة من الله العظيم.",
        virtue = "\"من لزم الاستغفار جعل الله له من كل هم فرجاً ومن كل ضيق مخرجاً\" (رواه أبو داود)."
    ))
    put("seyyidul_istighfar", DhikrTranslation(
        title = "سيد الاستغفار",
        category = "الاستغفار",
        meaning = "اللهم أنت ربي لا إله إلا أنت خلقتني وأنا عبدك...",
        virtue = "\"من قالها من النهار موقناً بها فمات من يومه فهو من أهل الجنة\" (رواه البخاري)."
    ))
    put("subhanallahi_ve_bihamdihi", DhikrTranslation(
        title = "سبحان الله وبحمده",
        category = "الأذكار اليومية",
        meaning = "سبحان الله وبحمده، سبحان الله العظيم.",
        virtue = "\"من قال سبحان الله وبحمده في يوم مائة مرة حطت خطاياه وإن كانت مثل زبد البحر\" (رواه البخاري)."
    ))
    put("hasbunallah", DhikrTranslation(
        title = "حسبنا الله ونعم الوكيل",
        category = "التوكل والدعاء",
        meaning = "حسبنا الله ونعم الوكيل في كل الأمور.",
        virtue = "قالها إبراهيم عليه السلام حين ألقي في النار، وقيل لها فقالا حسناً."
    ))
    put("la_havle", DhikrTranslation(
        title = "لا حول ولا قوة إلا بالله",
        category = "التوكل والدعاء",
        meaning = "لا حول لنا ولا قوة إلا بالله العلي العظيم.",
        virtue = "\"كنز من كنز الجنة\" (رواه البخاري)."
    ))
    put("hz_yunus_zikri", DhikrTranslation(
        title = "دعاء ذي النون (ونس)",
        category = "التوكل والدعاء",
        meaning = "لا إله إلا أنت سبحانك إني كنت من الظالمين.",
        virtue = "\"لم يدع بها مسلم في شيء قط إلا استجاب الله له\" (رواه الترمذي)."
    ))
    put("kelime_i_tevhid_tam", DhikrTranslation(
        title = "كلمة التوحيد الكاملة",
        category = "التسبيحات الأساسية",
        meaning = "لا إله إلا الله وحده لا شريك له...",
        virtue = "أعظم كلمة توحيد تطهر القلوب."
    ))
    put("subhanallahi_velhamdulillah", DhikrTranslation(
        title = "سبحان الله والحمد لله",
        category = "الأذكار اليومية",
        meaning = "سبحان الله والحمد لله ولا إله إلا الله والله أكبر.",
        virtue = "من أحب الكلام إلى الله."
    ))
    put("ya_hayyu_ya_kayyum", DhikrTranslation(
        title = "يا حي يا قيوم",
        category = "أسماء الله الحسنى",
        meaning = "يا حي يا قيوم برحمتك أستغيث.",
        virtue = "دعاء عظيم يستغيث بصفات الحياة والقيومية لله."
    ))
    put("ya_fettah", DhikrTranslation(
        title = "يا فتاح",
        category = "أسماء الله الحسنى",
        meaning = "يا فتاح يا عليم افتح لنا خيراً.",
        virtue = "يذكر لفتح الأبواب المغلقة وتيسير الأمور."
    ))
    put("ya_shafi", DhikrTranslation(
        title = "يا شافي",
        category = "أسماء الله الحسنى",
        meaning = "يا شافي اشفنا شفاءً لا يغادر سقماً.",
        virtue = "يدعى به لطلب الشفاء العاجل."
    ))
    put("ya_vedud", DhikrTranslation(
        title = "يا ودود",
        category = "أسماء الله الحسنى",
        meaning = "يا ودود يا ذا العرش المجيد.",
        virtue = "يذكر لزيادة المودة والألفة والسلام."
    ))
    put("ya_rezzak", DhikrTranslation(
        title = "يا رزاق",
        category = "أسماء الله الحسنى",
        meaning = "يا رزاق ارزقنا رزقاً حلالاً طيباً.",
        virtue = "يذكر لطلب الرسق والبركة."
    ))
    put("salat_i_münciye", DhikrTranslation(
        title = "الصلاة المنجية",
        category = "الصلوات والسلام",
        meaning = "اللهم صل على سيدنا محمد صلاة تنجينا بها من جميع الأهوال...",
        virtue = "صلاة مباركة للنجاة من البلايا والشدائد."
    ))
    put("ihlas_zikri", DhikrTranslation(
        title = "ورد سورة الإخلاص",
        category = "الورد القرآني",
        meaning = "قراءة سورة الإخلاص ورداً يومياً.",
        virtue = "\"قل هو الله أحد\" تعدل ثلث القرآن (رواه البخاري)."
    ))
    put("hasbiyallahu", DhikrTranslation(
        title = "حسبي الله لا إله إلا هو",
        category = "التتوكل والدعاء",
        meaning = "حسبي الله لا إله إلا هو عليه توكلت وهو رب العرش العظيم.",
        virtue = "\"من قالها صباحاً ومساءً سبع مرات كفاه الله ما أهمه\" (رواه أبو داود)."
    ))
}

val indonesianDhikrTranslations = mutableMapOf<String, DhikrTranslation>().apply {
    put("subhanallah", DhikrTranslation(
        title = "Subhanallah",
        category = "Tasbihat Dasar",
        meaning = "Maha Suci Allah dari segala kekurangan dan cela.",
        virtue = "Pilar pertama tasbihat setelah shalat. Barangsiapa membacanya 100 kali sehari, dosanya diampuni meski sebanyak buih di laut."
    ))
    put("alhamdulillah", DhikrTranslation(
        title = "Alhamdulillah",
        category = "Tasbihat Dasar",
        meaning = "Segala puji, syukur, dan sanjungan hanya bagi Allah.",
        virtue = "\"Alhamdulillah memenuhi timbangan.\" (Muslim). Menjadi sebab bertambahnya nikmat."
    ))
    put("allahu_akbar", DhikrTranslation(
        title = "Allahu Akbar",
        category = "Tasbihat Dasar",
        meaning = "Allah Maha Besar di atas segalanya.",
        virtue = "Mengagungkan kebesaran-Nya yang melampaui langit dan bumi. Mahkota shalat dan ibadah."
    ))
    put("la_ilahe_illallah", DhikrTranslation(
        title = "La ilaha illallah",
        category = "Tasbihat Dasar",
        meaning = "Tiada ilah yang berhak disembah selain Allah.",
        virtue = "\"Dzikir yang paling utama adalah La ilaha illallah.\" (Tirmidzi). Kunci surga."
    ))
    put("salawat", DhikrTranslation(
        title = "Shalawat Nabi",
        category = "Shalawat & Salam",
        meaning = "Ya Allah, limpahkanlah shalawat kepada Nabi Muhammad dan keluarganya.",
        virtue = "\"Barangsiapa bershalawat kepadaku sekali, Allah bershalawat kepadanya sepuluh kali.\" (Muslim)"
    ))
    put("istighfar", DhikrTranslation(
        title = "Astaghfirullah",
        category = "Mohon Ampun",
        meaning = "Aku memohon ampunan kepada Allah Yang Maha Agung.",
        virtue = "\"Barangsiapa istiqomah beristighfar, Allah beri jalan keluar dari setiap kesusahan.\" (Abu Dawud)"
    ))
    put("seyyidul_istighfar", DhikrTranslation(
        title = "Sayyidul Istighfar",
        category = "Mohon Ampun",
        meaning = "Ya Allah, Engkau Tuhanku, tiada Tuhan selain Engkau yang menciptakanku...",
        virtue = "\"Barangsiapa membacanya dengan penuh keyakinan lalu meninggal pada hari/malam itu, ia ahli surga.\" (Bukhari)"
    ))
    put("subhanallahi_ve_bihamdihi", DhikrTranslation(
        title = "Subhanallahi wa bihamdihi",
        category = "Dzikir Harian",
        meaning = "Maha Suci Allah dan segala puji bagi-Nya, Maha Suci Allah Yang Maha Agung.",
        virtue = "\"Barangsiapa membacanya 100 kali sehari, dosanya diampuni meski seperti buih di laut.\" (Bukhari)"
    ))
    put("hasbunallah", DhikrTranslation(
        title = "Hasbunallahu wa ni'mal wakeel",
        category = "Tawakal & Doa",
        meaning = "Cukuplah bagi kami Allah, dan Dialah sebaik-baik pelindung.",
        virtue = "Dibaca oleh Nabi Ibrahim (as) saat dilempar ke dalam api. Benteng dari segala kesulitan."
    ))
    put("la_havle", DhikrTranslation(
        title = "La hawla wala quwwata illa billah",
        category = "Tawakal & Doa",
        meaning = "Tiada daya dan kekuatan melainkan dengan pertolongan Allah.",
        virtue = "\"Merupakan salah satu simpanan di surga.\" (Bukhari)"
    ))
    put("hz_yunus_zikri", DhikrTranslation(
        title = "Doa Nabi Yunus (as)",
        category = "Tawakal & Doa",
        meaning = "Tiada Tuhan selain Engkau, Maha Suci Engkau, sesungguhnya aku termasuk orang-orang yang zalim.",
        virtue = "\"Tidaklah seorang Muslim berdoa dengannya kecuali Allah mengabulkannya.\" (Tirmidzi)"
    ))
    put("kelime_i_tevhid_tam", DhikrTranslation(
        title = "Tauhid Lengkap",
        category = "Tasbihat Dasar",
        meaning = "Tiada Tuhan selain Allah semata, tiada sekutu bagi-Nya...",
        virtue = "Kalimat agung yang mensucikan hati."
    ))
    put("subhanallahi_velhamdulillah", DhikrTranslation(
        title = "Subhanallah walhamdulillah...",
        category = "Dzikir Harian",
        meaning = "Maha Suci Allah, segala puji bagi Allah, tiada Tuhan selain Allah, Allah Maha Besar.",
        virtue = "Termasuk kalimat yang paling dicintai oleh Allah."
    ))
    put("ya_hayyu_ya_kayyum", DhikrTranslation(
        title = "Ya Hayyu Ya Qayyum",
        category = "Asmaul Husna",
        meaning = "Wahai Yang Maha Hidup, Wahai Yang Berdiri Sendiri, dengan rahmat-Mu aku memohon pertolongan.",
        virtue = "Doa agung memohon pertolongan dengan sifat keabadian-Nya."
    ))
    put("ya_fettah", DhikrTranslation(
        title = "Ya Fattah",
        category = "Asmaul Husna",
        meaning = "Wahai Pembuka Pintu Kebaikan dan Pemberi Solusi.",
        virtue = "Diamalkan untuk membukakan jalan keluar dan memudahkan urusan."
    ))
    put("ya_shafi", DhikrTranslation(
        title = "Ya Syafi",
        category = "Asmaul Husna",
        meaning = "Wahai Yang Maha Penyembuh.",
        virtue = "Diamalkan saat memohon kesembuhan lahir dan batin."
    ))
    put("ya_vedud", DhikrTranslation(
        title = "Ya Wadud",
        category = "Asmaul Husna",
        meaning = "Wahai Yang Maha Mencintai dan Menyayangi.",
        virtue = "Diamalkan untuk mempererat kasih sayang dan keharmonisan."
    ))
    put("ya_rezzak", DhikrTranslation(
        title = "Ya Razzaq",
        category = "Asmaul Husna",
        meaning = "Wahai Pemberi Rezeki.",
        virtue = "Diamalkan untuk memohon keberkahan rezeki yang halal."
    ))
    put("salat_i_münciye", DhikrTranslation(
        title = "Shalawat Munjiyah",
        category = "Shalawat & Salam",
        meaning = "Ya Allah, limpahkanlah shalawat kepada junjungan kami Muhammad, dengan shalawat yang menyelamatkan kami dari segala ketakutan...",
        virtue = "Shalawat pembawa keselamatan dari segala marabahaya."
    ))
    put("ihlas_zikri", DhikrTranslation(
        title = "Vird Surat Al-Ikhlas",
        category = "Vird Al-Qur'an",
        meaning = "Membaca Surat Al-Ikhlas sebagai amalan rutin harian.",
        virtue = "\"Qul huwallahu ahad\" sebanding dengan sepertiga Al-Qur'an. (Bukhari)"
    ))
    put("hasbiyallahu", DhikrTranslation(
        title = "Hasbiyallahu la ilaha illa hu",
        category = "Tawakal & Doa",
        meaning = "Cukuplah Allah bagiku, tiada Tuhan selain Dia.",
        virtue = "\"Barangsiapa membacanya 7 kali pagi dan petang, Allah cukupkan apa yang menyusahkannya.\" (Abu Dawud)"
    ))
}

val urduDhikrTranslations = mutableMapOf<String, DhikrTranslation>().apply {
    put("subhanallah", DhikrTranslation(
        title = "سبحان اللہ",
        category = "بنیادی تسبیحات",
        meaning = "اللہ ہر قسم کے عیب اور کمی سے پاک ہے۔",
        virtue = "نماز کے بعد کی تسبیحات کا پہلا رکن۔ جو دن میں 100 بار پڑھے، گناہ سمندر کی جھاگ جتنے بھی ہوں معاف ہو جاتے ہیں۔"
    ))
    put("alhamdulillah", DhikrTranslation(
        title = "الحمد لله",
        category = "بنیادی تسبیحات",
        meaning = "تمام تعریفیں، شکر اور حمد صرف اللہ کے لیے ہیں۔",
        virtue = "\"الحمد للہ ترازو کو بھر دیتا ہے۔\" (مسلم)۔ نعمتوں میں اضافے کا ذریعہ ہے۔"
    ))
    put("allahu_akbar", DhikrTranslation(
        title = "الله أكبر",
        category = "بنیادی تسبیحات",
        meaning = "اللہ سب سے بڑا اور بلند ہے۔",
        virtue = "اس کی عظمت کا اعتراف جو آسمانوں اور زمین سے بالاتر ہے۔"
    ))
    put("la_ilahe_illallah", DhikrTranslation(
        title = "لا إله إلا الله",
        category = "بنیادی تسبیحات",
        meaning = "اللہ کے سوا کوئی معبود برحق نہیں۔",
        virtue = "\"بہترین ذکر لا الہ الا اللہ ہے۔\" (ترمذی)۔ جنت کی کنجی۔"
    ))
    put("salawat", DhikrTranslation(
        title = "درود پاک (صلوات)",
        category = "درود و سلام",
        meaning = "اے اللہ! ہمارے نبی محمد ﷺ اور آپ کی آل پر رحمت نازل فرما۔",
        virtue = "\"جو مجھ پر ایک بار درود بھیجے، اللہ اس پر دس رحمتیں نازل فرماتا ہے۔\" (مسلم)"
    ))
    put("istighfar", DhikrTranslation(
        title = "أستغفر الله",
        category = "استغفار",
        meaning = "میں عظمت والے اللہ سے بخشش طلب کرتا ہوں۔",
        virtue = "\"جو کثرت سے استغفار کرے، اللہ اسے ہر غم سے نجات دیتا ہے۔\" (ابو داؤد)"
    ))
    put("seyyidul_istighfar", DhikrTranslation(
        title = "سید الاستغفار",
        category = "استغفار",
        meaning = "اے اللہ! تو میرا رب ہے، تیرے سوا کوئی معبود نہیں، تو نے مجھے پیدا کیا...",
        virtue = "\"جو اسے دن یا رات میں یقین کے ساتھ پڑھے اور اس کا انتقال ہو جائے، وہ جنتی ہے۔\" (بخاری)"
    ))
    put("subhanallahi_ve_bihamdihi", DhikrTranslation(
        title = "سبحان الله وبحمده",
        category = "روزانہ کا ذکر",
        meaning = "اللہ پاک ہے اور اسی کے لیے تمام تعریفیں ہیں۔",
        virtue = "\"جو دن میں 100 بار یہ پڑھے، اس کے گناہ معاف کر دیے جاتے ہیں اگرچہ سمندر کی جھاگ جتنے ہوں۔\" (بخاری)"
    ))
    put("hasbunallah", DhikrTranslation(
        title = "حسبنا الله ونعم الوكيل",
        category = "توکل اور دعا",
        meaning = "اللہ ہمارے لیے کافی ہے اور وہ بہترین کارساز ہے۔",
        virtue = "حضرت ابراہیم (ع) نے آگ میں ڈالے جاتے وقت یہ کلمہ پڑھا تھا۔"
    ))
    put("la_havle", DhikrTranslation(
        title = "لا حول ولا قوة إلا بالله",
        category = "توکل اور دعا",
        meaning = "گناهوں سے بچنے کی طاقت اور نیکی کرنے کی توفیق اللہ ہی کی طرف سے ہے۔",
        virtue = "\"جنت کے خزانوں میں سے ایک خزانہ ہے۔\" (بخاری)"
    ))
    put("hz_yunus_zikri", DhikrTranslation(
        title = "دعائے یونس (ع)",
        category = "توکل اور دعا",
        meaning = "تیرے سوا کوئی معبود نہیں، تو پاک ہے، بے شک میں ظالموں میں سے ہوں۔",
        virtue = "\"کوئی مسلمان اس دعا سے دعا نہیں کرتا مگر اللہ اس کی دعا قبول کرتا ہے۔\" (ترمذی)"
    ))
    put("kelime_i_tevhid_tam", DhikrTranslation(
        title = "مکمل کلمہ توحید",
        category = "بنیادی تسبیحات",
        meaning = "اللہ کے سوا کوئی معبود نہیں، وہ اکیلا ہے، اس کا کوئی شریک نہیں...",
        virtue = "توحید کا عظیم ترین کلمہ جو دلوں کو پاک کرتا ہے۔"
    ))
    put("subhanallahi_velhamdulillah", DhikrTranslation(
        title = "سبحان الله والحمد لله",
        category = "روزانہ کا ذکر",
        meaning = "اللہ پاک ہے، تمام تعریفیں اللہ کے لیے ہیں، اللہ کے سوا کوئی معبود نہیں، اللہ سب سے بڑا ہے۔",
        virtue = "اللہ کو سب سے زیادہ محبوب کلمات میں سے ہے۔"
    ))
    put("ya_hayyu_ya_kayyum", DhikrTranslation(
        title = "يا حي يا قيوم",
        category = "اسمائے حسنى",
        meaning = "اے ہمیشہ زندہ رہنے والے، اے کائنات کو سنبھالने والے، تیری رحمت سے فریاد کرتا ہوں۔",
        virtue = "اللہ کی حیات اور قیومیت کے صفات کے واسطے سے عظیم دعا۔"
    ))
    put("ya_fettah", DhikrTranslation(
        title = "يا فتاح",
        category = "اسمائے حسنى",
        meaning = "اے کھولنے والے، اے مشکلات آسان کرنے والے۔",
        virtue = "بند دروازے کھولنے اور مشکلات آسان کرنے کے لیے ورد کیا جاتا ہے۔"
    ))
    put("ya_shafi", DhikrTranslation(
        title = "يا شافي",
        category = "اسمائے حسنى",
        meaning = "اے شفا دینے والے۔",
        virtue = "جسمانی اور روحانی شفایابی کے لیے پڑھا جاتا ہے۔"
    ))
    put("ya_vedud", DhikrTranslation(
        title = "يا ودود",
        category = "اسمائے حسنى",
        meaning = "اے محبت کرنے والے، اے مہربان۔",
        virtue = "محبت اور خلوص میں اضافے کے لیے۔"
    ))
    put("ya_rezzak", DhikrTranslation(
        title = "يا رزاق",
        category = "اسمائے حسنى",
        meaning = "اے رزق دینے والے۔",
        virtue = "حلال اور برکت والے رزق کے حصول کے لیے۔"
    ))
    put("salat_i_münciye", DhikrTranslation(
        title = "صلوٰة منجیة",
        category = "درود و سلام",
        meaning = "اے اللہ! ہمارے آقا محمد پر ایسی رحمت نازل فرما جس کے ذریعے تو ہمیں تمام ہولناکیوں سے نجات دے...",
        virtue = "آفتوں اور مصائب سے نجات کی بابکت دعا۔"
    ))
    put("ihlas_zikri", DhikrTranslation(
        title = "سورۃ الاخلاص کا ورد",
        category = "قرآن کا ورد",
        meaning = "روزانہ کا معمول کے طور پر سورۃ الاخلاص کی تلاوت۔",
        virtue = "\"قل هو الله أحد\" تہائی قرآن کے برابر ہے۔ (بخاری)"
    ))
    put("hasbiyallahu", DhikrTranslation(
        title = "حسبي الله لا إله إلا هو",
        category = "توکل اور دعا",
        meaning = "مجھ کو اللہ کافی ہے، اس کے سوا کوئی معبود نہیں۔",
        virtue = "\"جو صبح و شام سات بار پڑھے، اللہ اس کی تمام پریشانیوں کے لیے کافی ہو جاتا ہے۔\" (Abu Dawud)"
    ))
}
