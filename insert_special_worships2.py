import re

with open('app/src/main/java/com/example/ui/WorshipViewModel.kt', 'r') as f:
    content = f.read()

replacement = """        val specialDayWorships = mutableListOf<WorshipDisplayItem>()
        if (currentState.hijriInfo.specialDayTitle != null && 
            !currentState.hijriInfo.specialDayTitle.contains("Eyyâm-ı Bîz")) {
            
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
                        period = TimePeriod.YATSI,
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
                        period = TimePeriod.YATSI,
                        category = WorshipCategory.ZIKIR,
                        description = "Bol bol istiğfar çekmek (Örn: 70 kere Estağfirullah)",
                        virtueOrHadith = "Bu gece rahmet kapılarının açıldığı mübarek bir gecedir.",
                        isCustom = false,
                        isCompleted = progressMap["special_regaib_istighfar"] == true,
                        dayBadge = "REGAİB KANDİLİ"
                    )
                )
            } else if (title.contains("Berat")) {
                specialDayWorships.add(
                    WorshipDisplayItem(
                        id = "special_berat_dua",
                        title = "Berat Kandili İbadetleri",
                        period = TimePeriod.YATSI,
                        category = WorshipCategory.NAFILE,
                        description = "Bol bol dua, tevbe ve istiğfar ile geceyi ihyâ etmek.",
                        virtueOrHadith = "Allah Teâlâ Şaban'ın 15. gecesi dünya semasına rahmetiyle tecelli eder.",
                        isCustom = false,
                        isCompleted = progressMap["special_berat_dua"] == true,
                        dayBadge = "BERAT KANDİLİ"
                    )
                )
            } else if (title.contains("Ramazan Bayramı") || title.contains("Kurban Bayramı")) {
                specialDayWorships.add(
                    WorshipDisplayItem(
                        id = "special_eid_takbir",
                        title = "Bayram Tekbirleri",
                        period = TimePeriod.SABAH,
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
