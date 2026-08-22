path = "app/src/main/java/com/example/ui/components/ZikirmatikScreen.kt"
with open(path, "r", encoding="utf-8") as f:
    content = f.read()

replacements = [
    ("contentDescription = \"Ara\"", "contentDescription = strings.searchDhikrPlaceholder"),
    ("contentDescription = \"Temizle\"", "contentDescription = strings.cancel"),
    ("text = \"Aradığınız kriterlere uygun zikir veya vird bulunamadı.\"", "text = strings.noDhikrFound"),
    ("contentDescription = \"Tamamlandı\"", "contentDescription = strings.completedAction"),
    ("text = if (tour > 0) \"Tur $tour\" else \"Tamam\"", "text = if (tour > 0) \"${strings.tourLabel} $tour\" else strings.completeAction"),
    ("val categoryLabel = if (isCustomItem) \"Özel Vird\" else meta?.category", "val categoryLabel = if (isCustomItem) strings.customVirdsCategory else (meta?.category ?: \"\")"),
    ("text = \"Tur $tour\"", "text = \"${strings.tourLabel} $tour\""),
    ("text = \"Toplam: $count zikir\"", "text = \"${strings.totalLabel}: $count ${strings.dhikrLabel}\""),
    ("text = \"Başla\"", "text = strings.startDhikr"),
]

for old, new in replacements:
    if old in content:
        content = content.replace(old, new)
        print(f"Replaced: {old}")
    else:
        print(f"NOT FOUND: {old}")

with open(path, "w", encoding="utf-8") as f:
    f.write(content)
print("Updated remaining ZikirmatikScreen strings")
