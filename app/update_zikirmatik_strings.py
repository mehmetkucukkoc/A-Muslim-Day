path = "app/src/main/java/com/example/ui/components/ZikirmatikScreen.kt"
with open(path, "r", encoding="utf-8") as f:
    content = f.read()

replacements = [
    ("\"Özel Zikir Ekle\"", "strings.addCustomDhikr"),
    ("\"Toplam: ${dhikr.totalEver + dhikr.count}\"", "\"${strings.totalLabel}: ${dhikr.totalEver + dhikr.count}\""),
    ("\"$target'li\"", "strings.targetCountLabel.replace(\"%d\", \"$target\")"),
    ("\"Sil\"", "strings.delete"),
    ("\"Sıfırla\"", "strings.resetDhikr"),
    ("contentDescription = \"Hedef Sayısı\"", "contentDescription = strings.dhikrTarget"),
    ("contentDescription = if (isExpanded) \"Kapat\" else \"Aç\"", "contentDescription = if (isExpanded) strings.collapse else strings.expand")
]

for old, new in replacements:
    if old in content:
        content = content.replace(old, new)
        print(f"Replaced: {old}")
    else:
        print(f"NOT FOUND: {old}")

with open(path, "w", encoding="utf-8") as f:
    f.write(content)
print("Done updating ZikirmatikScreen strings")
