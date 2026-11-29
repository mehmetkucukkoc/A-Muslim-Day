import re

with open('app/src/main/java/com/example/ui/components/QiblaCompassScreen.kt', 'r') as f:
    content = f.read()

pattern = r'\.size\(280\.dp\)[\s\S]*?\.clip\(CircleShape\)'
replacement = r'.size(280.dp)\n                .clip(CircleShape)'
content = re.sub(pattern, replacement, content)

with open('app/src/main/java/com/example/ui/components/QiblaCompassScreen.kt', 'w') as f:
    f.write(content)
