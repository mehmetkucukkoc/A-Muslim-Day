import re

with open('app/src/main/java/com/example/ui/MainScreen.kt', 'r') as f:
    content = f.read()

target = '''                            CompactNextPrayerCard(
                                prayerTimes = uiState.prayerTimes,
                                selectedCity = uiState.selectedCity,
                                onCitySelected = { viewModel.setCity(it) },
                                onOpenNotificationSettings = { showNotificationSettings = true },
                                onOpenPrayerCheck = { viewModel.openPrayerCheckPromptManual() }
                            )'''

replacement = '''                            CompactNextPrayerCard(
                                prayerTimes = uiState.prayerTimes,
                                selectedCity = uiState.selectedCity,
                                onCitySelected = { viewModel.setCity(it) },
                                onOpenNotificationSettings = { showNotificationSettings = true },
                                onOpenPrayerCheck = { viewModel.openPrayerCheckPromptManual() },
                                onRequestLocation = { viewModel.fetchCurrentLocation(context) }
                            )'''

content = content.replace(target, replacement)

with open('app/src/main/java/com/example/ui/MainScreen.kt', 'w') as f:
    f.write(content)
