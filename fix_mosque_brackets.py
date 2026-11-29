import re

with open('app/src/main/java/com/example/ui/components/NearbyMosqueFinderScreen.kt', 'r') as f:
    content = f.read()

target = '''                }
            }
        }
    }

    // Cami Detay Modalı'''

replacement = '''                }
            }
            }
        }
    }

    // Cami Detay Modalı'''

content = content.replace(target, replacement)

with open('app/src/main/java/com/example/ui/components/NearbyMosqueFinderScreen.kt', 'w') as f:
    f.write(content)
