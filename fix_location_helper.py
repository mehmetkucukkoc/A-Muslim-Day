import re

with open('app/src/main/java/com/example/util/LocationHelper.kt', 'r') as f:
    content = f.read()

target = '''        // 3. If location found, resolve details and return CityLocation
        return if (detectedLocation != null) {
            getLocationDetails(context, detectedLocation.latitude, detectedLocation.longitude)
        } else {
            null
        }'''

replacement = '''        // 3. Fallback to IP-based location if device location fails (especially for emulators)
        if (detectedLocation == null) {
            try {
                val ipLocation = withTimeoutOrNull(3000L) {
                    kotlinx.coroutines.Dispatchers.IO.let { ioDispatcher ->
                        kotlinx.coroutines.withContext(ioDispatcher) {
                            val url = java.net.URL("http://ip-api.com/json")
                            val connection = url.openConnection() as java.net.HttpURLConnection
                            connection.requestMethod = "GET"
                            connection.connectTimeout = 3000
                            connection.readTimeout = 3000
                            if (connection.responseCode == 200) {
                                val response = connection.inputStream.bufferedReader().use { it.readText() }
                                val jsonObject = org.json.JSONObject(response)
                                val lat = jsonObject.getDouble("lat")
                                val lon = jsonObject.getDouble("lon")
                                val loc = Location("")
                                loc.latitude = lat
                                loc.longitude = lon
                                loc
                            } else null
                        }
                    }
                }
                if (ipLocation != null) {
                    detectedLocation = ipLocation
                }
            } catch (e: Exception) {
                // Ignore IP fallback error
            }
        }

        // 4. If location found, resolve details and return CityLocation
        return if (detectedLocation != null) {
            getLocationDetails(context, detectedLocation.latitude, detectedLocation.longitude)
        } else {
            null
        }'''

content = content.replace(target, replacement)

with open('app/src/main/java/com/example/util/LocationHelper.kt', 'w') as f:
    f.write(content)
