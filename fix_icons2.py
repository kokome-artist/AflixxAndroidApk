import re

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    vps = f.read()

vps = vps.replace('import androidx.compose.material.icons.filled.Public', 'import androidx.compose.material.icons.filled.Public\nimport androidx.compose.material.icons.filled.ArrowBack\nimport androidx.compose.material.icons.filled.Settings\nimport androidx.compose.material.icons.filled.Fullscreen')

vps = vps.replace('androidx.compose.material.icons.Icons.Filled.ArrowBack', 'Icons.Filled.ArrowBack')
vps = vps.replace('androidx.compose.material.icons.Icons.Filled.Settings', 'Icons.Filled.Fullscreen')

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
    f.write(vps)

