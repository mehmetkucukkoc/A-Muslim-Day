with open('app/src/main/java/com/example/ui/MainScreen.kt', 'r') as f:
    lines = f.readlines()

new_lines = []
for i, line in enumerate(lines):
    if "QuranReaderScreen" in line and "," in line:
        line = line.replace(",", "(")
    new_lines.append(line)

with open('app/src/main/java/com/example/ui/MainScreen.kt', 'w') as f:
    f.writelines(new_lines)
