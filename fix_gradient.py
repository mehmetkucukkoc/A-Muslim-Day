import re

with open('app/src/main/java/com/example/ui/components/GradientHeader.kt', 'r') as f:
    content = f.read()

content = content.replace("modifier = modifier.fillMaxWidth(),", "modifier = modifier.fillMaxWidth().statusBarsPadding(),")

with open('app/src/main/java/com/example/ui/components/GradientHeader.kt', 'w') as f:
    f.write(content)
