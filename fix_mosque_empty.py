import re

with open('app/src/main/java/com/example/ui/components/NearbyMosqueFinderScreen.kt', 'r') as f:
    content = f.read()

target = '''            // En Yakın 5 Cami Listesi
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                itemsIndexed(closestMosques, key = { _, item -> item.first.id }) { index, (mosque, distKm, bearing) ->'''

replacement = '''            // Yakın Cami Listesi
            if (closestMosques.isEmpty() && !isLocating) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(imageVector = Icons.Default.LocationOff, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(text = "5 km yakınınızda cami bulunamadı.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    itemsIndexed(closestMosques, key = { _, item -> item.first.id }) { index, (mosque, distKm, bearing) ->'''

content = content.replace(target, replacement)

target2 = '''                item {
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }'''

replacement2 = '''                item {
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
            }'''

content = content.replace(target2, replacement2)

with open('app/src/main/java/com/example/ui/components/NearbyMosqueFinderScreen.kt', 'w') as f:
    f.write(content)
