package com.example.ui.theme

val indonesianTasbihatHeaders: Map<String, PrayerTasbihatHeaderTranslation> = mapOf(
    "FAJR" to PrayerTasbihatHeaderTranslation(
        prayerName = "Tasbihat Sholat Subuh",
        tabName = "Subuh",
        asrSharifTitle = "Surat Al-Hasyr (21-24)"
    ),
    "DHUHR" to PrayerTasbihatHeaderTranslation(
        prayerName = "Tasbihat Sholat Dzuhur",
        tabName = "Dzuhur",
        asrSharifTitle = "Surat Al-Fath (27-29)"
    ),
    "ASR" to PrayerTasbihatHeaderTranslation(
        prayerName = "Tasbihat Sholat Ashar",
        tabName = "Ashar",
        asrSharifTitle = "Surat An-Naba' (1-40)"
    ),
    "MAGHRIB" to PrayerTasbihatHeaderTranslation(
        prayerName = "Tasbihat Sholat Maghrib",
        tabName = "Maghrib",
        asrSharifTitle = "Surat Al-Hasyr (20-24)"
    ),
    "ISHA" to PrayerTasbihatHeaderTranslation(
        prayerName = "Tasbihat Sholat Isya",
        tabName = "Isya",
        asrSharifTitle = "Surat Al-Baqarah: Amanar-Rasul (285-286)"
    )
)

