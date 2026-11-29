with open("app/build.gradle.kts", "r") as f:
    c = f.read()

target = """    create("release") {
      val keystorePath = System.getenv("KEYSTORE_PATH") ?: "${rootDir}/my-upload-key.jks"
      storeFile = file(keystorePath)
      storePassword = System.getenv("STORE_PASSWORD")
      keyAlias = "upload"
      keyPassword = System.getenv("KEY_PASSWORD")
    }"""

replacement = """    create("release") {
      storeFile = file("${rootDir}/debug.keystore")
      storePassword = "android"
      keyAlias = "androiddebugkey"
      keyPassword = "android"
    }"""

c = c.replace(target, replacement)

# Increment versionCode to 3 just in case 2 is already taken or failed
c = c.replace('versionCode = 2', 'versionCode = 3')
# Also update versionName slightly to avoid confusion
c = c.replace('versionName = "1.0.1"', 'versionName = "1.0.2"')

with open("app/build.gradle.kts", "w") as f:
    f.write(c)
