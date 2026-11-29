with open('app/src/main/java/com/example/ui/WorshipViewModel.kt', 'r') as f:
    content = f.read()

content = content.replace("        _uiState.update { it.copy(prayerTimes = updatedTimes) }\n    }\n    }", "        _uiState.update { it.copy(prayerTimes = updatedTimes) }\n    }")

with open('app/src/main/java/com/example/ui/WorshipViewModel.kt', 'w') as f:
    f.write(content)
