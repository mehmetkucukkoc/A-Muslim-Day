package com.example.ui.theme

data class DuaTranslation(
    val title: String,
    val subCategory: String,
    val turkish: String,
    val meaning: String,
    val source: String,
    val virtue: String
)

val englishDuaTranslations: Map<String, DuaTranslation> = mapOf(
    "g_seyyidul_istigfar" to DuaTranslation(
        title = "Sayyid al-Istighfar (Master Supplication for Forgiveness)",
        subCategory = "Repentance & Istighfar",
        turkish = "Allāhumma Anta Rabbī lā ilāha illā Anta, khalaqtanī wa anā 'abduka, wa anā 'alā 'ahdika wa wa'dika mastata'tu...",
        meaning = "O Allah, You are my Lord; there is no deity except You. You created me and I am Your servant, and I abide by Your covenant and promise as best I can. I seek refuge in You from the evil of what I have done. I acknowledge Your blessing upon me and I confess my sin to You, so forgive me; none forgives sins except You.",
        source = "Bukhari, Da'awat 2; Tirmidhi 15",
        virtue = "\"Whoever recites this with conviction in the morning and dies before evening, or in the evening and dies before morning, will be among the people of Paradise.\" (Bukhari)"
    ),
    "g_istigfar_genel" to DuaTranslation(
        title = "Daily Istighfar & Repentance",
        subCategory = "Repentance & Istighfar",
        turkish = "Astaghfirullāhal-'Aẓīm alladhī lā ilāha illā huwal-Ḥayyul-Qayyūmu wa atūbu ilayh.",
        meaning = "I seek forgiveness from Allah the Almighty, other than Whom there is no god, the Ever-Living, the Eternal Guardian of all, and I repent unto Him.",
        source = "Abu Dawud 26; Tirmidhi 118",
        virtue = "\"Whoever recites this 3 or 100 times daily, their sins will be forgiven even if they fled from battle.\""
    ),
    "d_nuh_istigfar" to DuaTranslation(
        title = "Istighfar for Abundance & Blessings (Prophet Nuh)",
        subCategory = "Repentance & Istighfar",
        turkish = "Faqultustaghfirū Rabbakum innahū kāna Ghaffārā. Yursilis-samā'a 'alaykum midrārā...",
        meaning = "And I said, 'Ask forgiveness of your Lord. Indeed, He is ever a Perpetual Forgiver. He will send [rain from] the sky upon you in continuing showers and give you increase in wealth and children and provide for you gardens and provide for you rivers.'",
        source = "Surah Nuh 10-12",
        virtue = "Hasan al-Basri recommended abundant istighfar based on these verses for poverty, drought, childlessness, and all difficulties."
    ),
    "g_uyanis" to DuaTranslation(
        title = "Gratitude Dua upon Waking Up",
        subCategory = "Morning & Waking",
        turkish = "Alḥamdu lillāhilladhī aḥyānā ba'da mā amātanā wa ilayhin-nushūr.",
        meaning = "All praise is due to Allah who gave us life after having caused us to die, and unto Him is the resurrection.",
        source = "Bukhari 7; Muslim 59",
        virtue = "It is Sunnah to begin the morning with heartfelt gratitude for the renewed gift of life."
    ),
    "g_sabah_korunma" to DuaTranslation(
        title = "Morning Protection from Harm & Calamities",
        subCategory = "Morning Adhkar",
        turkish = "Bismillāhilladhī lā yaḍurru ma'asmihī shay'un fil-arḍi wa lā fis-samā'i wa Huwas-Samī'ul-'Alīm.",
        meaning = "In the Name of Allah, with Whose Name nothing can cause harm in the earth nor in the heavens, and He is the All-Hearing, the All-Knowing.",
        source = "Abu Dawud 101; Tirmidhi 13",
        virtue = "Whoever recites this 3 times morning and evening, no sudden affliction or harm will touch them."
    ),
    "g_evden_cikis" to DuaTranslation(
        title = "Dua when Leaving the House (Tawakkul)",
        subCategory = "Daily Life",
        turkish = "Bismillāhi tawakkaltu 'alallāh, lā ḥawla wa lā quwwata illā billāh.",
        meaning = "In the Name of Allah, I place my trust in Allah; there is no might and no power except through Allah.",
        source = "Abu Dawud 103; Tirmidhi 34",
        virtue = "Angels respond: 'You have been guided, defended, and protected, and Satan retreats from you.'"
    ),
    "g_eve_giris" to DuaTranslation(
        title = "Dua when Entering the House (Blessing & Peace)",
        subCategory = "Daily Life",
        turkish = "Allāhumma innī as'aluka khayral-mawlaji wa khayral-makhraj...",
        meaning = "O Allah, I ask You for the best entrance and the best exit. In the name of Allah we enter, in the name of Allah we leave, and upon Allah our Lord we rely.",
        source = "Abu Dawud 103",
        virtue = "Entering with remembrance and salam prevents Satan from dwelling in the house and brings divine peace."
    ),
    "g_abdest_sonu" to DuaTranslation(
        title = "Dua after Performing Wudu (Shahadah & Purity)",
        subCategory = "Worship & Purification",
        turkish = "Ashhadu allā ilāha illallāhu waḥdahū lā sharīka lah, wa ashhadu anna Muḥammadan 'abduhū wa rasūluh...",
        meaning = "I bear witness that there is no deity except Allah alone without partner, and I bear witness that Muhammad is His servant and messenger. O Allah, make me of those who repent and of those who purify themselves.",
        source = "Muslim 17; Tirmidhi 41",
        virtue = "The eight gates of Paradise are opened for the one who recites this after performing wudu."
    ),
    "g_ezan_duasi" to DuaTranslation(
        title = "Dua after the Adhan (Al-Wasilah)",
        subCategory = "Adhan & Prayer",
        turkish = "Allāhumma Rabba hādhihid-da'watit-tāmmah, waṣ-ṣalātil-qā'imah, āti Muḥammadanil-wasīlata wal-faḍīlah...",
        meaning = "O Allah, Lord of this perfect call and the established prayer! Grant Muhammad the intercession and highest virtue, and raise him to the Praised Station (Maqam Mahmud) which You promised him.",
        source = "Bukhari, Adhan 8",
        virtue = "The intercession of the Prophet (saw) becomes guaranteed for whoever recites this after the Adhan."
    ),
    "g_camiye_giris" to DuaTranslation(
        title = "Dua upon Entering the Mosque",
        subCategory = "Mosque & Masjid",
        turkish = "Allāhummaftaḥ lī abwāba raḥmatik.",
        meaning = "O Allah, open for me the gates of Your mercy.",
        source = "Muslim 68",
        virtue = "Enter with the right foot reciting this; when exiting with the left foot say: 'O Allah, I ask You of Your bounty.'"
    ),
    "g_yemek_basi_sonu" to DuaTranslation(
        title = "Gratitude Dua after Eating",
        subCategory = "Food & Gratitude",
        turkish = "Alḥamdu lillāhilladhī aṭ'amanā wa saqānā wa ja'alanā muslimīn.",
        meaning = "All praise is due to Allah Who has fed us, given us drink, and made us Muslims.",
        source = "Abu Dawud 52; Tirmidhi 55",
        virtue = "Begin with Bismillah; if forgotten say 'Bismillahi awwalahu wa akhirahu', and conclude with heartfelt thanks."
    ),
    "g_elbise_giyme" to DuaTranslation(
        title = "Dua when Wearing New Clothes",
        subCategory = "Daily Life",
        turkish = "Alḥamdu lillāhilladhī kasānī hādhath-thawba wa razaqanīhi min ghayri ḥawlin minnī wa lā quwwah.",
        meaning = "All praise is due to Allah Who clothed me with this garment and provided it for me without any power or strength on my part.",
        source = "Abu Dawud 1; Tirmidhi 107",
        virtue = "Whoever recites this when wearing clothing will have their past minor sins forgiven."
    ),
    "g_uyku_oncesi" to DuaTranslation(
        title = "Dua before Sleeping (Night Protection)",
        subCategory = "Night & Sleep",
        turkish = "Bismika Rabbī waḍa'tu janbī wa bika arfa'uh, fa-in amsakta nafsī farḥamhā...",
        meaning = "In Your name, my Lord, I lay down my side, and by You I raise it. If You hold back my soul, have mercy upon it, and if You release it, protect it with that which You protect Your righteous servants.",
        source = "Bukhari 13; Muslim 64",
        virtue = "Sunnah to perform wudu, lie on the right side, recite this dua and the 3 Quls (Ikhlas, Falaq, Nas)."
    ),
    "a_hilal_duasi" to DuaTranslation(
        title = "Dua upon Sighting the Crescent Moon",
        subCategory = "New Hijri Month",
        turkish = "Allāhumma ahillahu 'alaynā bil-yumni wal-īmān was-salāmati wal-Islām, Rabbī wa Rabbukallāh.",
        meaning = "O Allah, bring it over us with blessings, faith, safety, and Islam! (O Crescent!) My Lord and your Lord is Allah.",
        source = "Tirmidhi 51; Darimi 10",
        virtue = "Recited at the beginning of each lunar month to pray for spiritual peace, wellness, and barakah."
    ),
    "a_eyyam_biyz" to DuaTranslation(
        title = "Dua for the White Days (Mid-Month Fasting)",
        subCategory = "Monthly Voluntary",
        turkish = "Allāhumma innī as'alukas-sabāta fil-amr, wal-'azīmata 'alar-rushd...",
        meaning = "O Allah, I ask You for steadfastness in the affair, determination upon guidance, and I ask You for the causes of Your mercy and the resolves of Your forgiveness.",
        source = "Tirmidhi 23; Nasa'i 61",
        virtue = "Fasting the 13th, 14th, and 15th of each lunar month brings immense reward and physical-spiritual renewal."
    ),
    "a_cuma_icabet" to DuaTranslation(
        title = "Dua during Friday's Hour of Acceptance",
        subCategory = "Weekly / Friday",
        turkish = "Allāhumma ṣalli 'alā Muḥammadin wa 'alā āli Muḥammad...",
        meaning = "O Allah, send blessings upon Muhammad and his family. O Allah, I ask You of all good that Your Prophet Muhammad asked You for, and seek refuge from all evil that Your Prophet Muhammad sought refuge from.",
        source = "Bukhari 37; Tirmidhi 89",
        virtue = "On Friday there is a secret moment (Sa'at al-Ijabah) where supplications are answered, especially between Asr and Maghrib."
    ),
    "a_ay_basi_istighfar" to DuaTranslation(
        title = "Monthly Accounting & Forgiveness Dua",
        subCategory = "Monthly Accounting",
        turkish = "Rabbanāghfir lanā dhunūbanā wa isrāfanā fī amrinā wa thabbit aqdāmanā wanṣurnā 'alal-qawmil-kāfirīn.",
        meaning = "Our Lord, forgive us our sins and the excess [committed] in our affairs and plant firmly our feet and give us victory over the disbelieving people.",
        source = "Surah Ali 'Imran 147",
        virtue = "Recited to seek forgiveness for shortcomings of the past month and begin the new month with a pure heart."
    ),
    "y_kadir_gecesi" to DuaTranslation(
        title = "Laylat al-Qadr Dua for Forgiveness",
        subCategory = "Ramadan & Night of Power",
        turkish = "Allāhumma innaka 'Afuwwun tuḥibbul-'afwa fa'fu 'annī.",
        meaning = "O Allah, You are Forgiving and love to forgive, so forgive me.",
        source = "Tirmidhi 84; Ibn Majah 5",
        virtue = "Taught directly by the Prophet (saw) to Aisha (ra) when she asked what to pray on the Night of Power."
    ),
    "y_berat_kandili" to DuaTranslation(
        title = "Mid-Sha'ban (Bara'ah) Dua for Destiny & Ease",
        subCategory = "Sha'ban & Bara'ah",
        turkish = "Allāhumma yā Dhal-Manni wa lā yumannu 'alayk, yā Dhal-Jalāli wal-Ikrām...",
        meaning = "O Allah, Possessor of infinite favors upon Whom none can bestow favor, Possessor of majesty and honor! If You have written me as wretched or restricted in provision, erase it and write me as blessed, provided with good, and successful.",
        source = "Ibn Abi Shaybah, Musannaf",
        virtue = "Recited with sincerity on the 15th night of Sha'ban when destinies are reviewed."
    ),
    "y_regaib_ve_ucaylar" to DuaTranslation(
        title = "Three Sacred Months & Ragha'ib Dua",
        subCategory = "Rajab & Sacred Months",
        turkish = "Allāhumma bārik lanā fī Rajabin wa Sha'bān, wa ballighnā Ramaḍān.",
        meaning = "O Allah, bless us in the months of Rajab and Sha'ban, and enable us to reach the blessed month of Ramadan.",
        source = "Ahmad 1/259; Tabarani",
        virtue = "The premier supplication welcoming the holy season of the three months."
    ),
    "y_mirac_kandili" to DuaTranslation(
        title = "Night of Mi'raj (Ascension) Quranic Gift",
        subCategory = "Rajab & Mi'raj",
        turkish = "Rabbanā lā tu'ākhidhnā in nasīnā aw akhṭa'nā... Wa'fu 'annā waghfir lanā warḥamnā Anta mawlānā...",
        meaning = "Our Lord, do not impose blame upon us if we have forgotten or erred... Pardon us; forgive us; and have mercy upon us. You are our protector, so give us victory over the disbelieving people.",
        source = "Surah Al-Baqarah 286 (Gift of Mi'raj)",
        virtue = "One of the three grand gifts bestowed directly without intermediary upon the Prophet (saw) on the Night of Mi'raj."
    ),
    "y_mevlid_kandili" to DuaTranslation(
        title = "Mawlid an-Nabi Salawat (Tibbil Qulub)",
        subCategory = "Rabi' al-Awwal & Mawlid",
        turkish = "Allāhumma ṣalli 'alā sayyidinā Muḥammadin ṭibbil-qulūbi wa dawā'ihā, wa 'āfiyatil-abdāni wa shifā'ihā...",
        meaning = "O Allah, send blessings upon our Master Muhammad, the remedy of hearts and their cure, the wellness of bodies and their healing, and the light of eyes and their brightness, and upon his family and companions.",
        source = "Salawat at-Tibbil Qulub",
        virtue = "Recited on Mawlid night and daily to bring peace to hearts and deep love for the Messenger of Allah."
    ),
    "y_hicri_yilbasi_asure" to DuaTranslation(
        title = "Islamic New Year & Ashura Dua",
        subCategory = "Muharram & Ashura",
        turkish = "Allāhumma Antal-Abadiyyul-Qadīmul-Awwal, wa hādhā 'āmun jadīd...",
        meaning = "O Allah, You are the Eternal, Ancient, the First! This is a new year; I ask You for protection from Satan and his allies, assistance against the soul commanding evil, and engagement with that which draws me closer to You.",
        source = "Supplication for the Islamic New Year",
        virtue = "Recited on the 1st of Muharram and the Day of Ashura for divine shelter and guidance through the year."
    ),
    "y_arefe_kurban" to DuaTranslation(
        title = "Dua of the Day of Arafah & Eid al-Adha",
        subCategory = "Dhu al-Hijjah & Arafah",
        turkish = "Lā ilāha illallāhu waḥdahū lā sharīka lah, lahul-mulku wa lahul-ḥamdu wa Huwa 'alā kulli shay'in qadīr.",
        meaning = "There is no deity except Allah alone, without partner; to Him belongs all sovereignty and praise, and He is over all things competent.",
        source = "Tirmidhi 122",
        virtue = "\"The best supplication is that of the Day of Arafah...\" Reciting this brings immense forgiveness."
    ),
    "d_sikinti_keder" to DuaTranslation(
        title = "Dua for Relief from Distress, Grief & Anxiety",
        subCategory = "Grief & Distress",
        turkish = "Allāhumma innī a'ūdhu bika minal-hammi wal-ḥazan, wa a'ūdhu bika minal-'ajzi wal-kasal...",
        meaning = "O Allah, I seek refuge in You from grief and sadness, from incapacity and laziness, from cowardice and miserliness, and from the burden of debt and oppression of people.",
        source = "Bukhari 36; Abu Dawud 367",
        virtue = "Recommended morning and evening for anyone experiencing anxiety, financial burden, or sadness."
    ),
    "d_yunus_nebi" to DuaTranslation(
        title = "Prophet Yunus's Dua of Deliverance (Dhun-Nun)",
        subCategory = "Hardship & Rescue",
        turkish = "Lā ilāha illā Anta subḥānaka innī kuntu minaẓ-ẓālimīn.",
        meaning = "There is no deity except You; exalted are You. Indeed, I have been among the wrongdoers.",
        source = "Surah Al-Anbiya 87; Tirmidhi 81",
        virtue = "\"No Muslim supplicates with this in any distress except that Allah answers their prayer.\" (Hadith)"
    ),
    "d_sifa_hastalik" to DuaTranslation(
        title = "Dua for Healing & Visiting the Sick",
        subCategory = "Sickness & Shifa",
        turkish = "Allāhumma Rabban-nāsi adhhibil-ba's, ishfi Antash-Shāfī, lā shifā'a illā shifā'uk...",
        meaning = "O Allah, Lord of mankind, remove the affliction and grant cure! You are the Healer; there is no cure except Your cure, a cure that leaves no illness behind.",
        source = "Bukhari 38; Muslim 46",
        virtue = "Place the right hand on the painful area and recite 7 times with firm faith."
    ),
    "d_nazar_korunma" to DuaTranslation(
        title = "Dua for Protection from Evil Eye & Harm",
        subCategory = "Protection & Shifa",
        turkish = "U'īdhukum bi-kalimātillāhit-tāmmah min kulli shayṭānin wa hāmmah wa min kulli 'aynin lāmmah.",
        meaning = "I seek protection for you in the perfect words of Allah from every devil, poisonous creature, and from every evil looking eye.",
        source = "Bukhari, Anbiya 10",
        virtue = "The Prophet (saw) recited this dua to shield his grandsons Hasan and Husain from the evil eye."
    ),
    "d_borc_rizik" to DuaTranslation(
        title = "Dua for Relief from Debt & Provision",
        subCategory = "Debt & Livelihood",
        turkish = "Allāhummakfinī bi-ḥalālika 'an ḥarāmik, wa aghninī bi-faḍlika 'amman siwāk.",
        meaning = "O Allah, suffice me with Your lawful provisions against Your forbidden, and make me independent of all besides You by Your bounty.",
        source = "Tirmidhi 111",
        virtue = "Ali (ra) said: 'Even if your debt were as immense as Mount Sebir, Allah would settle it for you through this dua.'"
    ),
    "d_yolculuk_sefer" to DuaTranslation(
        title = "Dua for Travel & Journey",
        subCategory = "Travel",
        turkish = "Subḥānalladhī sakhkhara lanā hādhā wa mā kunnā lahū muqrinīn...",
        meaning = "Exalted is He who has subjected this to us, and we could not have otherwise subdued it. And indeed, to our Lord we will return. O Allah, we ask You in this journey for righteousness and piety.",
        source = "Surah Az-Zukhruf 13-14; Muslim 425",
        virtue = "Recited upon boarding any vehicle or embarking on a trip for safe travel and divine blessing."
    ),
    "d_zihin_imtihan" to DuaTranslation(
        title = "Dua for Exams, Clarity of Mind & Ease",
        subCategory = "Knowledge & Exams",
        turkish = "Rabbishraḥ lī ṣadrī wa yassir lī amrī waḥlul 'uqdatam-min lisānī...",
        meaning = "My Lord, expand for me my chest and ease for me my task and untie the knot from my tongue that they may understand my speech. O Allah, there is no ease except what You make easy, and You make hardship easy if You will.",
        source = "Surah Taha 25-28; Ibn Hibban 972",
        virtue = "Recited before exams, studying, or public speech for courage and articulateness."
    ),
    "d_yagmur_ve_gok" to DuaTranslation(
        title = "Dua during Rain and Thunder",
        subCategory = "Natural Phenomena",
        turkish = "Allāhumma ṣayyiban nāfi'an. Subḥānalladhī yusabbiḥur-ra'du bi-ḥamdihī wal-malā'ikatu min khīfatih.",
        meaning = "O Allah, make it a beneficial downpour. Glory be to the One whom thunder glorifies with praise, and the angels out of reverence of Him.",
        source = "Bukhari 22; Muwatta 4",
        virtue = "Rainfall is a blessed time when prayers ascend and gates of acceptance are opened."
    ),
    "d_istihare" to DuaTranslation(
        title = "Istikhara Dua (Seeking Divine Guidance)",
        subCategory = "Decision & Goodness",
        turkish = "Allāhumma innī astakhīruka bi-'ilmika wa astaqdiruka bi-qudratika...",
        meaning = "O Allah, I seek Your guidance by Your knowledge and ask strength through Your power, and I ask from Your magnificent grace. You have power and I do not; You know and I do not, and You are the Knower of the unseen.",
        source = "Bukhari, Tahajjud 25",
        virtue = "Recited after praying two voluntary rakahs before making major career, marriage, or personal decisions."
    ),
    "d_ana_baba" to DuaTranslation(
        title = "Quranic Dua for Parents & Family",
        subCategory = "Family & Parents",
        turkish = "Rabbanāghfir lī wa li-wālidayya wa lil-mu'minīna yawma yaqūmul-ḥisāb. Rabbirḥamhumā kamā rabbayānī ṣaghīrā.",
        meaning = "Our Lord, forgive me and my parents and the believers on the Day the account is established. My Lord, have mercy upon them as they brought me up when I was small.",
        source = "Surah Ibrahim 41; Surah Al-Isra 24",
        virtue = "Prescribed supplication for parents in the final sitting of daily prayers and throughout lifetime."
    )
)

