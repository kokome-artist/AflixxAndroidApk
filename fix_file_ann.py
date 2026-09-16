import re

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    content = f.read()

content = content.replace("package com.example\n\n@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)\n\n", "package com.example\n")

content = "@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)\n" + content

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
    f.write(content)
