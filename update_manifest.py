with open("app/src/main/AndroidManifest.xml", "r") as f:
    c = f.read()

if "android.permission.ACCESS_BACKGROUND_LOCATION" not in c:
    c = c.replace('<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />', '<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />\n    <uses-permission android:name="android.permission.ACCESS_BACKGROUND_LOCATION" />')

with open("app/src/main/AndroidManifest.xml", "w") as f:
    f.write(c)
