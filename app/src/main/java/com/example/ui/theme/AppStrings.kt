package com.example.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf

val LocalAppStrings = staticCompositionLocalOf { AppStrings() }



open class AppStrings {
    open val esmaTranslations: Map<Int, String> = emptyMap()
    open val hadithCatAll: String = "Tümü"
    open val hadithCatFaith: String = "İman & Niyet"
    open val hadithCatPrayer: String = "Namaz & İbadet"
    open val hadithCatMorals: String = "Ahlak & Edep"
    open val hadithCatMercy: String = "Merhamet & İyilik"
    open val hadithCatTongue: String = "Dil & Gıybet"
    open val hadithCatFamily: String = "Aile & Akraba"
    open val hadithCatKnowledge: String = "İlim & Hikmet"
    open val hadithCatRepentance: String = "Tevbe & Sabır"
    open val languageCode: String = "tr"
    open val cevsenHatimeBabTitle: String = "101. Bâb • Hatime Duası"
    open val cevsenGenericBabTitle: String = "%d. Bâb-ı Şerîf"
    open val shareCardTitle: String = "Paylaşım Kartı"
    open val shareCardSubtitle: String = "İslami Tasarım & Kart Görünümü"
    open val shareCardClose: String = "Kapat"

    open val shareThemeEmeraldGold: String = "Zümrüt & Altın"
    open val shareThemeMidnightBlue: String = "Gece & Hilal"
    open val shareThemeWarmParchment: String = "Kadim Parşömen"
    open val shareThemePearlMinimal: String = "Zarif İnci"
    open val shareCardPreparing: String = "Hazırlanıyor..."
    open val shareCardShareButton: String = "Paylaş"
    open val shareCardCopyButton: String = "Kopyala"
    open val shareCardShareTextButton: String = "Metin Paylaş"
    open val shareCardCopiedToast: String = "Metin panoya kopyalandı"
    open val shareCardAppSignature: String = "A Muslim's Day"
    open val shareCardAppSignatureWithApp: String = "A Muslim's Day app"
    open val shareCardAppUrlLabel: String = "Uygulama: %s"
    open val shareCardSourcePrefix: String = "Kaynak: %s"
    open val shareCardAppLinkPrefix: String = "Uygulama Linki: %s"
    open val shareCardChooserTitle: String = "%s Paylaş (Metin)"
}



val TurkishStrings = AppStrings()

object EnglishStrings : AppStrings() {
    override val esmaTranslations get() = englishEsmaTranslations
    override val hadithCatAll get() = "All"
    override val hadithCatFaith get() = "Faith & Intention"
    override val hadithCatPrayer get() = "Prayer & Worship"
    override val hadithCatMorals get() = "Morals & Etiquette"
    override val hadithCatMercy get() = "Mercy & Kindness"
    override val hadithCatTongue get() = "Tongue & Backbiting"
    override val hadithCatFamily get() = "Family & Kinship"
    override val hadithCatKnowledge get() = "Knowledge & Wisdom"
    override val hadithCatRepentance get() = "Repentance & Patience"
    override val languageCode get() = "en"
    override val cevsenHatimeBabTitle get() = "Chapter 101 • Concluding Supplication"
    override val cevsenGenericBabTitle get() = "Chapter %d • Noble Bab"
    override val shareCardTitle get() = "Share Card"
    override val shareCardSubtitle get() = "Islamic Design & Card View"
    override val shareCardClose get() = "Close"

    override val shareThemeEmeraldGold get() = "Emerald & Gold"
    override val shareThemeMidnightBlue get() = "Midnight & Crescent"
    override val shareThemeWarmParchment get() = "Ancient Parchment"
    override val shareThemePearlMinimal get() = "Elegant Pearl"
    override val shareCardPreparing get() = "Preparing..."
    override val shareCardShareButton get() = "Share"
    override val shareCardCopyButton get() = "Copy"
    override val shareCardShareTextButton get() = "Share Text"
    override val shareCardCopiedToast get() = "Text copied to clipboard"
    override val shareCardAppSignature get() = "A Muslim's Day"
    override val shareCardAppSignatureWithApp get() = "A Muslim's Day App"
    override val shareCardAppUrlLabel get() = "App: %s"
    override val shareCardSourcePrefix get() = "Source: %s"
    override val shareCardAppLinkPrefix get() = "App Link: %s"
    override val shareCardChooserTitle get() = "Share %s (Text)"
}

object ArabicStrings : AppStrings() {
    override val esmaTranslations get() = arabicEsmaTranslations
    override val hadithCatAll get() = "الكل"
    override val hadithCatFaith get() = "الإيمان والنية"
    override val hadithCatPrayer get() = "الصلاة والعبادة"
    override val hadithCatMorals get() = "الأخلاق والأدب"
    override val hadithCatMercy get() = "الرحمة والإحسان"
    override val hadithCatTongue get() = "حفظ اللسان والغيبة"
    override val hadithCatFamily get() = "الأسرة وصلة الرحم"
    override val hadithCatKnowledge get() = "العلم والحكمة"
    override val hadithCatRepentance get() = "التوبة والصبر"
    override val languageCode get() = "ar"
    override val cevsenHatimeBabTitle get() = "الباب ١٠١ • دعاء الختام"
    override val cevsenGenericBabTitle get() = "الباب الشريف %d"
    override val shareCardTitle get() = "بطاقة المشاركة"
    override val shareCardSubtitle get() = "تصميم إسلامي ومظهر البطاقة"
    override val shareCardClose get() = "إغلاق"

