import re

with open('app/src/main/java/com/example/ui/components/NearbyMosqueFinderScreen.kt', 'r') as f:
    content = f.read()

target = '''    // KONUMA GÖRE OTOMATİK OLARAK EN YAKIN 5 CAMİ SIRALANIP YÜKLENİR
    val top5ClosestMosques = remember(mosqueDatabase, userLat, userLon) {
        mosqueDatabase
            .map { mosque ->
                val distKm = calculateDistanceKm(userLat, userLon, mosque.latitude, mosque.longitude)
                val bearing = calculateBearing(userLat, userLon, mosque.latitude, mosque.longitude)
                Triple(mosque, distKm, bearing)
            }
            .sortedBy { it.second } // En yakından en uzağa
            .take(5) // Kesinlikle en yakın 5 cami
    }'''

replacement = '''    // KONUMA GÖRE OTOMATİK OLARAK 5KM İÇİNDEKİ CAMİLER SIRALANIP YÜKLENİR
    val closestMosques = remember(mosqueDatabase, userLat, userLon) {
        mosqueDatabase
            .map { mosque ->
                val distKm = calculateDistanceKm(userLat, userLon, mosque.latitude, mosque.longitude)
                val bearing = calculateBearing(userLat, userLon, mosque.latitude, mosque.longitude)
                Triple(mosque, distKm, bearing)
            }
            .filter { it.second <= 5.0 } // 5 km yarıçapındaki camiler
            .sortedBy { it.second } // En yakından en uzağa
    }'''

content = content.replace(target, replacement)
content = content.replace('top5ClosestMosques', 'closestMosques')

with open('app/src/main/java/com/example/ui/components/NearbyMosqueFinderScreen.kt', 'w') as f:
    f.write(content)
