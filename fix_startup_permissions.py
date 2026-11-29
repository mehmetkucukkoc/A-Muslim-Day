import re

with open("app/src/main/java/com/example/MainActivity.kt", "r") as f:
    content = f.read()

# Uygulama acilista direkt konum istemesin. Bunu kapatıyoruz.
# Ancak bildirim iznini hala isteyebilir, o Android 13 kurali.
replacement = """
                LaunchedEffect(Unit) {
                    val permissionsToRequest = mutableListOf<String>()
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                            permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                    
                    // We only request notification on startup. Location is requested ONLY when the user clicks 'Find Mosques'.
                    val fineLocationGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    val coarseLocationGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    
                    if (fineLocationGranted || coarseLocationGranted) {
                        viewModel.fetchCurrentLocation(context)
                    }
                    
                    if (permissionsToRequest.isNotEmpty()) {
                        try {
                            permissionLauncher.launch(permissionsToRequest.toTypedArray())
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
"""

# Regex ile o LaunchedEffect blogunu degistirelim
pattern = re.compile(r'LaunchedEffect\(Unit\) \{.*?(?=AnimatedContent)', re.DOTALL)
content = pattern.sub(replacement, content)

with open("app/src/main/java/com/example/MainActivity.kt", "w") as f:
    f.write(content)
