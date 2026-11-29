with open("app/build.gradle.kts", "r") as f:
    c = f.read()

c = c.replace('targetSdk = 34', 'targetSdk = 35')
c = c.replace('versionCode = 4', 'versionCode = 5')
c = c.replace('versionName = "1.0.3"', 'versionName = "1.0.4"')

with open("app/build.gradle.kts", "w") as f:
    f.write(c)
