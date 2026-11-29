import re

with open('app/src/main/java/com/example/ui/MainScreen.kt', 'r') as f:
    content = f.read()

modal_code = '''
    interactiveTasbihDhikrTitle?.let { title ->
        val dhikr = uiState.dhikrs.find { it.title == title }
        if (dhikr != null) {
            com.example.ui.components.InteractiveTasbihModal(
                dhikr = dhikr,
                onIncrement = { viewModel.incrementDhikr(dhikr) },
                onDecrement = { viewModel.decrementDhikr(dhikr) },
                onReset = { viewModel.resetDhikr(dhikr) },
                onDismiss = { interactiveTasbihDhikrTitle = null }
            )
        }
    }

    if (showFavoritesScreen) {'''

if 'interactiveTasbihDhikrTitle?.let' not in content:
    content = content.replace('    if (showFavoritesScreen) {', modal_code)

with open('app/src/main/java/com/example/ui/MainScreen.kt', 'w') as f:
    f.write(content)
