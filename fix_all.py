import re

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    content = f.read()

# Remove all existing @OptIn(ExperimentalMaterial3Api::class) and @Composable above VideoPlayerScreen
content = re.sub(r'(@OptIn\(ExperimentalMaterial3Api::class\)\s*)+', '', content)
content = re.sub(r'(@Composable\s*)+fun VideoPlayerScreen\(', '@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)\n@Composable\nfun VideoPlayerScreen(', content)

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
    f.write(content)
