with open('app/src/main/java/com/example/ui/MainScreen.kt', 'r') as f:
    content = f.read()

content = content.replace('        QuranReaderScreen,', '        QuranReaderScreen(')

with open('app/src/main/java/com/example/ui/MainScreen.kt', 'w') as f:
    f.write(content)
