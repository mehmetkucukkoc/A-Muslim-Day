with open("app/src/main/java/com/example/util/HijriCalendarHelper.kt", "r") as f:
    text = f.read()

# I will replace the end part
old_part = """    }
}

    data class UpcomingSpecialDay(
        val title: String,
        val description: String,
        val gregorianDate: java.util.Date,
        val remainingDays: Int
    )"""

new_part = """    }

    data class UpcomingSpecialDay(
        val title: String,
        val description: String,
        val gregorianDate: java.util.Date,
        val remainingDays: Int
    )"""

if old_part in text:
    text = text.replace(old_part, new_part)

# Also check for double braces at the end
if text.strip().endswith("}\n}"):
    pass # Wait, we need it to end with ONE brace for the object?
    # No, it should end with `}` for `object` and we put it inside.

