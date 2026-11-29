import os
import re

dir_path = "app/src/main/java/com/example/ui"

for root, dirs, files in os.walk(dir_path):
    for file in files:
        if file.endswith(".kt"):
            filepath = os.path.join(root, file)
            with open(filepath, 'r') as f:
                content = f.read()

            original_content = content

            # Remove gradients in Modifiers:
            # .background(Brush.linearGradient(item.gradientColors)) -> .background(item.gradientColors.first())
            # We can use regex to target Brush.linearGradient, Brush.verticalGradient, Brush.horizontalGradient inside .background()
            content = re.sub(
                r'\.background\((?:androidx\.compose\.ui\.graphics\.)?Brush\.(?:linear|vertical|horizontal)Gradient\(\s*(.*?)\s*\)\)',
                r'.background(\1.first())',
                content
            )

            # Some might just be list of colors like listOf(Color.Red, Color.Blue), .first() works on lists.
            
            # Brush as parameter: brush = Brush.linearGradient(colors)
            # This is harder because brush argument might be in Box, Text etc.
            # We can leave brush = Brush... as is since it's just a paint without 3D effect. Flat UI can have simple gradients as long as there is no shadow or bevel.

            if content != original_content:
                with open(filepath, 'w') as f:
                    f.write(content)
                print(f"Updated {filepath}")

