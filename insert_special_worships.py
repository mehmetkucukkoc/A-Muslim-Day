with open("app/src/main/java/com/example/ui/WorshipViewModel.kt", "r") as f:
    text = f.read()

target = "val allItems = activeDefaults + activeCustoms"

replacement = """        // Özel Gün (Kandil/Bayram) ibadetleri ekle
        val specialDayWorships = mutableListOf<WorshipDisplayItem>()
        if (currentState.hijriInfo.specialDayTitle != null && 
            !currentState.hijriInfo.specialDayTitle.contains("Eyyâm-ı Bîz")) {
            
            val specialId = "special_day_worship"
            specialDayWorships.add(
                WorshipDisplayItem(
                    id = specialId,
                    title = "${currentState.hijriInfo.specialDayTitle} Özel İbadetleri",
                    period = TimePeriod.GUN_BOYU,
                    category = WorshipCategory.NAFILE,
                    description = currentState.hijriInfo.specialDayDescription ?: "Bu mübarek güne özel dualar, tesbihatlar ve nafile namazlar.",
                    virtueOrHadith = "Bu mübarek günleri ibadetle geçirmek çok sevaptır.",
                    isCustom = false,
                    isCompleted = progressMap[specialId] == true,
                    dayBadge = "ÖZEL GÜN"
                )
            )
        }

        val allItems = activeDefaults + activeCustoms + specialDayWorships"""

if target in text:
    text = text.replace(target, replacement)
else:
    print("Not found")

with open("app/src/main/java/com/example/ui/WorshipViewModel.kt", "w") as f:
    f.write(text)

