import re

with open('app/src/main/java/com/example/ui/MainScreen.kt', 'r') as f:
    content = f.read()

old_box = """    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {"""

new_box = """    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {"""

if old_box in content:
    content = content.replace(old_box, new_box)
    with open('app/src/main/java/com/example/ui/MainScreen.kt', 'w') as f:
        f.write(content)
        print("Updated MainScreen.kt")
else:
    print("Could not find box in MainScreen.kt")

