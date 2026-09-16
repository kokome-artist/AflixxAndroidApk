import re

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    content = f.read()

content = content.replace("@androidx.compose.material3.ExperimentalMaterial3Api\n@Composable\nfun VideoPlayerScreen(", "@androidx.annotation.OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)\n@Composable\nfun VideoPlayerScreen(")
content = content.replace("@OptIn(ExperimentalMaterial3Api::class)\n@Composable\nfun VideoPlayerScreen(", "@androidx.annotation.OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)\n@Composable\nfun VideoPlayerScreen(")

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
    f.write(content)
