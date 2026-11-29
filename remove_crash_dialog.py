import re

with open('app/src/main/java/com/example/MainActivity.kt', 'r') as f:
    content = f.read()

# The pattern to remove
pattern = r'\s*val crashPrefs = getSharedPreferences\("CrashPrefs", Context\.MODE_PRIVATE\).*?\.show\(\)\n\s*\}'

# Remove using dotall
content = re.sub(pattern, '', content, flags=re.DOTALL)

with open('app/src/main/java/com/example/MainActivity.kt', 'w') as f:
    f.write(content)
