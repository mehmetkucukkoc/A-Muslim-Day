import re

with open("app/src/main/java/com/example/ui/components/CustomWorshipDialog.kt", "r") as f:
    content = f.read()

content = content.replace('Text("İbadet Adı *")', 'Text(strings.worshipNameLabel)')
content = content.replace('Text("Örn: 10 Sayfa Cevşen Okuma, Kaza Namazı")', 'Text(strings.worshipNamePlaceholder)')

content = content.replace('Text("Kategori: ${selectedCategory.displayName}")', 'Text("${strings.worshipCategoryLabel} ${selectedCategory.displayName}")')
content = content.replace('Text("Zaman: ${getPeriodTitle(selectedPeriod)}")', 'Text("${strings.worshipTimeLabel} ${getPeriodTitle(selectedPeriod)}")')

content = content.replace('Text("Açıklama (İsteğe bağlı)")', 'Text(strings.worshipDescLabel)')
content = content.replace('Text("Örn: Her gün 2 rekat kaza veya 1 cüz dinleme")', 'Text(strings.worshipDescPlaceholder)')

content = content.replace('Text("Fazilet / Not (İsteğe bağlı)")', 'Text(strings.worshipVirtueLabel)')
content = content.replace('Text("Kişisel niyet veya hadis notu")', 'Text(strings.worshipVirtuePlaceholder)')

content = content.replace('Text("Ekle")', 'Text(strings.addBtn)')
content = content.replace('Text("İptal")', 'Text(strings.cancel)')

with open("app/src/main/java/com/example/ui/components/CustomWorshipDialog.kt", "w") as f:
    f.write(content)
