with open('app/src/main/java/com/example/ui/MainScreen.kt', 'r') as f:
    lines = f.readlines()

new_lines = []
for i, line in enumerate(lines):
    if i > 670 and i < 690:
        if "QuranReaderScreen," in line.replace(" ", ""):
            continue
    new_lines.append(line)

with open('app/src/main/java/com/example/ui/MainScreen.kt', 'w') as f:
    f.writelines(new_lines)
