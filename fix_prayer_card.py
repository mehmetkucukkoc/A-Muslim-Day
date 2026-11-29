import re

with open('app/src/main/java/com/example/ui/components/CompactNextPrayerCard.kt', 'r') as f:
    content = f.read()

target1 = '''    onOpenPrayerCheck: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {'''

replacement1 = '''    onOpenPrayerCheck: (() -> Unit)? = null,
    onRequestLocation: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {'''

content = content.replace(target1, replacement1)

target2 = '''                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )'''

replacement2 = '''                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (onRequestLocation != null) {
                                    Icon(
                                        imageVector = Icons.Default.MyLocation,
                                        contentDescription = "Konumumu Bul",
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp).clickable { onRequestLocation() }
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }'''

content = content.replace(target2, replacement2)

with open('app/src/main/java/com/example/ui/components/CompactNextPrayerCard.kt', 'w') as f:
    f.write(content)
