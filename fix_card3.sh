sed -i 's/val dailyAyah: DailyVerseItem = remember(calendar) {/val context = androidx.compose.ui.platform.LocalContext.current\n    val dailyAyah: DailyVerseItem = remember(calendar, context) {/g' app/src/main/java/com/example/ui/components/DailyVerseHadithCard.kt
sed -i 's/val ctx = androidx.compose.ui.platform.LocalContext.current; DailyVerseAndHadithCatalog.getDailyAyah(ctx)/DailyVerseAndHadithCatalog.getDailyAyah(context)/g' app/src/main/java/com/example/ui/components/DailyVerseHadithCard.kt

sed -i 's/val dailyHadith: DailyHadithItem = remember(calendar) {/val dailyHadith: DailyHadithItem = remember(calendar, context) {/g' app/src/main/java/com/example/ui/components/DailyVerseHadithCard.kt
sed -i 's/val ctx = androidx.compose.ui.platform.LocalContext.current; DailyVerseAndHadithCatalog.getDailyHadith(ctx)/DailyVerseAndHadithCatalog.getDailyHadith(context)/g' app/src/main/java/com/example/ui/components/DailyVerseHadithCard.kt
