import re

with open('app/src/main/java/com/example/ui/WorshipViewModel.kt', 'r') as f:
    content = f.read()

replacement = """        val specialDayWorships = mutableListOf<WorshipDisplayItem>()
        if (currentState.hijriInfo.specialDayTitle != null && 
            !currentState.hijriInfo.specialDayTitle.contains("Eyyâm-ı Bîz") &&
            !currentState.hijriInfo.specialDayTitle.contains("Mübarek Ramazan-ı Şerif")) {
            
            val title = currentState.hijriInfo.specialDayTitle
            
            // Add specific worships based on the special day
            if (title.contains("Mevlid")) {
                specialDayWorships.add(
                    WorshipDisplayItem(
                        id = "special_mevlid_salavat",
                        title = "Mevlid Kandili Salavatları",
                        period = TimePeriod.GUN_BOYU,
                        category = WorshipCategory.ZIKIR,
                        description = "Peygamber Efendimiz'e (s.a.v) bolca salat ve selam getirmek (Örn: 1000 Salavat)",
                        virtueOrHadith = "\\"Bana en çok salavat getireniniz, kıyamet günü bana en yakın olanınızdır.\\"",
                        isCustom = false,
                        isCompleted = progressMap["special_mevlid_salavat"] == true,
                        dayBadge = "MEVLİD KANDİLİ"
                    )
                )
            } else if (title.contains("Kadir")) {
                specialDayWorships.add(
                    WorshipDisplayItem(
                        id = "special_kadir_dua",
                        title = "Kadir Gecesi Duası",
                        period = TimePeriod.YATSI_GECE,
                        category = WorshipCategory.DUA,
                        description = "Allahümme inneke afüvvün tühıbbü'l-afve fa'fu annî (Allah'ım sen affedicisin, affı seversin, beni affet.)",
                        virtueOrHadith = "Hz. Aişe (r.a) validemizin Kadir gecesinde okunmasını tavsiye ettiği dua.",
                        isCustom = false,
                        isCompleted = progressMap["special_kadir_dua"] == true,
                        dayBadge = "KADİR GECESİ"
                    )
                )
            } else if (title.contains("Regaib")) {
                specialDayWorships.add(
                    WorshipDisplayItem(
                        id = "special_regaib_istighfar",
                        title = "Regaib Kandili İstiğfarı",
                        period = TimePeriod.YATSI_GECE,
                        category = WorshipCategory.ZIKIR,
                        description = "Bol bol istiğfar çekmek (Örn: 70 kere Estağfirullah)",
                        virtueOrHadith = "Bu gece rahmet kapılarının açıldığı mübarek bir gecedir.",
                        isCustom = false,
                        isCompleted = progressMap["special_regaib_istighfar"] == true,
                        dayBadge = "REGAİB KANDİLİ"
                    )
                )
            } else if (title.contains("Mirac")) {
                specialDayWorships.add(
                    WorshipDisplayItem(
                        id = "special_mirac_namaz",
                        title = "Mirac Kandili İbadetleri",
                        period = TimePeriod.YATSI_GECE,
                        category = WorshipCategory.NAFILE,
                        description = "Bolca salavat getirmek, kaza veya nafile namaz kılmak ve dua etmek.",
                        virtueOrHadith = "Namaz müminin miracıdır.",
                        isCustom = false,
                        isCompleted = progressMap["special_mirac_namaz"] == true,
                        dayBadge = "MİRAC KANDİLİ"
                    )
                )
            } else if (title.contains("Berat")) {
                specialDayWorships.add(
                    WorshipDisplayItem(
                        id = "special_berat_dua",
                        title = "Berat Kandili İbadetleri",
                        period = TimePeriod.YATSI_GECE,
                        category = WorshipCategory.NAFILE,
                        description = "Bol bol dua, tevbe ve istiğfar ile geceyi ihyâ etmek.",
                        virtueOrHadith = "Allah Teâlâ Şaban'ın 15. gecesi dünya semasına rahmetiyle tecelli eder.",
                        isCustom = false,
                        isCompleted = progressMap["special_berat_dua"] == true,
                        dayBadge = "BERAT KANDİLİ"
                    )
                )
            } else if (title.contains("Üç Aylar")) {
                specialDayWorships.add(
                    WorshipDisplayItem(
                        id = "special_uc_aylar_dua",
                        title = "Üç Aylar Duası",
                        period = TimePeriod.GUN_BOYU,
                        category = WorshipCategory.DUA,
                        description = "Allahümme bârik lenâ fî Recebe ve Şa'bân ve belliğnâ Ramadân.",
                        virtueOrHadith = "Peygamber Efendimiz üç aylara girince bu duayı çokça okurdu.",
                        isCustom = false,
                        isCompleted = progressMap["special_uc_aylar_dua"] == true,
                        dayBadge = "ÜÇ AYLAR"
                    )
                )
            } else if (title.contains("Aşure")) {
                specialDayWorships.add(
                    WorshipDisplayItem(
                        id = "special_asure_oruc",
                        title = "Aşure Günü Orucu ve İbadetleri",
                        period = TimePeriod.GUN_BOYU,
                        category = WorshipCategory.NAFILE,
                        description = "Bugünü oruçlu geçirmek ve aile efradına ikramda bulunmak.",
                        virtueOrHadith = "Aşure günü tutulan orucun geçmiş bir yıllık günaha kefaret olacağı umulur.",
                        isCustom = false,
                        isCompleted = progressMap["special_asure_oruc"] == true,
                        dayBadge = "AŞURE GÜNÜ"
                    )
                )
            } else if (title.contains("Hicri Yılbaşı")) {
                specialDayWorships.add(
                    WorshipDisplayItem(
                        id = "special_hicri_yilbasi",
                        title = "Hicri Yılbaşı Duası",
                        period = TimePeriod.GUN_BOYU,
                        category = WorshipCategory.DUA,
                        description = "Yeni yılın ümmeti Muhammed'e hayırlar getirmesi için dua etmek.",
                        virtueOrHadith = "Muharrem ayı Allah'ın ayıdır.",
                        isCustom = false,
                        isCompleted = progressMap["special_hicri_yilbasi"] == true,
                        dayBadge = "HİCRİ YILBAŞI"
                    )
                )
            } else if (title.contains("Arefe")) {
                specialDayWorships.add(
                    WorshipDisplayItem(
                        id = "special_arefe_dua",
                        title = "Arefe Günü Zikirleri ve Orucu",
                        period = TimePeriod.GUN_BOYU,
                        category = WorshipCategory.NAFILE,
                        description = "İhlas suresi okumak, arefe orucu tutmak ve teşrik tekbirlerine başlamak.",
                        virtueOrHadith = "Arefe günü tutulan oruç (Kurban Arefesi) geçmiş ve gelecek 1 yıllık günaha kefarettir.",
                        isCustom = false,
                        isCompleted = progressMap["special_arefe_dua"] == true,
                        dayBadge = "AREFE GÜNÜ"
                    )
                )
            } else if (title.contains("Ramazan Bayramı") || title.contains("Kurban Bayramı")) {
                specialDayWorships.add(
                    WorshipDisplayItem(
                        id = "special_eid_takbir",
                        title = "Bayram Tekbirleri",
                        period = TimePeriod.SABAH_IMSAK,
                        category = WorshipCategory.ZIKIR,
                        description = "Teşrik Tekbirleri getirmek",
                        virtueOrHadith = "Bayram günlerini tekbir ile süsleyiniz.",
                        isCustom = false,
                        isCompleted = progressMap["special_eid_takbir"] == true,
                        dayBadge = "BAYRAM"
                    )
                )
            } else {
                // Fallback for other special days
                val specialId = "special_day_worship"
                specialDayWorships.add(
                    WorshipDisplayItem(
                        id = specialId,
                        title = "${title} Özel İbadetleri",
                        period = TimePeriod.GUN_BOYU,
                        category = WorshipCategory.NAFILE,
                        description = currentState.hijriInfo.specialDayDescription ?: "Bu mübarek güne özel dualar, tesbihatlar.",
                        virtueOrHadith = "Mübarek günleri ibadetle geçirmek çok sevaptır.",
                        isCustom = false,
                        isCompleted = progressMap[specialId] == true,
                        dayBadge = "ÖZEL GÜN"
                    )
                )
            }
        }"""

pattern = r'val specialDayWorships = mutableListOf<WorshipDisplayItem>\(\).*?\}\s*val allItems'
content = re.sub(pattern, replacement + "\n\n        val allItems", content, flags=re.DOTALL)

with open('app/src/main/java/com/example/ui/WorshipViewModel.kt', 'w') as f:
    f.write(content)
