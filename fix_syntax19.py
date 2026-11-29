with open('app/src/main/java/com/example/ui/MainScreen.kt', 'r') as f:
    lines = f.readlines()

new_lines = []
for line in lines:
    if "QuranReaderScreen" in line and "," in line:
        pass
    else:
        new_lines.append(line)

with open('app/src/main/java/com/example/ui/MainScreen.kt', 'w') as f:
    f.writelines(new_lines)
