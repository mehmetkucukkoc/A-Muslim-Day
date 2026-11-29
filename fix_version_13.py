import re

with open("app/build.gradle.kts", "r") as f:
    c = f.read()

c = re.sub(r'versionCode\s*=\s*\d+', 'versionCode = 11', c)
c = re.sub(r'versionName\s*=\s*".*?"', 'versionName = "11.0"', c)

with open("app/build.gradle.kts", "w") as f:
    f.write(c)
