with open("app/build.gradle.kts", "r") as f:
    c = f.read()
c = c.replace("  implementation(libs.coil.compose)\n", "  implementation(\"androidx.work:work-runtime-ktx:2.9.0\")\n  implementation(libs.coil.compose)\n")
with open("app/build.gradle.kts", "w") as f:
    f.write(c)
