path = "app/src/main/java/com/example/ui/components/ZikirmatikScreen.kt"
with open(path, "rb") as f:
    raw = f.read()

content = raw.replace(b"\r\n", b"\n")
with open(path, "wb") as f:
    f.write(content)
print("Converted CRLF to LF")
