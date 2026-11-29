sed -i 's/contentDescription = LocalAppStrings.current.tabZikirmatik,/contentDescription = LocalAppStrings.current.tabDuas,/g' app/src/main/java/com/example/ui/MainScreen.kt
sed -i 's/label = { Text(LocalAppStrings.current.tabZikirmatik/label = { Text(LocalAppStrings.current.tabDuas/g' app/src/main/java/com/example/ui/MainScreen.kt
sed -i 's/imageVector = Icons.Default.TouchApp,/imageVector = Icons.Default.MenuBook,/g' app/src/main/java/com/example/ui/MainScreen.kt

sed -i 's/contentDescription = LocalAppStrings.current.tabDuas,/contentDescription = "Kur'\''an",/g' app/src/main/java/com/example/ui/MainScreen.kt
sed -i 's/label = { Text(LocalAppStrings.current.tabDuas/label = { Text("Kur'\''an"/g' app/src/main/java/com/example/ui/MainScreen.kt
sed -i '274s/imageVector = Icons.Default.MenuBook,/imageVector = Icons.AutoMirrored.Filled.MenuBook,/' app/src/main/java/com/example/ui/MainScreen.kt
