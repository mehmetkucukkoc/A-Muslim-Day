import re

with open('app/src/main/java/com/example/ui/components/QiblaCompassScreen.kt', 'r') as f:
    content = f.read()

content = content.replace(".verticalScroll(rememberScrollState())", ".verticalScroll(rememberScrollState())\n            .statusBarsPadding()")

with open('app/src/main/java/com/example/ui/components/QiblaCompassScreen.kt', 'w') as f:
    f.write(content)

