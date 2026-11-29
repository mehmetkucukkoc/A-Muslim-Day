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

            # Replace CardDefaults.cardElevation
            content = re.sub(r'CardDefaults\.cardElevation\([^)]+\)', 'CardDefaults.cardElevation(defaultElevation = 0.dp)', content)
            
            # Replace ButtonDefaults.buttonElevation
            content = re.sub(r'ButtonDefaults\.buttonElevation\([^)]+\)', 'ButtonDefaults.buttonElevation(defaultElevation = 0.dp)', content)

            # Replace shadowElevation = ...
            content = re.sub(r'shadowElevation\s*=\s*[^,\)\n]+', 'shadowElevation = 0.dp', content)
            
            # Remove .shadow(...)
            # shadow can be .shadow(elevation = 3.dp, ...)
            # We will use a non-greedy regex, but need to be careful about nested parentheses.
            # Usually .shadow doesn't have nested parens other than maybe a copy() or color.
            # Let's just do a simple replacement for single line shadows.
            content = re.sub(r'\.shadow\([^)]+\)', '', content)
            
            # Also handle multiline shadow in QiblaCompassScreen.kt
            content = re.sub(r'\.shadow\([\s\S]*?elevation\s*=[^\)]+\)', '', content)

            # Let's make borders subtle everywhere if they exist
            # For BorderStroke(1.dp, Color...) we can leave it as it contributes to flat design.

            if content != original_content:
                with open(filepath, 'w') as f:
                    f.write(content)
                print(f"Updated {filepath}")

