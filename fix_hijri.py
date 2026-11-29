with open("app/src/main/java/com/example/util/HijriCalendarHelper.kt", "r") as f:
    text = f.read()

# find "    }\n}\n    data class UpcomingSpecialDay"
idx = text.find("    }\n}\n    data class UpcomingSpecialDay")
if idx != -1:
    text = text[:idx] + "    }\n\n    data class UpcomingSpecialDay" + text[idx + len("    }\n}\n    data class UpcomingSpecialDay"):]

with open("app/src/main/java/com/example/util/HijriCalendarHelper.kt", "w") as f:
    f.write(text)
