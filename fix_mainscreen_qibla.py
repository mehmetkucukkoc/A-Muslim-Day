import re

with open('app/src/main/java/com/example/ui/MainScreen.kt', 'r') as f:
    content = f.read()

target = '''        com.example.ui.components.QiblaCompassScreen(
            selectedCity = uiState.selectedCity,
            onClose = { showQiblaCompass = false },
            onRequestCurrentLocation = { },
            currentLanguage = uiState.userProfile.language
        )'''

replacement = '''        com.example.ui.components.QiblaCompassScreen(
            selectedCity = uiState.selectedCity,
            onClose = { showQiblaCompass = false },
            onRequestCurrentLocation = { viewModel.fetchCurrentLocation(context) },
            currentLanguage = uiState.userProfile.language
        )'''

content = content.replace(target, replacement)

with open('app/src/main/java/com/example/ui/MainScreen.kt', 'w') as f:
    f.write(content)
