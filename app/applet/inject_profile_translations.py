import re

with open("app/src/main/java/com/example/ui/theme/AppStrings.kt", "r") as f:
    content = f.read()

en_overrides = """    override val profileGuestName get() = "Believer"
    override val profileGoogleLinked get() = "Google Account Linked"
    override val profileGuestUser get() = "Guest User (Local Profile)"
    override val profileVerifiedGoogle get() = "✓ Verified with Google"
    override val profileLocalAccount get() = "Local Account"
    override val profileSignInBtn get() = "Sign In / Register"
    override val profileSignOutBtn get() = "Sign Out"
"""

ar_overrides = """    override val profileGuestName get() = "مؤمن"
    override val profileGoogleLinked get() = "حساب جوجل مرتبط"
    override val profileGuestUser get() = "مستخدم ضيف (حساب محلي)"
    override val profileVerifiedGoogle get() = "✓ موثق من جوجل"
    override val profileLocalAccount get() = "حساب محلي"
    override val profileSignInBtn get() = "تسجيل الدخول / إنشاء حساب"
    override val profileSignOutBtn get() = "تسجيل الخروج"
"""

id_overrides = """    override val profileGuestName get() = "Hamba Allah"
    override val profileGoogleLinked get() = "Akun Google Terhubung"
    override val profileGuestUser get() = "Tamu (Profil Lokal)"
    override val profileVerifiedGoogle get() = "✓ Terverifikasi dengan Google"
    override val profileLocalAccount get() = "Akun Lokal"
    override val profileSignInBtn get() = "Masuk / Daftar"
    override val profileSignOutBtn get() = "Keluar"
"""

ur_overrides = """    override val profileGuestName get() = "مومن"
    override val profileGoogleLinked get() = "گوگل اکاؤنٹ منسلک ہے"
    override val profileGuestUser get() = "مہمان صارف (مقامی پروفائل)"
    override val profileVerifiedGoogle get() = "✓ گوگل سے تصدیق شدہ"
    override val profileLocalAccount get() = "مقامی اکاؤنٹ"
    override val profileSignInBtn get() = "لاگ ان / رجسٹر کریں"
    override val profileSignOutBtn get() = "لاگ آؤٹ"
"""

content = content.replace("object EnglishStrings : AppStrings() {", f"object EnglishStrings : AppStrings() {{\n{en_overrides}")
content = content.replace("object ArabicStrings : AppStrings() {", f"object ArabicStrings : AppStrings() {{\n{ar_overrides}")
content = content.replace("object IndonesianStrings : AppStrings() {", f"object IndonesianStrings : AppStrings() {{\n{id_overrides}")
content = content.replace("object UrduStrings : AppStrings() {", f"object UrduStrings : AppStrings() {{\n{ur_overrides}")

with open("app/src/main/java/com/example/ui/theme/AppStrings.kt", "w") as f:
    f.write(content)

print("Successfully updated language overrides in AppStrings.kt")
