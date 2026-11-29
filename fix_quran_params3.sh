sed -i 's/QuranReaderScreen(/QuranReaderScreen(\n                        onClose = { viewModel.setTab(0) },/g' app/src/main/java/com/example/ui/MainScreen.kt
sed -i 's/onNavigateBack = { viewModel.setTab(0) }//g' app/src/main/java/com/example/ui/MainScreen.kt
