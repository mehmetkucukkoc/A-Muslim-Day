with open("app/build.gradle.kts", "r") as f:
    c = f.read()

c = c.replace('targetSdk = 35', 'targetSdk = 36')
c = c.replace('versionCode = 5', 'versionCode = 6')
c = c.replace('versionName = "1.0.4"', 'versionName = "1.0.5"')

with open("app/build.gradle.kts", "w") as f:
    f.write(c)