val indonesianTasbihatSteps: Map<String, TasbihatStepTranslation> = mapOf(
    // FAJR
    "FAJR_1" to TasbihatStepTranslation(
        title = "Doa Salam Setelah Sholat Fardhu",
        subtitle = "Dibaca langsung setelah salam dari sholat fardhu",
        timingBadge = "Langsung setelah Fardhu",
        reading = "Allāhumma anta's-salāmu wa minka's-salām, tabārakta yā dha'l-jalāli wa'l-ikrām.",
        meaning = "Ya Allah! Engkaulah Pemilik kedamaian dan dari-Mu lah segala kedamaian. Maha Berkah Engkau, wahai Dzat Yang Maha Memiliki Keagungan dan Kemuliaan.",
        noteOrVirtue = ""
    ),
    "FAJR_2" to TasbihatStepTranslation(
        title = "Sholawat Munjiyat (Salatan Tunjina)",
        subtitle = "Kedua tangan diangkat dengan telapak tangan terbuka saat berdoa",
        timingBadge = "Dibaca setelah Fardhu",
        reading = "Allāhumma salli 'alā sayyidinā Muhammadin wa 'alā āli sayyidinā Muhammadin salātan tunjīnā bihā min jamī'il-ahwāli wa'l-āfāt, wa taqdī lanā bihā jamī'a'l-hājāt, wa tutahhirunā bihā min jamī'is-sayyi'āt, wa tarfa'unā bihā 'indaka a'la'd-darajāt, wa tuballighunā bihā aqsa'l-ghāyāt, min jamī'il-khayrāti fi'l-hayāti wa ba'da'l-mamāt. Āmīn yā mujība'd-da'awāt, wa'l-hamdu lillāhi rabbi'l-'ālamīn.",
        meaning = "Ya Allah! Limpahkanlah rahmat kepada junjungan kami Nabi Muhammad dan kepada keluarganya, rahmat yang dengannya Engkau menyelamatkan kami dari segala ketakutan dan bencana, memenuhi segala hajat kami, menyucikan kami dari segala keburukan, mengangkat derajat kami di sisi-Mu ke tingkat yang tertinggi, dan menyampaikan kami kepada puncak segala kebaikan dalam kehidupan dan setelah kematian. Aamiin wahai Dzat Yang Mengabulkan doa! Segala puji bagi Allah, Tuhan seluruh alam.",
        noteOrVirtue = "Sholawat agung untuk memohon perlindungan dari segala musibah, kesulitan, dan marabahaya."
    ),
    "FAJR_3" to TasbihatStepTranslation(
        title = "10 Kalimat Tauhid (Tahlilat)",
        subtitle = "Ucapkan 'Amanna bi-annahu' 1 kali, lalu 9 kali versi ringkas + ke-10 versi lengkap",
        timingBadge = "Dibaca setelah Fardhu",
        reading = "Āmannā bi-annahū:\n(9 kali:) Lā ilāha illallāhu wahdahū lā syarīka lah, lahu'l-mulku wa lahu'l-hamdu yuhyī wa yumītu bi-yadihi'l-khayr wa huwa 'alā kulli syay'in qadīr.\n\n(Ke-10:) Lā ilāha illallāhu wahdahū lā syarīka lah, lahu'l-mulku wa lahu'l-hamdu yuhyī wa yumītu wa huwa hayyun lā yamūtu bi-yadihi'l-khayru wa huwa 'alā kulli syay'in qadīr wa ilayhi'l-masīr.",
        meaning = "Kami beriman dan membenarkan bahwa:\n(9 kali) Tiada tuhan selain Allah Yang Maha Esa, tiada sekutu bagi-Nya. Bagi-Nya segala kerajaan dan bagi-Nya segala puji. Dia yang menghidupkan dan mematikan. Di tangan-Nya segala kebaikan dan Dia Maha Kuasa atas segala sesuatu.\n\n(Ke-10) ...Dia Maha Hidup dan tidak pernah mati. Di tangan-Nya segala kebaikan, Dia Maha Kuasa atas segala sesuatu, dan kepada-Nya tempat kembali.",
        noteOrVirtue = "Rasulullah saw. bersabda: 'Barangsiapa membaca ini 10 kali setelah Subuh sebelum mengubah posisi duduknya, dicatat baginya 10 kebaikan, dihapus 10 keburukan, dan dijaga dari setan sepanjang hari.' (HR. Tirmidzi)"
    ),
    "FAJR_4" to TasbihatStepTranslation(
        title = "Doa Perlindungan dari Api Neraka dan Kejahatan",
        subtitle = "Telapak tangan menghadap ke bawah saat memohon perlindungan -> menghadap ke atas saat berdoa",
        timingBadge = "Dibaca setelah Fardhu",
        reading = "(Telapak tangan ke bawah, 3, 5, atau 7 kali:)\nAllāhumma ajirnā mina'n-nār (7x).\n\nAllāhumma ajirnā min kulli nār. Allāhumma ajirnā min fitnati'd-dīniyyati wa'd-dunyawiyyah...",
        meaning = "(Telapak tangan ke bawah:) Ya Allah! Lindungilah kami dari api neraka (7 kali).\n\nYa Allah! Lindungilah kami dari segala api, fitnah agama dan dunia, fitnah akhir zaman, fitnah Dajjal, kesesatan, bid'ah, kejahatan nafsu, azab kubur, dan azab hari kiamat. (Telapak tangan ke atas:) Dengan ampunan-Mu wahai Maha Pelindung! Masukkanlah kami ke dalam surga bersama orang-orang berbakti dengan syafaat Nabi-Mu yang terpilih. Aamiin, segala puji bagi Allah Tuhan semesta alam.",
        noteOrVirtue = "Barangsiapa memohon perlindungan dari neraka 7 kali di waktu pagi, neraka akan berkata: 'Ya Allah, lindungilah ia dariku.' (HR. Abu Dawud)"
    ),
    "FAJR_5" to TasbihatStepTranslation(
        title = "Tasbih dan Pengagungan Sebelum Butir Dzikir",
        subtitle = "Sholawat dan pujian pengagungan kepada Allah Ta'ala",
        timingBadge = "Dibaca setelah Fardhu",
        reading = "Subhānallāhi wa'l-hamdu lillāhi wa lā ilāha illallāhu wallāhu akbar, wa lā hawla wa lā quwwata illā billāhi'l-'Aliyyi'l-'Aẓīm.",
        meaning = "Maha Suci Allah, segala puji bagi Allah, tiada tuhan selain Allah, dan Allah Maha Besar. Tiada daya dan tiada kekuatan melainkan dengan pertolongan Allah Yang Maha Tinggi lagi Maha Agung.",
        noteOrVirtue = ""
    ),
    "FAJR_6" to TasbihatStepTranslation(
        title = "Ayat Kursi (Surat Al-Baqarah 255)",
        subtitle = "Ayat paling agung dan mulia dalam Al-Qur'an",
        timingBadge = "Dibaca setelah Fardhu",
        reading = "Allāhu lā ilāha illā huwa'l-Hayyu'l-Qayyūm, lā ta'khudhuhū sinatun wa lā nawm, lahū mā fi's-samāwāti wa mā fi'l-ard, man dha'lladhī yashfa'u 'indahū illā bi-idhnih, ya'lamu mā bayna aydīhim wa mā khalfahum, wa lā yuhītūna bi-shay'in min 'ilmihī illā bimā shā', wasi'a kursiyyuhu's-samāwāti wa'l-ard, wa lā ya'ūduhū hifzuhumā, wa huwa'l-'Aliyyu'l-'Aẓīm.",
        meaning = "Allah, tidak ada tuhan selain Dia. Yang Maha Hidup, Yang terus-menerus mengurus (makhluk-Nya), tidak mengantuk dan tidak tidur. Milik-Nya apa yang ada di langit dan apa yang ada di bumi. Tidak ada yang dapat memberi syafaat di sisi-Nya tanpa izin-Nya. Dia mengetahui apa yang ada di hadapan mereka dan apa yang ada di belakang mereka, dan mereka tidak mengetahui sesuatu apa pun tentang ilmu-Nya melainkan apa yang Dia kehendaki. Kursi-Nya meliputi langit dan bumi. Dan Dia tidak merasa berat memelihara keduanya, dan Dia Maha Tinggi, Maha Besar.",
        noteOrVirtue = "\"Barangsiapa membaca Ayat Kursi setiap selesai sholat fardhu, tidak ada yang menghalanginya masuk surga selain kematian.\" (HR. An-Nasa'i)"
    ),
    "FAJR_7" to TasbihatStepTranslation(
        title = "Dzikir 33 Kali (Subhanallah, Alhamdulillah, Allahu Akbar)",
        subtitle = "33 Subhanallah + 33 Alhamdulillah + 33 Allahu Akbar & Penutup Tauhid ke-100",
        timingBadge = "Tasbih & Dzikir",
        reading = "33 kali: Subhānallāh\n33 kali: Alhamdulillāh\n33 kali: Allāhu Akbar\n\nPenutup ke-100:\nLā ilāha illallāhu wahdahū lā syarīka lah, lahu'l-mulku wa lahu'l-hamdu yuhyī wa yumītu wa huwa hayyun lā yamūtu bi-yadihi'l-khayru wa huwa 'alā kulli syay'in qadīr wa ilayhi'l-masīr.",
        meaning = "Maha Suci Allah (33 kali).\nSegala puji bagi Allah (33 kali).\nAllah Maha Besar (33 kali).\n\nPenutup ke-100: Tiada tuhan selain Allah semata, tiada sekutu bagi-Nya. Milik-Nya segala kerajaan dan bagi-Nya segala puji. Dia yang menghidupkan dan mematikan, dan Dia Maha Hidup tidak pernah mati. Di tangan-Nya segala kebaikan dan Dia Maha Kuasa atas segala sesuatu. Kepada-Nya tempat kembali.",
        noteOrVirtue = "Dilanjutkan dengan berdoa memohon kepada Allah."
    ),
    "FAJR_8" to TasbihatStepTranslation(
        title = "33 Kalimat Tauhid (La Ilaha Illallah)",
        subtitle = "Dimulai dengan 'Fa'lam annahu' 1 kali, lalu dzikir 33 kali",
        timingBadge = "Dibaca setelah Doa",
        reading = "Fa'lam annahū:\n33 kali: Lā ilāha illallāh\n\nPenutup:\nMuhammadu'r-Rasūlullāhi sallallāhu ta'ālā 'alayhi wa sallam.",
        meaning = "Ketahuilah bahwa:\n33 kali: Tiada tuhan selain Allah.\n\nPenutup: Muhammad (saw.) adalah utusan Allah.",
        noteOrVirtue = "Dzikir yang paling utama adalah 'La ilaha illallah'."
    ),
    "FAJR_9" to TasbihatStepTranslation(
        title = "Sholawat dan Permohonan Syafaat",
        subtitle = "Dimulai dengan Surat Al-Ahzab ayat 56 dilanjutkan sholawat",
        timingBadge = "Dibaca setelah Doa",
        reading = "Bismillāhi'r-Rahmāni'r-Rahīm.\nInnallāha wa malā'ikatahū yusallūne 'ala'n-nabiyyi yā ayyuha'lladhīna āmanū sallū 'alayhi wa sallimū taslīmā. Labbayk!...",
        meaning = "Dengan nama Allah Yang Maha Pengasih lagi Maha Penyayang.\nSesungguhnya Allah dan para malaikat-Nya bersholawat untuk Nabi. Wahai orang-orang yang beriman! Bersholawatlah kamu untuk Nabi dan ucapkanlah salam dengan penuh penghormatan kepadanya...",
        noteOrVirtue = ""
    ),
    "FAJR_10" to TasbihatStepTranslation(
        title = "Tilawah Asyr Subuh (Surat Al-Hasyr 21-24)",
        subtitle = "Lau anzalna hazal-Qur'ana... hingga akhir surat",
        timingBadge = "Tilawah Asyr Syarif",
        reading = "Bismillāhir-Rahmānir-Rahīm.\nLaw anzalnā hādha'l-Qur'āna 'alā jabalil-lara'aytahū khāshi'am-mutaṣaddi'am-min khashyatillāh...",
        meaning = "Dengan nama Allah Yang Maha Pengasih lagi Maha Penyayang.\nSekiranya Kami turunkan Al-Qur'an ini kepada sebuah gunung, pasti kamu akan melihatnya tunduk terpecah-belah disebabkan takut kepada Allah. Dan perumpamaan-perumpamaan itu Kami buat untuk manusia agar mereka berpikir. Dialah Allah Yang tiada Tuhan selain Dia, Yang Mengetahui yang ghaib dan yang nyata, Dialah Yang Maha Pengasih lagi Maha Penyayang...",
        noteOrVirtue = "Barangsiapa membaca akhir Surat Al-Hasyr di waktu pagi, tujuh puluh ribu malaikat akan mendoakannya hingga petang."
    ),
    "FAJR_11" to TasbihatStepTranslation(
        title = "Penutup dengan Surat Al-Fatihah",
        subtitle = "Tasbihat ditutup dengan membaca surat pembuka Al-Qur'an",
        timingBadge = "Penutup & Khotmil",
        reading = "Bismillāhir-Rahmānir-Rahīm. (1) Al-hamdu lillāhi rabbi'l-'ālamīn. (2) Ar-Rahmāni'r-Rahīm. (3) Māliki yawmi'd-dīn. (4) Iyyāka na'budu wa iyyāka nasta'īn. (5) Ihdina's-sirāta'l-mustaqīm. (6) Sirātalladhīna an'amta 'alayhim, ghayri'l-maghdūbi 'alayhim wa la'd-dāllīn. Āmīn. (7)",
        meaning = "Dengan nama Allah Yang Maha Pengasih, Maha Penyayang. Segala puji bagi Allah, Tuhan seluruh alam. Yang Maha Pengasih, Maha Penyayang. Pemilik hari pembalasan. Hanya kepada Engkaulah kami menyembah dan hanya kepada Engkaulah kami memohon pertolongan. Tunjukilah kami jalan yang lurus. (Yaitu) jalan orang-orang yang telah Engkau beri nikmat kepadanya; bukan (jalan) mereka yang dimurkai, dan bukan (pula jalan) mereka yang sesat. (Aamiin)",
        noteOrVirtue = ""
    ),

    // DHUHR
    "DHUHR_1" to TasbihatStepTranslation(
        title = "Doa Salam Setelah Sholat Fardhu",
        subtitle = "Dibaca langsung setelah salam sholat Dzuhur",
        timingBadge = "Langsung setelah Fardhu",
        reading = "Allāhumma anta's-salāmu wa minka's-salām, tabārakta yā dha'l-jalāli wa'l-ikrām.",
        meaning = "Ya Allah! Engkaulah Pemilik kedamaian dan dari-Mu lah segala kedamaian. Maha Berkah Engkau, wahai Dzat Yang Maha Memiliki Keagungan dan Kemuliaan.",
        noteOrVirtue = ""
    ),
    "DHUHR_2" to TasbihatStepTranslation(
        title = "Sholawat Munjiyat (Salatan Tunjina)",
        subtitle = "Kedua tangan diangkat saat berdoa",
        timingBadge = "Dibaca setelah Fardhu",
        reading = "Allāhumma salli 'alā sayyidinā Muhammadin wa 'alā āli sayyidinā Muhammadin...",
        meaning = "Ya Allah! Limpahkanlah rahmat kepada junjungan kami Nabi Muhammad...",
        noteOrVirtue = "Dilanjutkan dengan sholat 2 rakaat Sunnah Ba'diyah Dzuhur."
    ),
    "DHUHR_3" to TasbihatStepTranslation(
        title = "Tasbih dan Pengagungan Sebelum Dzikir",
        subtitle = "Dibaca setelah selesai sholat Sunnah Ba'diyah",
        timingBadge = "Dibaca setelah Sunnah",
        reading = "Subhānallāhi wa'l-hamdu lillāhi wa lā ilāha illallāhu wallāhu akbar, wa lā hawla wa lā quwwata illā billāhi'l-'Aliyyi'l-'Aẓīm.",
        meaning = "Maha Suci Allah, segala puji bagi Allah, tiada tuhan selain Allah, dan Allah Maha Besar. Tiada daya dan kekuatan melainkan dengan Allah Yang Maha Tinggi lagi Maha Agung.",
        noteOrVirtue = ""
    ),
    "DHUHR_4" to TasbihatStepTranslation(
        title = "Ayat Kursi (Surat Al-Baqarah 255)",
        subtitle = "Ayat paling agung dalam Al-Qur'an",
        timingBadge = "Dibaca setelah Sunnah",
        reading = "Allāhu lā ilāha illā huwa'l-Hayyu'l-Qayyūm, lā ta'khudhuhū sinatun wa lā nawm...",
        meaning = "Allah, tidak ada tuhan selain Dia. Yang Maha Hidup, Yang terus-menerus mengurus (makhluk-Nya)...",
        noteOrVirtue = "Membaca Ayat Kursi setelah sholat fardhu adalah kunci masuk surga."
    ),
    "DHUHR_5" to TasbihatStepTranslation(
        title = "Dzikir 33 Kali",
        subtitle = "33 Subhanallah + 33 Alhamdulillah + 33 Allahu Akbar & Penutup ke-100",
        timingBadge = "Tasbih & Dzikir",
        reading = "33 kali: Subhānallāh, 33 kali: Alhamdulillāh, 33 kali: Allāhu Akbar...",
        meaning = "Maha Suci Allah (33 kali), Segala puji bagi Allah (33 kali), Allah Maha Besar (33 kali)...",
        noteOrVirtue = "Dilanjutkan dengan berdoa."
    ),
    "DHUHR_6" to TasbihatStepTranslation(
        title = "33 Kalimat Tauhid",
        subtitle = "Dibaca 33 kali setelah doa",
        timingBadge = "Dibaca setelah Doa",
        reading = "Fa'lam annahū: 33 kali: Lā ilāha illallāh",
        meaning = "Ketahuilah bahwa tiada tuhan selain Allah, Muhammad adalah utusan Allah.",
        noteOrVirtue = ""
    ),
    "DHUHR_7" to TasbihatStepTranslation(
        title = "Sholawat dan Permohonan Syafaat",
        subtitle = "Dimulai dengan Al-Ahzab 56 dilanjutkan sholawat",
        timingBadge = "Dibaca setelah Doa",
        reading = "Innallāha wa malā'ikatahū yusallūne 'ala'n-nabiyyi...",
        meaning = "Sesungguhnya Allah dan para malaikat-Nya bersholawat untuk Nabi...",
        noteOrVirtue = ""
    ),
    "DHUHR_8" to TasbihatStepTranslation(
        title = "Doa Ism-i Azam Dzuhur (44 Asmaul Husna)",
        subtitle = "Munajat penuh berkah dengan 44 Nama Allah",
        timingBadge = "Dibaca setelah Doa",
        reading = "Yā Jamīlu yā Allāh, Yā Qarību yā Allāh, Yā Mujību yā Allāh, Yā Habību yā Allāh...",
        meaning = "Wahai Dzat Yang Maha Indah ya Allah, Wahai Yang Maha Dekat ya Allah, Wahai Yang Maha Mengabulkan ya Allah...",
        noteOrVirtue = ""
    ),
    "DHUHR_9" to TasbihatStepTranslation(
        title = "Penutup Doa Ism-i Azam",
        subtitle = "Kedua telapak tangan dibuka menghadap ke atas",
        timingBadge = "Dibaca setelah Doa",
        reading = "Yā Rabba's-samāwāti wa'l-ardi yā dha'l-jalāli wa'l-ikrām...",
        meaning = "Wahai Tuhan langit dan bumi, Pemilik Keagungan dan Kemuliaan! Kami memohon kepada-Mu demi hak nama-nama ini agar melimpahkan sholawat kepada Nabi Muhammad...",
        noteOrVirtue = ""
    ),
    "DHUHR_10" to TasbihatStepTranslation(
        title = "Tilawah Asyr Dzuhur (Surat Al-Fath 27-29)",
        subtitle = "Laqad sadaqallahu rasulahu'r-ru'ya... hingga akhir surat",
        timingBadge = "Tilawah Asyr Syarif",
        reading = "Laqad sadaqallāhu rasūlahu'r-ru'yā bi'l-haqq...",
        meaning = "Sungguh Allah akan membuktikan kepada Rasul-Nya tentang kebenaran mimpinya dengan sebenarnya...",
        noteOrVirtue = "Membaca akhir Surat Al-Fath membawa ketenangan hati dan kemudahan dalam segala urusan."
    ),
    "DHUHR_11" to TasbihatStepTranslation(
        title = "Penutup dengan Surat Al-Fatihah",
        subtitle = "Tasbihat ditutup dengan membaca surat Al-Fatihah",
        timingBadge = "Penutup & Khotmil",
        reading = "Bismillāhir-Rahmānir-Rahīm. Al-hamdu lillāhi rabbi'l-'ālamīn...",
        meaning = "Dengan nama Allah Yang Maha Pengasih, Maha Penyayang. Segala puji bagi Allah, Tuhan seluruh alam...",
        noteOrVirtue = ""
    ),

    // ASR
    "ASR_1" to TasbihatStepTranslation(
        title = "Doa Salam Setelah Sholat Fardhu",
        subtitle = "Dibaca langsung setelah salam sholat Ashar",
        timingBadge = "Langsung setelah Fardhu",
        reading = "Allāhumma anta's-salāmu wa minka's-salām, tabārakta yā dha'l-jalāli wa'l-ikrām.",
        meaning = "Ya Allah! Engkaulah Pemilik kedamaian dan dari-Mu lah kedamaian.",
        noteOrVirtue = ""
    ),
    "ASR_2" to TasbihatStepTranslation(
        title = "Sholawat Munjiyat (Salatan Tunjina)",
        subtitle = "Kedua tangan diangkat saat berdoa",
        timingBadge = "Dibaca setelah Fardhu",
        reading = "Allāhumma salli 'alā sayyidinā Muhammadin...",
        meaning = "Ya Allah! Limpahkanlah rahmat kepada junjungan kami Nabi Muhammad...",
        noteOrVirtue = ""
    ),
    "ASR_3" to TasbihatStepTranslation(
        title = "Tasbih dan Pengagungan Sebelum Dzikir",
        subtitle = "Dibaca sebelum butir tasbih",
        timingBadge = "Dibaca setelah Fardhu",
        reading = "Subhānallāhi wa'l-hamdu lillāhi wa lā ilāha illallāhu wallāhu akbar...",
        meaning = "Maha Suci Allah, segala puji bagi Allah, tiada tuhan selain Allah, dan Allah Maha Besar...",
        noteOrVirtue = ""
    ),
    "ASR_4" to TasbihatStepTranslation(
        title = "Ayat Kursi (Surat Al-Baqarah 255)",
        subtitle = "Ayat paling agung dalam Al-Qur'an",
        timingBadge = "Dibaca setelah Fardhu",
        reading = "Allāhu lā ilāha illā huwa'l-Hayyu'l-Qayyūm...",
        meaning = "Allah, tidak ada tuhan selain Dia. Yang Maha Hidup, Yang terus-menerus mengurus (makhluk-Nya)...",
        noteOrVirtue = ""
    ),
    "ASR_5" to TasbihatStepTranslation(
        title = "Dzikir 33 Kali",
        subtitle = "33 Subhanallah + 33 Alhamdulillah + 33 Allahu Akbar & Penutup ke-100",
        timingBadge = "Tasbih & Dzikir",
        reading = "33 kali: Subhānallāh, 33 kali: Alhamdulillāh, 33 kali: Allāhu Akbar...",
        meaning = "Maha Suci Allah (33 kali), Segala puji bagi Allah (33 kali), Allah Maha Besar (33 kali)...",
        noteOrVirtue = ""
    ),
    "ASR_6" to TasbihatStepTranslation(
        title = "33 Kalimat Tauhid",
        subtitle = "Dibaca 33 kali setelah doa",
        timingBadge = "Dibaca setelah Doa",
        reading = "Fa'lam annahū: 33 kali: Lā ilāha illallāh",
        meaning = "Ketahuilah bahwa tiada tuhan selain Allah, Muhammad adalah utusan Allah.",
        noteOrVirtue = ""
    ),
    "ASR_7" to TasbihatStepTranslation(
        title = "Sholawat dan Permohonan Syafaat",
        subtitle = "Dimulai dengan Al-Ahzab 56 dilanjutkan sholawat",
        timingBadge = "Dibaca setelah Doa",
        reading = "Innallāha wa malā'ikatahū yusallūne 'ala'n-nabiyyi...",
        meaning = "Sesungguhnya Allah dan para malaikat-Nya bersholawat untuk Nabi...",
        noteOrVirtue = ""
    ),
    "ASR_8" to TasbihatStepTranslation(
        title = "Doa Tarjuman Ism-i Azam",
        subtitle = "Memohon perlindungan dari api neraka dengan 38 Asmaul Husna",
        timingBadge = "Dibaca setelah Doa",
        reading = "Subhānaka yā Allāhu ta'ālayta yā Rahmānu ajirnā mina'n-nāri bi-'afwika yā Rahmān...",
        meaning = "Maha Suci Engkau ya Allah, Maha Tinggi Engkau ya Rahman! Selamatkanlah kami dari api neraka dengan ampunan-Mu ya Rahman...",
        noteOrVirtue = ""
    ),
    "ASR_9" to TasbihatStepTranslation(
        title = "Munajat Tarjuman & Perlindungan",
        subtitle = "Telapak tangan menghadap atas -> bawah -> atas saat berdoa",
        timingBadge = "Dibaca setelah Doa",
        reading = "Subhānaka āhiyyen syarāhiyyen ta'ālayta lā ilāha illā anta ajirnā...",
        meaning = "Maha Suci Engkau wahai Yang Maha Terdahulu lagi Kekal! Selamatkanlah kami dari api neraka dan lindungilah kami dari kejahatan nafsu dan setan...",
        noteOrVirtue = ""
    ),
    "ASR_10" to TasbihatStepTranslation(
        title = "Tilawah Asyr Ashar (Surat An-Naba')",
        subtitle = "'Amma yatasa'alun... Surat lengkap (Ayat 1-40)",
        timingBadge = "Tilawah Asyr Syarif",
        reading = "'Amma yatasā'alūn. (1) 'Anin-naba'il-'aẓīm. (2)...",
        meaning = "Tentang apakah mereka saling bertanya-tanya? Tentang berita yang besar (hari berbangkit), yang dalam hal itu mereka berselisih...",
        noteOrVirtue = "Membaca Surat An-Naba' setelah sholat Ashar merupakan amalan sunnah yang sangat dianjurkan."
    ),
    "ASR_11" to TasbihatStepTranslation(
        title = "Penutup dengan Surat Al-Fatihah",
        subtitle = "Tasbihat ditutup dengan membaca surat Al-Fatihah",
        timingBadge = "Penutup & Khotmil",
        reading = "Bismillāhir-Rahmānir-Rahīm. Al-hamdu lillāhi rabbi'l-'ālamīn...",
        meaning = "Dengan nama Allah Yang Maha Pengasih, Maha Penyayang. Segala puji bagi Allah...",
        noteOrVirtue = ""
    ),

    // MAGHRIB
    "MAGHRIB_1" to TasbihatStepTranslation(
        title = "Doa Salam Setelah Sholat Fardhu",
        subtitle = "Dibaca langsung setelah salam sholat Maghrib",
        timingBadge = "Langsung setelah Fardhu",
        reading = "Allāhumma anta's-salāmu wa minka's-salām, tabārakta yā dha'l-jalāli wa'l-ikrām.",
        meaning = "Ya Allah! Engkaulah Pemilik kedamaian dan dari-Mu lah kedamaian.",
        noteOrVirtue = ""
    ),
    "MAGHRIB_2" to TasbihatStepTranslation(
        title = "Sholawat Munjiyat (Salatan Tunjina)",
        subtitle = "Kedua tangan diangkat saat berdoa",
        timingBadge = "Dibaca setelah Fardhu",
        reading = "Allāhumma salli 'alā sayyidinā Muhammadin...",
        meaning = "Ya Allah! Limpahkanlah rahmat kepada junjungan kami Nabi Muhammad...",
        noteOrVirtue = "Dilanjutkan dengan sholat 2 rakaat Sunnah Ba'diyah Maghrib."
    ),
    "MAGHRIB_3" to TasbihatStepTranslation(
        title = "10 Kalimat Tauhid (Tahlilat)",
        subtitle = "Dibaca setelah sholat Sunnah Ba'diyah: 1x Amanna lalu 9x ringkas + ke-10 lengkap",
        timingBadge = "Dibaca setelah Sunnah",
        reading = "Āmannā bi-annahū: (9x) Lā ilāha illallāhu wahdahū lā syarīka lah...",
        meaning = "Kami beriman dan membenarkan bahwa tiada tuhan selain Allah...",
        noteOrVirtue = "Membaca 10 Tahlilat setelah Maghrib mendatangkan pahala berlimpah dan ketenteraman hati."
    ),
    "MAGHRIB_4" to TasbihatStepTranslation(
        title = "Doa Perlindungan dari Api Neraka dan Kejahatan",
        subtitle = "Telapak tangan menghadap ke bawah lalu ke atas saat berdoa",
        timingBadge = "Dibaca setelah Sunnah",
        reading = "Allāhumma ajirnā mina'n-nār (7x)...",
        meaning = "Ya Allah! Lindungilah kami dari api neraka (7 kali)...",
        noteOrVirtue = ""
    ),
    "MAGHRIB_5" to TasbihatStepTranslation(
        title = "Tasbih dan Pengagungan Sebelum Dzikir",
        subtitle = "Dibaca setelah sholat Sunnah Ba'diyah",
        timingBadge = "Dibaca setelah Sunnah",
        reading = "Subhānallāhi wa'l-hamdu lillāhi wa lā ilāha illallāhu wallāhu akbar...",
        meaning = "Maha Suci Allah, segala puji bagi Allah, tiada tuhan selain Allah, dan Allah Maha Besar...",
        noteOrVirtue = ""
    ),
    "MAGHRIB_6" to TasbihatStepTranslation(
        title = "Ayat Kursi (Surat Al-Baqarah 255)",
        subtitle = "Ayat paling agung dalam Al-Qur'an",
        timingBadge = "Dibaca setelah Sunnah",
        reading = "Allāhu lā ilāha illā huwa'l-Hayyu'l-Qayyūm...",
        meaning = "Allah, tidak ada tuhan selain Dia. Yang Maha Hidup, Yang terus-menerus mengurus (makhluk-Nya)...",
        noteOrVirtue = ""
    ),
    "MAGHRIB_7" to TasbihatStepTranslation(
        title = "Dzikir 33 Kali",
        subtitle = "33 Subhanallah + 33 Alhamdulillah + 33 Allahu Akbar & Penutup ke-100",
        timingBadge = "Tasbih & Dzikir",
        reading = "33 kali: Subhānallāh, 33 kali: Alhamdulillāh, 33 kali: Allāhu Akbar...",
        meaning = "Maha Suci Allah (33 kali), Segala puji bagi Allah (33 kali), Allah Maha Besar (33 kali)...",
        noteOrVirtue = ""
    ),
    "MAGHRIB_8" to TasbihatStepTranslation(
        title = "33 Kalimat Tauhid",
        subtitle = "Dibaca 33 kali setelah doa",
        timingBadge = "Dibaca setelah Doa",
        reading = "Fa'lam annahū: 33 kali: Lā ilāha illallāh",
        meaning = "Ketahuilah bahwa tiada tuhan selain Allah, Muhammad adalah utusan Allah.",
        noteOrVirtue = ""
    ),
    "MAGHRIB_9" to TasbihatStepTranslation(
        title = "Sholawat dan Permohonan Syafaat",
        subtitle = "Dimulai dengan Al-Ahzab 56 dilanjutkan sholawat",
        timingBadge = "Dibaca setelah Doa",
        reading = "Innallāha wa malā'ikatahū yusallūne 'ala'n-nabiyyi...",
        meaning = "Sesungguhnya Allah dan para malaikat-Nya bersholawat untuk Nabi...",
        noteOrVirtue = ""
    ),
    "MAGHRIB_10" to TasbihatStepTranslation(
        title = "Tilawah Asyr Maghrib (Surat Al-Hasyr 20-24)",
        subtitle = "La yastawi ash-habun-nari... hingga akhir surat",
        timingBadge = "Tilawah Asyr Syarif",
        reading = "Lā yastawī aṣhābun-nāri wa aṣhābul-jannah...",
        meaning = "Tidak sama para penghuni neraka dengan para penghuni surga; para penghuni surga itulah orang-orang yang memperoleh kemenangan...",
        noteOrVirtue = "Membaca akhir Surat Al-Hasyr di waktu petang memberikan perlindungan malaikat hingga pagi."
    ),
    "MAGHRIB_11" to TasbihatStepTranslation(
        title = "Penutup dengan Surat Al-Fatihah",
        subtitle = "Tasbihat ditutup dengan membaca surat Al-Fatihah",
        timingBadge = "Penutup & Khotmil",
        reading = "Bismillāhir-Rahmānir-Rahīm. Al-hamdu lillāhi rabbi'l-'ālamīn...",
        meaning = "Dengan nama Allah Yang Maha Pengasih, Maha Penyayang. Segala puji bagi Allah...",
        noteOrVirtue = ""
    ),

    // ISHA
    "ISHA_1" to TasbihatStepTranslation(
        title = "Doa Salam Setelah Sholat Fardhu",
        subtitle = "Dibaca langsung setelah salam sholat Isya",
        timingBadge = "Langsung setelah Fardhu",
        reading = "Allāhumma anta's-salāmu wa minka's-salām, tabārakta yā dha'l-jalāli wa'l-ikrām.",
        meaning = "Ya Allah! Engkaulah Pemilik kedamaian dan dari-Mu lah kedamaian.",
        noteOrVirtue = ""
    ),
    "ISHA_2" to TasbihatStepTranslation(
        title = "Sholawat Munjiyat (Salatan Tunjina)",
        subtitle = "Kedua tangan diangkat saat berdoa",
        timingBadge = "Dibaca setelah Fardhu",
        reading = "Allāhumma salli 'alā sayyidinā Muhammadin...",
        meaning = "Ya Allah! Limpahkanlah rahmat kepada junjungan kami Nabi Muhammad...",
        noteOrVirtue = "Dilanjutkan dengan sholat Sunnah Ba'diyah Isya dan sholat Witir."
    ),
    "ISHA_3" to TasbihatStepTranslation(
        title = "Tasbih dan Pengagungan Sebelum Dzikir",
        subtitle = "Dibaca setelah sholat Sunnah dan sholat Witir",
        timingBadge = "Dibaca setelah Sholat Witir",
        reading = "Subhānallāhi wa'l-hamdu lillāhi wa lā ilāha illallāhu wallāhu akbar...",
        meaning = "Maha Suci Allah, segala puji bagi Allah, tiada tuhan selain Allah, dan Allah Maha Besar...",
        noteOrVirtue = ""
    ),
    "ISHA_4" to TasbihatStepTranslation(
        title = "Ayat Kursi (Surat Al-Baqarah 255)",
        subtitle = "Ayat paling agung dalam Al-Qur'an",
        timingBadge = "Dibaca setelah Sholat Witir",
        reading = "Allāhu lā ilāha illā huwa'l-Hayyu'l-Qayyūm...",
        meaning = "Allah, tidak ada tuhan selain Dia. Yang Maha Hidup, Yang terus-menerus mengurus (makhluk-Nya)...",
        noteOrVirtue = ""
    ),
    "ISHA_5" to TasbihatStepTranslation(
        title = "Dzikir 33 Kali",
        subtitle = "33 Subhanallah + 33 Alhamdulillah + 33 Allahu Akbar & Penutup ke-100",
        timingBadge = "Tasbih & Dzikir",
        reading = "33 kali: Subhānallāh, 33 kali: Alhamdulillāh, 33 kali: Allāhu Akbar...",
        meaning = "Maha Suci Allah (33 kali), Segala puji bagi Allah (33 kali), Allah Maha Besar (33 kali)...",
        noteOrVirtue = ""
    ),
    "ISHA_6" to TasbihatStepTranslation(
        title = "33 Kalimat Tauhid",
        subtitle = "Dibaca 33 kali setelah doa",
        timingBadge = "Dibaca setelah Doa",
        reading = "Fa'lam annahū: 33 kali: Lā ilāha illallāh",
        meaning = "Ketahuilah bahwa tiada tuhan selain Allah, Muhammad adalah utusan Allah.",
        noteOrVirtue = ""
    ),
    "ISHA_7" to TasbihatStepTranslation(
        title = "Sholawat dan Permohonan Syafaat",
        subtitle = "Dimulai dengan Al-Ahzab 56 dilanjutkan sholawat",
        timingBadge = "Dibaca setelah Doa",
        reading = "Innallāha wa malā'ikatahū yusallūne 'ala'n-nabiyyi...",
        meaning = "Sesungguhnya Allah dan para malaikat-Nya bersholawat untuk Nabi...",
        noteOrVirtue = ""
    ),
    "ISHA_8" to TasbihatStepTranslation(
        title = "Doa Ism-i Azam (44 Asmaul Husna)",
        subtitle = "Munajat dengan 44 Nama Mulia Allah Ta'ala",
        timingBadge = "Dibaca setelah Doa",
        reading = "Yā Jamīlu Yā Allāh, Yā Qarību Yā Allāh, Yā Mujību Yā Allāh...",
        meaning = "Wahai Dzat Yang Maha Indah ya Allah, Wahai Yang Maha Dekat ya Allah, Wahai Yang Maha Mengabulkan ya Allah...",
        noteOrVirtue = ""
    ),
    "ISHA_9" to TasbihatStepTranslation(
        title = "Tilawah Asyr Isya: Amanar-Rasul (Surat Al-Baqarah 285-286)",
        subtitle = "Perisai malam, obat hati, dan perbendaharaan agung dari bawah Arsy",
        timingBadge = "Tilawah Asyr Syarif",
        reading = "Āmanar-Rasūlu bimā unzila ilayhi mir-Rabbihī wal-mu'minūn... (285)\n\nLā yukallifullāhu nafsan illā wus'ahā... (286)",
        meaning = "Rasul (Muhammad) beriman kepada apa yang diturunkan kepadanya dari Tuhannya, demikian pula orang-orang yang beriman. Semuanya beriman kepada Allah, malaikat-malaikat-Nya, kitab-kitab-Nya dan rasul-rasul-Nya... Allah tidak membebani seseorang melainkan sesuai dengan kesanggupannya...",
        noteOrVirtue = "\"Barangsiapa membaca dua ayat terakhir dari Surat Al-Baqarah pada malam hari, maka kedua ayat itu telah mencukupinya.\" (HR. Bukhari dan Muslim)"
    ),
    "ISHA_10" to TasbihatStepTranslation(
        title = "Penutup dengan Surat Al-Fatihah",
        subtitle = "Tasbihat ditutup dengan membaca surat Al-Fatihah",
        timingBadge = "Penutup & Khotmil",
        reading = "Bismillāhir-Rahmānir-Rahīm. Al-hamdu lillāhi rabbi'l-'ālamīn...",
        meaning = "Dengan nama Allah Yang Maha Pengasih, Maha Penyayang. Segala puji bagi Allah...",
        noteOrVirtue = ""
    )
,
    "FAJR_12" to TasbihatStepTranslation(
        title = "Doa Ism-i Azam (38 Asmaul Husna)",
        subtitle = "Munajat penuh berkah dengan 38 Nama Allah",
        timingBadge = "Dibaca Setelah Doa",
        reading = "Sübhâneke yâ Allāh te'âleyte yâ Rahmân ecirnâ mine'n-nâr bi-'afvike yâ Rahmân...",
        meaning = "Maha Suci Engkau ya Allah! Maha Tinggi Engkau ya Rahman, lindungi kami dari api neraka dengan ampunan-Mu ya Rahman...",
        noteOrVirtue = ""
    ),
    "FAJR_13" to TasbihatStepTranslation(
        title = "Asy-Syarif Subuh (QS. Al-Hasyr 20-24)",
        subtitle = "La Yestavi Ashabun-Nari... & Huwallahullevzi",
        timingBadge = "Asy-Syarif & Tilawah",
        reading = "Bismillâhir-Rahmânir-Rahîm.\nLâ yestevî ashâbü'n-nâri ve ashâbü'l-cenneh...",
        meaning = "Dengan nama Allah Yang Maha Pengasih, Maha Penyayang. Tidak sama penghuni-penghuni neraka dengan penghuni-penghuni surga...",
        noteOrVirtue = "Membaca akhir Surah Al-Hasyr mendatangkan perlindungan malaikat."
    ),
    "FAJR_14" to TasbihatStepTranslation(
        title = "Penutup dengan Surah Al-Fatihah",
        subtitle = "Tesbihat ditutup dengan membaca Surah Al-Fatihah",
        timingBadge = "Penutup & Khatam",
        reading = "Bismillâhir-Rahmânir-Rahîm. (1) Al-hamdu lillâhi rabbi'l-'âlemîn...",
        meaning = "Dengan nama Allah Yang Maha Pengasih, Maha Penyayang. Segala puji bagi Allah, Tuhan seluruh alam...",
        noteOrVirtue = ""
    ),
    "MAGHRIB_12" to TasbihatStepTranslation(
        title = "Penutup dengan Surah Al-Fatihah",
        subtitle = "Tesbihat ditutup dengan membaca Surah Al-Fatihah",
        timingBadge = "Penutup & Khatam",
        reading = "Bismillâhir-Rahmânir-Rahîm. (1) Al-hamdu lillâhi rabbi'l-'âlemîn...",
        meaning = "Dengan nama Allah Yang Maha Pengasih, Maha Penyayang. Segala puji bagi Allah, Tuhan seluruh alam...",
        noteOrVirtue = ""
    )
)
