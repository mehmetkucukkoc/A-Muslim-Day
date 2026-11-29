with open("app/build.gradle.kts", "r") as f:
    c = f.read()

target_signing = """    create("release") {
      storeFile = file("${rootDir}/debug.keystore")
      storePassword = "android"
      keyAlias = "androiddebugkey"
      keyPassword = "android"
    }"""

replacement_signing = """    create("release") {
      val keystorePath = System.getenv("KEYSTORE_PATH")
      if (keystorePath != null) {
        storeFile = file(keystorePath)
        storePassword = System.getenv("STORE_PASSWORD")
        keyAlias = System.getenv("KEY_ALIAS") ?: "upload"
        keyPassword = System.getenv("KEY_PASSWORD")
      } else {
        storeFile = file("${rootDir}/debug.keystore")
        storePassword = "android"
        keyAlias = "androiddebugkey"
        keyPassword = "android"
      }
    }"""

c = c.replace(target_signing, replacement_signing)

c = c.replace('versionCode = 3', 'versionCode = 4')
c = c.replace('versionName = "1.0.2"', 'versionName = "1.0.3"')

with open("app/build.gradle.kts", "w") as f:
    f.write(c)
