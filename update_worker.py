with open("app/src/main/java/com/example/util/LocationUpdateWorker.kt", "r") as f:
    c = f.read()

c = c.replace("val locationHelper = LocationHelper()\n            val location = locationHelper.getCurrentLocation(applicationContext)", "val location = LocationHelper.getCurrentLocation(applicationContext)")

with open("app/src/main/java/com/example/util/LocationUpdateWorker.kt", "w") as f:
    f.write(c)
