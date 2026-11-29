import re

new_strings = {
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

# I noticed the output was 9, meaning only the base strings are there. The overrides are missing. Let's add them back correctly.

def add_override(lang_class, lang_dict, text):
    lines = text.split('\n')
    for i, line in enumerate(lines):
        if line.startswith(f"class {lang_class}"):
            # find where to insert
            for j in range(i, len(lines)):
                if "override val addCustomWorshipDesc" in lines[j]:
                    # insert after this line
                    insert_lines = [f"    override val {k} get() = {v}" for k, v in lang_dict.items()]
                    return '\n'.join(lines[:j+1] + insert_lines + lines[j+1:])
    return text
    
content = add_override("EnglishStrings", new_strings["en"], content)
content = add_override("ArabicStrings", new_strings["ar"], content)
content = add_override("IndonesianStrings", new_strings["id"], content)
content = add_override("UrduStrings", new_strings["ur"], content)

with open("app/src/main/java/com/example/ui/theme/AppStrings.kt", "w") as f:
    f.write(content)
