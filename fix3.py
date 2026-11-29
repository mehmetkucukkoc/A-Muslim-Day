with open("app/src/main/java/com/example/util/HijriCalendarHelper.kt", "r") as f:
    text = f.read()

# find "    data class UpcomingSpecialDay("
idx = text.find("    data class UpcomingSpecialDay(")
if idx != -1:
    before = text[:idx]
    # replace all closing braces at the end of before
    import re
    before = re.sub(r'\}\s*\}\s*$', '    }\n\n', before)
    text = before + text[idx:]

with open("app/src/main/java/com/example/util/HijriCalendarHelper.kt", "w") as f:
    f.write(text)
