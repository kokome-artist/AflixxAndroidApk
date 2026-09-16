import re

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    content = f.read()

# Add ExperimentalMaterial3Api opt-in to the function
content = content.replace("@androidx.annotation.OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)\n@Composable\nfun VideoPlayerScreen(", "@androidx.compose.material3.ExperimentalMaterial3Api\n@Composable\nfun VideoPlayerScreen(")

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
    f.write(content)