    override val shareThemeEmeraldGold get() = "الزمرد والذهب"
    override val shareThemeMidnightBlue get() = "الليل والهلال"
    override val shareThemeWarmParchment get() = "الرق القديم"
    override val shareThemePearlMinimal get() = "اللؤلؤ الأنيق"
    override val shareCardPreparing get() = "جارٍ الإعداد..."
    override val shareCardShareButton get() = "مشاركة"
    override val shareCardCopyButton get() = "نسخ"
    override val shareCardShareTextButton get() = "مشاركة النص"
    override val shareCardCopiedToast get() = "تم نسخ النص إلى الحافظة"
    override val shareCardAppSignature get() = "يوم المسلم"
    override val shareCardAppSignatureWithApp get() = "تطبيق يوم المسلم"
    override val shareCardAppUrlLabel get() = "التطبيق: %s"
    override val shareCardSourcePrefix get() = "المصدر: %s"
    override val shareCardAppLinkPrefix get() = "رابط التطبيق: %s"
    override val shareCardChooserTitle get() = "مشاركة %s (نص)"
}

object IndonesianStrings : AppStrings() {
    override val esmaTranslations get() = indonesianEsmaTranslations
    override val hadithCatAll get() = "Semua"
    override val hadithCatFaith get() = "Iman & Niat"
    override val hadithCatPrayer get() = "Shalat & Ibadah"
    override val hadithCatMorals get() = "Akhlak & Adab"
    override val hadithCatMercy get() = "Kasih Sayang & Kebaikan"
    override val hadithCatTongue get() = "Menjaga Lisan & Ghibah"
    override val hadithCatFamily get() = "Keluarga & Kerabat"
    override val hadithCatKnowledge get() = "Ilmu & Hikmah"
    override val hadithCatRepentance get() = "Taubat & Sabar"
    override val languageCode get() = "id"
    override val cevsenHatimeBabTitle get() = "Bab 101 • Doa Penutup (Khatimah)"
    override val cevsenGenericBabTitle get() = "Bab Mulia %d"
    override val shareCardTitle get() = "Kartu Berbagi"
    override val shareCardSubtitle get() = "Desain Islami & Tampilan Kartu"
    override val shareCardClose get() = "Tutup"

    override val shareThemeEmeraldGold get() = "Zamrud & Emas"
    override val shareThemeMidnightBlue get() = "Malam & Bulan Sabit"
    override val shareThemeWarmParchment get() = "Perkamen Kuno"
    override val shareThemePearlMinimal get() = "Mutiara Elegan"
    override val shareCardPreparing get() = "Menyiapkan..."
    override val shareCardShareButton get() = "Bagikan"
    override val shareCardCopyButton get() = "Salin"
    override val shareCardShareTextButton get() = "Bagikan Teks"
    override val shareCardCopiedToast get() = "Teks disalin ke papan klip"
    override val shareCardAppSignature get() = "Sehari Muslim"
    override val shareCardAppSignatureWithApp get() = "Aplikasi Sehari Muslim"
    override val shareCardAppUrlLabel get() = "Aplikasi: %s"
    override val shareCardSourcePrefix get() = "Sumber: %s"
    override val shareCardAppLinkPrefix get() = "Tautan Aplikasi: %s"
    override val shareCardChooserTitle get() = "Bagikan %s (Teks)"
}

object UrduStrings : AppStrings() {
    override val esmaTranslations get() = urduEsmaTranslations
    override val hadithCatAll get() = "سب"
    override val hadithCatFaith get() = "ایمان اور نیت"
    override val hadithCatPrayer get() = "نماز اور عبادت"
    override val hadithCatMorals get() = "اخلاق اور آداب"
    override val hadithCatMercy get() = "رحمت اور نیکی"
    override val hadithCatTongue get() = "زبان کی حفاظت اور غیبت"
    override val hadithCatFamily get() = "خاندان اور صلہ رحمی"
    override val hadithCatKnowledge get() = "علم اور حکمت"
    override val hadithCatRepentance get() = "توبہ اور صبر"
    override val languageCode get() = "ur"
    override val cevsenHatimeBabTitle get() = "باب 101 • اختتامی دعا"
    override val cevsenGenericBabTitle get() = "باب شریف نمبر %d"
    override val shareCardTitle get() = "شیئر کارڈ"
    override val shareCardSubtitle get() = "اسلامی ڈیزائن اور کارڈ منظر"
    override val shareCardClose get() = "بند کریں"

    override val shareThemeEmeraldGold get() = "زمرد اور سونا"
    override val shareThemeMidnightBlue get() = "شب اور ہلال"
    override val shareThemeWarmParchment get() = "قدیم چرمینہ"
    override val shareThemePearlMinimal get() = "نفیس موتی"
    override val shareCardPreparing get() = "تیاری ہو رہی ہے..."
    override val shareCardShareButton get() = "شیئر کریں"
    override val shareCardCopyButton get() = "کاپی کریں"
    override val shareCardShareTextButton get() = "متن شیئر کریں"
    override val shareCardCopiedToast get() = "متن کلپ بورڈ پر کاپی ہو گیا"
    override val shareCardAppSignature get() = "مسلمان کا ایک دن"
    override val shareCardAppSignatureWithApp get() = "مسلمان کا ایک دن ایپ"
    override val shareCardAppUrlLabel get() = "ایپ: %s"
    override val shareCardSourcePrefix get() = "ماخذ: %s"
    override val shareCardAppLinkPrefix get() = "ایپ لنک: %s"
    override val shareCardChooserTitle get() = "%s شیئر کریں (متن)"
}

fun getStringsForLanguage(code: String): AppStrings = when (code) {
    "en" -> EnglishStrings
    "ar" -> ArabicStrings
    "id" -> IndonesianStrings
    "ur" -> UrduStrings
    else -> TurkishStrings
}
