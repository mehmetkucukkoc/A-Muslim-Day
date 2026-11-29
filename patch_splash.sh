sed -i 's/val dailyAyah = remember { com.example.util.DailyVerseAndHadithCatalog.getDailyAyah() }/val context = androidx.compose.ui.platform.LocalContext.current\n    val dailyAyah = remember { com.example.util.DailyVerseAndHadithCatalog.getDailyAyah(context) }/g' app/src/main/java/com/example/ui/components/SplashScreen.kt

sed -i 's/val dailyHadith = remember { com.example.util.DailyVerseAndHadithCatalog.getDailyHadith() }/val dailyHadith = remember { com.example.util.DailyVerseAndHadithCatalog.getDailyHadith(context) }/g' app/src/main/java/com/example/ui/components/SplashScreen.kt
