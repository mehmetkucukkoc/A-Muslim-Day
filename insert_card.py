with open("app/src/main/java/com/example/ui/components/DuasAndResourcesScreen.kt", "r") as f:
    text = f.read()

# Add a call to UpcomingSpecialDaysCard() right after:
#         Spacer(modifier = Modifier.height(10.dp))
#
#         // Search Bar

target = "        Spacer(modifier = Modifier.height(10.dp))\n\n        // Search Bar"
replacement = "        Spacer(modifier = Modifier.height(10.dp))\n\n        UpcomingSpecialDaysCard()\n\n        // Search Bar"

if target in text:
    text = text.replace(target, replacement)
else:
    print("Could not find target block!")

with open("app/src/main/java/com/example/ui/components/DuasAndResourcesScreen.kt", "w") as f:
    f.write(text)
