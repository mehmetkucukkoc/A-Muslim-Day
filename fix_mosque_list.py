import re

with open('app/src/main/java/com/example/ui/components/NearbyMosqueFinderScreen.kt', 'r') as f:
    content = f.read()

# Change radius from 10000 to 5000
content = content.replace(
    'val live = com.example.util.MosqueHelper.fetchLiveMosquesFromOsm(loc.latitude, loc.longitude, 10000)',
    'val live = com.example.util.MosqueHelper.fetchLiveMosquesFromOsm(loc.latitude, loc.longitude, 5000)'
)

# Find the start and end of mosqueDatabase
start_str = 'val mosqueDatabase = remember(userLat, userLon, detectedCityName, currentCityLocation, liveOsmMosques) {'
# End of the block is around line 923. Let's find 'list\n    }'
end_str = '        list\n    }'

start_idx = content.find(start_str)
end_idx = content.find(end_str, start_idx) + len(end_str)

new_db_block = '''val mosqueDatabase = remember(userLat, userLon, detectedCityName, currentCityLocation, liveOsmMosques) {
        val list = mutableListOf<NearbyMosque>()
        
        // 1. CANLI HARİTA (OPENSTREETMAP) CAMİLERİ (Sadece gerçek camiler)
        if (liveOsmMosques.isNotEmpty()) {
            list.addAll(liveOsmMosques)
        }
        
        list
    }'''

content = content[:start_idx] + new_db_block + content[end_idx:]

with open('app/src/main/java/com/example/ui/components/NearbyMosqueFinderScreen.kt', 'w') as f:
    f.write(content)
