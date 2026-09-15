import re

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    vps = f.read()

vps = vps.replace('androidx.compose.material.icons.Icons.AutoMirrored.Filled.ArrowBack', 'androidx.compose.material.icons.Icons.Filled.ArrowBack')
vps = vps.replace('androidx.compose.material.icons.Icons.Default.AspectRatio', 'androidx.compose.material.icons.Icons.Filled.Settings')

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
    f.write(vps)

