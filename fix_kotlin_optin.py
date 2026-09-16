import re

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    content = f.read()

content = content.replace("@androidx.annotation.OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)\n@Composable", "@kotlin.OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)\n@Composable")

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
    f.write(content)
