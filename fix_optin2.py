import re

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    content = f.read()

# Remove @file:OptIn
content = content.replace("@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)\n", "")

# Remove any @OptIn around VideoPlayerScreen
content = re.sub(r'(@OptIn\([^\)]+\)\s*)+', '', content)
content = re.sub(r'(@Composable\s*)+fun VideoPlayerScreen\(', '@androidx.compose.material3.ExperimentalMaterial3Api\n@Composable\nfun VideoPlayerScreen(', content)

# Wait, if I use @OptIn on the function, it works.
# Or better, just add @OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class) to the function
content = content.replace("@androidx.compose.material3.ExperimentalMaterial3Api\n@Composable\nfun VideoPlayerScreen(", "@androidx.annotation.OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)\n@Composable\nfun VideoPlayerScreen(")

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
    f.write(content)
