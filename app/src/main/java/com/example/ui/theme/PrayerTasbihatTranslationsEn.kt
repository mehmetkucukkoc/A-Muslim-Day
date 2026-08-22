package com.example.ui.theme

val englishTasbihatHeaders: Map<String, PrayerTasbihatHeaderTranslation> = mapOf(
    "FAJR" to PrayerTasbihatHeaderTranslation(
        prayerName = "Fajr (Dawn) Prayer Tasbihat",
        tabName = "Fajr",
        asrSharifTitle = "Surah Al-Hashr (21-24)"
    ),
    "DHUHR" to PrayerTasbihatHeaderTranslation(
        prayerName = "Dhuhr (Noon) Prayer Tasbihat",
        tabName = "Dhuhr",
        asrSharifTitle = "Surah Al-Fath (27-29)"
    ),
    "ASR" to PrayerTasbihatHeaderTranslation(
        prayerName = "Asr (Afternoon) Prayer Tasbihat",
        tabName = "Asr",
        asrSharifTitle = "Surah An-Naba (1-40)"
    ),
    "MAGHRIB" to PrayerTasbihatHeaderTranslation(
        prayerName = "Maghrib (Sunset) Prayer Tasbihat",
        tabName = "Maghrib",
        asrSharifTitle = "Surah Al-Hashr (20-24)"
    ),
    "ISHA" to PrayerTasbihatHeaderTranslation(
        prayerName = "Isha (Night) Prayer Tasbihat",
        tabName = "Isha",
        asrSharifTitle = "Surah Al-Baqarah: Amanar-Rasulu (285-286)"
    )
)

