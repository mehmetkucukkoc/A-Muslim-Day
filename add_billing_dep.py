with open("app/build.gradle.kts", "r") as f:
    c = f.read()

if "billingclient" not in c:
    c = c.replace('  implementation(libs.androidx.room.runtime)\n', '  implementation(libs.androidx.room.runtime)\n  implementation("com.android.billingclient:billing-ktx:6.2.1")\n')
    with open("app/build.gradle.kts", "w") as f:
        f.write(c)