val arabicDuaTranslations: Map<String, DuaTranslation> = mapOf(
    "g_seyyidul_istigfar" to DuaTranslation(
        title = "سيد الاستغفار (دعاء المغفرة الأعظم)",
        subCategory = "التوبة والاستغفار",
        turkish = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ ، خَلَقْتَنِي وَأَنَا عَبْدُكَ...",
        meaning = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ ، خَلَقْتَنِي وَأَنَا عَبْدُكَ ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ.",
        source = "رواه البخاري والترمذي",
        virtue = "من قالها موقناً بها حين يمسي فمات دخل الجنة، وكذلك إذا أصبح (رواه البخاري)."
    ),
    "g_istigfar_genel" to DuaTranslation(
        title = "الاستغفار اليومي والتوبة",
        subCategory = "التوبة والاستغفار",
        turkish = "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ الَّذِي لَا إِلَهَ إِلَّا هُوَ الْحَيَّ الْقَيُّومَ وَأَتُوبُ إِلَيْهِ",
        meaning = "أستغفر الله العظيم الذي لا إله إلا هو الحي القيوم وأتوب إليه.",
        source = "رواه أبو داود والترمذي",
        virtue = "من قالها غفرت ذنوبه وإن كان فر من الزحف."
    ),
    "d_nuh_istigfar" to DuaTranslation(
        title = "استغفار البركة والرزق والذرية (نوح عليه السلام)",
        subCategory = "التوبة والاستغفار",
        turkish = "فَقُلْتُ اسْتَغْفِرُوا رَبَّكُمْ إِنَّهُ كَانَ غَفَّارًا...",
        meaning = "فَقُلْتُ اسْتَغْفِرُوا رَبَّكُمْ إِنَّهُ كَانَ غَفَّارًا • يُرْسِلِ السَّمَاءَ عَلَيْكُمْ مِدْرَارًا • وَيُمْدِدْكُمْ بِأَمْوَالٍ وَبَنِينَ وَيَجْعَلْ لَكُمْ جَنَّاتٍ وَيَجْعَلْ لَكُمْ أَنْهَارًا.",
        source = "سورة نوح، الآيات 10-12",
        virtue = "أوصى الإمام الحسن البصري بكثرة الاستغفار لدفع الفقر وحصول المطر والولد."
    ),
    "g_uyanis" to DuaTranslation(
        title = "دعاء الاستيقاظ من النوم والحمد",
        subCategory = "الصباح والاستيقاظ",
        turkish = "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ",
        meaning = "الحمد لله الذي أحيانا بعد ما أماتنا وإليه النشور.",
        source = "رواه البخاري ومسلم",
        virtue = "سنة نبوية شريفة لبدء اليوم بحمد الله وشكره على نعمة الحياة المتجددة."
    ),
    "g_sabah_korunma" to DuaTranslation(
        title = "دعاء التحصين والحفظ الصباحي",
        subCategory = "أذكار الصباح",
        turkish = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
        meaning = "بسم الله الذي لا يضر مع اسمه شيء في الأرض ولا في السماء وهو السميع العليم.",
        source = "رواه أبو داود والترمذي",
        virtue = "من قالها 3 مرات صباحاً ومساءً لم يضره شيء ولم تصبه فجأة بلاء."
    ),
    "g_evden_cikis" to DuaTranslation(
        title = "دعاء الخروج من المنزل (التوكل على الله)",
        subCategory = "الحياة اليومية",
        turkish = "بِسْمِ اللَّهِ تَوَكَّلْتُ عَلَى اللَّهِ ، لاَ حَوْلَ وَلاَ قُوَّةَ إِلاَّ بِاللَّهِ",
        meaning = "بسم الله توكلت على الله، لا حول ولا قوة إلا بالله.",
        source = "رواه أبو داود والترمذي",
        virtue = "يقال له: هديت وكفيت ووقيت، وتنحى عنه الشيطان."
    ),
    "g_eve_giris" to DuaTranslation(
        title = "دعاء دخول المنزل والبركة والسلام",
        subCategory = "الحياة اليومية",
        turkish = "اللَّهُمَّ إِنِّي أَسْأَلُكَ خَيْرَ الْمَوْلِجِ وَخَيْرَ الْمَخْرَجِ...",
        meaning = "اللهم إني أسألك خير المولج وخير المخرج، بسم الله ولجنا وبسم الله خرجنا وعلى الله ربنا توكلنا.",
        source = "رواه أبو داود",
        virtue = "إذا دخل وذكر الله وسلم تنزل البركة ولا يبيت الشيطان في البيت."
    ),
    "g_abdest_sonu" to DuaTranslation(
        title = "دعاء ما بعد الفراغ من الوضوء والشهادة",
        subCategory = "العبادة والطهور",
        turkish = "أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ...",
        meaning = "أشهد أن لا إله إلا الله وحده لا شريك له، وأشهد أن محمداً عبده ورسوله، اللهم اجعلني من التوابين واجعلني من المتطهرين.",
        source = "رواه مسلم والترمذي",
        virtue = "فتحت له أبواب الجنة الثمانية يدخل من أيها شاء."
    ),
    "g_ezan_duasi" to DuaTranslation(
        title = "دعاء ما بعد الأذان (الوسيلة والفضيلة)",
        subCategory = "الأذان والصلاة",
        turkish = "اللَّهُمَّ رَبَّ هَذِهِ الدَّعْوَةِ التَّامَّةِ وَالصَّلاَةِ الْقَائِمَةِ...",
        meaning = "اللهم رب هذه الدعوة التامة والصلاة القائمة، آت محمداً الوسيلة والفضيلة وابعثه مقاماً محموداً الذي وعدته.",
        source = "رواه البخاري",
        virtue = "حلت له شفاعة النبي صلى الله عليه وسلم يوم القيامة."
    ),
    "g_camiye_giris" to DuaTranslation(
        title = "دعاء دخول المسجد",
        subCategory = "المسجد والصلاة",
        turkish = "اللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ",
        meaning = "اللهم افتح لي أبواب رحمتك.",
        source = "رواه مسلم",
        virtue = "يدخل بالرجل اليمنى، وعند الخروج باليسرى يقول: اللهم إني أسألك من فضلك."
    ),
    "g_yemek_basi_sonu" to DuaTranslation(
        title = "دعاء الفراغ من الطعام والحمد",
        subCategory = "الطعام والشراب",
        turkish = "الْحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنَا وَسَقَانَا وَجَعَلَنَا مُسْلِمِينَ",
        meaning = "الحمد لله الذي أطعمنا وسقانا وجعلنا مسلمين.",
        source = "رواه أبو داود والترمذي",
        virtue = "يبدأ الطعام ببسم الله ويختم بهذا الحمد شكراً لله على نعمه."
    ),
    "g_elbise_giyme" to DuaTranslation(
        title = "دعاء لبس الثوب الجديد",
        subCategory = "الحياة اليومية",
        turkish = "الْحَمْدُ لِلَّهِ الَّذِي كَسَانِي هَذَا الثَّوْبَ وَرَزَقَنِيهِ...",
        meaning = "الحمد لله الذي كساني هذا الثوب ورزقنيه من غير حول مني ولا قوة.",
        source = "رواه أبو داود والترمذي",
        virtue = "غفر له ما تقدم من ذنبه."
    ),
    "g_uyku_oncesi" to DuaTranslation(
        title = "دعاء النوم والمضجع (التحصين الليلي)",
        subCategory = "الليل والنوم",
        turkish = "بِاسْمِكَ رَبِّي وَضَعْتُ جَنْبِي وَبِكَ أَرْفَعُهُ...",
        meaning = "باسمك ربي وضعت جنبي وبك أرفعه، فإن أمسكت نفسي فارحمها، وإن أرسلتها فاحفظها بما تحفظ به عبادك الصالحين.",
        source = "رواه البخاري ومسلم",
        virtue = "سنة للنوم على وضوء وعلى الجانب الأيمن وقراءة المعوذات."
    ),
    "a_hilal_duasi" to DuaTranslation(
        title = "دعاء رؤية الهلال ومستهل الشهر الهجري",
        subCategory = "بداية الشهر الهجري",
        turkish = "اللَّهُمَّ أَهِلَّهُ عَلَيْنَا بِالْيُمْنِ وَالإِيمَانِ وَالسَّلاَمَةِ وَالإِسْلاَمِ...",
        meaning = "اللهم أهله علينا باليمن والإيمان والسلامة والإسلام، ربي وربك الله.",
        source = "رواه الترمذي والدارمي",
        virtue = "يقرأ عند استهلال كل شهر هجري جديد طلباً للأمان والسلام والبركة."
    ),
    "a_eyyam_biyz" to DuaTranslation(
        title = "دعاء الأيام البيض (نافلة منتصف الشهر)",
        subCategory = "نافلة الشهر",
        turkish = "اللَّهُمَّ إِنِّي أَسْأَلُكَ الثَّبَاتَ فِي الْأَمْرِ وَالْعَزِيمَةَ عَلَى الرُّشْدِ...",
        meaning = "اللهم إني أسألك الثبات في الأمر، والعزيمة على الرشد، وأسألك موجبات رحمتك وعزائم مغفرتك.",
        source = "رواه الترمذي والنسائي",
        virtue = "يستحب صيام الأيام البيض (13 و14 و15) من كل شهر هجري مع هذا الدعاء المبارك."
    ),
    "a_cuma_icabet" to DuaTranslation(
        title = "دعاء ساعة الإجابة يوم الجمعة",
        subCategory = "يوم الجمعة المبارك",
        turkish = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ...",
        meaning = "اللهم صل على محمد وعلى آل محمد... اللهم إني أسألك من خير ما سألك منه نبيك محمد، وأعوذ بك من شر ما استعاذ منه نبيك محمد.",
        source = "رواه البخاري والترمذي",
        virtue = "في يوم الجمعة ساعة استجابة لا يوافقها عبد مسلم يسأل الله خيراً إلا أعطاه إياه."
    ),
    "a_ay_basi_istighfar" to DuaTranslation(
        title = "دعاء محاسبة النفس والاستغفار القرآني",
        subCategory = "المحاسبة الشهرية",
        turkish = "رَبَّنَا اغْفِرْ لَنَا ذُنُوبَنَا وَإِسْرَافَنَا فِي أَمْرِنَا...",
        meaning = "ربنا اغفر لنا ذنوبنا وإسرافنا في أمرنا وثبت أقدامنا وانصرنا على القوم الكافرين.",
        source = "سورة آل عمران، الآية 147",
        virtue = "للتوبة من التقصير وتطهير القلوب لاستقبال الأيام الجديدة بنقاء."
    ),
    "y_kadir_gecesi" to DuaTranslation(
        title = "دعاء ليلة القدر وطلب العفو",
        subCategory = "رمضان وليلة القدر",
        turkish = "اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي",
        meaning = "اللهم إنك عفو تحب العفو فاعف عني.",
        source = "رواه الترمذي وابن ماجه",
        virtue = "علمها رسول الله ﷺ لأم المؤمنين عائشة رضي الله عنها لما سألته عما تدعو به في ليلة القدر."
    ),
    "y_berat_kandili" to DuaTranslation(
        title = "دعاء ليلة النصف من شعبان (ليلة البراءة)",
        subCategory = "شعبان وليلة البراءة",
        turkish = "اللَّهُمَّ يَا ذَا الْمَنِّ وَلَا يُمَنُّ عَلَيْكَ ، يَا ذَا الْجَلَالِ وَالإِكْرَامِ...",
        meaning = "اللهم يا ذا المن ولا يمن عليك، يا ذا الجلال والإكرام... إن كنت كتبتني عندك شقياً أو محروماً فامح شقاوتي وحرماني واكتبني عندك سعيداً مرزوقاً للخيرات.",
        source = "مصنف ابن أبي شيبة",
        virtue = "يستحب التضرع به في ليلة النصف من شعبان المباركة حيث ترفع المقادير."
    ),
    "y_regaib_ve_ucaylar" to DuaTranslation(
        title = "دعاء استقبال رجب وشعبان وبلوغ رمضان",
        subCategory = "الأشهر الحرم ورجب",
        turkish = "اللَّهُمَّ بَارِكْ لَنَا فِي رَجَبٍ وَشَعْبَانَ وَبَلِّغْنَا رَمَضَانَ",
        meaning = "اللهم بارك لنا في رجب وشعبان وبلغنا رمضان.",
        source = "مسند أحمد والطبراني",
        virtue = "الدعاء النبوي الجامع للبركة عند استقبال الموسم الإيماني للأشهر الثلاثة."
    ),
    "y_mirac_kandili" to DuaTranslation(
        title = "دعاء ليلة المعراج (خواتيم سورة البقرة)",
        subCategory = "رجب والمعراج",
        turkish = "رَبَّنَا لَا تُؤَاخِذْنَا إِنْ نَسِينَا أَوْ أَخْطَأْنَا...",
        meaning = "ربنا لا تؤاخذنا إن نسينا أو أخطأنا ربنا ولا تحمل علينا إصراً كما حملته على الذين من قبلنا... واعف عنا واغفر لنا وارحمنا أنت مولانا فانصرنا على القوم الكافرين.",
        source = "سورة البقرة 286 (هدية المعراج)",
        virtue = "من الهدايا العظيمة التي أعطاها الله لنبيه ﷺ في ليلة الإسراء والمعراج."
    ),
    "y_mevlid_kandili" to DuaTranslation(
        title = "صلاة طب القلوب ودعاء المولد النبوي الشريف",
        subCategory = "ربيع الأول والمولد",
        turkish = "اللَّهُمَّ صَلِّ عَلَى سَيِّدِنَا مُحَمَّدٍ طِبِّ الْقُلُوبِ وَدَوَائِهَا...",
        meaning = "اللهم صل على سيدنا محمد طب القلوب ودوائها، وعافية الأبدان وشفائها، ونور الأبصار وضيائها، وعلى آله وصحبه وسلم.",
        source = "صلاة طب القلوب (شفاء)",
        virtue = "تقرأ في ليلة المولد النبوي الشريف وفي كل وقت للشفاء وزيادة المحبة والنور."
    ),
    "y_hicri_yilbasi_asure" to DuaTranslation(
        title = "دعاء أول السنة الهجرية ويوم عاشوراء",
        subCategory = "شهر محرم وعاشوراء",
        turkish = "اللَّهُمَّ أَنْتَ الأَبَدِيُّ القَدِيمُ الأَوَّلُ ، وَهَذَا عَامٌ جَدِيدٌ...",
        meaning = "اللهم أنت الأبدي القديم الأول، وهذا عام جديد أسألك فيه العصمة من الشيطان وأوليائه، والعون على هذه النفس الأمارة بالسوء، والاشتغال بما يقربني إليك.",
        source = "دعاء مستهل العام الهجري",
        virtue = "يقرأ في غرة محرم ويوم عاشوراء طلباً للحفظ الإلهي والبركة طوال العام الجديد."
    ),
    "y_arefe_kurban" to DuaTranslation(
        title = "دعاء يوم عرفة وعيد الأضحى المبارك",
        subCategory = "ذي الحجة ويوم عرفة",
        turkish = "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ...",
        meaning = "لا إله إلا الله وحده لا شريك له، له الملك وله الحمد وهو على كل شيء قدير.",
        source = "رواه الترمذي (خير الدعاء دعاء يوم عرفة)",
        virtue = "أفضل ما دعا به النبي صلى الله عليه وسلم والنبيون من قبله في يوم عرفة."
    ),
    "d_sikinti_keder" to DuaTranslation(
        title = "دعاء تفريج الهم والغم والحزن وقضاء الدين",
        subCategory = "الحزن والهم",
        turkish = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْهَمِّ وَالْحَزَنِ ، وَأَعُوذُ بِكَ مِنَ الْعَجْزِ وَالْكَسَلِ...",
        meaning = "اللهم إني أعوذ بك من الهم والحزن، وأعوذ بك من العجز والكسل، وأعوذ بك من الجبن والبخل، وأعوذ بك من غلبة الدين وقهر الرجال.",
        source = "رواه البخاري وأبو داود",
        virtue = "دعاء جامع يزيل الهم ويفك الكرب ويقضي الدين ويشرح الصدر."
    ),
    "d_yunus_nebi" to DuaTranslation(
        title = "دعاء ذي النون (يونس عليه السلام) في بطن الحوت للنجاة",
        subCategory = "الشدة والفرج",
        turkish = "لَا إِلَهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ",
        meaning = "لا إله إلا أنت سبحانك إني كنت من الظالمين.",
        source = "سورة الأنبياء 87؛ الترمذي",
        virtue = "ما دعا بها رجل مسلم في كرب أو ضيق إلا فرج الله عنه واستجاب له."
    ),
    "d_sifa_hastalik" to DuaTranslation(
        title = "دعاء الشفاء وعيادة المريض والرقى",
        subCategory = "المرض والشفاء",
        turkish = "اللَّهُمَّ رَبَّ النَّاسِ أَذْهِبِ الْبَاسَ ، اشْفِ أَنْتَ الشَّافِي...",
        meaning = "اللهم رب الناس أذهب الباس، اشف أنت الشافي، لا شفاء إلا شفاؤك، شفاءً لا يغادر سقماً.",
        source = "رواه البخاري ومسلم",
        virtue = "يضع يده اليمنى على موضع الألم ويدعو به 7 مرات بيقين تام."
    ),
    "d_nazar_korunma" to DuaTranslation(
        title = "دعاء الحفظ من العين والحسد والشرور",
        subCategory = "الحفظ والشفاء",
        turkish = "أُعِيذُكُمْ بِكَلِمَاتِ اللَّهِ التَّامَّةِ مِنْ كُلِّ شَيْطَانٍ وَهَامَّةٍ...",
        meaning = "أعيذكما بكلمات الله التامة من كل شيطان وهامة، ومن كل عين لامة.",
        source = "رواه البخاري",
        virtue = "كان النبي ﷺ يعوذ به الحسن والحسين من كل عين حاسدة وشيطان."
    ),
    "d_borc_rizik" to DuaTranslation(
        title = "دعاء قضاء الدين وسعة الرزق والبركة",
        subCategory = "الدين والمعيشة",
        turkish = "اللَّهُمَّ اكْفِنِي بِحَلَالِكَ عَنْ حَرَامِكَ ، وَأَغْنِنِي بِفَضْلِكَ عَمَّنْ سِوَاكَ",
        meaning = "اللهم اكفني بحلالك عن حرامك، وأغنني بفضلك عمن سواك.",
        source = "رواه الترمذي",
        virtue = "قال علي رضي الله عنه: لو كان عليك مثل جبل دين لأداه الله عنك بهذا الدعاء."
    ),
    "d_yolculuk_sefer" to DuaTranslation(
        title = "دعاء السفر والركوب والتيسير",
        subCategory = "السفر",
        turkish = "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ...",
        meaning = "سبحان الذي سخر لنا هذا وما كنا له مقرنين وإنا إلى ربنا لمنقلبون. اللهم إنا نسألك في سفرنا هذا البر والتقوى.",
        source = "سورة الزخرف 13-14؛ رواه مسلم",
        virtue = "يقال عند ركوب أي وسيلة نقل والشروع في السفر للأمان والحفظ."
    ),
    "d_zihin_imtihan" to DuaTranslation(
        title = "دعاء التيسير وزيادة الفهم والامتحان",
        subCategory = "العلم والامتحان",
        turkish = "رَبِّ اشْرَحْ لِي صَدْرِي وَيَسِّرْ لِي أَمْرِي وَاحْلُلْ عُقْدَةً مِنْ لِسَانِي...",
        meaning = "رب اشرح لي صدري ويسر لي أمري واحلل عقدة من لساني يفقهوا قولي. اللهم لا سهل إلا ما جعلته سهلاً وأنت تجعل الحزن إذا شئت سهلاً.",
        source = "سورة طه 25-28؛ ابن حبان",
        virtue = "يقرأ قبل الامتحانات والمذاكرة والخطابة لانشراح الصدر وتيسير الفهم."
    ),
    "d_yagmur_ve_gok" to DuaTranslation(
        title = "دعاء نزول المطر والبرق وسماع الرعد",
        subCategory = "الظواهر الطبيعية",
        turkish = "اللَّهُمَّ صَيِّبًا نَافِعًا ، سُبْحَانَ الَّذِي يُسَبِّحُ الرَّعْدُ بِحَمْدِهِ...",
        meaning = "اللهم صيباً نافعاً. سبحان الذي يسبح الرعد بحمده والملائكة من خيفته.",
        source = "رواه البخاري والموطأ",
        virtue = "وقت نزول المطر من الأوقات المباركة التي تفتح فيها أبواب السماء وتستجاب الدعوات."
    ),
    "d_istihare" to DuaTranslation(
        title = "دعاء الاستخارة وطلب الخير من الله",
        subCategory = "القرار والخير",
        turkish = "اللَّهُمَّ إِنِّي أَسْتَخِيرُكَ بِعِلْمِكَ ، وَأَسْتَقْدِرُكَ بِقُدْرَتِكَ...",
        meaning = "اللهم إني أستخيرك بعلمك وأستقدرك بقدرتك وأسألك من فضلك العظيم، فإنك تقدر ولا أقدر وتعلم ولا أعلم وأنت علام الغيوب.",
        source = "رواه البخاري",
        virtue = "يصلي ركعتين ثم يدعو به قبل اتخاذ القرارات المصيرية في الزواج والعمل والسفر."
    ),
    "d_ana_baba" to DuaTranslation(
        title = "دعاء الوالدين والأسرة من القرآن الكريم",
        subCategory = "الأسرة والوالدان",
        turkish = "رَبَّنَا اغْفِرْ لِي وَلِوَالِدَيَّ وَلِلْمُؤْمِنِينَ يَوْمَ يَقُومُ الْحِسَابُ...",
        meaning = "ربنا اغفر لي ولوالدي وللمؤمنين يوم يقوم الحساب. رب ارحمهما كما ربياني صغيراً.",
        source = "سورة إبراهيم 41؛ سورة الإسراء 24",
        virtue = "دعاء قرآني مبارك أمرنا بالدعاء به للوالدين في كل صلاة وحين."
    )
)

