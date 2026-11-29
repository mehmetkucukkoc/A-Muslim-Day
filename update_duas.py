import re

with open('app/src/main/java/com/example/ui/components/DuasAndResourcesScreen.kt', 'r') as f:
    content = f.read()

target = '''            // Virtue & Source (when present)
            if (displayVirtue.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = displayVirtue,
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                }
            }'''

replacement = target + '''

            if (onOpenZikirmatik != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { onOpenZikirmatik(displayTitle, dua.arabic, displayMeaning) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.TouchApp,
                        contentDescription = "Zikirmatikte Çek",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Zikir Olarak Çek",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }'''

content = content.replace(target, replacement)

with open('app/src/main/java/com/example/ui/components/DuasAndResourcesScreen.kt', 'w') as f:
    f.write(content)
