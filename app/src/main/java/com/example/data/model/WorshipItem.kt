package com.example.data.model

enum class WorshipCategory(val displayName: String, val badgeColorHex: Long) {
    FARZ("Farz İbadetler", 0xFF166534),
    SUNNET("Sünnetler", 0xFF0F766E),
    NAFILE("Nafile & Gece", 0xFFB45309),
    ZIKIR("Zikir & Tesbihat", 0xFF4338CA),
    DUA("Dualar & Münacat", 0xFF7C2D12),
    KURAN("Kuran-ı Kerim", 0xFF047857),
    RAMAZAN("Ramazan-ı Şerif", 0xFF9333EA),
    OZEL_GUN("Cuma & Özel Günler", 0xFFBE185D)
}

enum class TimePeriod(val title: String, val subtitle: String, val iconRes: String) {
    TEHECCUD_SEHER("Teheccüd & Seher", "Gecenin son üçte biri - İmsak öncesi", "nightlight"),
    SABAH_IMSAK("Sabah & İmsak", "Günün bereketi, farz ve sünnet", "wb_twilight"),
    ISRAK_DUSLUK("İşrak & Kuşluk (Duhâ)", "Güneşin doğuşu ve öğle arası", "wb_sunny"),
    OGLE("Öğle Vakti", "Günün ortası, farz ve kaylûle", "sunny"),
    IKINDI("İkindi Vakti", "Asr vakti, sünnet ve Nebe suresi", "filter_drama"),
    AKSAM("Akşam Vakti", "Günün batışı, Evvabin ve iftar", "wb_twilight"),
    YATSI_GECE("Yatsı & Gece", "Yatsı, Vitir, Teravih ve uyku öncesi", "bedtime"),
    GUN_BOYU("Gün Boyu / Genel", "Her an yapılabilecek salih ameller", "all_inclusive")
}

enum class DaySpecificType {
    NONE,       // Daily standard (Pure White background)
    FRIDAY,     // Cuma (Emerald green theme)
    THURSDAY,   // Perşembe (Warm amber/golden theme)
    MONDAY,     // Pazartesi (Sky blue / indigo theme)
    SPECIAL_DAY // Diğer özel günler
}

data class WorshipDefinition(
    val id: String,
    val title: String,
    val period: TimePeriod,
    val category: WorshipCategory,
    val description: String,
    val virtueOrHadith: String = "",
    val rakahsOrCount: String? = null,
    val arabicDua: String? = null,
    val turkishDua: String? = null,
    val meaning: String? = null,
    val isRamadanOnly: Boolean = false,
    val isFridayOnly: Boolean = false,
    val isThursdayOnly: Boolean = false,
    val isMondayOnly: Boolean = false,
    val isWhiteDaysOnly: Boolean = false,
    val isSpecialFastDay: Boolean = false,
    val daySpecificType: DaySpecificType = DaySpecificType.NONE,
    val dayBadge: String? = null
)
