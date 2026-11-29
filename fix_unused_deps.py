with open("app/build.gradle.kts", "r") as f:
    c = f.read()

deps_to_comment = [
    "implementation(libs.converter.moshi)",
    "implementation(libs.firebase.ai)",
    "implementation(libs.androidx.credentials)",
    "implementation(libs.androidx.credentials.play.services)",
    "implementation(libs.googleid)",
    "implementation(libs.firebase.appcheck.recaptcha)",
    "implementation(libs.logging.interceptor)",
    "implementation(libs.okhttp)",
    "implementation(libs.retrofit)",
    '\"ksp\"(libs.moshi.kotlin.codegen)'
]

for dep in deps_to_comment:
    if dep in c and not ("// " + dep) in c:
        c = c.replace(dep, "// " + dep)

with open("app/build.gradle.kts", "w") as f:
    f.write(c)
