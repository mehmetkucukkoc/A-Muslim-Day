import re

with open('app/src/main/java/com/example/ui/MainScreen.kt', 'r') as f:
    content = f.read()

# Add state
if 'var interactiveTasbihDhikrTitle' not in content:
    content = content.replace(
        'var showFavoritesScreen by remember { mutableStateOf(false) }',
        'var showFavoritesScreen by remember { mutableStateOf(false) }\n    var interactiveTasbihDhikrTitle by remember { mutableStateOf<String?>(null) }'
    )

# Change onOpenZikirmatik
old_open_zikir = '''                        onOpenZikirmatik = { title, arabic, meaning ->
                            val exists = uiState.dhikrs.any { it.title == title }
                            if (!exists) {
                                viewModel.addCustomDhikr(title, arabic, meaning, 33)
                            }
                            viewModel.setTab(800)
                        },'''

new_open_zikir = '''                        onOpenZikirmatik = { title, arabic, meaning ->
                            val exists = uiState.dhikrs.any { it.title == title }
                            if (!exists) {
                                viewModel.addCustomDhikr(title, arabic, meaning, 33)
                            }
                            interactiveTasbihDhikrTitle = title
                        },'''
content = content.replace(old_open_zikir, new_open_zikir)

# Add InteractiveTasbihModal at the bottom, just before the closing brace of MainScreen
# Let's find a good place.
# We have a bunch of if (showXYZ) { ... } near the end of MainScreen.kt
# Let's find `if (showFavoritesScreen) {`
