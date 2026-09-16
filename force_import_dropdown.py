import re

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    content = f.read()

imports = """
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
"""

# Insert right after package
content = content.replace("package com.example", "package com.example\n" + imports)

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
    f.write(content)

