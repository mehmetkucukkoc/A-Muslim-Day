with open("app/src/main/java/com/example/ui/components/RamadanSpecialBanner.kt", "r") as f:
    lines = f.readlines()

new_lines = []
for line in lines:
    if line.strip() == "}":
        if len(new_lines) > 0 and new_lines[-1].strip() == ")":
            # Might be the wrong order
            pass
    new_lines.append(line)

# Let's just do it manually with python
content = "".join(lines)
content = content.replace("                    }\n                    )", "                    )\n                    }")
with open("app/src/main/java/com/example/ui/components/RamadanSpecialBanner.kt", "w") as f:
    f.write(content)
