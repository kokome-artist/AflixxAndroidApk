import re

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    content = f.read()

# Remove all annotations from the function
content = re.sub(r'@OptIn\(androidx\.compose\.material3\.ExperimentalMaterial3Api::class\)\s*\n', '', content)
content = re.sub(r'(@Composable\s*)+fun VideoPlayerScreen\(', '@Composable\nfun VideoPlayerScreen(', content)

# Ensure there's only ONE @Composable above VideoPlayerScreen (just to be safe)
content = re.sub(r'(@Composable\s*)+fun VideoPlayerScreen\(', '@Composable\nfun VideoPlayerScreen(', content)

# Add file level opt-in
content = content.replace("package com.example\n", "package com.example\n\n@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)\n\n", 1)

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
    f.write(content)