val englishTasbihatSteps: Map<String, TasbihatStepTranslation> = mapOf(
    // FAJR
    "FAJR_1" to TasbihatStepTranslation(
        title = "Salam Supplication after Obligatory Prayer",
        subtitle = "Recited immediately upon completing the obligatory prayer salam",
        timingBadge = "Immediately after Fard",
        reading = "Allāhumma anta's-salāmu wa minka's-salām, tabārakta yā dha'l-jalāli wa'l-ikrām.",
        meaning = "O Allah! You are Peace and from You comes peace. Blessed are You, O Possessor of Majesty and Honor.",
        noteOrVirtue = ""
    ),
    "FAJR_2" to TasbihatStepTranslation(
        title = "Salat al-Munjiyya (Salatan Tunjina)",
        subtitle = "Hands are raised with open palms while supplicating",
        timingBadge = "Recited after Fard",
        reading = "Allāhumma salli 'alā sayyidinā Muhammadin wa 'alā āli sayyidinā Muhammadin salātan tunjīnā bihā min jamī'il-ahwāli wa'l-āfāt, wa taqdī lanā bihā jamī'a'l-hājāt, wa tutahhirunā bihā min jamī'is-sayyi'āt, wa tarfa'unā bihā 'indaka a'la'd-darajāt, wa tuballighunā bihā aqsa'l-ghāyāt, min jamī'il-khayrāti fi'l-hayāti wa ba'da'l-mamāt. Āmīn yā mujība'd-da'awāt, wa'l-hamdu lillāhi rabbi'l-'ālamīn.",
        meaning = "O Allah! Send blessings upon our Master Muhammad and upon his family—blessings through which You deliver us from all fears and disasters, fulfill all our needs, purify us from all evil, elevate us to the highest ranks in Your presence, and bring us to the utmost goals of all goodness in this life and after death. Ameen, O Answerer of prayers! All praise belongs to Allah, Lord of all the worlds.",
        noteOrVirtue = "A blessed salawat recited for protection from tribulations, hardships, and all afflictions."
    ),
    "FAJR_3" to TasbihatStepTranslation(
        title = "10 Declarations of Tawhid (Tahlilat)",
        subtitle = "Say 'Amanna bi-annahu' once, then 9 times short version + 10th time extended version",
        timingBadge = "Recited after Fard",
        reading = "Āmannā bi-annahū:\n(9 times:) Lā ilāha illallāhu wahdahū lā sharīka lah, lahu'l-mulku wa lahu'l-hamdu yuhyī wa yumītu bi-yadihi'l-khayr wa huwa 'alā kulli shay'in qadīr.\n\n(10th time:) Lā ilāha illallāhu wahdahū lā sharīka lah, lahu'l-mulku wa lahu'l-hamdu yuhyī wa yumītu wa huwa hayyun lā yamūtu bi-yadihi'l-khayru wa huwa 'alā kulli shay'in qadīr wa ilayhi'l-masīr.",
        meaning = "We believe and affirm that:\n(9 times) There is no deity but Allah alone, with no partner. His is the dominion and His is all praise. He gives life and causes death. In His hand is all good, and He is over all things competent.\n\n(10th time) ...He is the Ever-Living Who never dies. In His hand is all good, He has power over all things, and to Him is the final return.",
        noteOrVirtue = "The Prophet (pbuh) said: 'Whoever says this 10 times after Fajr while in the prayer posture will have 10 good deeds recorded, 10 sins erased, and be protected from Satan all day.' (Tirmidhi)"
    ),
    "FAJR_4" to TasbihatStepTranslation(
        title = "Seeking Refuge from the Hellfire and Evils",
        subtitle = "Palms facing down during refuge -> Palms facing up during supplication",
        timingBadge = "Recited after Fard",
        reading = "(Palms facing downward, 3, 5, or 7 times:)\nAllāhumma ajirnā mina'n-nār (7x).\n\nAllāhumma ajirnā min kulli nār. Allāhumma ajirnā min fitnati'd-dīniyyati wa'd-dunyawiyyah...",
        meaning = "(With palms down:) O Allah! Save us from the Hellfire (7 times).\n\nO Allah! Save us from all fires, religious and worldly tribulations, the trials of the end times, the trial of the False Messiah (Dajjal), misguidance, innovations, the evil of the inciting self, the punishment of the grave, and the torment of Judgment Day. (Palms facing up:) By Your pardon O Protector! O Allah, admit us into Paradise with the righteous, by the intercession of Your Chosen Prophet. Ameen, and all praise belongs to Allah, Lord of the worlds.",
        noteOrVirtue = "Whoever asks Allah for protection from the Fire seven times in the morning, the Fire says: 'O Allah, protect him from me.' (Abu Dawud)"
    ),
    "FAJR_5" to TasbihatStepTranslation(
        title = "Salawat & Glorification Before Beads",
        subtitle = "Salawat is recited followed by glorification of Allah's magnificence",
        timingBadge = "Recited after Fard",
        reading = "Subhānallāhi wa'l-hamdu lillāhi wa lā ilāha illallāhu wallāhu akbar, wa lā hawla wa lā quwwata illā billāhi'l-'Aliyyi'l-'Aẓīm.",
        meaning = "Glory be to Allah, and all praise belongs to Allah, and there is no deity but Allah, and Allah is the Greatest. There is no power and no strength except through Allah, the Most High, the Supreme.",
        noteOrVirtue = ""
    ),
    "FAJR_6" to TasbihatStepTranslation(
        title = "Ayat al-Kursi (Surah Al-Baqarah 255)",
        subtitle = "The greatest and most majestic verse in the Holy Quran",
        timingBadge = "Recited after Fard",
        reading = "Allāhu lā ilāha illā huwa'l-Hayyu'l-Qayyūm, lā ta'khudhuhū sinatun wa lā nawm, lahū mā fi's-samāwāti wa mā fi'l-ard, man dha'lladhī yashfa'u 'indahū illā bi-idhnih, ya'lamu mā bayna aydīhim wa mā khalfahum, wa lā yuhītūna bi-shay'in min 'ilmihī illā bimā shā', wasi'a kursiyyuhu's-samāwāti wa'l-ard, wa lā ya'ūduhū hifzuhumā, wa huwa'l-'Aliyyu'l-'Aẓīm.",
        meaning = "Allah! There is no deity except Him, the Ever-Living, the Sustainer of all existence. Neither drowsiness overtakes Him nor sleep. To Him belongs whatever is in the heavens and whatever is on the earth. Who is it that can intercede with Him except by His permission? He knows what is before them and what is behind them, and they encompass not a thing of His knowledge except for what He wills. His Kursi extends over the heavens and the earth, and their preservation tires Him not. And He is the Most High, the Most Great.",
        noteOrVirtue = "\"Whoever recites Ayat al-Kursi after every obligatory prayer, nothing stands between him and entering Paradise except death.\" (Nasa'i)"
    ),
    "FAJR_7" to TasbihatStepTranslation(
        title = "33-33-33 Tasbihat (Subhanallah, Alhamdulillah, Allahu Akbar)",
        subtitle = "33 Subhanallah + 33 Alhamdulillah + 33 Allahu Akbar & 100th Tawhid Completion",
        timingBadge = "Tasbih & Remembrance",
        reading = "33 times: Subhānallāh\n33 times: Alhamdulillāh\n33 times: Allāhu Akbar\n\n100th completion:\nLā ilāha illallāhu wahdahū lā sharīka lah, lahu'l-mulku wa lahu'l-hamdu yuhyī wa yumītu wa huwa hayyun lā yamūtu bi-yadihi'l-khayru wa huwa 'alā kulli shay'in qadīr wa ilayhi'l-masīr.",
        meaning = "Glory be to Allah (33 times).\nAll praise belongs to Allah (33 times).\nAllah is the Greatest (33 times).\n\n100th Seal: There is no deity but Allah alone, with no partner. His is the dominion and His is all praise. He gives life and causes death, and He is the Ever-Living Who never dies. In His hand is all good, and He is over all things competent. Unto Him is the final return.",
        noteOrVirtue = "Followed by personal supplication (Dua)."
    ),
    "FAJR_8" to TasbihatStepTranslation(
        title = "33 Declarations of Kalima at-Tawhid",
        subtitle = "Begin with 'Fa'lam annahu' once, then recite Kalima at-Tawhid 33 times",
        timingBadge = "Recited after Dua",
        reading = "Fa'lam annahū:\n33 times: Lā ilāha illallāh\n\nCompletion:\nMuhammadu'r-Rasūlullāhi sallallāhu ta'ālā 'alayhi wa sallam.",
        meaning = "Know well that:\n33 times: There is no deity except Allah.\n\nCompletion: Muhammad (pbuh) is the Messenger of Allah.",
        noteOrVirtue = "The Prophet (pbuh) said: 'The best remembrance is La ilaha illallah.'"
    ),
    "FAJR_9" to TasbihatStepTranslation(
        title = "Salawat & Intercession Supplications",
        subtitle = "Commences with Surah Al-Ahzab verse 56, followed by profound Salawat",
        timingBadge = "Recited after Dua",
        reading = "Bismillāhi'r-Rahmāni'r-Rahīm.\nInnallāha wa malā'ikatahū yusallūne 'ala'n-nabiyyi yā ayyuha'lladhīna āmanū sallū 'alayhi wa sallimū taslīmā. Labbayk!...",
        meaning = "In the Name of Allah, the Most Gracious, the Most Merciful.\nIndeed, Allah and His angels confer blessings upon the Prophet. O you who have believed, ask [Allah to confer] blessings upon him and ask [Allah to grant him] peace. Here I am at Your service, O Allah!...",
        noteOrVirtue = ""
    ),
    "FAJR_10" to TasbihatStepTranslation(
        title = "Fajr Ashr-i Sharif (Surah Al-Hashr 21-24)",
        subtitle = "Law anzalna hadha'l-Qur'ana... & Huwallahulladhi la ilaha illa Huw...",
        timingBadge = "Ashr-i Sharif & Tilawah",
        reading = "Bismillāhir-Rahmānir-Rahīm.\nLaw anzalnā hādha'l-Qur'āna 'alā jabalil-lara'aytahū khāshi'am-mutaṣaddi'am-min khashyatillāh...",
        meaning = "In the Name of Allah, the Most Gracious, the Most Merciful.\nIf We had sent down this Quran upon a mountain, you would have seen it humbled and split apart from fear of Allah. And these examples We present to the people that perhaps they will give thought. He is Allah, other than whom there is no deity, Knower of the unseen and the witnessed. He is the Entirely Merciful, the Especially Merciful...",
        noteOrVirtue = "Whoever recites the end of Surah Al-Hashr in the morning, seventy thousand angels pray for them until evening."
    ),
    "FAJR_11" to TasbihatStepTranslation(
        title = "Completion with Surah Al-Fatihah",
        subtitle = "The tasbihat concludes by reciting the opening Surah of the Quran",
        timingBadge = "Conclusion & Seal",
        reading = "Bismillāhir-Rahmānir-Rahīm. (1) Al-hamdu lillāhi rabbi'l-'ālamīn. (2) Ar-Rahmāni'r-Rahīm. (3) Māliki yawmi'd-dīn. (4) Iyyāka na'budu wa iyyāka nasta'īn. (5) Ihdina's-sirāta'l-mustaqīm. (6) Sirātalladhīna an'amta 'alayhim, ghayri'l-maghdūbi 'alayhim wa la'd-dāllīn. Āmīn. (7)",
        meaning = "In the Name of Allah, the Most Gracious, the Most Merciful. [All] praise is [due] to Allah, Lord of the worlds. The Entirely Merciful, the Especially Merciful. Sovereign of the Day of Recompense. It is You we worship and You we ask for help. Guide us to the straight path. The path of those upon whom You have bestowed favor, not of those who have evoked [Your] anger or of those who are astray. (Ameen)",
        noteOrVirtue = ""
    ),

    // DHUHR
    "DHUHR_1" to TasbihatStepTranslation(
        title = "Salam Supplication after Obligatory Prayer",
        subtitle = "Recited immediately upon completing the obligatory prayer salam",
        timingBadge = "Immediately after Fard",
        reading = "Allāhumma anta's-salāmu wa minka's-salām, tabārakta yā dha'l-jalāli wa'l-ikrām.",
        meaning = "O Allah! You are Peace and from You comes peace. Blessed are You, O Possessor of Majesty and Honor.",
        noteOrVirtue = ""
    ),
    "DHUHR_2" to TasbihatStepTranslation(
        title = "Salat al-Munjiyya (Salatan Tunjina)",
        subtitle = "Hands are raised with open palms while supplicating",
        timingBadge = "Recited after Fard",
        reading = "Allāhumma salli 'alā sayyidinā Muhammadin wa 'alā āli sayyidinā Muhammadin salātan tunjīnā bihā min jamī'il-ahwāli wa'l-āfāt, wa taqdī lanā bihā jamī'a'l-hājāt, wa tutahhirunā bihā min jamī'is-sayyi'āt, wa tarfa'unā bihā 'indaka a'la'd-darajāt, wa tuballighunā bihā aqsa'l-ghāyāt, min jamī'il-khayrāti fi'l-hayāti wa ba'da'l-mamāt. Āmīn yā mujība'd-da'awāt, wa'l-hamdu lillāhi rabbi'l-'ālamīn.",
        meaning = "O Allah! Send blessings upon our Master Muhammad and upon his family—blessings through which You deliver us from all fears and disasters, fulfill all our needs, purify us from all evil, elevate us to the highest ranks in Your presence, and bring us to the utmost goals of all goodness in this life and after death. Ameen, O Answerer of prayers! All praise belongs to Allah, Lord of all the worlds.",
        noteOrVirtue = "Followed by the 2-unit final Sunnah of Dhuhr."
    ),
    "DHUHR_3" to TasbihatStepTranslation(
        title = "Salawat & Glorification Before Beads",
        subtitle = "Recited after the final Sunnah prayer",
        timingBadge = "Recited after Sunnah",
        reading = "Subhānallāhi wa'l-hamdu lillāhi wa lā ilāha illallāhu wallāhu akbar, wa lā hawla wa lā quwwata illā billāhi'l-'Aliyyi'l-'Aẓīm.",
        meaning = "Glory be to Allah, and all praise belongs to Allah, and there is no deity but Allah, and Allah is the Greatest. There is no power and no strength except through Allah, the Most High, the Supreme.",
        noteOrVirtue = ""
    ),
    "DHUHR_4" to TasbihatStepTranslation(
        title = "Ayat al-Kursi (Surah Al-Baqarah 255)",
        subtitle = "The greatest verse in the Holy Quran",
        timingBadge = "Recited after Sunnah",
        reading = "Allāhu lā ilāha illā huwa'l-Hayyu'l-Qayyūm, lā ta'khudhuhū sinatun wa lā nawm, lahū mā fi's-samāwāti wa mā fi'l-ard, man dha'lladhī yashfa'u 'indahū illā bi-idhnih, ya'lamu mā bayna aydīhim wa mā khalfahum, wa lā yuhītūna bi-shay'in min 'ilmihī illā bimā shā', wasi'a kursiyyuhu's-samāwāti wa'l-ard, wa lā ya'ūduhū hifzuhumā, wa huwa'l-'Aliyyu'l-'Aẓīm.",
        meaning = "Allah! There is no deity except Him, the Ever-Living, the Sustainer of all existence. Neither drowsiness overtakes Him nor sleep. To Him belongs whatever is in the heavens and whatever is on the earth...",
        noteOrVirtue = "\"Whoever recites Ayat al-Kursi after every obligatory prayer, nothing stands between him and entering Paradise except death.\" (Nasa'i)"
    ),
    "DHUHR_5" to TasbihatStepTranslation(
        title = "33-33-33 Tasbihat (Subhanallah, Alhamdulillah, Allahu Akbar)",
        subtitle = "33 Subhanallah + 33 Alhamdulillah + 33 Allahu Akbar & 100th Tawhid Completion",
        timingBadge = "Tasbih & Remembrance",
        reading = "33 times: Subhānallāh\n33 times: Alhamdulillāh\n33 times: Allāhu Akbar\n\n100th completion:\nLā ilāha illallāhu wahdahū lā sharīka lah, lahu'l-mulku wa lahu'l-hamdu yuhyī wa yumītu wa huwa hayyun lā yamūtu bi-yadihi'l-khayru wa huwa 'alā kulli shay'in qadīr wa ilayhi'l-masīr.",
        meaning = "Glory be to Allah (33 times).\nAll praise belongs to Allah (33 times).\nAllah is the Greatest (33 times).\n\n100th Seal: There is no deity but Allah alone, with no partner...",
        noteOrVirtue = "Followed by personal supplication (Dua)."
    ),
    "DHUHR_6" to TasbihatStepTranslation(
        title = "33 Declarations of Kalima at-Tawhid",
        subtitle = "Recited 33 times after Dua starting with 'Fa'lam annahu'",
        timingBadge = "Recited after Dua",
        reading = "Fa'lam annahū:\n33 times: Lā ilāha illallāh\n\nCompletion:\nMuhammadu'r-Rasūlullāhi sallallāhu ta'ālā 'alayhi wa sallam.",
        meaning = "Know well that:\n33 times: There is no deity except Allah.\n\nCompletion: Muhammad (pbuh) is the Messenger of Allah.",
        noteOrVirtue = "The greatest form of dhikr is 'La ilaha illallah'."
    ),
    "DHUHR_7" to TasbihatStepTranslation(
        title = "Salawat & Intercession Supplications",
        subtitle = "Commences with Surah Al-Ahzab 56 followed by Salawat",
        timingBadge = "Recited after Dua",
        reading = "Bismillāhi'r-Rahmāni'r-Rahīm. Innallāha wa malā'ikatahū yusallūne 'ala'n-nebiyyi...",
        meaning = "In the Name of Allah, the Most Gracious, the Most Merciful. Indeed, Allah and His angels confer blessings upon the Prophet...",
        noteOrVirtue = ""
    ),
    "DHUHR_8" to TasbihatStepTranslation(
        title = "Dhuhr Ism-i Azam Supplication (44 Names of Allah)",
        subtitle = "Munajat invoking 44 Divine Names of Allah",
        timingBadge = "Recited after Dua",
        reading = "Bismillāhi'r-Rahmāni'r-Rahīm.\nYā Jamīlu yā Allāh, Yā Qarību yā Allāh, Yā Mujību yā Allāh, Yā Habību yā Allāh...",
        meaning = "In the Name of Allah, the Most Gracious, the Most Merciful.\nO Possessor of absolute Beauty, O Allah! O Ever-Near, O Allah! O Responder to prayers, O Allah! O Beloved, O Allah! O Compassionate, O Allah! O Clement, O Allah! O Knower, O Subtle One, O Magnificent...",
        noteOrVirtue = ""
    ),
    "DHUHR_9" to TasbihatStepTranslation(
        title = "Conclusion of Ism-i Azam (Plea for Blessings)",
        subtitle = "Recited with palms facing upwards",
        timingBadge = "Recited after Dua",
        reading = "Yā Rabba's-samāwāti wa'l-ardi yā dha'l-jalāli wa'l-ikrām. As'aluka bi-haqqi hādhihi'l-asmā'i kullihā an tusalliya 'alā sayyidinā Muhammadin...",
        meaning = "O Lord of the heavens and the earth! O Possessor of Majesty and Honor! I ask You by the truth of all these Divine Names to send blessings upon our Master Muhammad and his family, and to show mercy upon Muhammad just as You sent blessings upon Ibrahim...",
        noteOrVirtue = ""
    ),
    "DHUHR_10" to TasbihatStepTranslation(
        title = "Dhuhr Ashr-i Sharif (Surah Al-Fath 27-29)",
        subtitle = "Laqad sadaqallahu rasulahu'r-ru'ya... & Muhammadu'r-Rasulullah...",
        timingBadge = "Ashr-i Sharif & Tilawah",
        reading = "Bismillāhir-Rahmānir-Rahīm. Laqad sadaqallāhu rasūlahu'r-ru'yā bi'l-haqq...",
        meaning = "In the Name of Allah, the Most Gracious, the Most Merciful.\nCertainly has Allah showed to His Messenger the vision in truth. You will surely enter al-Masjid al-Haram, if Allah wills, in safety, with your heads shaved and [hair] shortened, not fearing [anyone]...",
        noteOrVirtue = "Reciting the concluding verses of Surah Al-Fath brings peace of heart, spiritual victories, and divine openings."
    ),
    "DHUHR_11" to TasbihatStepTranslation(
        title = "Completion with Surah Al-Fatihah",
        subtitle = "The tasbihat concludes by reciting the opening Surah of the Quran",
        timingBadge = "Conclusion & Seal",
        reading = "Bismillāhir-Rahmānir-Rahīm. (1) Al-hamdu lillāhi rabbi'l-'ālamīn. (2) Ar-Rahmāni'r-Rahīm. (3) Māliki yawmi'd-dīn. (4) Iyyāka na'budu wa iyyāka nasta'īn. (5) Ihdina's-sirāta'l-mustaqīm. (6) Sirātalladhīna an'amta 'alayhim, ghayri'l-maghdūbi 'alayhim wa la'd-dāllīn. Âmîn. (7)",
        meaning = "In the Name of Allah, the Most Gracious, the Most Merciful. [All] praise is [due] to Allah, Lord of the worlds. The Entirely Merciful, the Especially Merciful. Sovereign of the Day of Recompense. It is You we worship and You we ask for help. Guide us to the straight path. The path of those upon whom You have bestowed favor, not of those who have evoked [Your] anger or of those who are astray. (Ameen)",
        noteOrVirtue = ""
    ),

    // ASR
    "ASR_1" to TasbihatStepTranslation(
        title = "Salam Supplication after Obligatory Prayer",
        subtitle = "Recited immediately upon completing the obligatory prayer salam",
        timingBadge = "Immediately after Fard",
        reading = "Allāhumma anta's-salāmu wa minka's-salām, tabārakta yā dha'l-jalāli wa'l-ikrām.",
        meaning = "O Allah! You are Peace and from You comes peace. Blessed are You, O Possessor of Majesty and Honor.",
        noteOrVirtue = ""
    ),
    "ASR_2" to TasbihatStepTranslation(
        title = "Salat al-Munjiyya (Salatan Tunjina)",
        subtitle = "Hands are raised with open palms while supplicating",
        timingBadge = "Recited after Fard",
        reading = "Allāhumma salli 'alā sayyidinā Muhammadin wa 'alā āli sayyidinā Muhammadin salātan tunjīnā bihā min jamī'il-ahwāli wa'l-āfāt...",
        meaning = "O Allah! Send blessings upon our Master Muhammad and upon his family—blessings through which You deliver us from all fears and disasters...",
        noteOrVirtue = "A blessed salawat recited for protection from tribulations and hardships."
    ),
    "ASR_3" to TasbihatStepTranslation(
        title = "Salawat & Glorification Before Beads",
        subtitle = "Salawat is recited followed by glorification of Allah's magnificence",
        timingBadge = "Recited after Fard",
        reading = "Subhānallāhi wa'l-hamdu lillāhi wa lā ilāha illallāhu wallāhu akbar, wa lā hawla wa lā quwwata illā billāhi'l-'Aliyyi'l-'Aẓīm.",
        meaning = "Glory be to Allah, and all praise belongs to Allah, and there is no deity but Allah, and Allah is the Greatest. There is no power and no strength except through Allah, the Most High, the Supreme.",
        noteOrVirtue = ""
    ),
    "ASR_4" to TasbihatStepTranslation(
        title = "Ayat al-Kursi (Surah Al-Baqarah 255)",
        subtitle = "The greatest verse in the Holy Quran",
        timingBadge = "Recited after Fard",
        reading = "Allāhu lā ilāha illā huwa'l-Hayyu'l-Qayyūm, lā ta'khudhuhū sinatun wa lā nawm...",
        meaning = "Allah! There is no deity except Him, the Ever-Living, the Sustainer of all existence...",
        noteOrVirtue = "\"Whoever recites Ayat al-Kursi after every obligatory prayer, nothing stands between him and entering Paradise except death.\" (Nasa'i)"
    ),
    "ASR_5" to TasbihatStepTranslation(
        title = "33-33-33 Tasbihat (Subhanallah, Alhamdulillah, Allahu Akbar)",
        subtitle = "33 Subhanallah + 33 Alhamdulillah + 33 Allahu Akbar & 100th Tawhid Completion",
        timingBadge = "Tasbih & Remembrance",
        reading = "33 times: Subhānallāh\n33 times: Alhamdulillāh\n33 times: Allāhu Akbar\n\n100th completion:\nLā ilāha illallāhu wahdahū lā sharīka lah...",
        meaning = "Glory be to Allah (33 times).\nAll praise belongs to Allah (33 times).\nAllah is the Greatest (33 times).\n\n100th Seal: There is no deity but Allah alone...",
        noteOrVirtue = "Followed by personal supplication (Dua)."
    ),
    "ASR_6" to TasbihatStepTranslation(
        title = "33 Declarations of Kalima at-Tawhid",
        subtitle = "Recited 33 times after Dua starting with 'Fa'lam annahu'",
        timingBadge = "Recited after Dua",
        reading = "Fa'lam annahū:\n33 times: Lā ilāha illallāh\n\nCompletion:\nMuhammadu'r-Rasūlullāhi sallallāhu ta'ālā 'alayhi wa sallam.",
        meaning = "Know well that:\n33 times: There is no deity except Allah.\n\nCompletion: Muhammad (pbuh) is the Messenger of Allah.",
        noteOrVirtue = "The greatest form of dhikr is 'La ilaha illallah'."
    ),
    "ASR_7" to TasbihatStepTranslation(
        title = "Salawat & Intercession Supplications",
        subtitle = "Commences with Surah Al-Ahzab 56 followed by Salawat",
        timingBadge = "Recited after Dua",
        reading = "Bismillāhi'r-Rahmāni'r-Rahīm. Innallāha wa malā'ikatahū yusallūne 'ala'n-nebiyyi...",
        meaning = "In the Name of Allah, the Most Gracious, the Most Merciful. Indeed, Allah and His angels confer blessings upon the Prophet...",
        noteOrVirtue = ""
    ),
    "ASR_8" to TasbihatStepTranslation(
        title = "Tarcuman al-Ism al-Azam Supplication",
        subtitle = "Seeking refuge from Hellfire through 38 Divine Names of Allah",
        timingBadge = "Recited after Dua",
        reading = "Bismillāhi'r-Rahmāni'r-Rahīm.\nSubhānaka yā Allāhu ta'ālayta yā Rahmānu ajirnā mina'n-nāri bi-'afwika yā Rahmān.\nSubhānaka yā Rahīmu ta'ālayta yā Karīmu ajirnā mina'n-nāri bi-'afwika yā Rahmān...",
        meaning = "In the Name of Allah, the Most Gracious, the Most Merciful.\nGlory be to You O Allah, Exalted are You O Merciful! Save us from the Hellfire by Your pardon, O Merciful! Glory be to You O Compassionate, Exalted are You O Generous! Save us from the Hellfire by Your pardon, O Merciful...",
        noteOrVirtue = ""
    ),
    "ASR_9" to TasbihatStepTranslation(
        title = "Tarcuman Munajat & Seeking Refuge",
        subtitle = "Palms up -> Palms down -> Palms up during supplication",
        timingBadge = "Recited after Dua",
        reading = "Subhānaka āhiyyen sharāhiyyen ta'ālayta lā ilāha illā anta ajirnā...",
        meaning = "Glory be to You, O Eternal and Everlasting! There is no god but You, Exalted are You. Deliver us from the fire of Hell...",
        noteOrVirtue = ""
    ),
    "ASR_10" to TasbihatStepTranslation(
        title = "Asr Ashr-i Sharif (Surah An-Naba 1-40)",
        subtitle = "'Amma yatasa'alun... Complete Surah (Verses 1-40)",
        timingBadge = "Ashr-i Sharif & Tilawah",
        reading = "Bismillāhir-Rahmānir-Rahīm.\n'Amma yatasā'alūn. (1) 'Anin-naba'il-'aẓīm. (2) Alladhī hum fīhi mukhtalifūn. (3)...",
        meaning = "In the Name of Allah, the Most Gracious, the Most Merciful.\nAbout what are they asking one another? About the great news—that over which they are in disagreement. No! They are going to know...",
        noteOrVirtue = "Reciting Surah An-Naba after the Asr prayer is a venerable Sunnah practice."
    ),
    "ASR_11" to TasbihatStepTranslation(
        title = "Completion with Surah Al-Fatihah",
        subtitle = "The tasbihat concludes by reciting the opening Surah of the Quran",
        timingBadge = "Conclusion & Seal",
        reading = "Bismillāhir-Rahmānir-Rahīm. (1) Al-hamdu lillāhi rabbi'l-'ālamīn. (2) Ar-Rahmāni'r-Rahīm. (3) Māliki yawmi'd-dīn. (4) Iyyāka na'budu wa iyyāka nasta'īn. (5) Ihdina's-sirāta'l-mustaqīm. (6) Sirātalladhīna an'amta 'alayhim, ghayri'l-maghdūbi 'alayhim wa la'd-dāllīn. Âmîn. (7)",
        meaning = "In the Name of Allah, the Most Gracious, the Most Merciful. [All] praise is [due] to Allah, Lord of the worlds. The Entirely Merciful, the Especially Merciful. Sovereign of the Day of Recompense. It is You we worship and You we ask for help. Guide us to the straight path. The path of those upon whom You have bestowed favor, not of those who have evoked [Your] anger or of those who are astray. (Ameen)",
        noteOrVirtue = ""
    ),

    // MAGHRIB
    "MAGHRIB_1" to TasbihatStepTranslation(
        title = "Salam Supplication after Obligatory Prayer",
        subtitle = "Recited immediately upon completing the obligatory prayer salam",
        timingBadge = "Immediately after Fard",
        reading = "Allāhumma anta's-salāmu wa minka's-salām, tabārakta yā dha'l-jalāli wa'l-ikrām.",
        meaning = "O Allah! You are Peace and from You comes peace. Blessed are You, O Possessor of Majesty and Honor.",
        noteOrVirtue = ""
    ),
    "MAGHRIB_2" to TasbihatStepTranslation(
        title = "Salat al-Munjiyya (Salatan Tunjina)",
        subtitle = "Hands are raised with open palms while supplicating",
        timingBadge = "Recited after Fard",
        reading = "Allāhumma salli 'alā sayyidinā Muhammadin wa 'alā āli sayyidinā Muhammadin salātan tunjīnā bihā min jamī'il-ahwāli wa'l-āfāt...",
        meaning = "O Allah! Send blessings upon our Master Muhammad and upon his family—blessings through which You deliver us from all fears and disasters...",
        noteOrVirtue = "Followed by the 2-unit final Sunnah of Maghrib."
    ),
    "MAGHRIB_3" to TasbihatStepTranslation(
        title = "10 Declarations of Tawhid (Tahlilat)",
        subtitle = "Say 'Amanna bi-annahu' once, then 9 times short version + 10th time extended version",
        timingBadge = "Recited after Sunnah",
        reading = "Āmannā bi-annahū:\n(9 times:) Lā ilāha illallāhu wahdahū lā sharīka lah, lahu'l-mulku wa lahu'l-hamdu yuhyī wa yumītu bi-yadihi'l-khayr wa huwa 'alā kulli shay'in qadīr.\n\n(10th time:) Lā ilāha illallāhu wahdahū lā sharīka lah...",
        meaning = "We believe and affirm that:\n(9 times) There is no deity but Allah alone, with no partner. His is the dominion and His is all praise...",
        noteOrVirtue = "Reciting 10 Tahlilat after Maghrib is a great source of divine reward and spiritual tranquility."
    ),
    "MAGHRIB_4" to TasbihatStepTranslation(
        title = "Seeking Refuge from the Hellfire and Evils",
        subtitle = "Palms facing down during refuge -> Palms facing up during supplication",
        timingBadge = "Recited after Sunnah",
        reading = "(Palms facing downward, 3, 5, or 7 times:)\nAllāhumma ajirnā mina'n-nār (7x)...",
        meaning = "(With palms down:) O Allah! Save us from the Hellfire (7 times). O Allah! Save us from all fires and tribulations...",
        noteOrVirtue = ""
    ),
    "MAGHRIB_5" to TasbihatStepTranslation(
        title = "Salawat & Glorification Before Beads",
        subtitle = "Salawat is recited followed by glorification of Allah's magnificence",
        timingBadge = "Recited after Sunnah",
        reading = "Subhānallāhi wa'l-hamdu lillāhi wa lā ilāha illallāhu wallāhu akbar, wa lā hawla wa lā quwwata illā billāhi'l-'Aliyyi'l-'Aẓīm.",
        meaning = "Glory be to Allah, and all praise belongs to Allah, and there is no deity but Allah, and Allah is the Greatest. There is no power and no strength except through Allah, the Most High, the Supreme.",
        noteOrVirtue = ""
    ),
    "MAGHRIB_6" to TasbihatStepTranslation(
        title = "Ayat al-Kursi (Surah Al-Baqarah 255)",
        subtitle = "The greatest verse in the Holy Quran",
        timingBadge = "Recited after Sunnah",
        reading = "Allāhu lā ilāha illā huwa'l-Hayyu'l-Qayyūm, lā ta'khudhuhū sinatun wa lā nawm...",
        meaning = "Allah! There is no deity except Him, the Ever-Living, the Sustainer of all existence...",
        noteOrVirtue = "\"Whoever recites Ayat al-Kursi after every obligatory prayer, nothing stands between him and entering Paradise except death.\" (Nasa'i)"
    ),
    "MAGHRIB_7" to TasbihatStepTranslation(
        title = "33-33-33 Tasbihat (Subhanallah, Alhamdulillah, Allahu Akbar)",
        subtitle = "33 Subhanallah + 33 Alhamdulillah + 33 Allahu Akbar & 100th Tawhid Completion",
        timingBadge = "Tasbih & Remembrance",
        reading = "33 times: Subhānallāh\n33 times: Alhamdulillāh\n33 times: Allāhu Akbar\n\n100th completion:\nLā ilāha illallāhu wahdahū lā sharīka lah...",
        meaning = "Glory be to Allah (33 times).\nAll praise belongs to Allah (33 times).\nAllah is the Greatest (33 times).\n\n100th Seal: There is no deity but Allah alone...",
        noteOrVirtue = "Followed by personal supplication (Dua)."
    ),
    "MAGHRIB_8" to TasbihatStepTranslation(
        title = "33 Declarations of Kalima at-Tawhid",
        subtitle = "Recited 33 times after Dua starting with 'Fa'lam annahu'",
        timingBadge = "Recited after Dua",
        reading = "Fa'lam annahū:\n33 times: Lā ilāha illallāh\n\nCompletion:\nMuhammadu'r-Rasūlullāhi sallallāhu ta'ālā 'alayhi wa sallam.",
        meaning = "Know well that:\n33 times: There is no deity except Allah.\n\nCompletion: Muhammad (pbuh) is the Messenger of Allah.",
        noteOrVirtue = "The greatest form of dhikr is 'La ilaha illallah'."
    ),
    "MAGHRIB_9" to TasbihatStepTranslation(
        title = "Salawat & Intercession Supplications",
        subtitle = "Commences with Surah Al-Ahzab 56 followed by Salawat",
        timingBadge = "Recited after Dua",
        reading = "Bismillāhi'r-Rahmāni'r-Rahīm. Innallāha wa malā'ikatahū yusallūne 'ala'n-nebiyyi...",
        meaning = "In the Name of Allah, the Most Gracious, the Most Merciful. Indeed, Allah and His angels confer blessings upon the Prophet...",
        noteOrVirtue = ""
    ),
    "MAGHRIB_10" to TasbihatStepTranslation(
        title = "Maghrib Ashr-i Sharif (Surah Al-Hashr 20-24)",
        subtitle = "La yastawi as-habu'n-nari... to the end of the Surah",
        timingBadge = "Ashr-i Sharif & Tilawah",
        reading = "Bismillāhir-Rahmānir-Rahīm.\nLā yastawī aṣhābun-nāri wa aṣhābul-jannah, aṣhābul-jannati humul-fā'izūn (20)...",
        meaning = "In the Name of Allah, the Most Gracious, the Most Merciful.\nNot equal are the companions of the Fire and the companions of Paradise. The companions of Paradise—they are the attainers [of success]...",
        noteOrVirtue = "Reciting the end of Surah Al-Hashr in the evening provides angelical protection until morning."
    ),
    "MAGHRIB_11" to TasbihatStepTranslation(
        title = "Completion with Surah Al-Fatihah",
        subtitle = "The tasbihat concludes by reciting the opening Surah of the Quran",
        timingBadge = "Conclusion & Seal",
        reading = "Bismillāhir-Rahmānir-Rahīm. (1) Al-hamdu lillāhi rabbi'l-'ālamīn. (2) Ar-Rahmāni'r-Rahīm. (3) Māliki yawmi'd-dīn. (4) Iyyāka na'budu wa iyyāka nasta'īn. (5) Ihdina's-sirāta'l-mustaqīm. (6) Sirātalladhīna an'amta 'alayhim, ghayri'l-maghdūbi 'alayhim wa la'd-dāllīn. Âmîn. (7)",
        meaning = "In the Name of Allah, the Most Gracious, the Most Merciful. [All] praise is [due] to Allah, Lord of the worlds...",
        noteOrVirtue = ""
    ),

    // ISHA
    "ISHA_1" to TasbihatStepTranslation(
        title = "Salam Supplication after Obligatory Prayer",
        subtitle = "Recited immediately upon completing the obligatory prayer salam",
        timingBadge = "Immediately after Fard",
        reading = "Allāhumma anta's-salāmu wa minka's-salām, tabārakta yā dha'l-jalāli wa'l-ikrām.",
        meaning = "O Allah! You are Peace and from You comes peace. Blessed are You, O Possessor of Majesty and Honor.",
        noteOrVirtue = ""
    ),
    "ISHA_2" to TasbihatStepTranslation(
        title = "Salat al-Munjiyya (Salatan Tunjina)",
        subtitle = "Hands are raised with open palms while supplicating",
        timingBadge = "Recited after Fard",
        reading = "Allāhumma salli 'alā sayyidinā Muhammadin wa 'alā āli sayyidinā Muhammadin salātan tunjīnā bihā min jamī'il-ahwāli wa'l-āfāt...",
        meaning = "O Allah! Send blessings upon our Master Muhammad and upon his family—blessings through which You deliver us from all fears and disasters...",
        noteOrVirtue = "Followed by the 2-unit final Sunnah of Isha and the Witr prayer."
    ),
    "ISHA_3" to TasbihatStepTranslation(
        title = "Salawat & Glorification Before Beads",
        subtitle = "Recited after final Sunnah and Witr prayer",
        timingBadge = "Recited after Witr Prayer",
        reading = "Subhānallāhi wa'l-hamdu lillāhi wa lā ilāha illallāhu wallāhu akbar, wa lā hawla wa lā quwwata illā billāhi'l-'Aliyyi'l-'Aẓīm.",
        meaning = "Glory be to Allah, and all praise belongs to Allah, and there is no deity but Allah, and Allah is the Greatest. There is no power and no strength except through Allah, the Most High, the Supreme.",
        noteOrVirtue = ""
    ),
    "ISHA_4" to TasbihatStepTranslation(
        title = "Ayat al-Kursi (Surah Al-Baqarah 255)",
        subtitle = "The greatest verse in the Holy Quran",
        timingBadge = "Recited after Witr Prayer",
        reading = "Allāhu lā ilāha illā huwa'l-Hayyu'l-Qayyūm, lā ta'khudhuhū sinatun wa lā nawm...",
        meaning = "Allah! There is no deity except Him, the Ever-Living, the Sustainer of all existence...",
        noteOrVirtue = "\"Whoever recites Ayat al-Kursi after every obligatory prayer, nothing stands between him and entering Paradise except death.\" (Nasa'i)"
    ),
    "ISHA_5" to TasbihatStepTranslation(
        title = "33-33-33 Tasbihat (Subhanallah, Alhamdulillah, Allahu Akbar)",
        subtitle = "33 Subhanallah + 33 Alhamdulillah + 33 Allahu Akbar & 100th Tawhid Completion",
        timingBadge = "Tasbih & Remembrance",
        reading = "33 times: Subhānallāh\n33 times: Alhamdulillāh\n33 times: Allāhu Akbar\n\n100th completion:\nLā ilāha illallāhu wahdahū lā sharīka lah...",
        meaning = "Glory be to Allah (33 times).\nAll praise belongs to Allah (33 times).\nAllah is the Greatest (33 times).\n\n100th Seal: There is no deity but Allah alone...",
        noteOrVirtue = "Followed by personal supplication (Dua)."
    ),
    "ISHA_6" to TasbihatStepTranslation(
        title = "33 Declarations of Kalima at-Tawhid",
        subtitle = "Recited 33 times after Dua starting with 'Fa'lam annahu'",
        timingBadge = "Recited after Dua",
        reading = "Fa'lam annahū:\n33 times: Lā ilāha illallāh\n\nCompletion:\nMuhammadu'r-Rasūlullāhi sallallāhu ta'ālā 'alayhi wa sallam.",
        meaning = "Know well that:\n33 times: There is no deity except Allah.\n\nCompletion: Muhammad (pbuh) is the Messenger of Allah.",
        noteOrVirtue = "The greatest form of dhikr is 'La ilaha illallah'."
    ),
    "ISHA_7" to TasbihatStepTranslation(
        title = "Salawat & Intercession Supplications",
        subtitle = "Commences with Surah Al-Ahzab 56 followed by Salawat",
        timingBadge = "Recited after Dua",
        reading = "Bismillāhi'r-Rahmāni'r-Rahīm. Innallāha wa malā'ikatahū yusallūne 'ala'n-nebiyyi...",
        meaning = "In the Name of Allah, the Most Gracious, the Most Merciful. Indeed, Allah and His angels confer blessings upon the Prophet...",
        noteOrVirtue = ""
    ),
    "ISHA_8" to TasbihatStepTranslation(
        title = "Ism-i Azam Supplication (44 Names of Allah)",
        subtitle = "Munajat invoking 44 Divine Names of Allah",
        timingBadge = "Recited after Dua",
        reading = "Bismillāhi'r-Rahmāni'r-Rahīm.\nYā Jamīlu Yā Allāh, Yā Qarību Yā Allāh, Yā Mujību Yā Allāh...",
        meaning = "In the Name of Allah, the Most Gracious, the Most Merciful.\nO Possessor of absolute Beauty, O Allah! O Ever-Near, O Responder...",
        noteOrVirtue = ""
    ),
    "ISHA_9" to TasbihatStepTranslation(
        title = "Isha Ashr-i Sharif: Amanar-Rasulu (Surah Al-Baqarah 285-286)",
        subtitle = "The night armor, spiritual cure, and divine treasure of two blessed verses",
        timingBadge = "Ashr-i Sharif & Tilawah",
        reading = "Bismillāhir-Rahmānir-Rahīm.\nĀmanar-Rasūlu bimā unzila ilayhi mir-Rabbihī wal-mu'minūn, kullun āmana billāhi wa malā'ikatihī wa kutubihī wa rusulih... (285)\n\nLā yukallifullāhu nafsan illā wus'ahā, lahā mā kasabat wa 'alayhā maktasabat, Rabbanā lā tu'ākhidhnā in nasīnā aw akhta'nā... (286)",
        meaning = "In the Name of Allah, the Most Gracious, the Most Merciful.\n(285) The Messenger has believed in what was revealed to him from his Lord, and [so have] the believers. All of them have believed in Allah and His angels and His books and His messengers, [saying], 'We make no distinction between any of His messengers.' And they say, 'We hear and we obey. [We seek] Your forgiveness, our Lord, and to You is the [final] destination.'\n\n(286) Allah does not charge a soul except [with that within] its capacity. It will have [the consequence of] what [good] it has gained, and it will bear [the consequence of] what [evil] it has earned. 'Our Lord, do not impose blame upon us if we have forgotten or erred. Our Lord, and lay not upon us a burden like that which You laid upon those before us. Our Lord, and burden us not with that which we have no ability to bear. And pardon us; and forgive us; and have mercy upon us. You are our protector, so give us victory over the disbelieving people.' (Ameen)",
        noteOrVirtue = "\"Whoever recites the last two verses of Surah Al-Baqarah at night, they will suffice him for everything.\" (Bukhari, Muslim)"
    ),
    "ISHA_10" to TasbihatStepTranslation(
        title = "Completion with Surah Al-Fatihah",
        subtitle = "The tasbihat concludes by reciting the opening Surah of the Quran",
        timingBadge = "Conclusion & Seal",
        reading = "Bismillāhir-Rahmānir-Rahīm. (1) Al-hamdu lillāhi rabbi'l-'ālamīn. (2) Ar-Rahmāni'r-Rahīm. (3) Māliki yawmi'd-dīn. (4) Iyyāka na'budu wa iyyāka nasta'īn. (5) Ihdina's-sirāta'l-mustaqīm. (6) Sirātalladhīna an'amta 'alayhim, ghayri'l-maghdūbi 'alayhim wa la'd-dāllīn. Âmîn. (7)",
        meaning = "In the Name of Allah, the Most Gracious, the Most Merciful. [All] praise is [due] to Allah, Lord of the worlds...",
        noteOrVirtue = ""
    )
,
    "FAJR_12" to TasbihatStepTranslation(
        title = "Intercessor of Ism-i Azam Supplication",
        subtitle = "Spiritual munajat invoking 38 Divine Names",
        timingBadge = "Recited after Dua",
        reading = "Sübhâneke yâ Allāh te'âleyte yâ Rahmân ecirnâ mine'n-nâr bi-'afvike yâ Rahmân...",
        meaning = "Glory be to You O Allah! Exalted are You O Rahman, protect us from the Fire with Your pardon O Rahman...",
        noteOrVirtue = ""
    ),
    "FAJR_13" to TasbihatStepTranslation(
        title = "Fajr Ashr-i Sharif (Surah Al-Hashr 20-24)",
        subtitle = "La Yestavi Ashabun-Nari... & Huwallahullevzi",
        timingBadge = "Ashr-i Sharif & Tilawah",
        reading = "Bismillâhir-Rahmânir-Rahîm.\nLâ yestevî ashâbü'n-nâri ve ashâbü'l-cenneh...",
        meaning = "In the Name of Allah, the Most Gracious, the Most Merciful.\nNot equal are the companions of the Fire and the companions of Paradise...",
        noteOrVirtue = "Reciting Surah Al-Hashr brings immense blessings and angelic protection."
    ),
    "FAJR_14" to TasbihatStepTranslation(
        title = "Completion with Surah Al-Fatihah",
        subtitle = "The tasbihat concludes by reciting the opening Surah of the Quran",
        timingBadge = "Conclusion & Seal",
        reading = "Bismillâhir-Rahmânir-Rahîm. (1) Al-hamdu lillâhi rabbi'l-'âlemîn...",
        meaning = "In the Name of Allah, the Most Gracious, the Most Merciful. [All] praise is [due] to Allah, Lord of the worlds...",
        noteOrVirtue = ""
    ),
    "MAGHRIB_12" to TasbihatStepTranslation(
        title = "Completion with Surah Al-Fatihah",
        subtitle = "The tasbihat concludes by reciting the opening Surah of the Quran",
        timingBadge = "Conclusion & Seal",
        reading = "Bismillâhir-Rahmânir-Rahîm. (1) Al-hamdu lillâhi rabbi'l-'âlemîn...",
        meaning = "In the Name of Allah, the Most Gracious, the Most Merciful. [All] praise is [due] to Allah, Lord of the worlds...",
        noteOrVirtue = ""
    )
)