val indonesianDuaTranslations: Map<String, DuaTranslation> = mapOf(
    "g_seyyidul_istigfar" to DuaTranslation(
        title = "Sayyidul Istighfar (Penghulu Segala Istighfar)",
        subCategory = "Taubat & Istighfar",
        turkish = "Allahumma Anta Rabbi la ilaha illa Anta, khalaqtani wa ana 'abduka...",
        meaning = "Ya Allah, Engkaulah Tuhanku, tiada Tuhan selain Engkau. Engkaulah yang menciptakanku dan aku adalah hamba-Mu. Aku senantiasa setia pada perjanjian dan janji-Mu semampuku. Aku berlindung kepada-Mu dari keburukan yang telah kuperbuat. Aku mengakui segala nikmat-Mu kepadaku dan aku mengakui dosaku, maka ampunilah aku; sesungguhnya tiada yang mengampuni dosa selain Engkau.",
        source = "HR. Bukhari & Tirmidzi",
        virtue = "Siapa yang membacanya dengan keyakinan di waktu pagi lalu meninggal sebelum petang, atau di waktu petang lalu meninggal sebelum pagi, maka ia termasuk penghuni surga."
    ),
    "g_istigfar_genel" to DuaTranslation(
        title = "Doa Istighfar & Taubat Harian",
        subCategory = "Taubat & Istighfar",
        turkish = "Astaghfirullahal-'Azhim alladzi la ilaha illa huwal-Hayyul-Qayyum wa atubu ilaih.",
        meaning = "Aku memohon ampunan kepada Allah Yang Maha Agung, tiada Tuhan selain Dia Yang Maha Hidup lagi Maha Mengurus segala makhluk, dan aku bertaubat kepada-Nya.",
        source = "HR. Abu Daud & Tirmidzi",
        virtue = "Barangsiapa membaca istighfar ini 3 atau 100 kali sehari, dosa-dosanya diampuni meski ia pernah lari dari medan perang."
    ),
    "d_nuh_istigfar" to DuaTranslation(
        title = "Istighfar untuk Kelimpahan Rezeki & Keturunan (Nabi Nuh)",
        subCategory = "Taubat & Istighfar",
        turkish = "Faqultustaghfiru Rabbakum innahu kana Ghaffara...",
        meaning = "Maka aku berkata: 'Mohonlah ampun kepada Tuhanmu, sesungguhnya Dia Maha Pengampun. Niscaya Dia akan menurunkan hujan yang lebat kepadamu dan melipatgandakan harta dan anak-anakmu serta mengadakan kebun-kebun dan sungai-sungai bagimu.'",
        source = "QS. Nuh: 10-12",
        virtue = "Hasan Al-Basri menganjurkan memperbanyak istighfar dengan ayat ini untuk mengatasi kemiskinan, paceklik, dan mendambakan keturunan."
    ),
    "g_uyanis" to DuaTranslation(
        title = "Doa Bangun Tidur & Rasa Syukur",
        subCategory = "Pagi & Bangun Tidur",
        turkish = "Alhamdulillahilladzi ahyana ba'da ma amatana wa ilaihin-nusyur.",
        meaning = "Segala puji bagi Allah yang telah menghidupkan kami kembali setelah mematikan kami, dan hanya kepada-Nya kami dibangkitkan.",
        source = "HR. Bukhari & Muslim",
        virtue = "Sunnah Rasulullah saw untuk memulai pagi hari dengan rasa syukur atas anugerah kehidupan yang baru."
    ),
    "g_sabah_korunma" to DuaTranslation(
        title = "Doa Perlindungan Pagi dari Segala Marabahaya",
        subCategory = "Dzikir Pagi",
        turkish = "Bismillahilladzi la yadhurru ma'asmihi syai'un fil-ardhi wa la fis-sama'i wa Huwas-Sami'ul-'Alim.",
        meaning = "Dengan nama Allah yang bersama nama-Nya tidak ada sesuatu pun di bumi maupun di langit yang dapat mendatangkan celaka, dan Dia Maha Mendengar lagi Maha Mengetahui.",
        source = "HR. Abu Daud & Tirmidzi",
        virtue = "Barangsiapa membacanya 3 kali pada pagi dan sore hari, niscaya tiada marabahaya mendadak yang dapat mencelakakannya."
    ),
    "g_evden_cikis" to DuaTranslation(
        title = "Doa Keluar Rumah (Tawakal kepada Allah)",
        subCategory = "Kehidupan Sehari-hari",
        turkish = "Bismillahi tawakkaltu 'alallah, la hawla wa la quwwata illa billah.",
        meaning = "Dengan nama Allah, aku bertawakal kepada Allah; tiada daya dan kekuatan melainkan dengan pertolongan Allah.",
        source = "HR. Abu Daud & Tirmidzi",
        virtue = "Malaikat akan berseru: 'Engkau telah diberi petunjuk, dicukupi, dan dilindungi dari godaan setan.'"
    ),
    "g_eve_giris" to DuaTranslation(
        title = "Doa Masuk Rumah (Keberkahan & Salam)",
        subCategory = "Kehidupan Sehari-hari",
        turkish = "Allahumma inni as'aluka khairal-mawlaji wa khairal-makhraj...",
        meaning = "Ya Allah, aku memohon kepada-Mu sebaik-baik tempat masuk dan sebaik-baik tempat keluar. Dengan nama Allah kami masuk dan dengan nama Allah kami keluar, serta kepada Allah Tuhan kami, kami bertawakal.",
        source = "HR. Abu Daud",
        virtue = "Membaca doa dan salam saat masuk rumah mengusir setan dan mendatangkan limpahan berkah."
    ),
    "g_abdest_sonu" to DuaTranslation(
        title = "Doa Setelah Wudhu (Syahadat & Kesucian)",
        subCategory = "Ibadah & Bersuci",
        turkish = "Asyhadu alla ilaha illallahu wahdahu la syarika lah...",
        meaning = "Aku bersaksi tiada Tuhan selain Allah Yang Maha Esa, tiada sekutu bagi-Nya, dan aku bersaksi bahwa Muhammad adalah hamba dan utusan-Nya. Ya Allah, jadikanlah aku termasuk orang yang bertaubat dan menyucikan diri.",
        source = "HR. Muslim & Tirmidzi",
        virtue = "Dibukakan baginya delapan pintu surga dan ia dipersilakan masuk dari pintu mana saja yang ia kehendaki."
    ),
    "g_ezan_duasi" to DuaTranslation(
        title = "Doa Setelah Adzan (Al-Wasilah)",
        subCategory = "Adzan & Shalat",
        turkish = "Allahumma Rabba hadzihid-da'watit-tammah wash-shalatil-qa'imah...",
        meaning = "Ya Allah, Tuhan Pemilik seruan yang sempurna ini dan shalat yang ditegakkan, anugerahkanlah kepada Nabi Muhammad wasilah dan keutamaan, serta bangkitkanlah beliau pada tempat terpuji (Maqam Mahmud) yang telah Engkau janjikan.",
        source = "HR. Bukhari",
        virtue = "Wajib baginya syafaat Rasulullah saw pada hari kiamat bagi yang mengamalkan doa ini sesudah adzan."
    ),
    "g_camiye_giris" to DuaTranslation(
        title = "Doa Masuk Masjid",
        subCategory = "Masjid & Shalat",
        turkish = "Allahummaftah li abwaba rahmatik.",
        meaning = "Ya Allah, bukakanlah untukku pintu-pintu rahmat-Mu.",
        source = "HR. Muslim",
        virtue = "Melangkah masuk dengan kaki kanan; saat keluar melangkah dengan kaki kiri sembari memohon karunia-Nya."
    ),
    "g_yemek_basi_sonu" to DuaTranslation(
        title = "Doa Sesudah Makan (Syukur)",
        subCategory = "Makanan & Syukur",
        turkish = "Alhamdulillahilladzi ath'amana wa saqana wa ja'alana muslimin.",
        meaning = "Segala puji bagi Allah yang telah memberi kami makan dan minum serta menjadikan kami orang-orang yang berserah diri (Muslim).",
        source = "HR. Abu Daud & Tirmidzi",
        virtue = "Mulai makan dengan bismillah, dan akhiri dengan doa syukur ini agar makanan berberkah."
    ),
    "g_elbise_giyme" to DuaTranslation(
        title = "Doa Mengenakan Pakaian Baru",
        subCategory = "Kehidupan Sehari-hari",
        turkish = "Alhamdulillahilladzi kasani hadzats-tsawba wa razaqanihi min ghairi hawlin minni wa la quwwah.",
        meaning = "Segala puji bagi Allah yang telah memakaikan pakaian ini kepadaku dan mengaruniakannya tanpa daya dan upaya dariku.",
        source = "HR. Abu Daud & Tirmidzi",
        virtue = "Diampuni dosa-dosanya yang telah lalu bagi orang yang membaca doa ini saat berpakaian."
    ),
    "g_uyku_oncesi" to DuaTranslation(
        title = "Doa Sebelum Tidur (Perlindungan Malam)",
        subCategory = "Malam & Tidur",
        turkish = "Bismika Rabbi wadha'tu janbi wa bika arfa'uh...",
        meaning = "Dengan nama-Mu ya Tuhanku, aku meletakkan lambungku dan dengan pertolongan-Mu aku mengangkatnya. Jika Engkau menahan jiwaku, rahmatilah ia; dan jika Engkau membiarkannya hidup, peliharalah ia sebagaimana Engkau menjaga hamba-hamba-Mu yang shalih.",
        source = "HR. Bukhari & Muslim",
        virtue = "Sunnah berwudhu, berbaring miring ke kanan, dan membaca doa ini beserta surat Al-Ikhlas, Al-Falaq, dan An-Nas."
    ),
    "a_hilal_duasi" to DuaTranslation(
        title = "Doa Melihat Hilal (Awal Bulan Hijriah)",
        subCategory = "Awal Bulan Hijriah",
        turkish = "Allahumma ahillahu 'alaina bil-yumni wal-iman was-salamati wal-Islam...",
        meaning = "Ya Allah, tampakkanlah bulan sabit itu kepada kami dengan keberkahan, keimanan, keselamatan, dan Islam! Tuhanku dan Tuhanmu adalah Allah.",
        source = "HR. Tirmidzi & Ad-Darimi",
        virtue = "Dibaca pada awal setiap bulan Hijriah memohon ketenteraman dan keberkahan sepanjang bulan."
    ),
    "a_eyyam_biyz" to DuaTranslation(
        title = "Doa Puasa Ayyamul Bidh (Hari-Hari Purnama)",
        subCategory = "Puasa Sunnah Bulanan",
        turkish = "Allahumma inni as'alukas-sabata fil-amr, wal-'azimata 'alar-rusyd...",
        meaning = "Ya Allah, aku memohon keteguhan dalam urusan agama, tekad kuat di atas petunjuk, serta amalan-amalan yang mendatangkan rahmat dan ampunan-Mu.",
        source = "HR. Tirmidzi & An-Nasa'i",
        virtue = "Disunnahkan berpuasa pada tanggal 13, 14, dan 15 setiap bulan Hijriah diiringi doa ini."
    ),
    "a_cuma_icabet" to DuaTranslation(
        title = "Doa Waktu Mustajab Hari Jumat",
        subCategory = "Hari Jumat Berkah",
        turkish = "Allahumma shalli 'ala Muhammadin wa 'ala ali Muhammad...",
        meaning = "Ya Allah, limpahkanlah shalawat kepada Nabi Muhammad dan keluarga beliau. Ya Allah, aku memohon segala kebaikan yang dipohonkan Nabi-Mu, dan berlindung dari segala keburukan yang dimintakan perlindungan oleh Nabi-Mu.",
        source = "HR. Bukhari & Tirmidzi",
        virtue = "Pada hari Jumat ada waktu mustajab di mana doa tidak tertolak, khususnya antara waktu Ashar dan Maghrib."
    ),
    "a_ay_basi_istighfar" to DuaTranslation(
        title = "Doa Muhasabah Bulanan & Istighfar Al-Qur'an",
        subCategory = "Muhasabah Bulanan",
        turkish = "Rabbanaghfir lana dzunubana wa israfana fi amrina...",
        meaning = "Ya Tuhan kami, ampunilah dosa-dosa kami dan tindakan-tindakan kami yang berlebih-lebihan dalam urusan kami, tetapkanlah pendirian kami dan tolonglah kami menghadapi orang-orang kafir.",
        source = "QS. Ali 'Imran: 147",
        virtue = "Dibaca untuk bertaubat atas kelalaian bulan lalu dan mengawali lembaran baru dengan hati bersih."
    ),
    "y_kadir_gecesi" to DuaTranslation(
        title = "Doa Malam Lailatul Qadar (Memohon Pengampunan)",
        subCategory = "Ramadhan & Lailatul Qadar",
        turkish = "Allahumma innaka 'Afuwwun tuhibbul-'afwa fa'fu 'anni.",
        meaning = "Ya Allah, sesungguhnya Engkau Maha Pemaaf dan mencintai permaafan, maka maafkanlah dan ampunilah aku.",
        source = "HR. Tirmidzi & Ibnu Majah",
        virtue = "Diajarkan langsung oleh Rasulullah saw kepada Sayyidah Aisyah ra saat beliau menanyakan doa di malam Lailatul Qadar."
    ),
    "y_berat_kandili" to DuaTranslation(
        title = "Doa Malam Nisfu Sya'ban (Pengampunan & Takdir)",
        subCategory = "Bulan Sya'ban",
        turkish = "Allahumma ya Dzal-Manni wa la yumannu 'alaik, ya Dzal-Jalali wal-Ikram...",
        meaning = "Ya Allah, Pemilik anugerah dan tiada yang dapat memberi anugerah kepada-Mu... Jika Engkau mencatatku celaka atau sempit rezeki, hapuslah dan catatlah aku sebagai orang yang berbahagia, lapang rezeki, dan diberi taufik.",
        source = "Musannaf Ibnu Abi Syaibah",
        virtue = "Sangat dianjurkan dibaca dengan khusyuk pada malam pertengahan bulan Sya'ban."
    ),
    "y_regaib_ve_ucaylar" to DuaTranslation(
        title = "Doa Memasuki Tiga Bulan Mulia (Rajab, Sya'ban, Ramadhan)",
        subCategory = "Bulan Rajab & Tiga Bulan",
        turkish = "Allahumma barik lana fi Rajaba wa Sya'ban, wa ballighna Ramadhan.",
        meaning = "Ya Allah, berkahilah kami di bulan Rajab dan Sya'ban, dan pertemukanlah kami dengan bulan Ramadhan dalam keadaan sehat dan iman.",
        source = "HR. Ahmad & At-Thabrani",
        virtue = "Doa utama menyambut musim ibadah tiga bulan suci yang penuh kelimpahan rahmat."
    ),
    "y_mirac_kandili" to DuaTranslation(
        title = "Doa Malam Isra Mi'raj (Hadiah Akhir Surat Al-Baqarah)",
        subCategory = "Rajab & Isra Mi'raj",
        turkish = "Rabbana la tu'akhidzna in nasina aw akhtha'na... Wa'fu 'anna waghfir lana warhamna Anta mawlana...",
        meaning = "Ya Tuhan kami, janganlah Engkau hukum kami jika kami lupa atau tersalah... Maafkanlah kami, ampunilah kami, dan rahmatilah kami. Engkaulah Pelindung kami, maka tolonglah kami menghadapi kaum yang ingkar.",
        source = "QS. Al-Baqarah: 286",
        virtue = "Salah satu dari tiga hadiah agung yang diturunkan langsung kepada Rasulullah saw pada malam Isra Mi'raj."
    ),
    "y_mevlid_kandili" to DuaTranslation(
        title = "Shalawat Tibbil Qulub & Doa Maulid Nabi",
        subCategory = "Rabi'ul Awwal & Maulid",
        turkish = "Allahumma shalli 'ala sayyidina Muhammadin thibbil-qulubi wa dawa'iha...",
        meaning = "Ya Allah, limpahkanlah rahmat kepada junjungan kami Nabi Muhammad sebagai obat hati dan penyembuhnya, penyehat badan dan kesembuhannya, serta cahaya mata dan sinarnya, beserta keluarga dan para sahabatnya.",
        source = "Shalawat Tibbil Qulub (Syifa)",
        virtue = "Dibaca pada malam kelahiran Nabi dan keseharian untuk menentramkan hati dan menumbuhkan mahabbah."
    ),
    "y_hicri_yilbasi_asure" to DuaTranslation(
        title = "Doa Awal Tahun Baru Hijriah & Hari Asyura",
        subCategory = "Bulan Muharram & Asyura",
        turkish = "Allahumma Antal-Abadiyyul-Qadimul-Awwal, wa hadza 'amun jadid...",
        meaning = "Ya Allah, Engkaulah Dzat Yang Abadi, Maha Terdahulu, dan Yang Pertama. Ini adalah tahun baru, aku memohon perlindungan dari setan, pertolongan atas nafsu angkara, dan kesibukan dengan amalan yang mendekatkanku kepada-Mu.",
        source = "Doa Awal Tahun Hijriah",
        virtue = "Dibaca pada 1 Muharram dan hari Asyura untuk memohon perlindungan dan kelimpahan taufik setahun penuh."
    ),
    "y_arefe_kurban" to DuaTranslation(
        title = "Doa Hari Arafah & Hari Raya Idul Adha",
        subCategory = "Dzulhijjah & Arafah",
        turkish = "La ilaha illallahu wahdahu la syarika lah, lahul-mulku wa lahul-hamdu wa Huwa 'ala kulli syai'in qadir.",
        meaning = "Tiada Tuhan selain Allah Yang Maha Esa, tiada sekutu bagi-Nya. Bagi-Nya segala kerajaan dan pujian, dan Dia Maha Kuasa atas segala sesuatu.",
        source = "HR. Tirmidzi 122",
        virtue = "\"Sebaik-baik doa adalah doa pada hari Arafah...\" Membaca tahlil ini mendatangkan ampunan dosa besar."
    ),
    "d_sikinti_keder" to DuaTranslation(
        title = "Doa Menghilangkan Kesedihan, Beban Hutang & Kegelisahan",
        subCategory = "Kesedihan & Kegundahan",
        turkish = "Allahumma inni a'udzu bika minal-hammi wal-hazan, wa a'udzu bika minal-'ajzi wal-kasal...",
        meaning = "Ya Allah, aku berlindung kepada-Mu dari rasa gundah dan sedih, dari kelemahan dan kemalasan, dari sifat pengecut dan kikir, serta dari lilitan hutang dan penindasan orang.",
        source = "HR. Bukhari & Abu Daud",
        virtue = "Sangat dianjurkan dibaca pagi dan petang saat hati gundah atau terbebani kesulitan ekonomi."
    ),
    "d_yunus_nebi" to DuaTranslation(
        title = "Doa Nabi Yunus as (Doa Keselamatan dari Kegelapan)",
        subCategory = "Krisis & Pertolongan",
        turkish = "La ilaha illa Anta subhanaka inni kuntu minazh-zhalimin.",
        meaning = "Tidak ada Tuhan selain Engkau. Maha Suci Engkau, sungguh aku termasuk orang-orang yang berbuat zhalim.",
        source = "QS. Al-Anbiya: 87; Tirmidzi",
        virtue = "\"Tiada seorang Muslim yang berdoa dengannya dalam kesulitan apa pun melainkan Allah pasti mengabulkannya.\""
    ),
    "d_sifa_hastalik" to DuaTranslation(
        title = "Doa Kesembuhan Penyakit & Menjenguk Orang Sakit",
        subCategory = "Penyakit & Kesembuhan",
        turkish = "Allahumma Rabban-nasi adzhibil-ba'sa, isyfi Antasy-Syafi...",
        meaning = "Ya Allah, Tuhan seluruh manusia, hilangkanlah penyakit ini dan berilah kesembuhan! Engkaulah Dzat Maha Penyembuh, tiada kesembuhan selain kesembuhan-Mu, kesembuhan yang tidak meninggalkan rasa sakit.",
        source = "HR. Bukhari & Muslim",
        virtue = "Letakkan tangan kanan di tempat yang sakit lalu baca doa ini sebanyak 7 kali dengan keyakinan penuh."
    ),
    "d_nazar_korunma" to DuaTranslation(
        title = "Doa Perlindungan dari Mata Jahat (Ain) & Bahaya",
        subCategory = "Perlindungan & Syifa",
        turkish = "U'idzukum bi-kalimatillahit-tammati min kulli syaithanin wa hammatin wa min kulli 'ainin lammah.",
        meaning = "Aku memohon perlindungan untuk kalian dengan kalimat-kalimat Allah yang sempurna dari setiap setan, binatang berbisa, dan dari setiap mata dengki yang mencelakakan.",
        source = "HR. Bukhari, Anbiya 10",
        virtue = "Nabi saw senantiasa membacakan doa ini untuk melindungi kedua cucunya, Hasan dan Husain."
    ),
    "d_borc_rizik" to DuaTranslation(
        title = "Doa Pelunas Hutang & Kelapangan Rezeki",
        subCategory = "Hutang & Penghidupan",
        turkish = "Allahummakfini bi-halalika 'an haramik, wa aghnini bi-fadhlika 'amman siwak.",
        meaning = "Ya Allah, cukupkanlah aku dengan rezeki yang halal dari-Mu sehingga terhindar dari yang haram, dan kayakanlah aku dengan karunia-Mu dari selain-Mu.",
        source = "HR. Tirmidzi 111",
        virtue = "Sayyidina Ali ra berkata: 'Meskipun hutangmu sebesar Gunung Sebir, Allah akan melunasinya melalui doa ini.'"
    ),
    "d_yolculuk_sefer" to DuaTranslation(
        title = "Doa Perjalanan & Berkendara",
        subCategory = "Perjalanan",
        turkish = "Subhanalladzi sakhkhara lana hadza wa ma kunna lahu muqrinin...",
        meaning = "Maha Suci Allah yang telah menundukkan kendaraan ini bagi kami padahal kami sebelumnya tidak mampu menguasainya, dan sesungguhnya kepada Tuhan kamilah kami akan kembali. Ya Allah, kami memohon kebaikan dan takwa dalam perjalanan ini.",
        source = "QS. Az-Zukhruf: 13-14; Muslim",
        virtue = "Dibaca saat menaiki kendaraan atau mengawali perjalanan untuk keselamatan dan perlindungan Allah."
    ),
    "d_zihin_imtihan" to DuaTranslation(
        title = "Doa Ujian, Ketajaman Pikiran & Kemudahan Urusan",
        subCategory = "Ilmu & Ujian",
        turkish = "Rabbisyrah li shadri wa yassir li amri wahlul 'uqdatan min lisani...",
        meaning = "Ya Tuhanku, lapangkanlah dadaku, mudahkanlah urusanku, dan lepaskanlah kekakuan dari lidahku supaya mereka mengerti perkataanku. Ya Allah, tiada kemudahan kecuali apa yang Engkau jadikan mudah.",
        source = "QS. Thaha: 25-28; Ibnu Hibban",
        virtue = "Dibaca sebelum ujian, belajar, atau berbicara di hadapan khalayak agar tenang dan lancar."
    ),
    "d_yagmur_ve_gok" to DuaTranslation(
        title = "Doa Saat Turun Hujan & Petir",
        subCategory = "Fenomena Alam",
        turkish = "Allahumma sayyiban nafi'an. Subhanalladzi yusabbihur-ra'du bi-hamdihi wal-mala'ikatu min khifatih.",
        meaning = "Ya Allah, jadikanlah ini hujan yang membawa manfaat. Maha Suci Dzat yang guruh bertasbih dengan memuji-Nya dan malaikat bertasbih karena takut kepada-Nya.",
        source = "HR. Bukhari & Malik",
        virtue = "Waktu hujan turun merupakan saat mustajab terbukanya pintu rahmat dan dikabulkannya doa."
    ),
    "d_istihare" to DuaTranslation(
        title = "Doa Istikharah (Memohon Petunjuk Pilihan Terbaik)",
        subCategory = "Keputusan & Kebaikan",
        turkish = "Allahumma inni astakhiruka bi-'ilmika wa astaqdiruka bi-qudratika...",
        meaning = "Ya Allah, aku memohon petunjuk kebaikan kepada-Mu dengan ilmu-Mu, memohon kekuatan dengan kekuasaan-Mu, dan memohon anugerah-Mu yang agung. Karena Engkau Maha Kuasa sedangkan aku tidak berdaya, Engkau Maha Mengetahui sedangkan aku tidak mengetahui.",
        source = "HR. Bukhari",
        virtue = "Dibaca sesudah shalat sunnah dua rakaat sebelum mengambil keputusan penting dalam hidup."
    ),
    "d_ana_baba" to DuaTranslation(
        title = "Doa untuk Orang Tua & Keluarga dari Al-Qur'an",
        subCategory = "Keluarga & Orang Tua",
        turkish = "Rabbanaghfir li wa li-walidayya wa lil-mu'minina yawma yaqumul-hisab...",
        meaning = "Ya Tuhan kami, ampunilah aku, kedua ibu bapakku, dan orang-orang mukmin pada hari terjadinya hisab. Ya Tuhanku, sayangilah mereka berdua sebagaimana mereka telah mendidikku di waktu kecil.",
        source = "QS. Ibrahim: 41; QS. Al-Isra: 24",
        virtue = "Doa utama yang senantiasa dipanjatkan pada tasyahud akhir setiap shalat dan sepanjang waktu untuk orang tua."
    )
)

