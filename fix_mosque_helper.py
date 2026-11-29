import re

with open('app/src/main/java/com/example/util/MosqueHelper.kt', 'r') as f:
    content = f.read()

target = 'out center 20;'
replacement = 'out center 100;'

content = content.replace(target, replacement)

with open('app/src/main/java/com/example/util/MosqueHelper.kt', 'w') as f:
    f.write(content)
