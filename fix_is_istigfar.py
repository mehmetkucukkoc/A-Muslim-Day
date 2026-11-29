with open('app/src/main/java/com/example/ui/components/DuasAndResourcesScreen.kt', 'r') as f:
    lines = f.readlines()

new_lines = []
skip = False
for line in lines:
    if "val isIstigfarOrZikir" in line:
        skip = True
        continue
    if skip:
        if "ignoreCase" in line or "Zikir" in line or "Tesbih" in line:
            if ")" in line and not "||" in line:
                skip = False
            continue
        else:
            skip = False
    new_lines.append(line)

with open('app/src/main/java/com/example/ui/components/DuasAndResourcesScreen.kt', 'w') as f:
    f.writelines(new_lines)
