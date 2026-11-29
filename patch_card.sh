sed -i 's/val dailyAyah = DailyVerseAndHadithCatalog.getDailyAyah(calendar)/val context = androidx.compose.ui.platform.LocalContext.current\n        val dailyAyah = remember { DailyVerseAndHadithCatalog.getDailyAyah(context) }/g' app/src/main/java/com/example/ui/components/DailyVerseHadithCard.kt

sed -i 's/val dailyHadith = DailyVerseAndHadithCatalog.getDailyHadith(calendar)/val dailyHadith = remember { DailyVerseAndHadithCatalog.getDailyHadith(context) }/g' app/src/main/java/com/example/ui/components/DailyVerseHadithCard.kt
