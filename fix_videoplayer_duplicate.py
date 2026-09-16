import re

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    content = f.read()

# Remove the leftover settingsButton block
leftover = re.search(r'val settingsButton = findViewById<View>\(androidx\.media3\.ui\.R\.id\.exo_settings\)\n                    settingsButton\?\.setOnClickListener \{.*?clearFlags\(android\.view\.WindowManager\.LayoutParams\.FLAG_NOT_FOCUSABLE\)\n                    }', content, re.DOTALL)

if leftover:
    content = content.replace(leftover.group(0), "")

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
    f.write(content)