val urduDuaTranslations: Map<String, DuaTranslation> = mapOf(
    "g_seyyidul_istigfar" to DuaTranslation(
        title = "سید الاستغفار (بخشش و مغفرت کی سب سے بڑی دعا)",
        subCategory = "توبہ و استغفار",
        turkish = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ ، خَلَقْتَنِي وَأَنَا عَبْدُكَ...",
        meaning = "اے اللہ! تو میرا رب ہے، تیرے سوا کوئی معبود نہیں، تو نے مجھے پیدا کیا اور میں تیرا بندہ ہوں، اور میں اپنی بساط کے مطابق تیرے عہد اور وعدے پر قائم ہوں۔ میں اپنے کیے کے شر سے تیری پناہ مانگتا ہوں، اپنے اوپر تیری نعمتوں کا اعتراف کرتا ہوں اور اپنے گناہوں کا اقرار کرتا ہوں، پس مجھے بخش دے، کیونکہ تیرے سوا کوئی گناہوں کو نہیں بخش سکتا۔",
        source = "بخاری، الدعوات 2؛ ترمذی 15",
        virtue = "جو شخص صبح کے وقت یقین کے ساتھ یہ پڑھے اور شام سے پہلے وفات پا جائے تو وہ جنتی ہے، اور اگر شام کو پڑھے اور صبح سے پہلے وفات پا جائے تو وہ بھی جنتی ہے (بخاری)۔"
    ),
    "g_istigfar_genel" to DuaTranslation(
        title = "روزمرہ استغفار اور توبہ کی دعا",
        subCategory = "توبہ و استغفار",
        turkish = "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ الَّذِي لَا إِلَهَ إِلَّا هُوَ الْحَيَّ الْقَيُّومَ وَأَتُوبُ إِلَيْهِ",
        meaning = "میں اللہ عظیم سے بخشش طلب کرتا ہوں جس کے سوا کوئی معبود نہیں، جو ہمیشہ زندہ اور سب کو قائم رکھنے والا ہے، اور میں اس کی بارگاہ میں توبہ کرتا ہوں۔",
        source = "ابو داؤد 26؛ ترمذی 118",
        virtue = "جو شخص روزانہ 3 یا 100 مرتبہ یہ استغفار پڑھے، اس کے گناہ معاف کر دیے جاتے ہیں اگرچہ وہ میدان جنگ سے بھاگا ہو۔"
    ),
    "d_nuh_istigfar" to DuaTranslation(
        title = "رزق، مال اور اولاد کی برکت کے لیے استغفار (حضرت نوحؑ)",
        subCategory = "توبہ و استغفار",
        turkish = "فَقُلْتُ اسْتَغْفِرُوا رَبَّكُمْ إِنَّهُ كَانَ غَفَّارًا...",
        meaning = "پس میں نے کہا: اپنے رب سے بخشش مانگو، بے شک وہ بڑا بخشنے والا ہے۔ وہ تم پر آسمان سے خوب بارشیں برسائے گا اور مال اور بیٹوں کے ساتھ تمہاری مدد فرمائے گا اور تمہارے لیے باغات اور نہریں بنا دے گا۔",
        source = "سورة نوح، آیات 10-12",
        virtue = "حضرت حسن بصری نے قحط، غربت، بے اولادی اور پریشانیوں کے ازالے کے لیے کثرت استغفار کی تلقین فرمائی۔"
    ),
    "g_uyanis" to DuaTranslation(
        title = "نیند سے بیدار ہونے پر شکر کی مسنون دعا",
        subCategory = "صبح اور بیداری",
        turkish = "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ",
        meaning = "تمام تعریفیں اللہ ہی کے لیے ہیں جس نے ہمیں مارنے (سلانے) کے بعد دوبارہ زندگی بخشی، اور اسی کی طرف سب کو اٹھ کر جانا ہے۔",
        source = "بخاری 7؛ مسلم 59",
        virtue = "نئی زندگی کی نعمت پر اللہ کا شکر ادا کرتے ہوئے دن کا آغاز کرنا سنت مبارکہ ہے۔"
    ),
    "g_sabah_korunma" to DuaTranslation(
        title = "صبح کے وقت ہر قسم کی بلا و آفت سے حفاظت کی دعا",
        subCategory = "صبح کے اذکار",
        turkish = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
        meaning = "اللہ کے نام کے ساتھ جس کے نام کی برکت سے زمین اور آسمان کی کوئی چیز نقصان نہیں پہنچا سکتی، اور وہ خوب سننے والا، سب کچھ جاننے والا ہے۔",
        source = "ابو داؤد 101؛ ترمذی 13",
        virtue = "جو شخص صبح اور شام 3، 3 مرتبہ پڑھے، اسے کوئی اچانک مصیبت یا بلا نقصان نہیں پہنچا سکتی۔"
    ),
    "g_evden_cikis" to DuaTranslation(
        title = "گھر سے نکلتے وقت توکل کی مسنون دعا",
        subCategory = "روزمرہ زندگی",
        turkish = "بِسْمِ اللَّهِ تَوَكَّلْتُ عَلَى اللَّهِ ، لاَ حَوْلَ وَلاَ قُوَّةَ إِلاَّ بِاللَّهِ",
        meaning = "اللہ کے نام سے، میں نے اللہ پر بھروسہ کیا، گناہوں سے بچنے اور نیکی کرنے کی طاقت صرف اللہ ہی کی مدد سے ہے۔",
        source = "ابو داؤد 103؛ ترمذی 34",
        virtue = "فرشتے کہتے ہیں: تجھے سیدھی راہ دکھائی گئی، تیری کفایت کی گئی، تجھے محفوظ رکھا گیا اور شیطان تجھ سے دور ہو گیا۔"
    ),
    "g_eve_giris" to DuaTranslation(
        title = "گھر میں داخل ہوتے وقت خیر و برکت کی دعا",
        subCategory = "روزمرہ زندگی",
        turkish = "اللَّهُمَّ إِنِّي أَسْأَلُكَ خَيْرَ الْمَوْلِجِ وَخَيْرَ الْمَخْرَجِ...",
        meaning = "اے اللہ! میں تجھ سے اچھے داخلے اور اچھے خروج کا سوال کرتا ہوں، اللہ کے نام سے ہم داخل ہوئے اور اللہ کے نام سے نکلے اور اپنے رب پر ہم نے بھروسہ کیا۔",
        source = "ابو داؤد 103",
        virtue = "گھر میں داخل ہوتے وقت اللہ کا ذکر اور سلام کرنے سے شیطان داخل نہیں ہوتا اور گھر میں برکت نازل ہوتی ہے۔"
    ),
    "g_abdest_sonu" to DuaTranslation(
        title = "وضو کے بعد شہادت اور پاکیزگی کی دعا",
        subCategory = "عبادت اور طہارت",
        turkish = "أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِیکَ لَهُ...",
        meaning = "میں گواہی دیتا ہوں کہ اللہ کے سوا کوئی معبود نہیں، وہ اکیلا ہے اس کا کوئی شریک نہیں، اور میں گواہی دیتا ہوں کہ محمد ﷺ اس کے بندے اور رسول ہیں۔ اے اللہ! مجھے خوب توبہ کرنے والوں اور پاک صاف رہنے والوں میں شامل فرما۔",
        source = "مسلم 17؛ ترمذی 41",
        virtue = "کامل وضو کے بعد یہ دعا پڑھنے والے کے لیے جنت کے آٹھوں دروازے کھول دیے جاتے ہیں۔"
    ),
    "g_ezan_duasi" to DuaTranslation(
        title = "اذان کے بعد کی مسنون دعا (وسیلہ)",
        subCategory = "اذان اور نماز",
        turkish = "اللَّهُمَّ رَبَّ هَذِهِ الدَّعْوَةِ التَّامَّةِ وَالصَّلاَةِ الْقَائِمَةِ...",
        meaning = "اے اللہ! اس کامل پکار اور قائم ہونے والی نماز کے رب! ہمارے آقا حضرت محمد ﷺ کو وسیلہ اور فضیلت عطا فرما اور انہیں اس مقام محمود پر پہنچا جس کا تو نے ان سے وعدہ فرمایا ہے۔",
        source = "بخاری، اذان 8",
        virtue = "اذان کے بعد یہ دعا پڑھنے والے کے لیے قیامت کے دن نبی کریم ﷺ کی شفاعت واجب ہو جاتی ہے۔"
    ),
    "g_camiye_giris" to DuaTranslation(
        title = "مسجد میں داخل ہونے کی دعا",
        subCategory = "مسجد اور نماز",
        turkish = "اللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ",
        meaning = "اے اللہ! میرے لیے اپنی رحمت کے دروازے کھول دے۔",
        source = "مسلم 68",
        virtue = "دایاں پاؤں رکھ کر مسجد میں داخل ہوتے ہوئے یہ دعا پڑھی جاتی ہے اور نکلتے وقت بایاں پاؤں نکال کر فضل کی دعا کی جاتی ہے۔"
    ),
    "g_yemek_basi_sonu" to DuaTranslation(
        title = "کھانے کے بعد شکر گزاری کی دعا",
        subCategory = "کھانا اور شکر",
        turkish = "الْحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنَا وَسَقَانَا وَجَعَلَنَا مُسْلِمِينَ",
        meaning = "تمام تعریفیں اللہ کے لیے ہیں جس نے ہمیں کھلایا، پلایا اور ہمیں مسلمان بنایا۔",
        source = "ابو داؤد 52؛ ترمذی 55",
        virtue = "کھانے کا آغاز بسم اللہ سے اور اختتام اس پرشکر دعا کے ساتھ کرنا سنت نبوی ہے۔"
    ),
    "g_elbise_giyme" to DuaTranslation(
        title = "نیا لباس پہنتے وقت کی مسنون دعا",
        subCategory = "روزمرہ زندگی",
        turkish = "الْحَمْدُ لِلَّهِ الَّذِي كَسَانِي هَذَا الثَّوْبَ وَرَزَقَنِيهِ مِنْ غَيْرِ حَوْلٍ مِنِّي وَلَا قُوَّةٍ",
        meaning = "تمام تعریفیں اللہ کے لیے ہیں جس نے مجھے یہ لباس پہنایا اور میری کسی طاقت اور قوت کے بغیر مجھے یہ عطا کیا۔",
        source = "ابو داؤد 1؛ ترمذی 107",
        virtue = "لباس پہنتے وقت یہ دعا پڑھنے والے کے پچھلے صغیرہ گناہ معاف کر دیے جاتے ہیں۔"
    ),
    "g_uyku_oncesi" to DuaTranslation(
        title = "سوتے وقت کی مسنون دعا (رات کی حفاظت)",
        subCategory = "رات اور نیند",
        turkish = "بِاسْمِكَ رَبِّي وَضَعْتُ جَنْبِي وَبِكَ أَرْفَعُهُ...",
        meaning = "اے میرے رب! تیرے نام کے ساتھ میں نے اپنا پہلو رکھا اور تیرے ہی سہارے اٹھاؤں گا۔ اگر تو میری جان روک لے تو اس پر رحم فرما اور اگر چھوڑ دے تو اس کی حفاظت فرما جس طرح تو اپنے نیک بندوں کی حفاظت فرماتا ہے۔",
        source = "بخاری 13؛ مسلم 64",
        virtue = "باوضو دائیں کروٹ لیٹ کر یہ دعا اور تینوں قل پڑھ کر دم کرنا سنت نبوی ہے۔"
    ),
    "a_hilal_duasi" to DuaTranslation(
        title = "نیا چاند (ہلال) دیکھنے کی دعا",
        subCategory = "ہجری مہینے کا آغاز",
        turkish = "اللَّهُمَّ أَهِلَّهُ عَلَيْنَا بِالْيُمْنِ وَالإِيمَانِ وَالسَّلاَمَةِ وَالإِسْلاَمِ...",
        meaning = "اے اللہ! اس چاند کو ہم پر برکت، ایمان، سلامتی اور اسلام کے ساتھ طلوع فرما! (اے چاند!) میرا اور تیرا رب اللہ ہے۔",
        source = "ترمذی 51؛ دارمی 10",
        virtue = "ہر نئے ہجری مہینے کے آغاز پر خیر و برکت، امن اور سلامتی کے لیے پڑھی جاتی ہے۔"
    ),
    "a_eyyam_biyz" to DuaTranslation(
        title = "ایام بیض (ماہانہ نفلی روزوں) کی دعا",
        subCategory = "ماہانہ نفل عبادت",
        turkish = "اللَّهُمَّ إِنِّي أَسْأَلُكَ الثَّبَاتَ فِي الْأَمْرِ وَالْعَزِيمَةَ عَلَى الرُّشْدِ...",
        meaning = "اے اللہ! میں تجھ سے دین میں ثابت قدمی، نیکی پر پختہ عزم، تیری رحمت کے اسباب اور مغفرت کے ذرائع کا سوال کرتا ہوں۔",
        source = "ترمذی 23؛ نسائی 61",
        virtue = "ہر قمری مہینے کی 13، 14 اور 15 تاریخ کو روزہ رکھ کر اس دعا کے ساتھ روحانی تجدید کی جاتی ہے۔"
    ),
    "a_cuma_icabet" to DuaTranslation(
        title = "جمعہ کے دن ساعت اجابت (قبولیت کی گھڑی) کی دعا",
        subCategory = "ہفتہ وار / جمعۃ المبارک",
        turkish = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ...",
        meaning = "اے اللہ! محمد ﷺ اور ان کی آل پر رحمتیں نازل فرما۔ اے اللہ! میں تجھ سے ان تمام بھلائیوں کا سوال کرتا ہوں جو تیرے نبی محمد ﷺ نے مانگیں، اور ان تمام برائیوں سے پناہ چاہتا ہوں جن سے تیرے نبی محمد ﷺ نے پناہ مانگی۔",
        source = "بخاری 37؛ ترمذی 89",
        virtue = "جمعہ کے دن ایک ایسی گھڑی ہوتی ہے جس میں مانگی گئی دعا رد نہیں ہوتی، خصوصاً عصر اور مغرب کے درمیان۔"
    ),
    "a_ay_basi_istighfar" to DuaTranslation(
        title = "ماہانہ خود احتسابی اور مغفرت کی قرآنی دعا",
        subCategory = "ماہانہ خود احتسابی",
        turkish = "رَبَّنَا اغْفِرْ لَنَا ذُنُوبَنَا وَإِسْرَافَنَا فِي أَمْرِنَا...",
        meaning = "اے ہمارے رب! ہمارے گناہوں اور ہمارے کاموں میں زیادتیوں کو بخش دے، ہمارے قدم جمائے رکھ اور منکر قوم کے مقابلے میں ہماری مدد فرما۔",
        source = "سورة آل عمران، آیت 147",
        virtue = "گزشتہ کوتاہیوں سے توبہ اور نئے مہینے کے آغاز پر دل کی پاکیزگی کے لیے مجرب قرآنی دعا۔"
    ),
    "y_kadir_gecesi" to DuaTranslation(
        title = "شب قدر اور معافی و درگزر کی دعا",
        subCategory = "رمضان اور شب قدر",
        turkish = "اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي",
        meaning = "اے اللہ! تو بہت معاف فرمانے والا ہے، معافی کو پسند فرماتا ہے، پس مجھے معاف فرما دے۔",
        source = "ترمذی 84؛ ابن ماجہ 5",
        virtue = "حضور ﷺ نے حضرت عائشہ صدیقہ (رض) کے پوچھنے پر شب قدر کے لیے خاص طور پر یہ دعا سکھائی۔"
    ),
    "y_berat_kandili" to DuaTranslation(
        title = "شب براءت (15 شعبان) مغفرت اور رزق کی دعا",
        subCategory = "ماہ شعبان اور شب براءت",
        turkish = "اللَّهُمَّ يَا ذَا الْمَنِّ وَلَا يُمَنُّ عَلَيْكَ ، يَا ذَا الْجَلَالِ وَالإِكْرَامِ...",
        meaning = "اے احسان فرمانے والے اللہ! اگر تو نے مجھے اپنے ہاں بدبخت یا محروم لکھا ہے تو میری محرومی کو مٹا کر مجھے اپنے ہاں خوش بخت اور رزق و خیر کی توفیق پانے والا لکھ دے۔",
        source = "مصنف ابن ابی شیبہ",
        virtue = "شعبان کی پندرہویں شب میں تقدیر کے فیصلے ہوتے وقت خلوص سے مانگنے کی مسنون دعا۔"
    ),
    "y_regaib_ve_ucaylar" to DuaTranslation(
        title = "رجب، شعبان اور رمضان کی برکت کی دعا",
        subCategory = "ماہ رجب اور تین مبارک مہینے",
        turkish = "اللَّهُمَّ بَارِكْ لَنَا فِي رَجَبٍ وَشَعْبَانَ وَبَلِّغْنَا رَمَضَانَ",
        meaning = "اے اللہ! ہمارے لیے رجب اور شعبان کے مہینوں میں برکت عطا فرما اور ہمیں خیر و عافیت کے ساتھ رمضان تک پہنچا دے۔",
        source = "مسند احمد؛ طبرانی",
        virtue = "تینوں مقدس مہینوں کے آغاز پر مانگی جانے والی جامع اور مسنون دعا۔"
    ),
    "y_mirac_kandili" to DuaTranslation(
        title = "معراج النبی ﷺ کا قرآنی تحفہ (آمن الرسول)",
        subCategory = "ماہ رجب اور شب معراج",
        turkish = "رَبَّنَا لَا تُؤَاخِذْنَا إِنْ نَسِينَا أَوْ أَخْطَأْنَا... وَاعْفُ عَنَّا وَاغْفِرْ لَنَا وَارْحَمْنَا...",
        meaning = "اے ہمارے رب! اگر ہم بھول جائیں یا خطا کر بیٹھیں تو ہماری گرفت نہ فرما... ہم سے درگزر فرما، ہمیں بخش دے اور ہم پر رحم فرما، تو ہی ہمارا مالک و کارساز ہے، پس منکر قوم کے مقابلے میں ہماری مدد فرما۔",
        source = "سورة البقرة 286 (معراج کا تحفہ)",
        virtue = "حضور ﷺ کو شب معراج میں بغیر کسی واسطے کے عطا کیے گئے تین عظیم ترین تحائف میں سے ایک ہے۔"
    ),
    "y_mevlid_kandili" to DuaTranslation(
        title = "میلاد النبی ﷺ اور درود طب القلوب (شفائے قلوب)",
        subCategory = "ربیع الاول اور جشن میلاد",
        turkish = "اللَّهُمَّ صَلِّ عَلَى سَيِّدِنَا مُحَمَّدٍ طِبِّ الْقُلُوبِ وَدَوَائِهَا...",
        meaning = "اے اللہ! ہمارے آقا حضرت محمد ﷺ پر درود بھیج جو دلوں کے طبیب اور ان کی دوا ہیں، جسموں کی عافیت اور شفا ہیں، آنکھوں کا نور اور اجالا ہیں، اور ان کی آل اور اصحاب پر بھی۔",
        source = "درود طب القلوب (شفاء)",
        virtue = "دلوں کے سکون، بیماریوں سے شفا اور حضور ﷺ کی محبت کو دل میں بسانے کے لیے باکثرت پڑھا جاتا ہے۔"
    ),
    "y_hicri_yilbasi_asure" to DuaTranslation(
        title = "ہجری نیا سال اور یوم عاشورہ کی دعا",
        subCategory = "ماہ محرم اور عاشورہ",
        turkish = "اللَّهُمَّ أَنْتَ الأَبَدِيُّ القَدِيمُ الأَوَّلُ ، وَهَذَا عَامٌ جَدِيدٌ...",
        meaning = "اے اللہ! تو ازلی، ابدی اور سب سے اول ہے۔ یہ نیا سال ہے، میں اس میں شیطان اور اس کے چیلوں سے حفاظت، نفس پر غلبے کے لیے تیری مدد اور تیری قربت دلانے والے اعمال میں مشغولیت مانگتا ہوں۔",
        source = "نئے ہجری سال کی دعا",
        virtue = "یکم محرم اور عاشورہ کے دن سال بھر کی حفاظت، خیر و برکت اور شیطانی شرور سے بچاؤ کے لیے پڑھی جاتی ہے۔"
    ),
    "y_arefe_kurban" to DuaTranslation(
        title = "یوم عرفہ اور عید الاضحیٰ کی مسنون دعا",
        subCategory = "ذوالحجہ اور یوم عرفہ",
        turkish = "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ...",
        meaning = "اللہ کے سوا کوئی معبود نہیں، وہ اکیلا ہے اس کا کوئی شریک نہیں، اسی کی بادشاہی ہے اور اسی کے لیے حمد ہے، اور وہ ہر چیز پر قادر ہے۔",
        source = "ترمذی 122 (بہترین دعا یوم عرفہ کی دعا ہے)",
        virtue = "یوم عرفہ کے عظیم دن پر کلمہ توحید کا ورد تمام گناہوں کی معافی اور رحمت کے نزول کا سبب ہے۔"
    ),
    "d_sikinti_keder" to DuaTranslation(
        title = "پریشانی، رنج و غم، بوجھ اور قرض سے نجات کی دعا",
        subCategory = "غم اور پریشانی",
        turkish = "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْهَمِّ وَالْحَزَنِ ، وَأَعُوذُ بِكَ مِنَ الْعَجْزِ وَالْكَسَلِ...",
        meaning = "اے اللہ! میں رنج اور غم سے تیری پناہ مانگتا ہوں، عاجزی اور سستی سے، بزدلی اور بخل سے، اور قرض کے بوجھ اور لوگوں کے تسلط و ظلم سے تیری پناہ مانگتا ہوں۔",
        source = "بخاری 36؛ ابو داؤد 367",
        virtue = "دل کی گھبراہٹ دور کرنے، کشادگی رزق اور پریشانیوں کے خاتمے کے لیے صبح و شام کی مسنون دعا۔"
    ),
    "d_yunus_nebi" to DuaTranslation(
        title = "حضرت یونسؑ کی دعا (آیت کریمہ - مچھلی کے پیٹ سے نجات)",
        subCategory = "مشکل وقت اور مدد",
        turkish = "لَا إِلَهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ",
        meaning = "تیرے سوا کوئی معبود نہیں، تو پاک ہے، بے شک میں ہی قصورواروں اور اپنے نفس پر ظلم کرنے والوں میں سے تھا۔",
        source = "سورة الانبیاء 87؛ ترمذی",
        virtue = "کوئی بھی مسلمان جب کسی مصیبت اور تنگی میں یہ دعا مانگے گا تو اللہ اس کی دعا ضرور قبول فرمائے گا۔"
    ),
    "d_sifa_hastalik" to DuaTranslation(
        title = "بیماری سے شفا اور عیادت مریض کی دعا",
        subCategory = "بیماری اور شفا",
        turkish = "اللَّهُمَّ رَبَّ النَّاسِ أَذْهِبِ الْبَاسَ ، اشْفِ أَنْتَ الشَّافِي...",
        meaning = "اے لوگوں کے رب اللہ! اس تکلیف کو دور فرما، شفا عطا کر، تو ہی شفا دینے والا ہے، تیری شفا کے سوا کوئی شفا نہیں، ایسی شفا دے جو کوئی بیماری نہ چھوڑے۔",
        source = "بخاری 38؛ مسلم 46",
        virtue = "مریض پر دایاں ہاتھ رکھ کر یا خود مریض اپنے اوپر 7 بار یہ دعا پڑھ کر دم کرے۔"
    ),
    "d_nazar_korunma" to DuaTranslation(
        title = "نظر بد اور شر سے حفاظت کی دعا",
        subCategory = "حفاظت اور شفا",
        turkish = "أُعِيذُكُمْ بِكَلِمَاتِ اللَّهِ التَّامَّةِ مِنْ كُلِّ شَيْطَانٍ وَهَامَّةٍ...",
        meaning = "میں تمہیں اللہ کے کامل کلمات کے ذریعے ہر شیطان، ہر زہریلے جانور اور ہر لگنے والی بری نظر سے اللہ کی پناہ میں دیتا ہوں۔",
        source = "بخاری، الانبیاء 10",
        virtue = "نبی کریم ﷺ اپنے نواسوں حسن اور حسین کو نظر بد سے بچانے کے لیے یہ دعا پڑھتے تھے۔"
    ),
    "d_borc_rizik" to DuaTranslation(
        title = "قرض کی ادائیگی اور رزق کی فراوانی کی دعا",
        subCategory = "قرض اور معاش",
        turkish = "اللَّهُمَّ اكْفِنِي بِحَلَالِكَ عَنْ حَرَامِكَ ، وَأَغْنِنِي بِفَضْلِكَ عَمَّنْ سِوَاكَ",
        meaning = "اے اللہ! مجھے اپنے حلال کے ذریعے حرام سے بچا، اور اپنے فضل سے اپنے سوا کسی اور کا محتاج نہ بنا۔",
        source = "ترمذی 111",
        virtue = "حضرت علی (رض) نے فرمایا: اگر تم پر صبیر پہاڑ جتنا بھی قرض ہو تو اللہ اسے ادا کر دے گا۔"
    ),
    "d_yolculuk_sefer" to DuaTranslation(
        title = "سفر اور سواری کی دعا",
        subCategory = "سفر",
        turkish = "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ...",
        meaning = "پاک ہے وہ ذات جس نے اسے ہمارے قابو میں کر دیا حالانکہ ہم میں اسے قابو کرنے کی طاقت نہ تھی، اور بے شک ہم اپنے رب کی طرف لوٹنے والے ہیں۔ اے اللہ! ہم اس سفر میں نیکی اور تقویٰ مانگتے ہیں۔",
        source = "سورة الزخرف 13-14؛ مسلم 425",
        virtue = "کسی بھی سواری پر سوار ہوتے وقت اور سفر شروع کرتے وقت سلامتی کے لیے پڑھی جاتی ہے۔"
    ),
    "d_zihin_imtihan" to DuaTranslation(
        title = "امتحان، ذہانت اور آسانی کی دعا",
        subCategory = "علم اور امتحان",
        turkish = "رَبِّ اشْرَحْ لِي صَدْرِي وَيَسِّرْ لِي أَمْرِي وَاحْلُلْ عُقْدَةً مِنْ لِسَانِي...",
        meaning = "اے میرے رب! میرا سینہ کھول دے اور میرا کام آسان کر دے، اور میری زبان کی گرہ کھول دے تاکہ وہ میری بات سمجھ سکیں۔ اے اللہ! کوئی چیز آسان نہیں سوائے اس کے جسے تو آسان بنا دے۔",
        source = "سورة طه 25-28؛ ابن حبان",
        virtue = "امتحان میں بیٹھنے، پڑھائی کرنے یا تقریر سے پہلے پڑھی جاتی ہے۔"
    ),
    "d_yagmur_ve_gok" to DuaTranslation(
        title = "بارش اور گرج چمک کے وقت کی دعا",
        subCategory = "قدرتی مظاہر",
        turkish = "اللَّهُمَّ صَيِّبًا نَافِعًا ، سُبْحَانَ الَّذِي يُسَبِّحُ الرَّعْدُ بِحَمْدِهِ...",
        meaning = "اے اللہ! اسے نفع بخش بارش بنا۔ پاک ہے وہ ذات جس کی حمد کے ساتھ بادل اور فرشتے اس کے خوف سے تسبیح کرتے ہیں۔",
        source = "بخاری 22؛ موطا 4",
        virtue = "بارش کا وقت دعا کی قبولیت کا بابرکت وقت ہے۔"
    ),
    "d_istihare" to DuaTranslation(
        title = "استخارہ کی دعا (بہتری طلب کرنے کی مسنون دعا)",
        subCategory = "فیصلہ اور بہتری",
        turkish = "اللَّهُمَّ إِنِّي أَسْتَخِيرُكَ بِعِلْمِكَ ، وَأَسْتَقْدِرُكَ بِقُدْرَتِكَ...",
        meaning = "اے اللہ! میں تیرے علم کے ساتھ تجھ سے بہتری طلب کرتا ہوں، تیری قدرت کے ذریعے تجھ سے طاقت مانگتا ہوں اور تیرے عظیم فضل کا سوال کرتا ہوں، کیونکہ تو قادر ہے اور میں بے بس ہوں، تو جانتا ہے اور میں نہیں جانتا، اور تو غیب کی باتوں کو خوب جاننے والا ہے۔",
        source = "بخاری، تہجد 25",
        virtue = "شادی، کاروبار یا سفر کے فیصلے سے پہلے دو رکعت نفل کے بعد پڑھی جاتی ہے۔"
    ),
    "d_ana_baba" to DuaTranslation(
        title = "والدین اور خاندان کے لیے قرآن کی جامع دعا",
        subCategory = "خاندان اور والدین",
        turkish = "رَبَّنَا اغْفِرْ لِي وَلِوَالِدَيَّ وَلِلْمُؤْمِنِينَ يَوْمَ يَقُومُ الْحِسَابُ...",
        meaning = "اے ہمارے رب! حساب قائم ہونے کے دن مجھے، میرے والدین کو اور تمام مومنین کو معاف فرما۔ اے میرے رب! ان دونوں پر رحم فرما جیسا کہ انہوں نے مجھے بچپن میں پالا۔",
        source = "سورة ابراهيم 41؛ سورة الإسراء 24",
        virtue = "ہر نماز کے قعدہ اخیرہ اور روزمرہ کی زندگی میں والدین کے لیے پڑھنے کی مسنون دعا۔"
    )
)
