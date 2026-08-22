import os

path = "app/src/main/java/com/example/ui/components/ZikirmatikScreen.kt"
with open(path, "r", encoding="utf-8") as f:
    content = f.read()

replacements = [
    ("\"Özel Zikir Ekle\"", "strings.addCustomDhikr"),
    ("\"Aradığınız kriterlere uygun zikir veya vird bulunamadı.\"", "strings.noDhikrFound"),
    ("\"Tur $tour\"", "\"${strings.tourLabel} $tour\""),
    ("\"Toplam: $count zikir\"", "\"${strings.totalLabel}: $count ${strings.dhikrLabel}\""),
    ("\"Başla\"", "strings.startDhikr"),
    ("\"Toplam: ${dhikr.totalEver + dhikr.count}\"", "\"${strings.totalLabel}: ${dhikr.totalEver + dhikr.count}\""),
    ("\"$target'li\"", "strings.targetCountLabel.format(target)"),
    ("\"Sıfırla\"", "strings.resetDhikr"),
    ("\"Sil\"", "strings.delete"),
    ("\"Özel Vird & Hedef Ekle\"", "strings.addCustomVirdAndTarget"),
    ("\"Hazır Vird Şablonları:\"", "strings.presetTemplatesLabel"),
    ("\"Hedef Sayısını Düzenle\"", "strings.editTargetTitle"),
    ("\"${dhikr.title} için yeni hedef belirleyin:\"", "strings.setNewTargetPrompt.format(dhikr.title)"),
    ("contentDescription = \"Hedef Sayısı\"", "contentDescription = strings.dhikrTarget"),
    ("contentDescription = \"Ara\"", "contentDescription = null"),
    ("contentDescription = \"Temizle\"", "contentDescription = strings.cancel")
]

for old, new in replacements:
    if old in content:
        content = content.replace(old, new)
        print(f"Replaced: {old}")
    else:
        print(f"NOT FOUND: {old}")

with open(path, "w", encoding="utf-8") as f:
    f.write(content)
print("Done")
