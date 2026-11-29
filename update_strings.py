import re

new_strings = {
    "base": {
        "worshipNameLabel": '"İbadet Adı *"',
        "worshipNamePlaceholder": '"Örn: 10 Sayfa Cevşen Okuma, Kaza Namazı"',
        "worshipCategoryLabel": '"Kategori: "',
        "worshipTimeLabel": '"Zaman: "',
        "worshipDescLabel": '"Açıklama (İsteğe bağlı)"',
        "worshipDescPlaceholder": '"Örn: Her gün 2 rekat kaza veya 1 cüz dinleme"',
        "worshipVirtueLabel": '"Fazilet / Not (İsteğe bağlı)"',
        "worshipVirtuePlaceholder": '"Kişisel niyet veya hadis notu"',
        "addBtn": '"Ekle"'
    },
    "en": {
        "worshipNameLabel": '"Worship Name *"',
        "worshipNamePlaceholder": '"e.g. 10 Pages of Quran, Qadha Prayer"',
        "worshipCategoryLabel": '"Category: "',
        "worshipTimeLabel": '"Time: "',
        "worshipDescLabel": '"Description (Optional)"',
        "worshipDescPlaceholder": '"e.g. 2 rakats every day"',
        "worshipVirtueLabel": '"Virtue / Note (Optional)"',
        "worshipVirtuePlaceholder": '"Personal intention or hadith note"',
        "addBtn": '"Add"'
    },
    "ar": {
        "worshipNameLabel": '"اسم العبادة *"',
        "worshipNamePlaceholder": '"مثل: قراءة 10 صفحات من القرآن، صلاة القضاء"',
        "worshipCategoryLabel": '"الفئة: "',
        "worshipTimeLabel": '"الوقت: "',
        "worshipDescLabel": '"الوصف (اختياري)"',
        "worshipDescPlaceholder": '"مثل: ركعتين كل يوم"',
        "worshipVirtueLabel": '"الفضل / الملاحظة (اختياري)"',
        "worshipVirtuePlaceholder": '"نية شخصية أو ملاحظة حديث"',
        "addBtn": '"إضافة"'
    },
    "id": {
        "worshipNameLabel": '"Nama Ibadah *"',
        "worshipNamePlaceholder": '"Contoh: 10 Halaman Al-Qur\'an, Shalat Qadha"',
        "worshipCategoryLabel": '"Kategori: "',
        "worshipTimeLabel": '"Waktu: "',
        "worshipDescLabel": '"Deskripsi (Opsional)"',
        "worshipDescPlaceholder": '"Contoh: 2 rakaat setiap hari"',
        "worshipVirtueLabel": '"Keutamaan / Catatan (Opsional)"',
        "worshipVirtuePlaceholder": '"Niat pribadi atau catatan hadis"',
        "addBtn": '"Tambah"'
    },
    "ur": {
        "worshipNameLabel": '"عبادت کا نام *"',
        "worshipNamePlaceholder": '"مثال: قرآن کے 10 صفحات، قضا نماز"',
        "worshipCategoryLabel": '"زمرہ: "',
        "worshipTimeLabel": '"وقت: "',
        "worshipDescLabel": '"تفصیل (اختیاری)"',
        "worshipDescPlaceholder": '"مثال: ہر دن 2 رکعت"',
        "worshipVirtueLabel": '"فضیلت / نوٹ (اختیاری)"',
        "worshipVirtuePlaceholder": '"ذاتی نیت یا حدیث کا نوٹ"',
        "addBtn": '"شامل کریں"'
    }
}

with open("app/src/main/java/com/example/ui/theme/AppStrings.kt", "r") as f:
    content = f.read()

# Insert into Base AppStrings
base_insert = "\n".join([f"    open val {k}: String = {v}" for k, v in new_strings["base"].items()])
content = re.sub(r'(open val addCustomWorshipDesc: String = [^\n]+\n)', r'\1' + base_insert + '\n', content, count=1)

# Insert into EnglishStrings
en_insert = "\n".join([f"    override val {k} get() = {v}" for k, v in new_strings["en"].items()])
content = re.sub(r'(override val addCustomWorshipDesc get\(\) = [^\n]+\n)', r'\1' + en_insert + '\n', content, count=1)

# Insert into ArabicStrings
ar_insert = "\n".join([f"    override val {k} get() = {v}" for k, v in new_strings["ar"].items()])
content = re.sub(r'(override val addCustomWorshipDesc get\(\) = [^\n]+\n)', r'\1' + ar_insert + '\n', content, count=1)

# Insert into IndonesianStrings
id_insert = "\n".join([f"    override val {k} get() = {v}" for k, v in new_strings["id"].items()])
content = re.sub(r'(override val addCustomWorshipDesc get\(\) = [^\n]+\n)', r'\1' + id_insert + '\n', content, count=1)

# Insert into UrduStrings
ur_insert = "\n".join([f"    override val {k} get() = {v}" for k, v in new_strings["ur"].items()])
content = re.sub(r'(override val addCustomWorshipDesc get\(\) = [^\n]+\n)', r'\1' + ur_insert + '\n', content, count=1)


with open("app/src/main/java/com/example/ui/theme/AppStrings.kt", "w") as f:
    f.write(content)
