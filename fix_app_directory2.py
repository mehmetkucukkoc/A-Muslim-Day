with open('app/src/main/java/com/example/ui/components/AppDirectoryGridScreen.kt', 'r') as f:
    content = f.read()

content = content.replace('''            // 11. Favorilerim
            ModernFeatureItem(
                id = "favorites",
                title = strings.gridFavorites,
                icon = Icons.Default.Bookmark,
                gradientColors = listOf(Color(0xFF6366F1), Color(0xFF8B5CF6))
            ),''', '''            // 11. Favorilerim
            ModernFeatureItem(
                id = "favorites",
                title = strings.gridFavorites,
                icon = Icons.Default.Bookmark,
                gradientColors = listOf(Color(0xFFD97706), Color(0xFFF59E0B))
            ),''')

with open('app/src/main/java/com/example/ui/components/AppDirectoryGridScreen.kt', 'w') as f:
    f.write(content)
