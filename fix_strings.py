import re

with open("app/src/main/java/com/example/ui/theme/AppStrings.kt", "r") as f:
    lines = f.readlines()

new_lines = []
skip = False
for line in lines:
    if line.strip().startswith("override val worshipNameLabel") or \
       line.strip().startswith("override val worshipNamePlaceholder") or \
       line.strip().startswith("override val worshipCategoryLabel") or \
       line.strip().startswith("override val worshipTimeLabel") or \
       line.strip().startswith("override val worshipDescLabel") or \
       line.strip().startswith("override val worshipDescPlaceholder") or \
       line.strip().startswith("override val worshipVirtueLabel") or \
       line.strip().startswith("override val worshipVirtuePlaceholder") or \
       line.strip().startswith("override val addBtn"):
        continue
    new_lines.append(line)

with open("app/src/main/java/com/example/ui/theme/AppStrings.kt", "w") as f:
    f.writelines(new_lines)
